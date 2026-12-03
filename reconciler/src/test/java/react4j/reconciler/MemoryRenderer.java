package react4j.reconciler;

import static react4j.ElementInputs.inputs;
import static react4j.reconciler.FixtureValues.defineHiddenProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import jsinterop.annotations.JsFunction;
import jsinterop.annotations.JsIgnore;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.ReactElement;
import react4j.ReactNode;
import react4j.internal.NativeView;
import react4j.internal.RuntimeValues;

@NullMarked
@JsType(namespace = "react4j.testing", name = "MemoryRenderer")
public final class MemoryRenderer {
    private static final boolean DEVELOPMENT = "development".equals(System.getProperty("react4j.environment"));

    private final MemoryHost _host;
    private final MemoryHost _testHost;
    private final MemoryHost _persistentHost;
    private final ReconcilerScheduler _scheduler;

    public MemoryRenderer(SchedulerCallbacks callbacks) {
        _host = new MemoryHost(true, false, callbacks);
        _testHost = new MemoryHost(false, false, callbacks);
        _persistentHost = new MemoryHost(true, true, callbacks);
        _scheduler = new ControlledScheduler(callbacks);
    }

    public static NativeView createView(@Nullable JsPropertyMap<@Nullable Object> inputs) {
        return new NativeView(inputs) {
            @Override
            public @Nullable ReactNode render() {
                return null;
            }
        };
    }

    public Root createRoot(boolean concurrent) {
        return new Root(concurrent, _host, _scheduler);
    }

    public Root createTestRoot(boolean concurrent) {
        return new Root(concurrent, _testHost, _scheduler);
    }

    public Root createPersistentRoot(boolean concurrent) {
        return new Root(concurrent, _persistentHost, _scheduler);
    }

    public Portal createPortal(@Nullable ReactNode children, Root target, @Nullable String key) {
        final var portal = Portal.create(children, target.getContainer());
        portal.key = key;
        return portal;
    }

    public void batchedUpdates(Reconciler.Batch action) {
        Reconciler.batchedUpdates(action);
    }

    public void interactiveUpdates(Reconciler.Task action) {
        Reconciler.interactiveUpdates(action::run);
    }

    public void flushSync(Reconciler.Batch action) {
        Reconciler.flushSync(action);
    }

    public void deferredUpdates(Reconciler.Batch action) {
        Reconciler.deferredUpdates(action);
    }

    public void unbatchedUpdates(Reconciler.Batch action) {
        Reconciler.unbatchedUpdates(action);
    }

    public void flushExpired() {
        Reconciler.flushExpired(_scheduler);
    }

    public Object getCounters() {
        return FixtureValues.of("hostDiffCounter", _host._diffs, "hostUpdateCounter", _host._updates);
    }

    public void resetCounters() {
        _host._diffs = 0;
        _host._updates = 0;
        _persistentHost._diffs = 0;
        _persistentHost._clones = 0;
    }

    public Object getPersistentCounters() {
        return FixtureValues.of("hostDiffCounter", _persistentHost._diffs, "hostCloneCounter", _persistentHost._clones);
    }

    public @Nullable Object findInstance(@Nullable Object value, boolean persistent) {
        if (null == value) {
            return null;
        }
        if (RuntimeValues.get(value, "id") instanceof Number) {
            return value;
        }
        return (persistent ? _persistentHost : _host).findInstance(value);
    }

    public boolean isMounted(Object value, boolean persistent) {
        return null != (persistent ? _persistentHost : _host)._instances.get(value);
    }

    @JsType(namespace = "react4j.testing", name = "MemoryRoot")
    public static final class Root {
        private final JsPropertyMap<@Nullable Object> _container = FixtureValues.of("children", new Object[0]);
        private final MemoryHost _host;
        private final Reconciler.Root _reconciler;

        private Root(boolean concurrent, MemoryHost host, ReconcilerScheduler scheduler) {
            _host = host;
            _reconciler = new Reconciler.Root(_container, concurrent, host, scheduler);
        }

        public void render(@Nullable ReactNode node, Reconciler.@Nullable Task callback) {
            _reconciler.render(node, callback);
        }

        public void unmount(Reconciler.@Nullable Task callback) {
            _reconciler.unmount(callback);
        }

        public Object getChildren() {
            return children(_container);
        }

        public Object getContainer() {
            return _container;
        }

        public @Nullable Object getTestTree() {
            final var devTools = _host._devTools;
            return null == devTools ? null : devTools.tree(_reconciler);
        }

        public @Nullable Object getPublicHost(Object instance) {
            return _host._directText ? instance : _host.publicHostInstance(properties(instance));
        }
    }

    @JsFunction
    interface NodeMock {
        @Nullable
        Object create(Object description);
    }

    @JsType(namespace = "react4j.testing", name = "MemorySchedulerCallbacks")
    public interface SchedulerCallbacks {
        double now();

        boolean strictReplay();

        boolean userTimingEnabled();

        @JsIgnore
        default ReconcilerHost.@Nullable TimingReporter timingReporter() {
            return null;
        }

        boolean replayFailedRender();

        boolean profilerEnabled();

        @JsIgnore
        default boolean captureProfilerMetrics() {
            return false;
        }

        @JsIgnore
        default void onProfilerCommit(Object root) {}

        Reconciler.@Nullable ProfilerInteractions profilerInteractions();

        boolean shouldYield(double deadline);

        int schedule(Reconciler.Task task, int delay);

        void cancel(int handle);
    }

    private record ControlledScheduler(SchedulerCallbacks callbacks) implements ReconcilerScheduler {
        @Override
        public double now() {
            return callbacks.now();
        }

        @Override
        public boolean shouldYield(double deadline) {
            return callbacks.shouldYield(deadline);
        }

        @Override
        public int schedule(Reconciler.Task task, int delay) {
            return callbacks.schedule(task, delay);
        }

        @Override
        public void cancel(int handle) {
            callbacks.cancel(handle);
        }
    }

    private record MemoryPlan(
            boolean reconcileChildren,
            boolean resetContent,
            @Nullable String text,
            @Nullable ReactElement update) implements ReconcilerHost.HostPlan<@Nullable Void> {
        @Override
        public @Nullable Void childContext() {
            return null;
        }

        @Override
        public boolean hasUpdate() {
            return null != update;
        }

        @Override
        public boolean needsMountEffect() {
            return false;
        }
    }

    private static final class MemoryHost
            implements ReconcilerHost<
                            JsPropertyMap<@Nullable Object>,
                            JsPropertyMap<@Nullable Object>,
                            @Nullable Void,
                            @Nullable Void,
                            MemoryPlan,
                            @Nullable Void>,
                    ReconcilerHost.Persistence<JsPropertyMap<@Nullable Object>, JsPropertyMap<@Nullable Object>> {
        private final boolean _directText;
        private final boolean _persistent;
        private final SchedulerCallbacks _callbacks;
        private final @Nullable FiberDevTools _devTools;
        private int _nextId;
        private int _diffs;
        private int _updates;
        private int _clones;
        private final WeakKeys<Object, Mounted> _instances = new WeakKeys<>();
        private final ArrayList<NativeView> _unmounted = new ArrayList<>();

        private MemoryHost(boolean directText, boolean persistent, SchedulerCallbacks callbacks) {
            _directText = directText;
            _persistent = persistent;
            _callbacks = callbacks;
            _devTools = directText ? null : FiberDevTools.connect("react4j-test-renderer");
        }

        @Override
        public @Nullable Persistence<JsPropertyMap<@Nullable Object>, JsPropertyMap<@Nullable Object>> persistence() {
            return _persistent ? this : null;
        }

        @Override
        public boolean childrenMatch(
                JsPropertyMap<@Nullable Object> parent, List<JsPropertyMap<@Nullable Object>> candidates) {
            final var previous = children(parent);
            if (previous.length != candidates.size()) {
                return false;
            }
            for (int i = 0; i < previous.length; i++) {
                if (previous[i] != candidates.get(i)) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public JsPropertyMap<@Nullable Object> cloneElement(
                JsPropertyMap<@Nullable Object> instance,
                ReactElement element,
                List<JsPropertyMap<@Nullable Object>> children,
                boolean keepChildren) {
            final var node = RuntimeValues.properties();
            defineHiddenProperty(node, "id", instance.get("id"));
            node.set("type", element.type());
            node.set("children", keepChildren ? children(instance) : children.toArray());
            defineHiddenProperty(node, "props", null);
            final var content = RuntimeValues.nodeValue(inputs(element).get("children"));
            defineHiddenProperty(node, "text", isDirectText(content) ? RuntimeValues.text(content) : null);
            writeProps(node, element);
            _clones++;
            return node;
        }

        @Override
        public JsPropertyMap<@Nullable Object> cloneHidden(
                JsPropertyMap<@Nullable Object> instance, @Nullable ReactElement element) {
            final JsPropertyMap<@Nullable Object> clone;
            if (null == element) {
                clone = FixtureValues.of("text", instance.get("text"));
                defineHiddenProperty(clone, "id", instance.get("id"));
            } else {
                clone = cloneElement(instance, element, List.of(), true);
            }
            defineHiddenProperty(clone, "suspended", true);
            clone.set("hidden", true);
            return clone;
        }

        @Override
        public void replaceChildren(
                JsPropertyMap<@Nullable Object> container, List<JsPropertyMap<@Nullable Object>> children) {
            container.set("children", children.toArray());
        }

        private @Nullable Object findInstance(Object value) {
            final var mounted = _instances.get(value);
            return null == mounted ? null : mounted.host();
        }

        @Override
        public void onCommitUnmount(HostFiber<?, ?, ?> info) {
            final var fiber = (Fiber) info;
            if (null != _devTools) {
                _devTools.onCommitUnmount(fiber);
            }
            if (null != fiber.view) {
                _unmounted.add(fiber.view);
            }
        }

        @Override
        public void onHostTreeCommitted(Reconciler.Root root) {
            for (final var instance : _unmounted) {
                _instances.delete(instance);
            }
            _unmounted.clear();
            cacheHostInstances(root.work.fiber);
        }

        @Override
        public boolean isProfiling() {
            return null != _devTools
                    && (RuntimeValues.IS_JAVASCRIPT ? _devTools.isActive() : _callbacks.captureProfilerMetrics());
        }

        @Override
        public boolean isPrimaryRenderer() {
            return _directText;
        }

        @Override
        public @Nullable Object publicHostInstance(JsPropertyMap<@Nullable Object> instance) {
            if (_directText) {
                return instance;
            }
            final var mock = instance.get("createNodeMock");
            return null == mock
                    ? null
                    : Js.<NodeMock>uncheckedCast(mock)
                            .create(FixtureValues.of("type", instance.get("type"), "props", instance.get("props")));
        }

        @Override
        public void onCommitRoot(Reconciler.Root root) {
            if (null != _devTools) {
                _devTools.onCommitRoot(root);
                if (!RuntimeValues.IS_JAVASCRIPT && _callbacks.captureProfilerMetrics()) {
                    final var tree = Objects.requireNonNull(_devTools.tree(root));
                    _callbacks.onProfilerCommit(
                            Objects.requireNonNull(properties(tree).get("stateNode")));
                }
            }
        }

        private @Nullable Object cacheHostInstances(Fiber fiber) {
            var host = fiber.hostInstance;
            for (final var child : fiber.children) {
                final var first = cacheHostInstances(child);
                if (null == host) {
                    host = first;
                }
            }
            if (null != fiber.view) {
                _instances.set(fiber.view, new Mounted(host));
            }
            return host;
        }

        @Override
        public boolean strictReplay() {
            return _callbacks.strictReplay();
        }

        @Override
        public boolean replayOutsideStrictMode() {
            return Boolean.TRUE.equals(RuntimeValues.get(_callbacks, "replayOutsideStrictMode"));
        }

        @Override
        public boolean warnDeprecatedLifecycles() {
            return Boolean.TRUE.equals(RuntimeValues.get(_callbacks, "warnDeprecatedLifecycles"));
        }

        @Override
        public boolean userTimingEnabled() {
            return _callbacks.userTimingEnabled();
        }

        @Override
        public ReconcilerHost.@Nullable TimingReporter timingReporter() {
            return RuntimeValues.IS_JAVASCRIPT ? null : _callbacks.timingReporter();
        }

        @Override
        public boolean deferHiddenChildren(ReactElement element) {
            return _directText && RuntimeValues.truthy(inputs(element).get("hidden"));
        }

        @Override
        public boolean replayFailedRender() {
            return _callbacks.replayFailedRender();
        }

        @Override
        public boolean profilerEnabled() {
            return _callbacks.profilerEnabled();
        }

        @Override
        public Reconciler.@Nullable ProfilerInteractions profilerInteractions() {
            return _callbacks.profilerInteractions();
        }

        @Override
        public MemoryPlan planHost(
                HostFiber<JsPropertyMap<@Nullable Object>, JsPropertyMap<@Nullable Object>, @Nullable Void> fiber,
                ReactElement element,
                @Nullable ReactElement previous,
                boolean mounting) {
            if ("errorInBeginPhase".equals(element.type())) {
                throw new IllegalStateException("Error in host config.");
            }
            final var content = RuntimeValues.nodeValue(inputs(element).get("children"));
            final var directText = isDirectText(content);
            final var reset = !directText
                    && null != previous
                    && isDirectText(RuntimeValues.nodeValue(inputs(previous).get("children")));
            final ReactElement update;
            if (!mounting && null != previous && inputs(previous) != inputs(element)) {
                verifyCompletePhase(element);
                _diffs++;
                update = element;
            } else {
                update = null;
            }
            return new MemoryPlan(!directText, reset, directText ? RuntimeValues.text(content) : null, update);
        }

        @Override
        public JsPropertyMap<@Nullable Object> createElement(
                HostFiber<JsPropertyMap<@Nullable Object>, JsPropertyMap<@Nullable Object>, @Nullable Void> fiber,
                JsPropertyMap<@Nullable Object> container,
                ReactElement element,
                MemoryPlan plan) {
            verifyCompletePhase(element);
            final var instance = createRecord();
            instance.set("type", element.type());
            instance.set("children", new Object[0]);
            defineHiddenProperty(instance, "props", null);
            if (!_directText) {
                defineHiddenProperty(instance, "createNodeMock", container.get("createNodeMock"));
            }
            defineHiddenProperty(instance, "text", plan.text());
            writeProps(instance, element);
            return instance;
        }

        @Override
        public @Nullable Void initializeElement(
                JsPropertyMap<@Nullable Object> instance, ReactElement element, MemoryPlan plan) {
            return null;
        }

        @Override
        public void updateElement(JsPropertyMap<@Nullable Object> instance, @Nullable Void state, MemoryPlan plan) {
            final var element = Objects.requireNonNull(plan.update());
            writeProps(instance, element);
            final var content = RuntimeValues.nodeValue(inputs(element).get("children"));
            if (isDirectText(content)) {
                instance.set("text", RuntimeValues.text(content));
            }
            _updates++;
        }

        @Override
        public JsPropertyMap<@Nullable Object> createText(
                HostFiber<JsPropertyMap<@Nullable Object>, JsPropertyMap<@Nullable Object>, @Nullable Void> fiber,
                JsPropertyMap<@Nullable Object> container,
                String text) {
            final var instance = createRecord();
            instance.set("text", text);
            instance.set("hidden", false);
            return instance;
        }

        @Override
        public boolean textMatches(JsPropertyMap<@Nullable Object> instance, String text) {
            return text.equals(instance.get("text"));
        }

        @Override
        public void setText(JsPropertyMap<@Nullable Object> instance, String text) {
            instance.set("text", text);
            _updates++;
        }

        @Override
        public void insert(
                JsPropertyMap<@Nullable Object> parent,
                JsPropertyMap<@Nullable Object> instance,
                @Nullable JsPropertyMap<@Nullable Object> anchor) {
            if (!_directText && !RuntimeValues.isArray(RuntimeValues.get(parent, "children"))) {
                final String message = "An invalid container has been provided.";
                if (DEVELOPMENT) {
                    final var warning = "Warning: " + message
                            + " This may indicate that another renderer is being used in addition to the test renderer."
                            + " (For example, ReactDOM.createPortal inside of a ReactTestRenderer tree.)"
                            + " This is not supported.";
                    if (RuntimeValues.IS_JAVASCRIPT) {
                        consoleError(warning);
                    } else {
                        System.err.println(warning);
                    }
                }
                throw new IllegalStateException(message);
            }
            if (parent == instance.get("parent") && instance == anchor) {
                return;
            }
            if (null != anchor && -1 == indexOf(children(parent), anchor)) {
                throw new IllegalStateException("Insertion anchor is outside its parent");
            }
            removeFromCurrentParent(instance);
            final var siblings = children(parent);
            splice(parent, siblings, null == anchor ? siblings.length : indexOf(siblings, anchor), 0, instance);
            instance.set("parent", parent);
        }

        @Override
        public void remove(JsPropertyMap<@Nullable Object> parent, JsPropertyMap<@Nullable Object> instance) {
            removeFromCurrentParent(instance);
        }

        private void removeFromCurrentParent(JsPropertyMap<@Nullable Object> instance) {
            final var parent = instance.get("parent");
            if (null != parent) {
                final var siblings = children(parent);
                final var index = indexOf(siblings, instance);
                if (-1 == index) {
                    throw new IllegalStateException("Host child is missing from its parent");
                }
                splice(parent, siblings, index, 1);
                instance.set("parent", null);
            }
        }

        @Override
        public void resetContent(JsPropertyMap<@Nullable Object> instance) {
            instance.set("text", null);
        }

        @Override
        public void setHidden(JsPropertyMap<@Nullable Object> instance, ReactElement element, boolean hidden) {
            instance.set("suspended", hidden);
            instance.set("hidden", hidden || Boolean.TRUE.equals(inputs(element).get("hidden")));
        }

        @Override
        public void setTextHidden(JsPropertyMap<@Nullable Object> instance, String text, boolean hidden) {
            instance.set("suspended", hidden);
            instance.set("hidden", hidden);
        }

        private boolean isDirectText(@Nullable Object content) {
            return _directText && (content instanceof String || content instanceof Number);
        }

        private JsPropertyMap<@Nullable Object> createRecord() {
            final var node = RuntimeValues.properties();
            defineHiddenProperty(node, "id", _nextId++);
            defineHiddenProperty(node, "parent", null);
            defineHiddenProperty(node, "suspended", false);
            return node;
        }

        private static void writeProps(JsPropertyMap<@Nullable Object> node, ReactElement element) {
            final var props = inputs(element);
            node.set("props", props);
            node.set("prop", props.get("prop"));
            node.set("hidden", Boolean.TRUE.equals(node.get("suspended")) || Boolean.TRUE.equals(props.get("hidden")));
        }

        private static void verifyCompletePhase(ReactElement element) {
            if ("errorInCompletePhase".equals(element.type())) {
                throw new IllegalStateException("Error in host config.");
            }
        }
    }

    private record Mounted(@Nullable Object host) {}

    @JsMethod(namespace = JsPackage.GLOBAL, name = "console.error")
    private static native void consoleError(String message);

    private static Object[] children(Object instance) {
        return Js.uncheckedCast(Objects.requireNonNull(properties(instance).get("children")));
    }

    private static JsPropertyMap<@Nullable Object> properties(Object instance) {
        return RuntimeValues.properties(instance);
    }

    private static int indexOf(Object[] children, Object instance) {
        for (int i = 0; i < children.length; i++) {
            if (instance == children[i]) {
                return i;
            }
        }
        return -1;
    }

    private static void splice(Object parent, Object[] children, int start, int count, Object... values) {
        properties(parent).set("children", FixtureValues.splice(children, start, count, values));
    }
}
