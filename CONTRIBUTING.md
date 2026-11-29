# Contributing to React4j

Follow the [Code of Conduct](CODE_OF_CONDUCT.md). Describe the problem, resulting behavior and relevant verification in a pull request. Add user-facing changes, including processor diagnostics and generated APIs, under `Unreleased` in [CHANGELOG.md](CHANGELOG.md). Keep logical changes in separate commits.

## Build and checks

Use Bazel 9.3.1 (pinned in `.bazelversion`, typically selected by Bazelisk) and Bash. Bazel downloads the Java toolchains, compiler dependencies and Chromium. Owned Java sources, publication bytecode and generated sources target Java 21; annotation processing requires Java 21 or later; build tools use the pinned Java 25 toolchain. Dependency maintenance uses a host Java 17+ command.

| Task | Command |
| --- | --- |
| Complete local/CI gate | `tools/check.sh` |
| Product archives | `bazel build //tools/release:maven_artifacts` |
| Core and DOM dependency checks | `bazel test //core:tests //dom:tests` |
| Processor tests | `bazel test //processor:all_tests` |
| Distribution and bundle tests | `bazel test //tools/release:tests` |
| Browser tests, development | `bazel test //:browser_tests` |
| Browser tests, optimized production | `bazel test -c opt //:browser_tests` |
| Format Java / check Java | `tools/java_format.sh write` / `tools/java_format.sh check` |
| Format Bazel / check Bazel | `bazel run //tools/buildifier:buildifier` / `bazel run //tools/buildifier:buildifier_check` |
| Review hermeticity | `bazel run //tools/ahab:hermeticity.check` |
| Update Java dependencies | Edit `third_party/java/dependencies.yml`, then `tools/update_java_deps.sh` |
| Preview example | `tools/examples.sh serve [hello_world\|drumloop\|heart-rate-monitor\|todomvc-raw\|todomvc-arez\|todomvc-sting\|native-utilities\|utility-css\|webspeechdemo] [development\|production]` |
| Build / check / serve site | `tools/site.sh build` / `tools/site.sh check` / `tools/site.sh serve` |

The complete gate runs local verification only. Publication commands are separate and documented in the [release guide](tools/release/README.md). Encrypted `etc/secrets` is retained untouched and is not needed for builds or checks.

## Java and nullness

Use the checked-in formatter and the complete Error Prone/NullAway policy in `examples/checks.bzl`. Mark owned packages/types with JSpecify `@NullMarked`; use JSpecify `@Nullable` for values that may be null. Legacy nullness annotations do not define processor contracts. Prefer specified contracts over suppressions. Keep runtime checks that establish a fact about nullable or JavaScript data; remove argument checks already proven by the static contract.

The processor distinguishes required builder calls from nullable values. Nullable AUTODETECT inputs are optional; explicitly required nullable inputs require a call and accept null. Optional non-null inputs need a non-null default or tree-context source. Parametric type variables preserve their conditional nullness; generation diagnoses missing evidence where it cannot safely initialize or omit a value. See [Project Setup](docs/project_setup.md) for consumer compiler configuration.

## Generators and fixtures

Edit generator sources and regenerate expected output; do not hand-edit generated Java. DOM templates and Java generators are in `tools/generation/`.

Processor fixtures are in `processor/src/test/fixtures`. The harness checks complete output sets and exact formatted/unformatted goldens, then compiles every emitted body with the full checker policy, including integrated Arez/Sting output. Update only the affected family with `tools/update_goldens.sh generated`, `jspecify` or `regressions`. The updater protects concurrent edits, copies only changed candidate outputs and reruns the family. Review the resulting diff, including diagnostics and file additions/removals. CSS fixtures use `css/processor/src/test/fixtures` and `tools/update_goldens.sh css`, with paired formatted/unformatted goldens covering generated Java, CSS resources and diagnostics.

## Reconciler development

Use the JVM development suite to step through a component update with ordinary Java breakpoints.

```sh
bazel test //reconciler/src/test/java/react4j/reconciler:jvm_isolated_development
bazel test //reconciler/src/test/java/react4j/reconciler:jvm_isolated_production
bazel test //reconciler/src/test/js/react4j/testing:isolated_cases_test
```

The [engine package](reconciler/src/main/java/react4j/reconciler) contains the per-root work loop, Fiber state, child matching, cross-root scheduling and commit passes. The [test package](reconciler/src/test/java/react4j/reconciler) contains the in-memory host, shared case registry and plain Java fixture components. The [upstream mappings](tools/verification/runtime/upstream/README.md) identify the original assertions and the cases that exercise JavaScript directly. See the [runtime source-set decision](docs/adr/0009-run-the-reconciler-on-the-jvm-and-j2cl.md) for the JVM and browser boundaries.

## Browser and distribution boundaries

Public `//:core` and `//:dom` provide J2CL libraries derived from the complete publication source archives; `//:css` supplies CSS annotations. `//:processor` and `//:css_processor` are annotation processor plugins. Root `//:defs.bzl` re-exports the public build rules, macros and providers. Curated dependency aliases in `//third_party` share upstream library compilations and offer optional processors/checkers. Implementation targets and Starlark modules restrict access to repository consumers. See the [Bazel integration contract](docs/specs/bazel-integration.md).

Use the checked rules in `third_party/java/rules.bzl` for owned Java packages, including the examples and browser tests. Use a JVM target for JVM execution or when a consumer needs JVM bytecode, such as a publication or bytecode check. Use J2CL for browser and Node JavaScript. When the same sources have both kinds of consumer, import the JVM target in the IDE. In other packages, the J2CL rule creates an `*_ide` target that exposes its authored sources and generated jars through `JavaInfo`. Downstream applications can use native J2CL with their own checker selection. CSS linking requests J2CL's javac outputs as validations so JavaScript-only builds run those checks.

Open the workspace in IntelliJ IDEA with the JetBrains Bazel plugin. The [managed project view](tools/intellij/.managed.bazelproject) syncs manual IDE targets and excludes the browser overlays and deliberately invalid fixtures. After a build or sync, use navigation from a checked example such as `DrumMachineView.java` into its generated builder to check generated sources.

Browser applications compile the Java renderer into `app.js`. Development uses BUNDLE with runtime Closure defines. `-c opt` selects ADVANCED production. Both modes exercise generated inputs, context and runtime configuration.

Child matching, Fiber state, and commit ordering live in the [reconciler](reconciler/src/main/java/react4j/reconciler/Reconciler.java). Platform renderers supply host operations and a scheduler. The in-memory host builds without ReactDOM and runs the [original React 16.6 reconciler suites](tools/verification/runtime/upstream/README.md) in Node. For browser changes, also compare the DOM scenarios, TodoMVC workloads and React DevTools behavior with the [pinned React 16.6 reference](tools/verification/runtime/README.md).

Write browser scenarios and assertions in checked Java/J2CL, called by thin Closure test-suite modules. Keep native JavaScript for browser/service instrumentation, generated-overlay discovery and interop fixtures. Compare observations in Java using explicit assertion failures that remain active in optimized builds.

## Coverage

The full gate enforces [coverage.json](tools/verification/coverage.json), including per-class overrides. It writes `reports/coverage/jvm.lcov`, `runtime.lcov` and `summary.txt`.

Core, reconciler and DOM code execute in pinned Chromium with the J2CL renderer and Arez, in both runtime configurations. Their coverage bundle preserves every owned J2CL module without optimization or pruning. Publication class archives supply the complete Java line and method inventory without loading or executing runtime classes; source maps and parsed Java expressions/callables establish browser execution. Every runtime hit comes from Chromium. Ambiguous or unmapped execution remains uncovered. Other configured roots use JVM coverage directly.

Browser branch obligations cover conditions, ternaries, short circuits, assertions, loop exits and switch arm entries, including fallthrough and unmatched defaults. These source decisions have stable identities independent of JVM branch numbering. Missing modules, source maps, declared sources, method inventories or counters fail collection. When investigating a coverage failure, retain the raw reports and verify attribution before changing tests or rules.

## Documentation and releases

Reader documentation lives in `docs/`; Java/CommonMark rendering, templates and navigation live in `tools/site/` and `website/`. Snippets come from checked example source jars. Site generation validates local links, assets, fragments, navigation and snippet boundaries. Rebuild and refresh the local preview after edits. Site deployment replaces published content with the generated site and preserves Git metadata.

Before signing or publishing, follow the [release guide](tools/release/README.md), verify the migrated Arez Maven prerequisite and review the exact tag and bundle. Keep validation independent of credentials and remote mutation.
