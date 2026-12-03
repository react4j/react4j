load("@j2cl//build_defs:rules.bzl", _j2cl_library = "j2cl_library")
load("@rules_java//java:defs.bzl", _java_binary = "java_binary", _java_library = "java_library", _java_plugin = "java_plugin", _java_test = "java_test")
load("//examples:checks.bzl", "BASE_JAVACOPTS", "JAVACOPTS", "JVM_JAVACOPTS")
load(":j2cl_ide.bzl", "j2cl_ide_library")

visibility(["//..."])

FORMATTER_JVM_FLAGS = [
    "--add-exports=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED",
    "--add-exports=jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED",
    "--add-exports=jdk.compiler/com.sun.tools.javac.file=ALL-UNNAMED",
    "--add-exports=jdk.compiler/com.sun.tools.javac.parser=ALL-UNNAMED",
    "--add-exports=jdk.compiler/com.sun.tools.javac.tree=ALL-UNNAMED",
    "--add-exports=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED",
]

_JSPECIFY = Label("//third_party/java:jspecify")
_JSPECIFY_J2CL = Label("//third_party:jspecify-j2cl")
_NULLAWAY = Label("//third_party:nullaway_plugin")

def _compile_policy(srcs, javacopts, deps, plugins, j2cl = False):
    checks = JAVACOPTS if j2cl else JVM_JAVACOPTS
    options = ([] if j2cl else ["--release", "21"]) + (checks if srcs else BASE_JAVACOPTS)
    if srcs:
        jspecify = _JSPECIFY_J2CL if j2cl else _JSPECIFY
        if jspecify not in [value if type(value) == "Label" else native.package_relative_label(value) for value in deps]:
            deps = [jspecify] + deps
        if _NULLAWAY not in [value if type(value) == "Label" else native.package_relative_label(value) for value in plugins]:
            plugins = [_NULLAWAY] + plugins
    return (options + javacopts, deps, plugins)

_J2CL_IDE_DEPS = {
    Label("//:core"): Label("//core"),
    Label("//:css"): Label("//css/core"),
    Label("//:dom"): Label("//dom"),
    Label("//reconciler/src/main/java/react4j/reconciler:reconciler-j2cl"): Label("//reconciler/src/main/java/react4j/reconciler"),
    Label("//third_party:arez_core-j2cl"): Label("//third_party:arez_core"),
    Label("//third_party:braincheck_core-j2cl"): Label("//third_party/java:braincheck_core"),
    Label("//third_party:grim_annotations-j2cl"): Label("//third_party/java:grim_annotations"),
    Label("//third_party:javaemul_internal_annotations-j2cl"): Label("//third_party/java:javaemul_internal_annotations"),
    Label("//third_party:jsinterop_annotations-j2cl"): Label("//third_party/java:jsinterop_annotations"),
    Label("//third_party:jsinterop_base-j2cl"): Label("//third_party/java:base"),
    Label("//third_party:jspecify-j2cl"): Label("//third_party/java:jspecify"),
    Label("//third_party:org_jetbrains_annotations-j2cl"): Label("//third_party/java:org_jetbrains_annotations"),
    Label("//third_party:sting_core-j2cl"): Label("//third_party:sting_core"),
    Label("//third_party:zemeckis_core-j2cl"): Label("//third_party/java:zemeckis_core"),
}

def _ide_dependencies(deps, overrides):
    result = []
    for dep in deps:
        label = native.package_relative_label(dep)
        if label in overrides:
            resolved = overrides[label]
        elif label in _J2CL_IDE_DEPS:
            resolved = _J2CL_IDE_DEPS[label]
        elif label.repo_name == _JSPECIFY.repo_name and ("/src/main/java/" in label.package or "/src/test/java/" in label.package):
            resolved = label.same_package_label(label.name + "_ide")
        else:
            # Dependencies that supply assets, CSS or Closure JavaScript alone.
            resolved = None
        if resolved != None and resolved not in result:
            result.append(resolved)
    return result

def j2cl_library(name, srcs = [], javacopts = [], deps = [], plugins = [], tags = [], ide = True, ide_overrides = {}, **kwargs):
    options, deps, plugins = _compile_policy(srcs, javacopts, deps, plugins, j2cl = True)
    java_srcs = [src for src in srcs if not str(src).endswith((".js", ".zip"))]
    _j2cl_library(
        name = name,
        srcs = srcs,
        javacopts = options,
        deps = deps,
        plugins = plugins,
        tags = tags + ["no-ide"],
        experimental_enable_jspecify_support_do_not_enable_without_jspecify_static_checking_or_you_might_cause_an_outage = True,
        **kwargs
    )
    if ide and java_srcs:
        overrides = {native.package_relative_label(dep): target for dep, target in ide_overrides.items()}
        j2cl_ide_library(
            name = name + "_ide",
            srcs = java_srcs,
            j2cl = ":" + name,
            deps = _ide_dependencies(deps, overrides),
            exports = _ide_dependencies(kwargs.get("exports", []), overrides),
            tags = ["ide-j2cl-adapter", "manual"],
            testonly = kwargs.get("testonly", False),
            visibility = kwargs.get("visibility"),
        )

def java_library(name, srcs = [], javacopts = [], deps = [], plugins = [], **kwargs):
    options, deps, plugins = _compile_policy(srcs, javacopts, deps, plugins)
    _java_library(name = name, srcs = srcs, javacopts = options, deps = deps, plugins = plugins, **kwargs)

def java_plugin(name, srcs = [], javacopts = [], deps = [], plugins = [], **kwargs):
    options, deps, plugins = _compile_policy(srcs, javacopts, deps, plugins)
    _java_plugin(name = name, srcs = srcs, javacopts = options, deps = deps, plugins = plugins, **kwargs)

def java_binary(name, srcs = [], javacopts = [], deps = [], plugins = [], **kwargs):
    options, deps, plugins = _compile_policy(srcs, javacopts, deps, plugins)
    _java_binary(name = name, srcs = srcs, javacopts = options, deps = deps, plugins = plugins, exclude_build_data = True, **kwargs)

def java_test(name, srcs = [], javacopts = [], deps = [], plugins = [], jvm_flags = [], **kwargs):
    options, deps, plugins = _compile_policy(srcs, javacopts, deps, plugins)
    _java_test(name = name, srcs = srcs, javacopts = options, deps = deps, plugins = plugins, exclude_build_data = True, jvm_flags = ["-ea"] + jvm_flags, **kwargs)

def java_testng(name, srcs, test_classes = [], test_class = None, test_methods = [], deps = [], runtime_deps = [], jvm_flags = [], javacopts = [], **kwargs):
    if test_class and test_classes:
        fail("Specify only one of test_class or test_classes")
    if test_class:
        test_classes = [test_class]
    if not test_classes:
        fail("Specify test_class or test_classes")
    java_test(
        name = name,
        srcs = srcs,
        use_testrunner = False,
        main_class = "org.testng.TestNG",
        args = ["-testclass", ",".join(test_classes), "-verbose", "2"] + (["-methods", ",".join(test_methods)] if test_methods else []),
        deps = [Label("//third_party/java:testng")] + deps if srcs else [],
        runtime_deps = runtime_deps + ([Label("//third_party/java:testng")] + deps if not srcs else []),
        javacopts = javacopts,
        jvm_flags = jvm_flags,
        **kwargs
    )

def _checker_options_impl(ctx):
    output = ctx.actions.declare_file(ctx.label.name + ".txt")
    ctx.actions.write(output, "\n".join(["--release", "21"] + JVM_JAVACOPTS) + "\n")
    return [DefaultInfo(files = depset([output]))]

strict_checker_options = rule(implementation = _checker_options_impl)

# Depgen emits its configuration export without an explicit visibility.
def repository_files(srcs):
    native.exports_files(srcs, visibility = ["//:__subpackages__"])
