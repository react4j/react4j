"""Re-export real J2CL trees through attributes the CSS aspect cannot traverse."""

visibility("private")

def _resource_wrapper_impl(ctx):
    return [DefaultInfo(files = ctx.attr.input[DefaultInfo].files)]

resource_wrapper = rule(
    implementation = _resource_wrapper_impl,
    attrs = {"input": attr.label(mandatory = True)},
)
