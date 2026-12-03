package react4j.dom;

import static react4j.FixtureElement.withInput;
import static react4j.webtesting.Checks.check;
import static react4j.webtesting.Checks.equal;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import jsinterop.annotations.JsConstructor;
import jsinterop.annotations.JsFunction;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.HostElements;
import react4j.ReactElement;
import react4j.ReactNode;
import react4j.internal.NativeView;
import react4j.internal.OnComponentDidMount;
import react4j.internal.OnComponentWillUnmount;
import react4j.internal.ViewConstructorFunction;
import react4j.reconciler.ReconcilerTestAccess;
import react4j.webtesting.Browser;

@NullMarked
public final class ClassStateBrowserTest {
    private ClassStateBrowserTest() {}

    static void run(Browser.Element host, boolean production) {
        classShapeDiagnostics(host, production);
        statelessProps(host);
        contextInClassConstructor(host);
        ordinaryClassLifecycle(host);
        componentStringRefs(host);
    }

    private static void statelessProps(Browser.Element host) {
        final ViewConstructorFunction inner = InputView::new;
        describe(inner, "Inner");
        final var child = ReactElement.createViewElement(inner);
        final var outer = ReactElement.createViewElement(DrawingView::new).input("draw", (Draw) view ->
                withInput(child.dup(), "initialValue", view.requireInputs().get("value")));
        render(withInput(outer.dup(), "value", "foo"), host);
        assertHost(host, "DIV", "foo");
        render(withInput(outer.dup(), "value", "bar"), host);
        assertHost(host, "DIV", "bar");
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void contextInClassConstructor(Browser.Element host) {
        final ReconcilerTestAccess.Validator accept = (values, property, name, location, publicName, secret) -> null;
        final ContextConstructor contextReader = ContextInputs::new;
        final ViewConstructorFunction reader = Js.uncheckedCast(contextReader);
        describe(reader, "Foo").set("contextTypes", JsPropertyMap.of("tag", accept, "className", accept));
        final ViewConstructorFunction provider = ClassContextProvider::new;
        describe(provider, "Outer").set("childContextTypes", JsPropertyMap.of("tag", accept, "className", accept));
        final var app = ReactElement.createViewElement(provider).input("child", ReactElement.createViewElement(reader));
        render(withInput(withInput(app.dup(), "tag", "span"), "className", "foo"), host);
        assertHost(host, "SPAN", "foo");
        ReactDOM.unmountComponentAtNode(host);
        render(withInput(withInput(app.dup(), "tag", "div"), "className", "bar-through-context"), host);
        assertHost(host, "DIV", "bar-through-context");
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void ordinaryClassLifecycle(Browser.Element host) {
        final var actions = new ArrayList<String>();
        final ViewConstructorFunction type = OrdinaryHooks::new;
        describe(type, "Foo");
        final var element = ReactElement.createViewElement(type).input("actions", actions);
        render(withInput(element.dup(), "value", "foo"), host);
        assertHost(host, "SPAN", "foo");
        check(actions.equals(List.of("will-mount", "did-mount")), "Ordinary mount phases: " + actions);
        actions.clear();
        render(withInput(element.dup(), "value", "bar"), host);
        assertHost(host, "SPAN", "bar");
        check(
                actions.equals(List.of("receive-props:bar", "should-update:bar", "will-update:bar", "did-update:foo")),
                "Ordinary hooks receive the new and previous inputs in order: " + actions);
        actions.clear();
        ReactDOM.unmountComponentAtNode(host);
        check(actions.equals(List.of("will-unmount")), "Ordinary unmount phase: " + actions);
    }

    private static void componentStringRefs(Browser.Element host) {
        final ViewConstructorFunction inner = InputView::new;
        describe(inner, "Inner");
        final var owner = ReactElement.createViewElement(DrawingView::new).input("draw", (Draw) view -> {
            final var innerView = ReactElement.createViewElement(inner).input("initialValue", "foo");
            ReconcilerTestAccess.properties(innerView).set("ref", "inner");
            return innerView;
        });
        final var instance = Objects.requireNonNull(Renderer.render(owner, Js.uncheckedCast(host), null));
        assertHost(host, "DIV", "foo");
        final var refs = ReconcilerTestAccess.properties(
                Objects.requireNonNull(ReconcilerTestAccess.properties(instance).get("refs")));
        final var referenced = (InputView) Objects.requireNonNull(refs.get("inner"));
        equal("foo", (String) referenced.requireInputs().get("initialValue"));
        ReactDOM.unmountComponentAtNode(host);
    }

    private static ReactElement styled(String tag, String className, @Nullable Hook click) {
        return HostElements.create(tag, null, null, JsPropertyMap.of("className", className, "onClick", click));
    }

    private static void assertHost(Browser.Element host, String tag, String className) {
        final var child = Objects.requireNonNull(host.getFirstElementChild());
        equal(tag, (String) Browser.property(child, "tagName"));
        equal(className, (String) Browser.property(child, "className"));
    }

    private static void classShapeDiagnostics(Browser.Element host, boolean production) {
        classShape(
                host,
                production,
                "Foo",
                (Hook) ClassStateBrowserTest::unexpected,
                shape -> {},
                "getSnapshotBeforeUpdate() is defined as a static method");
        classShape(
                host,
                production,
                "Foo",
                null,
                shape -> {
                    shape.set("getDefaultProps", (Hook) ClassStateBrowserTest::unexpected);
                    shape.set("propTypes", JsPropertyMap.of());
                    shape.set("contextType", JsPropertyMap.of());
                    shape.set("contextTypes", JsPropertyMap.of());
                },
                "getDefaultProps was defined on Foo",
                "propTypes was defined as an instance property on Foo",
                "contextType was defined as an instance property on Foo",
                "contextTypes was defined as an instance property on Foo");
        for (final var hook :
                List.of("componentShouldUpdate", "componentWillRecieveProps", "UNSAFE_componentWillRecieveProps")) {
            classShape(
                    host,
                    production,
                    "NamedComponent",
                    null,
                    shape -> shape.set(hook, (Hook) ClassStateBrowserTest::unexpected),
                    "NamedComponent has a method called " + hook + "()");
        }
    }

    private static void classShape(
            Browser.Element host,
            boolean production,
            String name,
            @Nullable Hook snapshot,
            Shape shape,
            String... expected) {
        final ViewConstructorFunction type = inputs -> new ClassShape(inputs, shape);
        final var descriptor = describe(type, name);
        descriptor.set("getSnapshotBeforeUpdate", snapshot);
        final var child = ReactElement.createViewElement(type);
        final var warnings = ComponentLifecycleBrowserTest.captureWarnings(() -> {
            render(child, host);
            render(child.dup(), host);
        });
        check(warnings.length == (production ? 0 : expected.length), "Class diagnostic count: " + List.of(warnings));
        for (final var message : expected) {
            check(
                    production == List.of(warnings).stream().noneMatch(w -> w.contains(message)),
                    "Class diagnostic " + message + ": " + List.of(warnings));
        }
        final var span = Objects.requireNonNull(host.getFirstElementChild());
        equal("SPAN", (String) Browser.property(span, "tagName"));
        equal("foo", (String) Browser.property(span, "className"));
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void unexpected() {
        throw new AssertionError("An incompatible class method was invoked");
    }

    private static JsPropertyMap<@Nullable Object> describe(ViewConstructorFunction type, String name) {
        final var descriptor = ReconcilerTestAccess.properties(type);
        descriptor.set("componentClass", type);
        descriptor.set("displayName", name);
        return descriptor;
    }

    private static void render(ReactNode node, Browser.Element host) {
        Renderer.render(node, Js.uncheckedCast(host), null);
    }

    @JsFunction
    private interface Hook {
        void run();
    }

    @JsFunction
    private interface ContextConstructor {
        NativeView construct(JsPropertyMap<@Nullable Object> inputs, Object context);
    }

    private static final class ClassContextProvider extends NativeView {
        @JsConstructor
        ClassContextProvider(JsPropertyMap<@Nullable Object> inputs) {
            super(inputs);
            ReconcilerTestAccess.properties(this).set("getChildContext", (ContextFields) () -> JsPropertyMap.of(
                    "tag",
                    requireInputs().get("tag"),
                    "className",
                    requireInputs().get("className")));
        }

        @Override
        public ReactNode render() {
            return (ReactNode) Objects.requireNonNull(requireInputs().get("child"));
        }
    }

    @JsFunction
    private interface ContextFields {
        Object get();
    }

    private static final class ContextInputs extends NativeView {
        private final JsPropertyMap<@Nullable Object> _context;

        @JsConstructor
        ContextInputs(JsPropertyMap<@Nullable Object> inputs, Object context) {
            super(inputs);
            _context = ReconcilerTestAccess.properties(context);
        }

        @Override
        public ReactNode render() {
            return styled(
                    (String) Objects.requireNonNull(_context.get("tag")),
                    (String) Objects.requireNonNull(_context.get("className")),
                    null);
        }
    }

    private static final class OrdinaryHooks extends NativeView implements OnComponentDidMount, OnComponentWillUnmount {
        private final List<String> _actions;

        @JsConstructor
        OrdinaryHooks(JsPropertyMap<@Nullable Object> inputs) {
            super(inputs);
            _actions = Js.uncheckedCast(Objects.requireNonNull(inputs.get("actions")));
            final var view = ReconcilerTestAccess.properties(this);
            view.set("UNSAFE_componentWillMount", (Hook) () -> _actions.add("will-mount"));
            view.set("UNSAFE_componentWillReceiveProps", (Receive) next -> _actions.add(
                    "receive-props:" + ReconcilerTestAccess.properties(next).get("value")));
            view.set("shouldComponentUpdate", (ObserveUpdate) next -> hook("should-update", next));
            view.set("UNSAFE_componentWillUpdate", (ObserveUpdate) next -> hook("will-update", next));
            view.set("componentDidUpdate", (ObserveUpdate) previous -> hook("did-update", previous));
        }

        private boolean hook(String name, Object inputs) {
            _actions.add(name + ":" + ReconcilerTestAccess.properties(inputs).get("value"));
            return true;
        }

        @Override
        public void componentDidMount() {
            _actions.add("did-mount");
        }

        @Override
        public void componentWillUnmount() {
            _actions.add("will-unmount");
        }

        @Override
        public ReactNode render() {
            return styled(
                    "span", (String) Objects.requireNonNull(requireInputs().get("value")), null);
        }
    }

    @JsFunction
    private interface Shape {
        void apply(JsPropertyMap<@Nullable Object> instance);
    }

    private interface Draw {
        @Nullable
        ReactNode draw(DrawingView view);
    }

    @JsFunction
    private interface Receive {
        void update(Object inputs);
    }

    @JsFunction
    private interface ObserveUpdate {
        boolean apply(Object inputs);
    }

    private static final class InputView extends NativeView {
        @JsConstructor
        InputView(@Nullable JsPropertyMap<@Nullable Object> inputs) {
            super(inputs);
        }

        @Override
        public ReactNode render() {
            return styled("div", (String) Objects.requireNonNull(requireInputs().get("initialValue")), null);
        }
    }

    private static final class DrawingView extends NativeView {
        @JsConstructor
        DrawingView(@Nullable JsPropertyMap<@Nullable Object> inputs) {
            super(inputs);
        }

        @Override
        public @Nullable ReactNode render() {
            return ((Draw) Objects.requireNonNull(requireInputs().get("draw"))).draw(this);
        }
    }

    private static final class ClassShape extends NativeView {
        @JsConstructor
        ClassShape(@Nullable JsPropertyMap<@Nullable Object> inputs, Shape shape) {
            super(inputs);
            shape.apply(ReconcilerTestAccess.properties(this));
        }

        @Override
        public ReactNode render() {
            return HostElements.create("span", null, null, JsPropertyMap.of("className", "foo"));
        }
    }
}
