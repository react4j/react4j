package react4j;

import static react4j.ElementInputs.inputs;
import static react4j.webtesting.Checks.check;

import arez.Arez;
import java.util.Objects;
import jsinterop.annotations.JsConstructor;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsPackage;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.dom.LegacyRenderSupport;
import react4j.dom.ReactDOM;
import react4j.internal.NativeView;
import react4j.webtesting.Browser;
import react4j.webtesting.BrowserPromise;

@NullMarked
public final class RuntimeBrowserTest {
    private RuntimeBrowserTest() {}

    @JsMethod
    public static BrowserPromise run() throws Throwable {
        RuntimeCoverageExample.configuration();
        check(
                "[1,2,3,\"4\",5.5,6.5,\"text\",[\"nested\"]]".equals(Browser.json(RuntimeCoverageExample.nodes())),
                "Node overloads");
        if (Arez.areSpiesEnabled() && Arez.arePropertyIntrospectorsEnabled()) {
            var introspected = Browser.json(RuntimeCoverageExample.introspection());
            check(
                    "[null,\"AUTODETECT\",42,true,4200000000,2.5,5,3,\"x\",\"<Stream>\",\"plain\"]"
                            .equals(introspected),
                    "Introspection: " + introspected);
        }
        var root = Browser.append("div");
        try {
            InputEnhancerBrowserTest.run(root);
            ContextsTest.run(root);
            ElementBrowserTest.run(root, ReactElement::isElement);
            BuildableBrowserTest.run(root);
            GeneratedBuildableBrowserTest.run(root);
            InputSemanticsBrowserTest.run(root);
            ArrayKeyBrowserTest.run(root);
            InputEqualityBrowserTest.run(root);
            InputEqualityBrowserTest.diagnosticSnapshot(root);
            final InputView[] mounted = new InputView[1];
            var element = RuntimeCoverageExample.element(inputs -> {
                final var view = new InputView(inputs);
                mounted[0] = view;
                return view;
            });
            check(
                    "copy-key".equals(element.key())
                            && "copy".equals(inputs(element).get("label")),
                    "Element inputs/key");
            render(element, root);
            check("copy".equals(root.getTextContent()), "View element rendering");
            var view = Objects.requireNonNull(mounted[0]);
            final var props = viewProperties(view);
            check(
                    RuntimeCoverageExample.inputs(view) == inputs(element)
                            && RuntimeCoverageExample.requireInputs(view) == inputs(element),
                    "Native inputs");
            check(RuntimeCoverageExample.inputs(view) == props.get("props"), "Java and JS props identity");
            check(1 == view.renders, "The view renders once on mount");
            view.invalidate();
            check(2 == view.renders, "Invalidating the view renders it again");
            final var forceUpdate = Js.<NativeView.UpdateCallback>uncheckedCast(props.get("forceUpdate"));
            invoke(Objects.requireNonNull(forceUpdate), view, new Object[0]);
            check(3 == view.renders, "The DevTools forceUpdate hook renders the view again");
            check("undefined".equals(Js.typeof(props.get("setState"))), "No JS state setter");
            var empty = new InputView(null);
            check(null == RuntimeCoverageExample.inputs(empty), "Nullable native inputs");
            check(RuntimeCoverageExample.rejectsNullInputs(empty), "Required native inputs reject null");
            render(RuntimeCoverageExample.contextTree("provided"), root);
            check("provided".equals(root.getTextContent()), "Context provider/consumer");
            render(RuntimeCoverageExample.contextTree(null), root);
            check("empty".equals(root.getTextContent()), "Null context update");
            RuntimeCoverageExample.pauseScheduler();
        } catch (Throwable error) {
            cleanup(root);
            throw error;
        }
        return Browser.delay(0)
                .then(value -> {
                    check(!RuntimeCoverageExample.schedulerPaused(), "Scheduler release after render turn");
                    RuntimeCoverageExample.pauseScheduler();
                    return Browser.delay(0);
                })
                .thenDo(() -> check(!RuntimeCoverageExample.schedulerPaused(), "Scheduler can pause again"))
                .then(value -> InputEqualityBrowserTest.reactiveScenario(root))
                .finallyDo(() -> cleanup(root));
    }

    @JsMethod
    public static void mapProbe() {
        check(7 == RuntimeCoverageExample.multilineElements(), "Native element map probe");
    }

    private static void cleanup(Browser.Element root) {
        ReactDOM.unmountComponentAtNode(root);
        root.remove();
    }

    static void render(@Nullable ReactNode element, Browser.Element root) {
        LegacyRenderSupport.render(element, root);
    }

    private static JsPropertyMap<@Nullable Object> viewProperties(NativeView view) {
        return Js.uncheckedCast(view);
    }

    @JsMethod(namespace = JsPackage.GLOBAL, name = "Reflect.apply")
    private static native void invoke(NativeView.UpdateCallback method, NativeView receiver, Object[] arguments);

    private static final class InputView extends NativeView {
        private int renders;

        @JsConstructor
        InputView(@Nullable JsPropertyMap<@Nullable Object> inputs) {
            super(inputs);
        }

        @Override
        public ReactNode render() {
            renders++;
            return ReactNode.of(Js.asString(requireInputs().get("label")));
        }
    }
}
