package react4j.reconciler;

import static react4j.FixtureElement.withInput;
import static react4j.reconciler.IsolatedReconcilerTest.captureWarnings;
import static react4j.reconciler.IsolatedReconcilerTest.equal;
import static react4j.reconciler.IsolatedReconcilerTest.props;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import jsinterop.annotations.JsConstructor;
import jsinterop.annotations.JsFunction;
import jsinterop.annotations.JsType;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.FixtureElement;
import react4j.HostElements;
import react4j.React;
import react4j.ReactElement;
import react4j.ReactNode;
import react4j.internal.NativeView;
import react4j.internal.OnComponentDidMount;
import react4j.internal.OnComponentDidUpdate;
import react4j.internal.ViewConstructorFunction;

@NullMarked
@JsType(namespace = "react4j.testing", name = "IsolatedStrictClassTest")
public final class IsolatedStrictClassTest {
    private IsolatedStrictClassTest() {}

    public static void phases(boolean strict, boolean enabled, boolean development) {
        final var driver = new Driver(strict && enabled, !strict && enabled);
        final var trace = new ArrayList<String>();
        final var fixture = new Probe[1];
        final ViewConstructorFunction type = Probe::new;
        props(type).set("componentClass", type);
        final var input = ReactElement.createViewElement(type)
                .input("trace", trace)
                .input("probe", fixture)
                .input("update", false);
        final var root = new MemoryRenderer(driver).createTestRoot(false);
        final var twice = development && enabled;
        root.render(wrap(strict, input), null);
        equal(
                twice
                        ? List.of("constructor", "constructor", "render", "render", "mount")
                        : List.of("constructor", "render", "mount"),
                trace);
        trace.clear();
        root.render(wrap(strict, withInput(input.dup(), "update", true)), null);
        equal(
                twice ? List.of("predicate", "render", "render", "update") : List.of("predicate", "render", "update"),
                trace);
        trace.clear();
        root.render(wrap(strict, input.dup()), null);
        equal(List.of("predicate"), trace);
        root.unmount(null);
    }

    public static void subtreeWarnings(boolean development) {
        final var root = new MemoryRenderer(new Driver(false, false)).createTestRoot(false);
        final var allHooks = withInput(diagnosticView("AllHooks"), "allHooks", true);
        final var mount = diagnosticView("OnlyMount");
        final var late = diagnosticView("LateMount");
        final var legacy = diagnosticView("LegacyProvider");
        final var legacyChild = diagnosticView("LegacyConsumer");
        props(legacy.type()).set("childContextTypes", FixtureValues.of());
        props(legacyChild.type()).set("contextTypes", FixtureValues.of());
        withInput(legacy, "children", legacyChild);
        final var first = region("first", React.ConcurrentMode, allHooks);
        final var second = region("second", React.StrictMode, mount);
        final var third = region("third", React.StrictMode, legacy);
        final var tree = HostElements.create(
                "div", null, null, FixtureValues.of("children", new Object[] {first, second, third}));
        final var initial = captureWarnings(() -> root.render(tree, null));
        if (development) {
            contains(initial, "strict-mode tree:\n    in ConcurrentMode\n    in div");
            contains(
                    initial,
                    "componentWillMount: Please update the following components to use componentDidMount instead:"
                            + " AllHooks");
            contains(
                    initial,
                    "componentWillReceiveProps: Please update the following components to use componentDidUpdate"
                            + " instead: AllHooks");
            contains(
                    initial,
                    "componentWillUpdate: Please update the following components to use componentDidUpdate instead:"
                            + " AllHooks");
            contains(
                    initial,
                    "strict-mode tree:\n"
                            + "    in StrictMode\n"
                            + "    in div\n\n"
                            + "componentWillMount: Please update the following components to use componentDidMount"
                            + " instead: OnlyMount");
            contains(
                    initial,
                    "Legacy context API has been detected within a strict-mode tree: \n"
                            + "    in StrictMode\n"
                            + "    in div\n\n"
                            + "Please update the following components: LegacyConsumer, LegacyProvider");
        } else {
            equal("", initial);
        }
        final var later = captureWarnings(() -> root.render(
                withInput(
                        tree.dup(), "children", new Object[] {first, withInput(second.dup(), "children", late), third}),
                null));
        if (development) {
            contains(later, "componentDidMount instead: LateMount");
            equal(false, later.contains("AllHooks"));
            equal(false, later.contains("OnlyMount"));
            equal(false, later.contains("Legacy context API"));
        } else {
            equal("", later);
        }
        root.unmount(null);
        equal("", captureWarnings(() -> root.render(tree, null)));
        root.unmount(null);
    }

    public static void deprecationWarnings(boolean development) {
        final var driver = new Driver(false, false);
        props(driver).set("warnDeprecatedLifecycles", true);
        final var root = new MemoryRenderer(driver).createTestRoot(false);
        final var first = withInput(diagnosticView("ZLegacyHooks"), "deprecated", true);
        final var second = withInput(diagnosticView("ALegacyHooks"), "deprecated", true);
        final var suppressed =
                withInput(withInput(diagnosticView("SuppressedLegacyHooks"), "deprecated", true), "suppressed", true);
        final var tree = ReactElement.createFragment(null, first, second, suppressed);
        final var warnings = captureLowPriorityWarnings(() -> root.render(tree, null));
        if (development) {
            final var messages = warnings.split("\u001E");
            equal(3, messages.length);
            for (final var message : messages) {
                contains(message, "Please update the following components: ALegacyHooks, ZLegacyHooks");
            }
            contains(messages[0], "componentWillMount is deprecated");
            contains(messages[1], "componentWillReceiveProps is deprecated");
            contains(messages[2], "componentWillUpdate is deprecated");
        } else {
            equal("", warnings);
        }
        equal(
                "",
                captureLowPriorityWarnings(() -> root.render(
                        withInput(
                                tree.dup(), "children", new ReactElement[] {first.dup(), second.dup(), suppressed.dup()
                                }),
                        null)));
        root.unmount(null);
        equal("", captureLowPriorityWarnings(() -> root.render(tree, null)));
        root.unmount(null);
    }

    private static String captureLowPriorityWarnings(Reconciler.Task action) {
        return FixtureConsole.lowPriorityWarnings(action);
    }

    public static void stringRefWarnings(boolean development) {
        final var root = new MemoryRenderer(new Driver(false, false)).createRoot(false);
        final var owner = new DiagnosticView[1];
        final var parent = withInput(diagnosticView("RefOwner"), "owner", owner);
        final var tree = ReactElement.createStrictMode(parent);
        final var warning = captureWarnings(() -> root.render(tree, null));
        if (development) {
            contains(warning, "A string ref, \"strictRef\", has been found within a strict mode tree.");
            contains(warning, "We recommend using createRef() instead.\n\n    in RefOwner\n    in StrictMode");
            contains(warning, "https://fb.me/react-strict-mode-string-ref");
        } else {
            equal("", warning);
        }
        final var refs =
                Objects.requireNonNull(props(Objects.requireNonNull(owner[0])).get("refs"));
        equal(true, props(refs).has("strictRef"));
        equal("", captureWarnings(() -> root.render(ReactElement.createStrictMode(parent.dup()), null)));
        root.unmount(null);
        equal(false, props(refs).has("strictRef"));
    }

    public static void reconciliation(boolean previousStrict, boolean nextStrict) {
        final ViewConstructorFunction type = Counter::new;
        props(type).set("componentClass", type);
        final var root = new MemoryRenderer(new Driver(false, false)).createTestRoot(false);
        final var first = ReactElement.createViewElement(type);
        root.render(mode(previousStrict, first), null);
        equal("count:1", renderedText(root));
        root.render(mode(nextStrict, first.dup()), null);
        equal(previousStrict == nextStrict ? "count:2" : "count:1", renderedText(root));
        root.unmount(null);
    }

    private static ReactNode mode(boolean strict, ReactElement child) {
        return strict ? ReactElement.createStrictMode(child) : ReactElement.createFragment(null, child);
    }

    private static @Nullable Object renderedText(MemoryRenderer.Root root) {
        return props(Js.<Object[]>uncheckedCast(root.getChildren())[0]).get("text");
    }

    private static final class Counter extends NativeView {
        private int renders;

        @JsConstructor
        Counter(JsPropertyMap<@Nullable Object> inputs) {
            super(inputs);
        }

        @Override
        public ReactNode render() {
            return ReactNode.of("count:" + ++renders);
        }
    }

    private static void contains(String warning, String text) {
        if (!warning.contains(text)) {
            throw new AssertionError("Expected " + text + " in " + warning);
        }
    }

    private static ReactElement diagnosticView(String name) {
        final var type = FixtureValues.distinctType(DiagnosticView::new);
        props(type).set("displayName", name);
        props(type).set("componentClass", type);
        return ReactElement.createViewElement(type).input("name", name);
    }

    private static ReactElement region(String key, Object type, ReactNode child) {
        final var element = FixtureElement.withType(
                HostElements.create("div", key, null, FixtureValues.of("children", child)), type);
        return element;
    }

    @JsFunction
    private interface Hook {
        void invoke();
    }

    private static final class DiagnosticView extends NativeView {
        @JsConstructor
        DiagnosticView(JsPropertyMap<@Nullable Object> inputs) {
            super(inputs);
            final var name = FixtureValues.stringValue(inputs.get("name"));
            if (Boolean.TRUE.equals(inputs.get("deprecated"))) {
                for (final var hook :
                        List.of("componentWillMount", "componentWillReceiveProps", "componentWillUpdate")) {
                    final Hook callback = this::deprecatedHook;
                    if (Boolean.TRUE.equals(inputs.get("suppressed"))) {
                        props(callback).set("__suppressDeprecationWarning", true);
                    }
                    props(this).set(hook, callback);
                }
            } else if ("RefOwner".equals(name)) {
                ((DiagnosticView[]) Objects.requireNonNull(inputs.get("owner")))[0] = this;
            } else if (name.startsWith("Legacy")) {
                if ("LegacyProvider".equals(name)) {
                    props(this).set("getChildContext", (ChildContext) FixtureValues::of);
                }
            } else {
                props(this).set("UNSAFE_componentWillMount", (Hook) () -> {});
                if (Boolean.TRUE.equals(inputs.get("allHooks"))) {
                    props(this).set("UNSAFE_componentWillReceiveProps", (Hook) () -> {});
                    props(this).set("UNSAFE_componentWillUpdate", (Hook) () -> {});
                }
            }
        }

        private void deprecatedHook() {}

        @Override
        public @Nullable ReactNode render() {
            if (requireInputs().has("owner")) {
                return HostElements.create("span", null, "strictRef", FixtureValues.of());
            }
            final var children = requireInputs().get("children");
            return null == children ? null : Js.uncheckedCast(children);
        }
    }

    private static ReactNode wrap(boolean strict, ReactElement element) {
        return strict ? ReactElement.createStrictMode(element) : element;
    }

    @JsFunction
    private interface ChildContext {
        Object get();
    }

    @JsFunction
    private interface Predicate {
        boolean shouldUpdate(Object inputs);
    }

    private static final class Probe extends NativeView implements OnComponentDidMount, OnComponentDidUpdate {
        private final List<String> trace;

        @JsConstructor
        Probe(JsPropertyMap<@Nullable Object> inputs) {
            super(inputs);
            trace = Js.uncheckedCast(Objects.requireNonNull(inputs.get("trace")));
            trace.add("constructor");
            ((Probe[]) Objects.requireNonNull(inputs.get("probe")))[0] = this;
            props(this).set("shouldComponentUpdate", (Predicate) next -> {
                trace.add("predicate");
                return Boolean.TRUE.equals(props(next).get("update"));
            });
        }

        @Override
        public @Nullable ReactNode render() {
            trace.add("render");
            return null;
        }

        @Override
        public void componentDidMount() {
            trace.add("mount");
        }

        @Override
        public void componentDidUpdate(JsPropertyMap<@Nullable Object> previous) {
            trace.add("update");
        }
    }

    private record Driver(boolean strictReplay, boolean outsideStrict) implements MemoryRenderer.SchedulerCallbacks {
        Driver {
            props(this).set("replayOutsideStrictMode", outsideStrict);
        }

        @Override
        public double now() {
            return 0;
        }

        @Override
        public boolean userTimingEnabled() {
            return false;
        }

        @Override
        public boolean replayFailedRender() {
            return false;
        }

        @Override
        public boolean profilerEnabled() {
            return false;
        }

        @Override
        public Reconciler.@Nullable ProfilerInteractions profilerInteractions() {
            return null;
        }

        @Override
        public boolean shouldYield(double deadline) {
            return false;
        }

        @Override
        public int schedule(Reconciler.Task task, int delay) {
            throw new AssertionError("Synchronous host");
        }

        @Override
        public void cancel(int handle) {}
    }
}
