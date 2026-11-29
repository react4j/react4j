"""Java metadata for IDEs, backed by an existing J2CL compilation."""

load("@rules_java//java/common:java_info.bzl", "JavaInfo")

visibility("private")

def _j2cl_ide_library_impl(ctx):
    original = ctx.attr.j2cl[JavaInfo]
    output = original.java_outputs[0]
    return [
        DefaultInfo(),
        JavaInfo(
            compile_jar = output.compile_jar,
            deps = [dep[JavaInfo] for dep in ctx.attr.deps],
            exports = [dep[JavaInfo] for dep in ctx.attr.exports],
            generated_class_jar = output.generated_class_jar,
            generated_source_jar = output.generated_source_jar,
            header_compilation_jar = output.header_compilation_jar,
            output_jar = output.class_jar,
            source_jar = output.source_jar,
            neverlink = True,
        ),
    ]

j2cl_ide_library = rule(
    implementation = _j2cl_ide_library_impl,
    attrs = {
        "deps": attr.label_list(providers = [JavaInfo]),
        "exports": attr.label_list(providers = [JavaInfo]),
        "j2cl": attr.label(mandatory = True, providers = [JavaInfo]),
        # IntelliJ uses these when JavaInfo has no compilation_info.
        "javacopts": attr.string_list(default = ["-source 21", "-target 21"]),
        "srcs": attr.label_list(allow_files = [".java", ".jar", ".srcjar"]),
    },
)
