package react4j.dom;

import static react4j.FixtureElement.withInput;
import static react4j.webtesting.Checks.check;
import static react4j.webtesting.Checks.equal;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import jsinterop.annotations.JsConstructor;
import jsinterop.annotations.JsFunction;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsPackage;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.HostElements;
import react4j.JsError;
import react4j.React;
import react4j.ReactElement;
import react4j.ReactErrorInfo;
import react4j.ReactNode;
import react4j.annotations.Render;
import react4j.annotations.ScheduleRender;
import react4j.annotations.View;
import react4j.dom.events.FormEvent;
import react4j.dom.events.FormEventHandler;
import react4j.internal.NativeView;
import react4j.internal.OnComponentDidCatch;
import react4j.internal.OnComponentDidMount;
import react4j.internal.OnComponentDidUpdate;
import react4j.internal.OnComponentWillUnmount;
import react4j.internal.OnShouldComponentUpdate;
import react4j.internal.ViewConstructorFunction;
import react4j.reconciler.Reconciler;
import react4j.reconciler.ReconcilerScheduler;
import react4j.reconciler.ReconcilerTestAccess;
import react4j.webtesting.Browser;
import react4j.webtesting.BrowserPromise;

@NullMarked
public final class UpdateSchedulingBrowserTest {
    private static final ViewConstructorFunction TEXT = TextView::new;
    private static final ViewConstructorFunction BATCH = batchClass();

    private UpdateSchedulingBrowserTest() {}

    @JsMethod
    public static void run(boolean production) {
        final var host = Browser.append("div");
        try {
            generatedRenderPhaseUpdate(host, production);
            concurrentRoot(host);
            synchronousRoots(host);
            concurrentViewUpdates(host, true, false);
            concurrentViewUpdates(host, false, false);
            concurrentViewUpdates(host, false, true);
            deferredInput(host);
            flushSyncBoundaries(host, false);
            flushSyncBoundaries(host, true);
            flushSyncInsideCommit(host);
            asyncFlushSync(host);
            flushControlled(host);
            batchValues(host);
            batchFamily(host);
            childrenCommitFirst(host);
            batchUnmounts(host);
            childrenCanUpdateThroughBailouts(host);
            chainedAndForcedRequests(host);
            nestedUpdateOrder(host);
            portalUpdatesBeforeParentEffect(host);
            synchronousRootLifetimes(host);
            lifecycleRenderBatches(host);
            callbackOrdersAcrossRoots(host);
            updatesDuringAnotherRender(host);
            callbacksFromReceiveProps(host);
            updateFromChildReceiveProps(host);
            deletingQueuedChild(host);
            legacyHiddenSubtree(host);
            updatesDuringUnmount(host);
            manyRootsAndUpdates(host);
            nestedUpdateLimits(host, production);
        } finally {
            ReactDOM.unmountComponentAtNode(host);
            host.remove();
        }
    }

    private static void concurrentRoot(Browser.Element host) {
        final var driver = new Driver();
        final var root = driver.root(host, true);
        final var ops = new ArrayList<String>();
        root.render(host("div", ReactNode.of("Hi")), () -> ops.add("inside callback: " + host.getTextContent()));
        ops.add("before committing: " + host.getTextContent());
        equal("", host.getTextContent());
        driver.drain();
        ops.add("after committing: " + host.getTextContent());
        check(
                ops.equals(List.of("before committing: ", "inside callback: Hi", "after committing: Hi")),
                "The render callback runs during the actual deferred commit: " + ops);
        root.render(host("div", ReactNode.of("Bye")));
        equal("Hi", host.getTextContent());
        driver.drain();
        equal("Bye", host.getTextContent());
        root.unmount();
        driver.drain();
        equal("", host.getTextContent());

        root.render(withInput(
                withInput(batch(new BatchView[1]), "draw", (Draw)
                        view -> ReactNode.of(0 == view.value("x") ? "Bye" : "Hi")),
                "onMount",
                (Probe) view -> view.change("x", 1)));
        equal("", host.getTextContent());
        driver.runNext();
        equal("Hi", host.getTextContent());
        root.unmount();
        driver.drain();

        final var foreign = driver.root(host, true);
        host.setTextContent("ab");
        foreign.render(host("div", ReactNode.of(host("span", ReactNode.of("c")), host("span", ReactNode.of("d")))));
        driver.drain();
        equal("abcd", host.getTextContent());
        foreign.render(host("div", ReactNode.of(host("span", ReactNode.of("d")), host("span", ReactNode.of("c")))));
        driver.drain();
        equal("abdc", host.getTextContent());
        foreign.unmount();
        driver.drain();
        equal("ab", host.getTextContent());
        host.setTextContent("");
        expectError(
                "unstable_createRoot(...): Target container is not a DOM element.",
                () -> ReactDOM.createRoot(host("div", ReactNode.of("Hi"))));
    }

    private static void synchronousRoots(Browser.Element host) {
        final var ops = new ArrayList<String>();
        for (final var wrapped : new boolean[] {false, true}) {
            final var hi = host("div", ReactNode.of("Hi"));
            final var bye = host("div", ReactNode.of("Bye"));
            Renderer.render(
                    wrapped ? concurrent(hi) : hi, Js.uncheckedCast(host), () -> ops.add(host.getTextContent()));
            equal("Hi", host.getTextContent());
            Renderer.render(
                    wrapped ? concurrent(bye) : bye, Js.uncheckedCast(host), () -> ops.add(host.getTextContent()));
            equal("Bye", host.getTextContent());
            check(ops.equals(List.of("Hi", "Bye")), "Legacy render callbacks run synchronously");
            ops.clear();
            ReactDOM.unmountComponentAtNode(host);
        }
    }

    private static void concurrentViewUpdates(Browser.Element host, boolean concurrentRoot, boolean nested) {
        final var driver = new Driver();
        final var root = driver.root(host, concurrentRoot);
        final var captured = new TextView[1];
        final var view = withInput(text(new ArrayList<>(), captured), "number", true);
        final var tree = concurrentRoot ? view : concurrent(view);
        root.render(nested ? host("div", tree) : tree);
        if (concurrentRoot) {
            equal("", host.getTextContent());
        }
        driver.drain();
        equal("0", host.getTextContent());
        Objects.requireNonNull(captured[0]).increment();
        equal("0", host.getTextContent());
        driver.drain();
        equal("1", host.getTextContent());
        root.unmount();
        driver.drain();
    }

    private static void flushSyncBoundaries(Browser.Element host, boolean nested) {
        final var trace = new ArrayList<String>();
        final var captured = new TextView[1];
        render(text(trace, captured), host);
        final var view = Objects.requireNonNull(captured[0]);
        view.push("A");
        expectText(host, trace, "A", "A");
        ReactDOM.flushSync(() -> {
            view.push("B");
            view.push("C");
            expectText(host, trace, "A", "A");
            if (nested) {
                ReactDOM.flushSync(() -> view.push("D"));
                expectText(host, trace, "ABCD", "A", "ABCD");
            }
        });
        if (nested) {
            expectText(host, trace, "ABCD", "A", "ABCD");
        } else {
            expectText(host, trace, "ABC", "A", "ABC");
            view.push("D");
            expectText(host, trace, "ABCD", "A", "ABC", "ABCD");
        }
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void flushSyncInsideCommit(Browser.Element host) {
        final var element = withInput(
                text(new ArrayList<>(), new TextView[1]), "onUpdate", (Runnable) () -> ReactDOM.flushSync(() -> {}));
        render(element, host);
        captureWarnings(() ->
                expectError("flushSync was called from inside a lifecycle method", () -> render(element.dup(), host)));
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void asyncFlushSync(Browser.Element host) {
        final var driver = new Driver();
        final var root = driver.root(host, false);
        final var trace = new ArrayList<String>();
        final var captured = new TextView[1];
        root.render(concurrent(text(trace, captured)));
        driver.drain();
        final var view = Objects.requireNonNull(captured[0]);
        final var callbacks = new ArrayList<String>();
        view.push("A", () -> callbacks.add("A"));
        expectText(host, trace, "");
        ReactDOM.flushSync(() -> {
            view.push("B", () -> callbacks.add("B"));
            view.push("C", () -> callbacks.add("C"));
            expectText(host, trace, "");
        });
        expectText(host, trace, "ABC", "ABC");
        check(callbacks.equals(List.of("B", "C")), "Only synchronous callbacks have committed");
        view.push("D", () -> callbacks.add("D"));
        expectText(host, trace, "ABC", "ABC");
        driver.drain();
        expectText(host, trace, "ABCD", "ABC", "ABCD");
        check(
                callbacks.equals(List.of("B", "C", "A", "D")),
                "Deferred callbacks commit after the synchronous callbacks");
        root.unmount();
        driver.drain();
    }

    private static void flushControlled(Browser.Element host) {
        final var driver = new Driver();
        final var root = driver.root(host, false);
        final var captured = new TextView[1];
        root.render(concurrent(withInput(text(new ArrayList<>(), captured), "number", true)));
        equal("0", host.getTextContent());
        final var view = Objects.requireNonNull(captured[0]);
        view.increment();
        equal("0", host.getTextContent());
        driver.drain();
        equal("1", host.getTextContent());
        ReactDOM.flushControlled(() -> {
            view.increment();
            ReactDOM.flushControlled(() -> {
                view.increment();
                equal("1", host.getTextContent());
            });
            equal("1", host.getTextContent());
        });
        equal("3", host.getTextContent());
        root.unmount();
        driver.drain();

        render(withInput(text(new ArrayList<>(), captured), "number", true), host);
        final var legacy = Objects.requireNonNull(captured[0]);
        ReactDOM.batchedUpdates(() -> {
            legacy.increment();
            ReactDOM.flushControlled(() -> {
                legacy.increment();
                equal("0", host.getTextContent());
            });
            equal("0", host.getTextContent());
        });
        equal("2", host.getTextContent());
        ReactDOM.unmountComponentAtNode(host);

        render(withInput(text(new ArrayList<>(), captured), "number", true), host);
        equal("0", host.getTextContent());
        ReactDOM.flushControlled(Objects.requireNonNull(captured[0])::increment);
        equal("1", host.getTextContent());
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void generatedRenderPhaseUpdate(Browser.Element host, boolean production) {
        final var messages =
                captureWarnings(() -> render(UpdateSchedulingBrowserTest_GeneratedRenderPhaseBuilder.build(), host));
        equal("1", host.getTextContent());
        final long warnings = List.of(messages).stream()
                .filter(x -> x.contains("Cannot request a render from within a render method."))
                .count();
        check(warnings == (production ? 0 : 1), "A generated view updating in render warns once: " + List.of(messages));
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void batchValues(Browser.Element host) {
        for (final var mode : List.of("same", "distinct", "props")) {
            final var captured = new BatchView[1];
            final var element = withInput(batch(captured), "prop", 0);
            render(element, host);
            final var view = Objects.requireNonNull(captured[0]);
            assertValues(view, 0, 0, 0, 0);
            ReactDOM.batchedUpdates(() -> {
                if ("props".equals(mode)) {
                    render(withInput(element.dup(), "prop", 1), host);
                } else {
                    view.change("x", 1);
                }
                view.change("same".equals(mode) ? "x" : "y", 2);
                assertValues(view, 0, 0, 0, 0);
            });
            assertValues(
                    view,
                    "same".equals(mode) ? 2 : "distinct".equals(mode) ? 1 : 0,
                    "same".equals(mode) ? 0 : 2,
                    "props".equals(mode) ? 1 : 0,
                    1);
            ReactDOM.unmountComponentAtNode(host);
        }
    }

    private static void assertValues(BatchView view, int x, int y, int prop, int updates) {
        check(x == view._renderedX && y == view._renderedY, "The render sees the expected model values");
        check(prop == Js.coerceToInt(view.requireInputs().get("prop")), "Batched inputs retain their committed prop");
        check(updates == view.updates, "Expected exactly " + updates + " commits, got " + view.updates);
    }

    private static void batchFamily(Browser.Element host) {
        for (final var reverse : new boolean[] {false, true}) {
            final var parent = new BatchView[1];
            final var child = new BatchView[1];
            final var element = withInput(batch(parent), "draw", (Draw) view -> batch(child));
            render(element, host);
            final var outer = Objects.requireNonNull(parent[0]);
            final var inner = Objects.requireNonNull(child[0]);
            assertValues(outer, 0, 0, 0, 0);
            assertValues(inner, 0, 0, 0, 0);
            ReactDOM.batchedUpdates(() -> {
                if (reverse) {
                    inner.change("y", 2);
                    outer.change("x", 1);
                } else {
                    outer.change("x", 1);
                    inner.change("y", 2);
                }
                assertValues(outer, 0, 0, 0, 0);
                assertValues(inner, 0, 0, 0, 0);
            });
            assertValues(outer, 1, 0, 0, 1);
            assertValues(inner, 0, 2, 0, 1);
            ReactDOM.unmountComponentAtNode(host);
        }
    }

    private static void childrenCommitFirst(Browser.Element host) {
        final var trace = new ArrayList<String>();
        final var parent = new BatchView[1];
        final var child = new BatchView[1];
        final boolean[] blocked = {false};
        final var leaf = withInput(batch(child), "onUpdate", (Probe) view -> trace.add("child"));
        final var middle = withInput(batch(new BatchView[1]), "draw", (Draw) view -> leaf.dup());
        render(
                withInput(
                        withInput(batch(parent), "draw", (Draw) view -> withInput(middle.dup(), "blocked", blocked[0])),
                        "onUpdate",
                        (Probe) view -> trace.add("parent")),
                host);
        for (final var skip : List.of(false, true)) {
            blocked[0] = skip;
            ReactDOM.batchedUpdates(() -> {
                Objects.requireNonNull(parent[0]).invalidate();
                Objects.requireNonNull(child[0]).invalidate();
            });
            check(
                    trace.equals(List.of("child", "parent")),
                    "A queued descendant commits before its ancestor through an intermediate bailout: " + trace);
            trace.clear();
        }
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void batchUnmounts(Browser.Element host) {
        final var parent = new BatchView[1];
        final var child = withInput(batch(new BatchView[1]), "onUnmount", (Probe)
                view -> Objects.requireNonNull(parent[0]).invalidate());
        render(withInput(batch(parent), "draw", (Draw) view -> child), host);
        final var warnings = captureWarnings(() -> ReactDOM.unmountComponentAtNode(host));
        check(0 == warnings.length, "A child can request a render of its unmounting parent: " + List.of(warnings));
    }

    private static void childrenCanUpdateThroughBailouts(Browser.Element host) {
        final var parent = new BatchView[1];
        final var child = new BatchView[1];
        final var innerElement = batch(child);
        final var element =
                withInput(withInput(batch(parent), "draw", (Draw) ignored -> innerElement), "blocked", true);
        render(element, host);
        final var outer = Objects.requireNonNull(parent[0]);
        final var inner = Objects.requireNonNull(child[0]);
        check(1 == outer.renders && 1 == inner.renders, "Both views mount once");
        outer.change("x", 1);
        check(1 == outer.renders && 1 == inner.renders, "A blocked parent does not reconcile its children");
        inner.change("y", 2);
        check(1 == outer.renders && 2 == inner.renders, "A child's own update crosses its blocked parent");
        equal("2", host.getTextContent());
        ReactDOM.unmountComponentAtNode(host);

        render(withInput(batch(parent), "draw", (Draw) ignored -> innerElement), host);
        Objects.requireNonNull(parent[0]).change("x", 1);
        check(
                2 == Objects.requireNonNull(parent[0]).renders && 1 == Objects.requireNonNull(child[0]).renders,
                "Retaining the exact child input skips that child when the parent renders");
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void chainedAndForcedRequests(Browser.Element host) {
        final var captured = new BatchView[1];
        render(batch(captured), host);
        final var view = Objects.requireNonNull(captured[0]);
        final var callbacks = new ArrayList<Integer>();
        assertValues(view, 0, 0, 0, 0);
        ReactDOM.batchedUpdates(() -> {
            view.changeWithCallback("x", 1, () -> {
                assertValues(view, 1, 0, 0, 1);
                callbacks.add(1);
                view.changeWithCallback("x", 2, () -> {
                    assertValues(view, 2, 0, 0, 2);
                    callbacks.add(2);
                });
            });
            assertValues(view, 0, 0, 0, 0);
        });
        check(callbacks.equals(List.of(1, 2)), "Chained callbacks run after their separate commits");
        assertValues(view, 2, 0, 0, 2);
        ReactDOM.unmountComponentAtNode(host);

        render(withInput(batch(captured), "blocked", true), host);
        final var forced = Objects.requireNonNull(captured[0]);
        callbacks.clear();
        ReactDOM.batchedUpdates(() -> {
            forced.forceUpdateWithCallback(() -> callbacks.add(1));
            forced.change("x", 1);
            forced.forceUpdateWithCallback(() -> callbacks.add(2));
            assertValues(forced, 0, 0, 0, 0);
        });
        assertValues(forced, 1, 0, 0, 1);
        check(
                callbacks.equals(List.of(1, 2)) && 0 == forced.predicates,
                "Both force callbacks run once and bypass the update predicate");
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void nestedUpdateOrder(Browser.Element host) {
        final var log = new ArrayList<String>();
        final var parent = new BatchView[1];
        final var child = new BatchView[1];
        final var inner = withInput(
                withInput(batch(child), "onRender", (Probe)
                        view -> log.add("Inner-render-" + view.prop() + "-" + view.value("x"))),
                "onUpdate",
                (Probe) view -> log.add("Inner-didUpdate-" + view.prop() + "-" + view.value("x")));
        final var outer = withInput(
                withInput(
                        withInput(
                                batch(parent), "draw", (Draw) view -> withInput(inner.dup(), "prop", view.value("x"))),
                        "onRender",
                        (Probe) view -> log.add("Outer-render-" + view.value("x"))),
                "onUpdate",
                (Probe) view -> {
                    final var value = view.value("x");
                    log.add("Outer-didUpdate-" + value);
                    log.add("Inner-request-" + value);
                    Objects.requireNonNull(child[0])
                            .changeWithCallback("x", value, () -> log.add("Inner-callback-" + value));
                });
        render(outer, host);
        final var view = Objects.requireNonNull(parent[0]);
        log.add("Outer-request-1");
        view.changeWithCallback("x", 1, () -> {
            log.add("Outer-callback-1");
            log.add("Outer-request-2");
            view.changeWithCallback("x", 2, () -> log.add("Outer-callback-2"));
        });
        check(
                log.equals(List.of(
                        "Outer-render-0",
                        "Inner-render-0-0",
                        "Outer-request-1",
                        "Outer-render-1",
                        "Inner-render-1-0",
                        "Inner-didUpdate-1-0",
                        "Outer-didUpdate-1",
                        "Inner-request-1",
                        "Outer-callback-1",
                        "Outer-request-2",
                        "Outer-render-2",
                        "Inner-render-2-1",
                        "Inner-didUpdate-2-1",
                        "Inner-callback-1",
                        "Outer-didUpdate-2",
                        "Inner-request-2",
                        "Outer-callback-2",
                        "Inner-render-2-2",
                        "Inner-didUpdate-2-2",
                        "Inner-callback-2")),
                "Nested renders, effects and render callbacks run in exact order: " + log);
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void portalUpdatesBeforeParentEffect(Browser.Element host) {
        final var target = Browser.append("div");
        try {
            final var parent = new BatchView[1];
            final var child = new BatchView[1];
            final var called = new boolean[1];
            final var portal = ReactDOM.createPortal(withInput(batch(child), "label", "B"), target);
            render(
                    withInput(
                            withInput(batch(parent), "draw", (Draw) view ->
                                    host("div", ReactNode.of(ReactNode.of("A" + view.value("x")), portal))),
                            "onUpdate",
                            (Probe) view -> {
                                equal("B1", target.getTextContent());
                                called[0] = true;
                            }),
                    host);
            ReactDOM.batchedUpdates(() -> {
                Objects.requireNonNull(parent[0]).change("x", 1);
                Objects.requireNonNull(child[0]).change("x", 1);
            });
            check(called[0], "Parent didUpdate sees the portal's committed text");
            ReactDOM.unmountComponentAtNode(host);
        } finally {
            target.remove();
        }
    }

    private static void synchronousRootLifetimes(Browser.Element host) {
        render(host("span", ReactNode.of("a")), host);
        ReactDOM.batchedUpdates(() -> {
            ReactDOM.unmountComponentAtNode(host);
            render(host("span", ReactNode.of("b")), host);
        });
        equal("b", host.getTextContent());
        ReactDOM.unmountComponentAtNode(host);
        final var ops = new ArrayList<String>();
        ReactDOM.batchedUpdates(() -> {
            render(host("div", ReactNode.of("Hello")), host);
            ops.add(host.getTextContent());
            ReactDOM.unmountComponentAtNode(host);
            ops.add(host.getTextContent());
        });
        check(ops.equals(List.of("Hello", "")), "Synchronous root mount and unmount both run inside a batch");

        final var placeholder = new BatchView[1];
        final var started = new int[1];
        final var element = withInput(
                withInput(batch(placeholder), "draw", (Draw) view -> host("div", ReactNode.of((String)
                        Objects.requireNonNull(view.requireInputs().get("message"))))),
                "onMount",
                (Probe) view -> {
                    started[0]++;
                    if (!Boolean.TRUE.equals(view.requireInputs().get("rendered"))) {
                        final var replacement = withInput(
                                withInput(
                                        withInput(
                                                withInput(
                                                        batch(placeholder),
                                                        "draw",
                                                        view.requireInputs().get("draw")),
                                                "onMount",
                                                view.requireInputs().get("onMount")),
                                        "rendered",
                                        true),
                                "message",
                                "hello");
                        render(replacement, host);
                    }
                });
        render(withInput(element.dup(), "message", "hello"), host);
        render(withInput(withInput(element.dup(), "message", "goodbye"), "rendered", true), host);
        equal("goodbye", host.getTextContent());
        check(1 == started[0], "A reentrant render from mount does not mount a second instance");
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void lifecycleRenderBatches(Browser.Element host) {
        for (final var sibling : new boolean[] {false, true}) {
            final var ops = new ArrayList<String>();
            final var foo = withInput(
                    withInput(
                            withInput(batch(new BatchView[1]), "willUpdate", (BeforeInputs) (view, next) -> {
                                if (0 == view.value("x")) {
                                    view.change("x", 1);
                                }
                            }),
                            "onRender",
                            (Probe) view -> {
                                final var a = "a: " + (0 != view.value("x"));
                                ops.add(sibling ? a : a + ", b: " + (0 != view.value("y")));
                            }),
                    "onUpdate",
                    (Probe) view -> {
                        ops.add("Foo updated");
                        if (!sibling && 0 == view.value("y")) {
                            view.change("y", 1);
                        }
                    });
            final var bar = withInput(
                    withInput(batch(new BatchView[1]), "onRender", (Probe)
                            view -> ops.add("b: " + (0 != view.value("y")))),
                    "onUpdate",
                    (Probe) view -> {
                        ops.add("Bar updated");
                        if (0 == view.value("y")) {
                            view.change("y", 1);
                        }
                    });
            render(sibling ? host("div", ReactNode.of(foo, bar)) : foo, host);
            render(sibling ? host("div", ReactNode.of(foo.dup(), bar.dup())) : foo.dup(), host);
            final var expected = sibling
                    ? List.of(
                            "a: false",
                            "b: false",
                            "a: true",
                            "b: false",
                            "Foo updated",
                            "Bar updated",
                            "a: true",
                            "b: true",
                            "Foo updated",
                            "Bar updated")
                    : List.of(
                            "a: false, b: false",
                            "a: true, b: false",
                            "Foo updated",
                            "a: true, b: true",
                            "Foo updated");
            check(ops.equals(expected), "WillUpdate and didUpdate changes join the following commit: " + ops);
            ReactDOM.unmountComponentAtNode(host);
        }
    }

    private static void deferredInput(Browser.Element host) {
        final var driver = new Driver();
        final var root = driver.root(host, false);
        final ViewConstructorFunction type = DeferredInput::new;
        root.render(concurrent(
                ReactElement.createViewElement(type).input("driver", driver).input("host", host)));
        final var shell = Objects.requireNonNull(host.getFirstElementChild());
        final var input = Objects.requireNonNull(shell.getFirstElementChild());
        equal("async:;sync:", host.getTextContent());
        dispatchInput(input, "hello");
        equal("async:;sync:hello", shell.getTextContent());
        driver.drain();
        equal("async:hello;sync:hello", shell.getTextContent());
        root.unmount();
        driver.drain();
    }

    private static void callbackOrdersAcrossRoots(Browser.Element host) {
        final var order = new ArrayList<Integer>();
        final var views = new ArrayList<BatchView>();
        final var childRoots = new ArrayList<Browser.Element>();
        render(depthElement(0, host, order, views, childRoots), host);
        check(order.equals(List.of(0, 1, 2)), "Nested roots mount in ascending depth order");
        ReactDOM.batchedUpdates(() -> views.forEach(NativeView::forceUpdate));
        check(order.equals(List.of(0, 1, 2, 0, 1, 2)), "Batched nested roots update in ascending depth order");
        for (int index = childRoots.size() - 1; 0 <= index; index--) {
            ReactDOM.unmountComponentAtNode(childRoots.get(index));
        }
        ReactDOM.unmountComponentAtNode(host);
    }

    private static ReactElement depthElement(
            int depth,
            Browser.Element container,
            List<Integer> order,
            List<BatchView> views,
            List<Browser.Element> childRoots) {
        return withInput(
                withInput(
                        withInput(batch(new BatchView[1]), "onRender", (Probe) view -> order.add(depth)),
                        "onMount",
                        (Probe) view -> {
                            views.add(view);
                            if (2 > depth) {
                                final var target = Objects.requireNonNull(container.getFirstElementChild());
                                childRoots.add(target);
                                render(depthElement(depth + 1, target, order, views, childRoots), target);
                            }
                        }),
                "draw",
                (Draw) view -> HostElements.create("div", null, null, JsPropertyMap.of()));
    }

    private static void updatesDuringAnotherRender(Browser.Element host) {
        final var auxiliary = Browser.append("div");
        try {
            final var captured = new BatchView[1];
            render(batch(captured), host);
            final var view = Objects.requireNonNull(captured[0]);
            final var other = withInput(batch(new BatchView[1]), "willUpdate", (BeforeInputs) (ignored, state) -> {
                view.change("x", 1);
                view.change("x", 0);
                view.change("x", 1);
            });
            render(other, auxiliary);
            equal("0", host.getTextContent());
            render(other.dup(), auxiliary);
            equal("1", host.getTextContent());
        } finally {
            ReactDOM.unmountComponentAtNode(auxiliary);
            auxiliary.remove();
            ReactDOM.unmountComponentAtNode(host);
        }

        final var captured = new BatchView[1];
        final var first = withInput(batch(captured), "label", "A");
        final var second =
                withInput(withInput(batch(new BatchView[1]), "draw", (Draw) view -> null), "willMount", (Probe)
                        view -> Objects.requireNonNull(captured[0]).change("x", 1));
        ReactDOM.batchedUpdates(() -> render(host("div", ReactNode.of(first, second)), host));
        check(
                1 == Objects.requireNonNull(captured[0]).value("x"),
                "A later component mounts and queues an earlier render");
        equal("A1", host.getTextContent());
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void callbacksFromReceiveProps(Browser.Element host) {
        final var calls = new int[1];
        final var element =
                withInput(withInput(batch(new BatchView[1]), "prop", 1), "willReceive", (BeforeInputs) (view, next) -> {
                    final var value = Js.coerceToInt(next.get("prop"));
                    view.changeWithCallback("x", value, () -> {
                        check(value == view.value("x"), "The callback observes the value set during prop receipt");
                        calls[0]++;
                    });
                });
        render(element, host);
        render(withInput(element.dup(), "prop", 2), host);
        check(1 == calls[0], "A prop-receive callback runs exactly once");
        equal("2", host.getTextContent());
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void updateFromChildReceiveProps(Browser.Element host) {
        final var trace = new ArrayList<String>();
        final var parent = new BatchView[1];
        final var changed = new boolean[1];
        final var child = withInput(
                withInput(batch(new BatchView[1]), "willReceive", (BeforeInputs) (view, inputs) -> {
                    if (!changed[0]) {
                        trace.add("child receive");
                        changed[0] = true;
                        Objects.requireNonNull(parent[0]).change("x", 1);
                    }
                }),
                "onRender",
                (Probe) view -> trace.add("child render " + view.prop()));
        final var element = withInput(batch(parent), "draw", (Draw) view -> {
            final var value = view.value("x");
            trace.add("parent render " + value);
            return withInput(child.dup(), "prop", value);
        });
        render(element, host);
        render(element.dup(), host);
        check(
                trace.equals(List.of(
                        "parent render 0",
                        "child render 0",
                        "parent render 0",
                        "child receive",
                        "child render 0",
                        "parent render 1",
                        "child render 1")),
                "The child finishes rendering before the parent's newly requested render: " + trace);
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void deletingQueuedChild(Browser.Element host) {
        final var parent = new BatchView[1];
        final var child = new BatchView[1];
        final var childElement = batch(child);
        render(withInput(batch(parent), "draw", (Draw) view -> 0 == view.value("x") ? childElement : null), host);
        final var removed = Objects.requireNonNull(child[0]);
        ReactDOM.batchedUpdates(() -> {
            removed.forceUpdate();
            Objects.requireNonNull(parent[0]).change("x", 1);
        });
        check(1 == removed.renders, "A removed child never renders its queued update");
        equal("", host.getTextContent());
        ReactDOM.unmountComponentAtNode(host);

        final var one = new boolean[1];
        final var rendered = new int[1];
        final var committed = new int[1];
        final var once = withInput(
                withInput(
                        withInput(
                                withInput(batch(child), "onRender", (Probe) view -> {
                                    check(rendered[0] == committed[0], "Each render follows the preceding commit");
                                    rendered[0]++;
                                }),
                                "onMount",
                                (Probe) view -> {
                                    check(rendered[0] == 1 + committed[0], "The mount commits precisely one render");
                                    committed[0]++;
                                }),
                        "onUpdate",
                        (Probe) view -> {
                            check(rendered[0] == 1 + committed[0], "Each update commits precisely one render");
                            committed[0]++;
                        }),
                "willUpdate",
                (BeforeInputs) (view, state) -> {
                    if (!one[0]) {
                        one[0] = true;
                        view.change("x", 1);
                    }
                });
        render(withInput(batch(parent), "draw", (Draw) view -> once.dup()), host);
        ReactDOM.batchedUpdates(() -> {
            Objects.requireNonNull(parent[0]).forceUpdate();
            Objects.requireNonNull(child[0]).forceUpdate();
        });
        check(3 == rendered[0] && 3 == committed[0], "Mount, batched force and queued render commit exactly once each");
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void legacyHiddenSubtree(Browser.Element host) {
        final var trace = new ArrayList<String>();
        final var root = withInput(
                withInput(batch(new BatchView[1]), "onRender", (Probe) view -> trace.add("Foo")), "draw", (Draw) view ->
                        host(
                                "div",
                                ReactNode.of(
                                        HostElements.create(
                                                "div",
                                                null,
                                                null,
                                                JsPropertyMap.of(
                                                        "hidden",
                                                        true,
                                                        "children",
                                                        withInput(batch(new BatchView[1]), "onRender", (Probe)
                                                                bar -> trace.add("Bar")))),
                                        withInput(batch(new BatchView[1]), "onRender", (Probe)
                                                baz -> trace.add("Baz")))));
        render(root, host);
        check(trace.equals(List.of("Foo", "Bar", "Baz")), "Legacy mount renders hidden children synchronously");
        trace.clear();
        render(root.dup(), host);
        check(trace.equals(List.of("Foo", "Bar", "Baz")), "Legacy update renders hidden children synchronously");
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void manyRootsAndUpdates(Browser.Element host) {
        final var roots = new ArrayList<Browser.Element>();
        final var launched = withInput(batch(new BatchView[1]), "onMount", (Probe) view -> {
            for (int index = 0; 1200 > index; index++) {
                final var target = detachedElement("div");
                roots.add(target);
                render(host("div", ReactNode.of("child")), target);
                if (1199 == index) {
                    Renderer.render(
                            host("div", ReactNode.of("last")), Js.uncheckedCast(target), () -> view.change("x", 1));
                }
            }
        });
        try {
            render(launched, host);
            equal("1", host.getTextContent());
            equal("last", roots.get(1199).getTextContent());
        } finally {
            roots.forEach(ReactDOM::unmountComponentAtNode);
            ReactDOM.unmountComponentAtNode(host);
        }

        final var views = new ArrayList<BatchView>();
        final var children = new ReactElement[1200];
        for (int index = 0; children.length > index; index++) {
            final var element = withInput(
                    withInput(batch(new BatchView[1]), "draw", (Draw) view -> null), "onMount", (Probe) views::add);
            element.setKey(String.valueOf(index));
            children[index] = element;
        }
        render(host("div", ReactNode.of(children)), host);
        check(1200 == views.size(), "All subscribers mount");
        ReactDOM.batchedUpdates(() -> views.forEach(view -> view.change("x", 1)));
        check(
                views.stream().allMatch(view -> 1 == view.updates && 1 == view.value("x")),
                "Every subscriber commits its scheduled render without tripping a nested update limit");
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void updatesDuringUnmount(Browser.Element host) {
        final var listener = new BatchView[1];
        final var requests = new int[1];
        final var producer = withInput(
                withInput(batch(new BatchView[1]), "draw", (Draw) view -> null), "onUnmount", (Probe) ignored -> {
                    requests[0]++;
                    Objects.requireNonNull(listener[0]).forceUpdate();
                });
        final var subscriber = withInput(
                withInput(batch(listener), "onMount", (Probe) view -> {
                    requests[0]++;
                    view.forceUpdate();
                }),
                "draw",
                (Draw) view -> {
                    final var button = host("button", ReactNode.of("listener"));
                    button.setKey(String.valueOf(view.renders));
                    return button;
                });
        final var parent = withInput(
                withInput(batch(new BatchView[1]), "draw", (Draw)
                        view -> 0 == view.value("x") ? ReactNode.of(subscriber, producer) : subscriber),
                "onMount",
                (Probe) view -> view.change("x", 1));
        render(parent, host);
        check(2 == requests[0], "The listener queues updates on mount and when its sibling unmounts");
        check(
                Objects.requireNonNull(listener[0]).updates <= 2,
                "The updates finish without recursive redundant commits");
        equal("listener", host.getTextContent());
        ReactDOM.unmountComponentAtNode(host);
    }

    private static void nestedUpdateLimits(Browser.Element host, boolean production) {
        final var infinite = withInput(
                withInput(batch(new BatchView[1]), "onMount", (Probe) view -> view.change("x", 1)),
                "willUpdate",
                (BeforeInputs) (view, next) -> view.change("x", 2));
        captureWarnings(
                () -> expectError(production ? "" : "Maximum update depth exceeded", () -> render(infinite, host)));
        ReactDOM.unmountComponentAtNode(host);

        final ViewConstructorFunction boundary = ErrorLoopBoundary::new;
        final var remounting = withInput(batch(new BatchView[1]), "draw", (Draw) parent -> {
            final var element = ReactElement.createViewElement(boundary).input("parent", parent);
            element.setKey(String.valueOf(parent.value("x")));
            return element;
        });
        captureWarnings(
                () -> expectError(production ? "" : "Maximum update depth exceeded", () -> render(remounting, host)));
        ReactDOM.unmountComponentAtNode(host);
        render(host("div", ReactNode.of("recovered")), host);
        equal("recovered", host.getTextContent());
        ReactDOM.unmountComponentAtNode(host);
    }

    private static ReactElement batch(BatchView[] capture) {
        return ReactElement.createViewElement(BATCH).input("capture", capture);
    }

    private static ViewConstructorFunction batchClass() {
        final ViewConstructorFunction type = BatchView::new;
        ReconcilerTestAccess.properties(type).set("componentClass", type);
        return type;
    }

    @JsMethod(namespace = JsPackage.GLOBAL, name = "Symbol.for")
    private static native Object symbol(String name);

    private static ReactElement concurrent(ReactNode child) {
        final var element = JsPropertyMap.of(
                "$$typeof",
                symbol("react.element"),
                "type",
                React.ConcurrentMode,
                "props",
                JsPropertyMap.of("children", child));
        element.set("key", null);
        element.set("ref", null);
        return Js.uncheckedCast(element);
    }

    private static ReactElement host(String tag, ReactNode children) {
        return HostElements.create(tag, null, null, JsPropertyMap.of("children", children));
    }

    private static @Nullable Object render(ReactNode value, Browser.Element host) {
        return Renderer.render(value, Js.uncheckedCast(host), null);
    }

    private static ReactElement text(List<String> trace, TextView[] captured) {
        return ReactElement.createViewElement(TEXT).input("trace", trace).input("capture", captured);
    }

    private static void expectText(Browser.Element host, List<String> trace, String value, String... expected) {
        equal(value, host.getTextContent());
        check(trace.equals(List.of(expected)), "The commit log matches the flushed values: " + trace);
    }

    private static void expectError(String message, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException error) {
            check(
                    Objects.requireNonNull(error.getMessage()).contains(message),
                    "Expected " + message + ", got " + error);
            return;
        }
        throw new AssertionError("Expected failure: " + message);
    }

    @JsMethod(namespace = JsPackage.GLOBAL, name = "document.createElement")
    private static native Browser.Element detachedElement(String tag);

    @JsMethod
    private static native void dispatchInput(Browser.Element input, String value);

    @JsMethod
    private static native String[] captureWarnings(BrowserPromise.Action action);

    @View(type = View.Type.STATEFUL)
    abstract static class GeneratedRenderPhase {
        private int _value;

        @ScheduleRender
        abstract void update();

        @Render
        ReactNode render() {
            final int value = _value;
            if (0 == value) {
                _value = 1;
                update();
            }
            return ReactNode.of(value);
        }
    }

    private static final class TextView extends NativeView implements OnComponentDidUpdate {
        private String _text = "";
        private int _counter;

        @JsConstructor
        TextView(@Nullable JsPropertyMap<@Nullable Object> inputs) {
            super(inputs);
            final var capture = Js.<@Nullable TextView[]>uncheckedCast(
                    Objects.requireNonNull(requireInputs().get("capture")));
            capture[0] = this;
        }

        void push(String suffix) {
            push(suffix, null);
        }

        void push(String suffix, @Nullable UpdateCallback callback) {
            _text += suffix;
            invalidateWithCallback(callback);
        }

        void increment() {
            _counter++;
            invalidate();
        }

        private String value() {
            return Boolean.TRUE.equals(requireInputs().get("number")) ? String.valueOf(_counter) : _text;
        }

        @Override
        public ReactNode render() {
            return host("span", ReactNode.of(value()));
        }

        @Override
        public void componentDidUpdate(JsPropertyMap<@Nullable Object> previousInputs) {
            final List<String> trace =
                    Js.uncheckedCast(Objects.requireNonNull(requireInputs().get("trace")));
            trace.add(value());
            final var update = (Runnable) requireInputs().get("onUpdate");
            if (null != update) {
                update.run();
            }
        }
    }

    private interface Probe {
        void accept(BatchView view);
    }

    private interface Draw {
        @Nullable
        ReactNode render(BatchView view);
    }

    private interface BeforeInputs {
        void update(BatchView view, JsPropertyMap<@Nullable Object> nextInputs);
    }

    @JsFunction
    private interface MountHook {
        void beforeMount();
    }

    @JsFunction
    private interface LifecycleArguments {
        void apply(JsPropertyMap<@Nullable Object> nextInputs);
    }

    private static final class BatchView extends NativeView
            implements OnComponentDidMount, OnComponentDidUpdate, OnComponentWillUnmount, OnShouldComponentUpdate {
        private int renders;
        private int updates;
        private int predicates;
        private int _x;
        private int _y;
        private int _renderedX;
        private int _renderedY;

        @JsConstructor
        BatchView(@Nullable JsPropertyMap<@Nullable Object> inputs) {
            super(inputs);
            final var capture = Js.<@Nullable BatchView[]>uncheckedCast(
                    Objects.requireNonNull(requireInputs().get("capture")));
            capture[0] = this;
            final var mount = (Probe) requireInputs().get("willMount");
            if (null != mount) {
                ReconcilerTestAccess.properties(this)
                        .set("UNSAFE_componentWillMount", (MountHook) () -> mount.accept(this));
            }
            final var receive = (BeforeInputs) requireInputs().get("willReceive");
            if (null != receive) {
                ReconcilerTestAccess.properties(this).set("UNSAFE_componentWillReceiveProps", (LifecycleArguments)
                        nextInputs -> receive.update(this, Js.uncheckedCast(nextInputs)));
            }
            final var willUpdate = (BeforeInputs) requireInputs().get("willUpdate");
            if (null != willUpdate) {
                ReconcilerTestAccess.properties(this).set("UNSAFE_componentWillUpdate", (LifecycleArguments)
                        nextInputs -> willUpdate.update(this, Js.uncheckedCast(nextInputs)));
            }
        }

        int value(String key) {
            return "x".equals(key) ? _x : _y;
        }

        void change(String key, int value) {
            changeWithCallback(key, value, null);
        }

        void changeWithCallback(String key, int value, @Nullable UpdateCallback callback) {
            if ("x".equals(key)) {
                _x = value;
            } else {
                _y = value;
            }
            invalidateWithCallback(callback);
        }

        int prop() {
            return Js.coerceToInt(requireInputs().get("prop"));
        }

        private void call(String key) {
            final var probe = (Probe) requireInputs().get(key);
            if (null != probe) {
                probe.accept(this);
            }
        }

        @Override
        public @Nullable ReactNode render() {
            renders++;
            _renderedX = _x;
            _renderedY = _y;
            call("onRender");
            final var draw = (Draw) requireInputs().get("draw");
            if (null != draw) {
                return draw.render(this);
            }
            return host(
                    "div",
                    ReactNode.of(Objects.toString(requireInputs().get("label"), "") + (value("x") + value("y"))));
        }

        @Override
        public void componentDidMount() {
            call("onMount");
        }

        @Override
        public void componentDidUpdate(JsPropertyMap<@Nullable Object> previousInputs) {
            updates++;
            call("onUpdate");
        }

        @Override
        public void componentWillUnmount() {
            call("onUnmount");
        }

        @Override
        public boolean shouldComponentUpdate(JsPropertyMap<@Nullable Object> nextInputs) {
            predicates++;
            return !Boolean.TRUE.equals(nextInputs.get("blocked"));
        }
    }

    private static final class DeferredInput extends NativeView {
        private final Driver _driver;
        private final Browser.Element _container;
        private String _sync = "";
        private String _async = "";

        @JsConstructor
        DeferredInput(@Nullable JsPropertyMap<@Nullable Object> inputs) {
            super(inputs);
            _driver = (Driver) Objects.requireNonNull(requireInputs().get("driver"));
            _container =
                    (Browser.Element) Objects.requireNonNull(requireInputs().get("host"));
        }

        private void changed(FormEvent event) {
            final var value = (String) Objects.requireNonNull(Browser.property(event.getTarget(), "value"));
            _driver.schedule(
                    () -> {
                        _async = value;
                        invalidate();
                        equal("async:;sync:hello", _container.getTextContent());
                    },
                    0);
            _sync = value;
            invalidate();
        }

        @Override
        public ReactNode render() {
            final var input = HostElements.create(
                    "input", null, null, JsPropertyMap.of("defaultValue", "", "onChange", (FormEventHandler)
                            this::changed));
            return host("div", ReactNode.of(input, ReactNode.of("async:" + _async + ";sync:" + _sync)));
        }
    }

    private static final class ErrorLoopBoundary extends NativeView implements OnComponentDidCatch {
        private static final ViewConstructorFunction BROKEN = BrokenChild::new;

        @JsConstructor
        ErrorLoopBoundary(@Nullable JsPropertyMap<@Nullable Object> inputs) {
            super(inputs);
        }

        @Override
        public ReactNode render() {
            return ReactElement.createViewElement(BROKEN);
        }

        @Override
        public void componentDidCatch(JsError error, ReactErrorInfo info) {
            invalidate();
            final var parent =
                    (BatchView) Objects.requireNonNull(requireInputs().get("parent"));
            parent.change("x", parent.value("x") + 1);
        }
    }

    private static final class BrokenChild extends NativeView {
        @JsConstructor
        BrokenChild(@Nullable JsPropertyMap<@Nullable Object> inputs) {
            super(inputs);
        }

        @Override
        public ReactNode render() {
            throw new IllegalStateException("error");
        }
    }

    private static final class Driver implements ReconcilerScheduler {
        private final LinkedHashMap<Integer, Reconciler.Task> _tasks = new LinkedHashMap<>();
        private int _nextId;

        Reconciler.Root root(Browser.Element host, boolean concurrent) {
            return new Reconciler.Root(Js.uncheckedCast(host), concurrent, DomReconcilerHost.INSTANCE, this);
        }

        void drain() {
            for (var step = 0; !_tasks.isEmpty(); step++) {
                check(100 > step, "Scheduled work must settle");
                runNext();
            }
        }

        void runNext() {
            final var id = _tasks.keySet().iterator().next();
            Objects.requireNonNull(_tasks.remove(id)).run();
        }

        @Override
        public double now() {
            return 0;
        }

        @Override
        public boolean shouldYield(double deadline) {
            return false;
        }

        @Override
        public int schedule(Reconciler.Task callback, int delay) {
            final var id = ++_nextId;
            _tasks.put(id, callback);
            return id;
        }

        @Override
        public void cancel(int id) {
            _tasks.remove(id);
        }
    }
}
