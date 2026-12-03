package react4j.reconciler;

import static react4j.ElementInputs.inputs;

import jsinterop.annotations.JsType;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.ReactElement;
import react4j.ReactNode;

@NullMarked
@JsType(namespace = "react4j.testing", name = "HostFixture")
public final class HostFixture {
    private final Callbacks _callbacks;

    public HostFixture(Callbacks callbacks) {
        _callbacks = callbacks;
    }

    public Object createContainer(@Nullable Object container) {
        return new Container(_callbacks, container);
    }

    public void updateContainer(@Nullable ReactNode children, Object container, Reconciler.@Nullable Task callback) {
        final var target = (Container) container;
        target.host.beginRender();
        target.root.render(children, callback);
    }

    @JsType(namespace = "react4j.testing", name = "HostFixtureCallbacks")
    public interface Callbacks {
        @Nullable
        Object getRootHostContext(@Nullable Object container);

        @Nullable
        Object getChildHostContext(@Nullable Object parentContext, Object type, @Nullable Object container);

        boolean shouldSetTextContent(Object type, Object props);

        @Nullable
        Object createInstance(
                Object type, Object props, @Nullable Object container, @Nullable Object context, Object fiber);

        @Nullable
        Object createTextInstance(String text, @Nullable Object container, @Nullable Object context, Object fiber);

        @Nullable
        Object finalizeInitialChildren(
                @Nullable Object instance,
                Object type,
                Object props,
                @Nullable Object container,
                @Nullable Object context);

        void appendInitialChild(@Nullable Object parent, @Nullable Object child);

        void appendChildToContainer(@Nullable Object container, @Nullable Object child);

        void prepareForCommit(@Nullable Object container);

        void resetAfterCommit(@Nullable Object container);

        double now();
    }

    private sealed interface Target permits Container, Instance {}

    private static final class Container implements Target {
        private final FixtureHost host;
        private final Reconciler.Root root;

        private Container(Callbacks callbacks, @Nullable Object container) {
            host = new FixtureHost(callbacks, container);
            root = new Reconciler.Root(this, false, host, new FixtureScheduler(callbacks));
        }
    }

    private record FixtureScheduler(Callbacks callbacks) implements ReconcilerScheduler {
        @Override
        public double now() {
            return callbacks.now();
        }

        @Override
        public boolean shouldYield(double deadline) {
            return false;
        }

        @Override
        public int schedule(Reconciler.Task task, int delay) {
            throw unsupported();
        }

        @Override
        public void cancel(int id) {
            throw unsupported();
        }
    }

    private static final class Instance implements Target {
        // The reconciler needs a stable, non-null handle even when the callback returns null.
        private final @Nullable Object value;
        private boolean initialized;

        private Instance(@Nullable Object value) {
            this.value = value;
        }
    }

    private record FixturePlan(
            boolean reconcileChildren,
            @Nullable Object childContext,
            @Nullable Object parentContext) implements ReconcilerHost.HostPlan<Object> {
        @Override
        public boolean resetContent() {
            return false;
        }

        @Override
        public boolean hasUpdate() {
            return false;
        }

        @Override
        public boolean needsMountEffect() {
            return false;
        }
    }

    private static final class FixtureHost
            implements ReconcilerHost<Target, Instance, @Nullable Void, Object, FixturePlan, @Nullable Void> {
        private final Callbacks _callbacks;
        private final @Nullable Object _container;
        private @Nullable Object _rootContext;

        private FixtureHost(Callbacks callbacks, @Nullable Object container) {
            _callbacks = callbacks;
            _container = container;
        }

        private void beginRender() {
            _rootContext = _callbacks.getRootHostContext(_container);
        }

        private @Nullable Object parentContext(HostFiber<Target, Instance, Object> fiber) {
            for (var parent = fiber.parentHost(); null != parent; parent = parent.parentHost()) {
                if (parent.isHostElement()) {
                    return parent.childHostContext();
                }
            }
            return _rootContext;
        }

        @Override
        public FixturePlan planHost(
                HostFiber<Target, Instance, Object> fiber,
                ReactElement element,
                @Nullable ReactElement previous,
                boolean mounting) {
            if (!mounting) {
                throw unsupported();
            }
            final var type = element.type();
            final var context = parentContext(fiber);
            final var childContext = _callbacks.getChildHostContext(context, type, _container);
            final var directText = _callbacks.shouldSetTextContent(type, inputs(element));
            return new FixturePlan(!directText, childContext, context);
        }

        @Override
        public Instance createElement(
                HostFiber<Target, Instance, Object> fiber, Target container, ReactElement element, FixturePlan plan) {
            final var context = plan.parentContext();
            final var value = _callbacks.createInstance(element.type(), inputs(element), _container, context, fiber);
            return new Instance(value);
        }

        @Override
        public @Nullable Void initializeElement(Instance instance, ReactElement element, FixturePlan plan) {
            final var mount = _callbacks.finalizeInitialChildren(
                    instance.value, element.type(), inputs(element), _container, plan.parentContext());
            if (Boolean.TRUE.equals(mount)) {
                throw unsupported();
            }
            instance.initialized = true;
            return null;
        }

        @Override
        public void updateElement(Instance instance, @Nullable Void state, FixturePlan plan) {
            throw unsupported();
        }

        @Override
        public Instance createText(HostFiber<Target, Instance, Object> fiber, Target container, String text) {
            final var context = parentContext(fiber);
            return new Instance(_callbacks.createTextInstance(text, _container, context, fiber));
        }

        @Override
        public boolean textMatches(Target instance, String text) {
            return false;
        }

        @Override
        public void setText(Target instance, String text) {
            throw unsupported();
        }

        @Override
        public void insert(Target parent, Target instance, @Nullable Target anchor) {
            if (null != anchor) {
                throw unsupported();
            }
            final var child = (Instance) instance;
            if (parent instanceof Container) {
                _callbacks.appendChildToContainer(_container, child.value);
            } else {
                final var target = (Instance) parent;
                if (target.initialized) {
                    throw unsupported();
                }
                _callbacks.appendInitialChild(target.value, child.value);
            }
        }

        @Override
        public void remove(Target parent, Target instance) {
            throw unsupported();
        }

        @Override
        public void resetContent(Instance instance) {
            throw unsupported();
        }

        @Override
        public void setHidden(Instance instance, ReactElement element, boolean hidden) {
            throw unsupported();
        }

        @Override
        public @Nullable Void prepareCommit(Target container) {
            _callbacks.prepareForCommit(_container);
            return null;
        }

        @Override
        public void resetAfterCommit(@Nullable Void state) {
            _callbacks.resetAfterCommit(_container);
        }
    }

    private static UnsupportedOperationException unsupported() {
        return new UnsupportedOperationException("Outside the host-context fixture's initial mutation contract");
    }
}
