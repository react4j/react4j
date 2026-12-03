package react4j.reconciler;

import static react4j.FixtureElement.withInput;
import static react4j.reconciler.IsolatedReconcilerTest.array;
import static react4j.reconciler.IsolatedReconcilerTest.captureWarnings;
import static react4j.reconciler.IsolatedReconcilerTest.check;
import static react4j.reconciler.IsolatedReconcilerTest.equal;
import static react4j.reconciler.IsolatedReconcilerTest.host;
import static react4j.reconciler.IsolatedReconcilerTest.props;
import static react4j.reconciler.IsolatedReconcilerTest.rootShape;
import static react4j.reconciler.IsolatedSchedulingTest.untilYield;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import jsinterop.annotations.JsConstructor;
import jsinterop.annotations.JsFunction;
import jsinterop.annotations.JsType;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.FixtureElement;
import react4j.ReactElement;
import react4j.ReactNode;
import react4j.internal.NativeView;
import react4j.internal.OnComponentDidUpdate;
import react4j.internal.OnShouldComponentUpdate;
import react4j.internal.ViewConstructorFunction;

@NullMarked
@JsType(namespace = "react4j.testing")
public final class IsolatedIncrementalTest {
    private IsolatedIncrementalTest() {}

    public static void cases(int number) {
        final var f = new Fixture();
        switch (number) {
            case 0 -> {
                f.render(f.view(() -> f.view(() -> host("div", null, ReactNode.of("Hello World")))));
                final var child = Js.<Object[]>uncheckedCast(f.root.getChildren())[0];
                equal("Hello World", props(child).get("text"));
            }
            case 1 -> simpleSteps(f);
            case 2 -> previousRender(f);
            case 3 -> cancelRender(f);
            case 4 -> interruptedCallbacks(f);
            case 5, 6 -> offscreen(f, 6 == number);
            case 14 -> memoizedInputs(f);
            case 20, 21 -> forceUpdate(f, 21 == number);
            case 31, 32 -> batching(f, 32 == number);
            case 47, 48, 49 -> priority(f, number);
            default -> throw new AssertionError(number);
        }
    }

    private static void simpleSteps(Fixture f) {
        final var bar =
                f.view(() -> f.yield("Bar", host("span", null, host("div", null, ReactNode.of("Hello World")))));
        final var other = bar.dup();
        bar.setKey("a");
        other.setKey("b");
        f.root.render(f.view(() -> f.yield("Foo", array(bar, other))), () -> f.trace.add("callback"));
        f.trace();
        untilYield(f.harness, f.trace, 1);
        f.trace("Foo");
        rootShape(f.root, "");
        f.harness.flush();
        f.trace("Bar", "Bar", "callback");
        rootShape(f.root, "span(div()),span(div())");
    }

    private static void previousRender(Fixture f) {
        final var header = f.view(() -> f.yield("Header", host("h1", null, ReactNode.of("Hi"))));
        final var footer = f.view(() -> f.yield("Footer", host("footer", null, ReactNode.of("Bye"))));
        final Function<String, ReactNode> output = value -> f.view(() -> f.yield(
                "Foo",
                host(
                        "div",
                        null,
                        array(
                                header,
                                f.view(() -> f.yield("Content", host("div", null, ReactNode.of(value)))),
                                footer))));
        f.root.render(output.apply("foo"), () -> f.trace.add("renderCallbackCalled"));
        f.harness.flush();
        f.trace("Foo", "Header", "Content", "Footer", "renderCallbackCalled");
        f.root.render(output.apply("bar"), () -> f.trace.add("firstRenderCallbackCalled"));
        f.root.render(output.apply("bar"), () -> f.trace.add("secondRenderCallbackCalled"));
        f.harness.flush();
        f.trace("Foo", "Content", "firstRenderCallbackCalled", "secondRenderCallbackCalled");
    }

    private static void cancelRender(Fixture f) {
        final Function<String, ReactNode> output = value -> f.view(() -> f.yield(
                "Foo",
                host(
                        "div",
                        null,
                        array(
                                f.view(() -> f.yield("Bar", host("div", null, ReactNode.of(value)))),
                                f.view(() -> f.yield("Bar", host("div", null, ReactNode.of(value))))))));
        f.render(output.apply("foo"));
        f.trace("Foo", "Bar", "Bar");
        f.root.render(output.apply("bar"), null);
        untilYield(f.harness, f.trace, 2);
        f.trace("Foo", "Bar");
        f.harness.memory.flushSync(() -> f.root.render(null, null));
        rootShape(f.root, "");
        f.root.render(output.apply("baz"), null);
        untilYield(f.harness, f.trace, 2);
        equal(List.of("Foo", "Bar"), f.trace);
        f.harness.flush();
        f.trace("Foo", "Bar", "Bar");
    }

    private static void interruptedCallbacks(Fixture f) {
        final var view = f.probe(() -> f.yield("render", f.view(() -> f.yield("child", null))));
        f.render(view);
        f.trace("render", "child");

        final var instance = f.instance();
        instance.invalidateWithCallback(() -> f.trace.add("first callback"));
        untilYield(f.harness, f.trace, 1);
        f.trace("render");
        f.harness.memory.flushSync(() -> f.root.render(view, null));
        f.trace();

        instance.invalidateWithCallback(() -> f.trace.add("second callback"));
        f.harness.flush();
        f.trace("render", "child", "first callback", "second callback");
    }

    private static void offscreen(Fixture f, boolean fromSync) {
        final Function<String, ReactNode> app = value -> f.view(() -> f.yield(
                "Foo",
                host(
                        "div",
                        null,
                        array(
                                f.view(() -> f.yield("Bar", host("div", null, ReactNode.of(value)))),
                                withInput(
                                        host(
                                                "section",
                                                null,
                                                f.view(() ->
                                                        f.yield("Middle", host("span", null, ReactNode.of(value))))),
                                        "hidden",
                                        true),
                                f.view(() -> f.yield("Bar", host("div", null, ReactNode.of(value)))),
                                withInput(
                                        host(
                                                "footer",
                                                null,
                                                f.view(() ->
                                                        f.yield("Middle", host("span", null, ReactNode.of("Footer"))))),
                                        "hidden",
                                        true)))));
        if (fromSync) {
            f.harness.memory.flushSync(() -> f.root.render(app.apply("foo"), null));
            f.harness.flush();
        } else {
            f.render(app.apply("foo"));
        }
        f.trace("Foo", "Bar", "Bar", "Middle", "Middle");
        if (fromSync) {
            f.harness.memory.flushSync(() -> f.root.render(app.apply("foo"), null));
        } else {
            f.root.render(app.apply("bar"), null);
            untilYield(f.harness, f.trace, 3);
        }
        f.trace("Foo", "Bar", "Bar");
        f.harness.flush();
        f.trace("Middle", "Middle");
    }

    private static void memoizedInputs(Fixture f) {
        final var view = withInput(
                withInput(f.probe(() -> f.yield("render", host("div", null, null))), "step", 1), "check", (Predicate)
                        (old, next) -> {
                            final boolean update = 1 != FixtureValues.intValue(old.get("step"));
                            f.trace.add("shouldComponentUpdate: " + update);
                            return update;
                        });
        f.render(view);
        f.trace("render");
        f.render(withInput(view.dup(), "step", 2));
        f.trace("shouldComponentUpdate: false");
        f.render(withInput(view.dup(), "step", 3));
        f.trace("shouldComponentUpdate: true", "render");
    }

    private static void forceUpdate(Fixture f, boolean clear) {
        if (clear) {
            final int[] a = {0};
            final var view = withInput(
                    withInput(
                            f.probe(() -> {
                                final var message = "A: " + a[0] + ", B: 0";
                                return f.yield(message, ReactNode.of(message));
                            }),
                            "b",
                            0),
                    "check",
                    (Predicate) (old, next) -> !Objects.equals(old.get("b"), next.get("b")));
            f.render(view);
            f.trace("A: 0, B: 0");
            a[0] = 1;
            f.instance().forceUpdate();
            f.harness.flush();
            f.trace("A: 1, B: 0");
            f.render(view.dup());
            f.trace();
        } else {
            final var view = withInput(
                    f.probe(() -> f.yield("Bar", f.view(() -> f.yield("Baz", host("div", null, null))))),
                    "check",
                    (Predicate) (old, next) -> false);
            f.render(f.view(() -> f.yield("Foo", host("div", null, view))));
            equal(List.of("Foo", "Bar", "Baz"), f.trace);
            f.instance().forceUpdate();
            f.harness.flush();
            f.trace("Foo", "Bar", "Baz", "Bar", "Baz");
        }
    }

    private static void batching(Fixture f, boolean throwsInCallback) {
        f.render(f.probe(() -> host("div", null, null)));
        final var instance = f.instance();
        if (throwsInCallback) {
            instance.invalidateWithCallback(() -> f.trace.add("first callback"));
            instance.invalidateWithCallback(() -> {
                f.trace.add("second callback");
                throw new IllegalStateException("callback error");
            });
            instance.invalidateWithCallback(() -> f.trace.add("third callback"));
            captureWarnings(() -> {
                try {
                    f.harness.flush();
                } catch (Throwable failure) {
                    check(
                            Objects.requireNonNull(failure.getMessage()).contains("callback error"),
                            "Invalidation callback exception should propagate");
                    return;
                }
                throw new AssertionError("Expected a callback failure");
            });
            f.trace("first callback", "second callback");
        } else {
            f.harness.memory.flushSync(() -> f.harness.memory.batchedUpdates(() -> {
                f.patchNumber(1);
                f.patchNumber(2);
                f.harness.memory.batchedUpdates(() -> {
                    f.patchNumber(3);
                    f.patchNumber(4);
                    f.trace.add("end inner batchedUpdates");
                });
                f.trace.add("end outer batchedUpdates");
            }));
            f.trace(
                    "end inner batchedUpdates",
                    "end outer batchedUpdates",
                    "invalidate 1",
                    "invalidate 2",
                    "invalidate 3",
                    "invalidate 4");
        }
    }

    private static void priority(Fixture f, int number) {
        final IntFunction<ReactNode> parent =
                step -> f.view(() -> f.yield("Parent: " + step, f.view(() -> f.yield("Child: " + step, null))));
        f.root.render(parent.apply(1), null);
        untilYield(f.harness, f.trace, 1);
        f.trace("Parent: 1");
        if (49 == number) {
            f.harness.memory.flushSync(() -> f.root.render(parent.apply(2), null));
            f.trace("Parent: 2", "Child: 2");
            f.harness.flush();
            f.trace();
        } else {
            if (48 == number) {
                f.harness.advance(2000);
            }
            f.root.render(parent.apply(2), null);
            f.harness.flush();
            f.trace("Child: 1", "Parent: 2", "Child: 2");
        }
    }

    @JsFunction
    private interface Predicate {
        boolean test(JsPropertyMap<@Nullable Object> old, JsPropertyMap<@Nullable Object> next);
    }

    private static final class Fixture {
        final IsolatedReconcilerTest.Harness harness = new IsolatedReconcilerTest.Harness();
        final MemoryRenderer.Root root = harness.memory.createRoot(true);
        final ViewConstructorFunction output = IsolatedReconcilerTest.Output::new;
        final ViewConstructorFunction probe = FixtureValues.distinctType(Probe::new);
        final List<String> trace = new ArrayList<>();
        final JsPropertyMap<@Nullable Object> ref = FixtureValues.of("current", null);

        ReactElement probe(Supplier<@Nullable ReactNode> render) {
            return FixtureElement.withRef(ReactElement.createViewElement(probe).input("output", render), ref);
        }

        Probe instance() {
            return Js.uncheckedCast(Objects.requireNonNull(ref.get("current")));
        }

        ReactElement view(Supplier<@Nullable ReactNode> render) {
            return ReactElement.createViewElement(output).input("output", render);
        }

        void render(ReactNode element) {
            harness.render(root, element);
        }

        void trace(String... expected) {
            equal(List.of(expected), trace);
            trace.clear();
        }

        @Nullable
        ReactNode yield(String name, @Nullable ReactNode rendered) {
            trace.add(name);
            return rendered;
        }

        void patchNumber(int value) {
            instance().invalidateWithCallback(() -> trace.add("invalidate " + value));
        }
    }

    private static final class Probe extends NativeView implements OnShouldComponentUpdate, OnComponentDidUpdate {
        @JsConstructor
        Probe(JsPropertyMap<@Nullable Object> inputs) {
            super(inputs);
        }

        @Override
        public boolean shouldComponentUpdate(JsPropertyMap<@Nullable Object> next) {
            final var predicate = requireInputs().get("check");
            return null == predicate || Js.<Predicate>uncheckedCast(predicate).test(requireInputs(), next);
        }

        @Override
        public void componentDidUpdate(JsPropertyMap<@Nullable Object> previous) {
            final var action = requireInputs().get("didUpdate");
            if (null != action) {
                Js.<Runnable>uncheckedCast(action).run();
            }
        }

        @Override
        public @Nullable ReactNode render() {
            return Js.<Supplier<@Nullable ReactNode>>uncheckedCast(
                            requireInputs().get("output"))
                    .get();
        }
    }
}
