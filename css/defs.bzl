"""Bazel rules for CSS-in-Java."""

load("@rules_closure//closure:defs.bzl", "CLOSURE_JS_TOOLCHAIN_ATTRS", "ClosureJsBinaryInfo", "closure_js_binary", "create_closure_js_library")
load("@rules_java//java:defs.bzl", "JavaInfo")
load("//tools/web-assets:defs.bzl", "ASSET_TOOL_ATTRIBUTES", "prepare_file")
load(":inputs.bzl", _css_compiled_provider = "css_compiled_provider", _css_sources = "css_sources")

visibility(["//..."])

css_sources = _css_sources
css_compiled_provider = _css_compiled_provider

_WebAssetsInfo = provider("Declared logical asset paths and their byte-independent catalogue.", fields = ["files", "manifest", "prepared"])

# Read by collection aspects; source bytes are inputs only to asset processing/packaging.
def _web_assets_impl(ctx):
    package_path = "/" + ctx.label.package + "/"
    roots = [marker for marker in ["/src/main/assets/", "/src/test/assets/"] if marker in package_path]
    if len(roots) != 1:
        fail("web_assets must be declared below src/main/assets or src/test/assets")
    prefix = package_path.split(roots[0], 1)[1]
    files = {}
    manifest = {}
    prepared = []
    for file in ctx.files.srcs:
        if file.is_directory:
            fail("web_assets requires individually declared files: " + str(file))
        own_package = file.owner.package == ctx.label.package and file.owner.repo_name == ctx.label.repo_name
        marker = "/" + ctx.label.package + "/"
        relative = ("/" + file.short_path).split(marker, 1)[1] if own_package else file.basename
        logical = prefix + relative
        if logical in files:
            fail("Duplicate declared logical asset path: " + logical)
        if any([part in ["", ".", ".."] for part in logical.split("/")]) or any([char in logical for char in ["\\", ":", "?", "#", "%"]]):
            fail("Invalid logical asset path: " + logical)
        files[logical] = file
        manifest[logical] = file.path
        metadata = prepare_file(ctx, file, logical, ctx.label.name + "_prepared/" + relative)
        prepared.append(metadata)
    ctx.actions.write(ctx.outputs.manifest, json.encode({path: manifest[path] for path in sorted(manifest)}))
    return [DefaultInfo(files = depset([ctx.outputs.manifest])), _WebAssetsInfo(files = files, manifest = ctx.outputs.manifest, prepared = prepared), create_closure_js_library(ctx)]

web_assets = rule(
    implementation = _web_assets_impl,
    outputs = {"manifest": "%{name}.assets.json"},
    attrs = dict(CLOSURE_JS_TOOLCHAIN_ATTRS, **dict(ASSET_TOOL_ATTRIBUTES, srcs = attr.label_list(allow_files = True, mandatory = True))),
)

_CssInfo = provider("Transitive J2CL resources, compiler validations and byte-independent asset catalogues.", fields = ["trees", "projections", "validations", "asset_manifests", "asset_files", "prepared"])

def _collect_impl(target, ctx):
    transitive = []
    projections = []
    own_projections = []
    manifests = []
    files = []
    own = []
    prepared = []
    validations = []
    if _WebAssetsInfo in target:
        own = [target[_WebAssetsInfo].manifest]
        files = [depset(target[_WebAssetsInfo].files.values())]
        prepared = [depset(target[_WebAssetsInfo].prepared)]
    for attribute in ["deps", "exports", "srcs"]:
        for dep in getattr(ctx.rule.attr, attribute, []):
            if _CssInfo in dep:
                transitive.append(dep[_CssInfo].trees)
                projections.append(dep[_CssInfo].projections)
                validations.append(dep[_CssInfo].validations)
                manifests.append(dep[_CssInfo].asset_manifests)
                files.append(dep[_CssInfo].asset_files)
                prepared.append(dep[_CssInfo].prepared)

    # J2CL declares its per-library JavaScript directory as a tree artifact.
    trees = [file for file in target[DefaultInfo].files.to_list() if file.is_directory and file.basename.endswith(".js")]

    for index, tree in enumerate(trees):
        if tree.owner == ctx.label:
            projected = ctx.actions.declare_directory(ctx.label.name + "_css_resources_" + str(index))
            args = ctx.actions.args()
            args.use_param_file("@%s", use_always = True)
            args.set_param_file_format("multiline")
            args.add("--project-resources")
            args.add(tree.path)
            args.add(projected.path)
            ctx.actions.run(
                executable = ctx.executable._catalogue,
                inputs = [tree],
                outputs = [projected],
                arguments = [args],
                mnemonic = "CssCatalogue",
                progress_message = "Preparing CSS resources for %s" % ctx.label,
                execution_requirements = {"requires-worker-protocol": "json", "supports-workers": "1"},
            )
            own_projections.append((tree, projected))

    # JS linking can otherwise skip J2CL's full javac action and its configured checks.
    own_validations = target[JavaInfo].runtime_output_jars if JavaInfo in target else []
    return [_CssInfo(trees = depset(trees, transitive = transitive), projections = depset(own_projections, transitive = projections), validations = depset(own_validations, transitive = validations), asset_manifests = depset(own, transitive = manifests), asset_files = depset(transitive = files), prepared = depset(transitive = prepared))]

_collect = aspect(
    implementation = _collect_impl,
    attr_aspects = ["deps", "exports", "srcs"],
    attrs = {"_catalogue": attr.label(default = Label("//css/linker/src/main/java/react4j/css/linker:catalogue"), executable = True, cfg = "exec")},
)

def _resource_trees(infos):
    trees = depset(transitive = [info.trees for info in infos])

    # Replace by artifact identity so re-exports cannot add the same resources twice.
    projections = dict(depset(transitive = [info.projections for info in infos]).to_list())
    return depset([projections.get(tree, tree) for tree in trees.to_list()])

def _configuration_impl(ctx):
    trees = _resource_trees([dep[_CssInfo] for dep in ctx.attr.deps])
    manifests = depset(transitive = [dep[_CssInfo].asset_manifests for dep in ctx.attr.deps])
    args = ctx.actions.args()
    args.use_param_file("@%s", use_always = True)
    args.set_param_file_format("multiline")
    args.add("--output", ctx.outputs.json)
    args.add("--link", ctx.label.repo_name + "//" + ctx.label.package + ":" + ctx.attr.binary_name)
    args.add("--mode", "optimized" if ctx.attr.compilation_level == "ADVANCED" else "retain")
    args.add_all(trees, before_each = "--input", expand_directories = False)
    args.add_all(ctx.attr.defs, before_each = "--define")
    args.add_all(manifests, before_each = "--asset-catalogue")
    ctx.actions.run(
        executable = ctx.executable._catalogue,
        inputs = depset(transitive = [trees, manifests]),
        outputs = [ctx.outputs.json],
        arguments = [args],
        mnemonic = "CssCatalogue",
        execution_requirements = {"requires-worker-protocol": "json", "supports-workers": "1"},
    )
    return [DefaultInfo(files = depset([ctx.outputs.json])), OutputGroupInfo(_validation = depset(transitive = [dep[_CssInfo].validations for dep in ctx.attr.deps]))]

_configuration = rule(
    implementation = _configuration_impl,
    outputs = {"json": "%{name}.json"},
    attrs = {
        "binary_name": attr.string(mandatory = True),
        "compilation_level": attr.string(mandatory = True),
        "defs": attr.string_list(),
        "deps": attr.label_list(aspects = [_collect]),
        "_catalogue": attr.label(default = Label("//css/linker/src/main/java/react4j/css/linker:catalogue"), executable = True, cfg = "exec"),
    },
)

def _css_js_binary_impl(name, visibility, deps, compilation_level, defs, testonly, **kwargs):
    """Complete Closure link producing evidence for independently rooted CSS bundles."""
    _configuration(
        name = name + "_css_catalogue",
        binary_name = name,
        compilation_level = compilation_level,
        deps = deps,
        defs = defs,
        testonly = testonly,
    )
    closure_js_binary(
        name = name,
        deps = deps,
        compilation_level = compilation_level,
        compiler = Label("//css/linker/src/main/java/react4j/css/linker:worker"),
        compiler_config = name + "_css_catalogue.json",
        compiler_report = name + ".css-live.json",
        defs = defs,
        testonly = testonly,
        visibility = visibility,
        **kwargs
    )

css_js_binary = macro(
    implementation = _css_js_binary_impl,
    inherit_attrs = closure_js_binary,
    attrs = {
        "compilation_level": attr.string(default = "ADVANCED"),
        "compiler": None,
        "compiler_config": None,
        "compiler_report": None,
        "defs": attr.string_list(),
        "deps": attr.label_list(mandatory = True),
        "testonly": attr.bool(default = False, configurable = False),
    },
)

_CssBundleInfo = provider("Independently pruned CSS and map from a particular JavaScript link.", fields = ["css", "source_map", "root"])

def _bundle_impl(ctx):
    trees = _resource_trees([ctx.attr.root[_CssInfo]])
    evidence = []
    args = ctx.actions.args()
    args.use_param_file("@%s", use_always = True)
    args.set_param_file_format("multiline")
    args.add("--css", ctx.outputs.css)
    args.add("--map", ctx.outputs.source_map)
    args.add_all(trees, before_each = "--input", expand_directories = False)
    args.add_all(ctx.files.shared, before_each = "--shared")
    args.add_all(ctx.attr.globals, before_each = "--global")
    if ClosureJsBinaryInfo in ctx.attr.root:
        binary = ctx.attr.root[ClosureJsBinaryInfo]
        if not binary.compiler_config or not binary.compiler_report:
            fail("CSS bundles rooted in a Closure binary require css_js_binary so liveness evidence is produced; use a library root for an unlinked library")
        evidence = [binary.compiler_config, binary.compiler_report, binary.bin]
        args.add("--link-config", binary.compiler_config)
        args.add("--liveness", binary.compiler_report)
        args.add("--javascript", binary.bin)
        label = binary.bin.owner
        args.add("--link", label.repo_name + "//" + label.package + ":" + label.name)
    ctx.actions.run(
        executable = ctx.executable._bundler,
        inputs = depset(ctx.files.shared + evidence, transitive = [trees]),
        outputs = [ctx.outputs.css, ctx.outputs.source_map],
        arguments = [args],
        mnemonic = "CssBundle",
        execution_requirements = {"requires-worker-protocol": "json", "supports-workers": "1"},
    )
    return [
        DefaultInfo(files = depset([ctx.outputs.css, ctx.outputs.source_map])),
        OutputGroupInfo(css = depset([ctx.outputs.css]), source_map = depset([ctx.outputs.source_map]), _validation = ctx.attr.root[_CssInfo].validations),
        _CssBundleInfo(css = ctx.outputs.css, source_map = ctx.outputs.source_map, root = ctx.attr.root[ClosureJsBinaryInfo].bin.owner if ClosureJsBinaryInfo in ctx.attr.root else ctx.attr.root.label),
    ]

css_bundle = rule(
    implementation = _bundle_impl,
    attrs = {
        "css": attr.output(mandatory = True),
        "globals": attr.string_list(doc = "Binary Java names of @GlobalCss roots, visited in order after their dependencies."),
        "root": attr.label(mandatory = True, aspects = [_collect]),
        "shared": attr.label_list(allow_files = [".css"]),
        "source_map": attr.output(mandatory = True),
        "_bundler": attr.label(default = Label("//css/bundler"), executable = True, cfg = "exec"),
    },
)

WebBundleInfo = provider("Finalized JavaScript, maps and retained assets with a build inventory.", fields = ["directory", "manifest", "javascript", "source_map", "styles"])

def _web_bundle_impl(ctx):
    binary = ctx.attr.root[ClosureJsBinaryInfo]
    if not binary.compiler_config or not binary.compiler_report:
        fail("web_bundle requires a css_js_binary root")
    resources = ctx.attr.root[_CssInfo]
    directory = ctx.actions.declare_directory(ctx.label.name)
    args = ctx.actions.args()
    args.use_param_file("@%s", use_always = True)
    args.set_param_file_format("multiline")
    args.add("--directory", directory.path)
    args.add("--manifest", ctx.outputs.manifest)
    args.add("--output-js", ctx.outputs.javascript)
    args.add("--output-map", ctx.outputs.source_map)
    args.add("--javascript", binary.bin)
    args.add("--map", binary.map)
    args.add("--link-config", binary.compiler_config)
    args.add("--liveness", binary.compiler_report)
    label = binary.bin.owner
    args.add("--link", label.repo_name + "//" + label.package + ":" + label.name)
    args.add_all(resources.trees, before_each = "--input", expand_directories = False)
    args.add_all(resources.asset_manifests, before_each = "--asset-catalogue")
    args.add_all(resources.prepared, before_each = "--prepared")
    styles = {}
    style_inputs = []
    for target, name in ctx.attr.styles.items():
        style = target[_CssBundleInfo]
        if style.root != binary.bin.owner:
            fail("Every CSS variant must share the web_bundle JavaScript root")
        if not name.endswith(".css") or name in styles.values():
            fail("CSS variant deployment names must be distinct .css paths")
        output = ctx.actions.declare_file(ctx.label.name + "_styles/" + name)
        source_map = ctx.actions.declare_file(ctx.label.name + "_styles/" + name + ".map")
        styles[output] = name
        styles[source_map] = name + ".map"
        style_inputs.extend([style.css, style.source_map])
        args.add("--style", json.encode({"input": style.css.path, "map": style.source_map.path, "name": name, "output": output.path, "outputMap": source_map.path}))
    ctx.actions.run(
        executable = ctx.executable._tool,
        inputs = depset([binary.bin, binary.map, binary.compiler_config, binary.compiler_report] + style_inputs, transitive = [resources.trees, resources.asset_manifests, resources.asset_files, resources.prepared]),
        outputs = [directory, ctx.outputs.manifest, ctx.outputs.javascript, ctx.outputs.source_map] + styles.keys(),
        arguments = [args],
        mnemonic = "WebBundle",
        execution_requirements = {"requires-worker-protocol": "json", "supports-workers": "1"},
    )
    return [DefaultInfo(files = depset([directory])), WebBundleInfo(directory = directory, manifest = ctx.outputs.manifest, javascript = ctx.outputs.javascript, source_map = ctx.outputs.source_map, styles = styles), OutputGroupInfo(manifest = depset([ctx.outputs.manifest]), javascript = depset([ctx.outputs.javascript]), source_map = depset([ctx.outputs.source_map]), _validation = resources.validations)]

web_bundle = rule(
    implementation = _web_bundle_impl,
    outputs = {"javascript": "%{name}.js", "manifest": "%{name}.manifest.json", "source_map": "%{name}.js.map"},
    attrs = {
        "root": attr.label(mandatory = True, providers = [ClosureJsBinaryInfo], aspects = [_collect]),
        "styles": attr.label_keyed_string_dict(providers = [_CssBundleInfo], doc = "CSS variant to application-relative .css deployment path."),
        "_tool": attr.label(default = Label("//css/bundler/src/main/java/react4j/css/bundler:assets_tool"), executable = True, cfg = "exec"),
    },
)
