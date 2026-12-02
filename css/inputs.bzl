"""Explicit CSS inputs available during Java header and J2CL compilation."""

load("@j2cl//build_defs:rules.bzl", "j2cl_import", "j2cl_library")
load("@rules_java//java/common:java_info.bzl", "JavaInfo")

visibility(["//css"])

def _inputs_impl(ctx):
    if not ctx.files.srcs:
        fail("css_sources requires at least one explicit source")
    package_path = "/" + ctx.label.package + "/"
    roots = [marker for marker in ["/src/main/java/", "/src/test/java/", "/src/main/css/", "/src/test/css/"] if marker in package_path]
    if len(roots) != 1:
        fail("css_sources must be declared beside package sources under src/main/java, src/test/java, src/main/css or src/test/css")
    prefix = package_path.split(roots[0], 1)[1]
    args = ctx.actions.args()
    args.add(ctx.outputs.jar)
    for file in ctx.files.srcs:
        if file.is_directory or file.owner.package != ctx.label.package or file.owner.repo_name != ctx.label.repo_name:
            fail("css_sources requires individually declared files in its package: " + str(file))
        relative = ("/" + file.short_path).split("/" + ctx.label.package + "/", 1)[1]
        args.add(prefix + relative)
        args.add(file)
    ctx.actions.run(
        executable = ctx.executable._tool,
        inputs = ctx.files.srcs,
        outputs = [ctx.outputs.jar],
        arguments = [args],
        mnemonic = "CssInputs",
    )
    return [DefaultInfo(files = depset([ctx.outputs.jar])), JavaInfo(output_jar = ctx.outputs.jar, compile_jar = ctx.outputs.jar)]

_inputs = rule(
    implementation = _inputs_impl,
    outputs = {"jar": "%{name}.jar"},
    attrs = {
        "srcs": attr.label_list(allow_files = [".css"], mandatory = True),
        "_tool": attr.label(default = Label("//css/processor/src/main/java/react4j/css/processor:css_inputs"), executable = True, cfg = "exec"),
    },
)

def css_sources(name, srcs, visibility = None, testonly = False):
    """Provide name for J2CL dependencies and name_java for JVM dependencies."""
    _inputs(name = name + "_java", srcs = srcs, visibility = visibility, testonly = testonly)
    j2cl_import(name = name, jar = ":" + name + "_java", visibility = visibility, testonly = testonly)

def _compiled_impl(ctx):
    jars = ctx.attr.provider[JavaInfo].runtime_output_jars
    args = ctx.actions.args()
    args.add(ctx.outputs.jar)
    args.add_all(jars)
    ctx.actions.run(
        executable = ctx.executable._tool,
        inputs = jars,
        outputs = [ctx.outputs.jar],
        arguments = [args],
        mnemonic = "CssProvider",
    )
    return [DefaultInfo(files = depset([ctx.outputs.jar])), JavaInfo(output_jar = ctx.outputs.jar, compile_jar = ctx.outputs.jar)]

_compiled = rule(
    implementation = _compiled_impl,
    outputs = {"jar": "%{name}.jar"},
    attrs = {
        "provider": attr.label(mandatory = True, providers = [JavaInfo]),
        "_tool": attr.label(default = Label("//css/processor/src/main/java/react4j/css/processor:css_providers"), executable = True, cfg = "exec"),
    },
)

def css_compiled_provider(name, provider, visibility = None, testonly = False, tags = []):
    """Export a native J2CL provider and header-visible bindings from its full javac output."""
    _compiled(name = name + "_metadata_java", provider = provider, visibility = ["//visibility:private"], testonly = testonly, tags = tags)
    j2cl_import(name = name + "_metadata", jar = ":" + name + "_metadata_java", visibility = ["//visibility:private"], testonly = testonly, tags = tags)
    j2cl_library(name = name, exports = [provider, ":" + name + "_metadata"], generate_build_test = False, generate_j2wasm_library = False, visibility = visibility, testonly = testonly, tags = tags)
