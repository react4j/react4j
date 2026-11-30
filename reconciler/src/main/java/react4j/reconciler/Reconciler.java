package react4j.reconciler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import jsinterop.annotations.JsFunction;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;
import react4j.Context;
import react4j.JsError;
import react4j.React;
import react4j.ReactElement;
import react4j.ReactErrorInfo;
import react4j.ReactNode;
import react4j.internal.CurrentOwner;
import react4j.internal.NativeView;
import react4j.internal.OnComponentDidCatch;
import react4j.internal.RuntimeValues;

public final class Reconciler {
    static final int ALL_CONTEXT_BITS = 0x3fffffff;
    static final Object CONTEXT_TYPE = RuntimeValues.symbol("react.context");
    static final HashSet<String> WARNED_FUNCTION_REFS = new HashSet<>();
    static final WeakKeys<Fiber, Boolean> WARNED_ANONYMOUS_FUNCTION_REFS = new WeakKeys<>();
    static final HashSet<String> WARNED_STRING_REFS = new HashSet<>();
    static boolean _warnedDirectConsumer;
    static final Object RENDERER_ID = new Object();

    @JsFunction
    interface ChangedBits {
        double calculate(@Nullable Object previous, @Nullable Object next);
    }

    static final Fiber[] NO_CHILDREN = new Fiber[0];
    static final List<Task> NO_CALLBACKS = List.of();
    static final double RENDER_BUDGET_MS = 5;
    static final int NORMAL_EXPIRATION_MS = 5000;
    static final double OFFSCREEN_EXPIRATION_MS = 10_737_418_210d;
    static final boolean DEVELOPMENT = "development".equals(System.getProperty("react4j.environment"));
    static final int INTERACTIVE_EXPIRATION_MS = DEVELOPMENT ? 500 : 150;
    static final boolean SEAL_FIBERS = DEVELOPMENT && RuntimeValues.IS_JAVASCRIPT && supportsNonExtensibleKeys();

    @JsMethod
    private static native boolean supportsNonExtensibleKeys();

    @JsMethod(namespace = JsPackage.GLOBAL, name = "Object.preventExtensions")
    static native void preventExtensions(Object object);

    static final HashSet<Fiber> FAILED_LEGACY_BOUNDARIES = new HashSet<>();
    static @Nullable RootWorkLoop _renderingRoot;
    static boolean _renderPhase;
    static boolean _warnedRenderUpdate;
    static boolean _warnedNestedRender;
    static boolean _readingChildContext;
    static boolean _warnedChildContextUpdate;
    static boolean _committing;
    static @Nullable Fiber _constructingFiber;

    private Reconciler() {}

    static @Nullable Fiber currentFiber() {
        final var owner = CurrentOwner.get();
        return owner instanceof Fiber fiber ? fiber : _constructingFiber;
    }

    static @Nullable Object readCurrentContext(Object context, @Nullable Object observedBits) {
        final var fiber = currentFiber();
        if (null == fiber) {
            throw new IllegalStateException("Context can only be read while React is rendering.");
        }
        return fiber.readContext(context, observedBits);
    }

    static void applyRef(Object ref, @Nullable Object value) {
        if ("function".equals(RuntimeValues.typeof(ref))) {
            if (RuntimeValues.IS_JAVASCRIPT) {
                Js.<Ref>uncheckedCast(ref).set(value);
            } else {
                ClassInvocation.apply(ref, null, new Object[] {value});
            }
        } else {
            RuntimeValues.properties(ref).set("current", value);
        }
    }

    @JsMethod
    static boolean shallowEqual(@Nullable Object previous, @Nullable Object next) {
        if (RuntimeValues.sameValue(previous, next)) {
            return true;
        }
        if (null == previous
                || null == next
                || !"object".equals(RuntimeValues.typeof(previous))
                || !"object".equals(RuntimeValues.typeof(next))) {
            return false;
        }
        final var keys = RuntimeValues.objectKeys(previous);
        if (keys.length != RuntimeValues.objectKeys(next).length) {
            return false;
        }
        final var before = RuntimeValues.properties(previous);
        final var after = RuntimeValues.properties(next);
        for (final var key : keys) {
            if (!RuntimeValues.ownsProperty(next, key) || !RuntimeValues.sameValue(before.get(key), after.get(key))) {
                return false;
            }
        }
        return true;
    }

    @JsMethod
    private static native Object throwRawJavaScript(@Nullable Object value);

    static <T> T throwRaw(@Nullable Object value) {
        if (RuntimeValues.IS_JAVASCRIPT) {
            return Js.uncheckedCast(throwRawJavaScript(value));
        }
        if (value instanceof Throwable error) {
            throw unchecked(error);
        }
        throw new RawThrownValue(value);
    }

    static <T> T suspend(Object wakeable) {
        return throwRaw(wakeable);
    }

    static @Nullable Object thrownValue(Throwable error) {
        if (RuntimeValues.IS_JAVASCRIPT) {
            return nativeThrown(() -> {
                throw unchecked(error);
            });
        }
        return error instanceof RawThrownValue raw ? raw.value : error;
    }

    private static final class RawThrownValue extends RuntimeException {
        private final @Nullable Object value;

        private RawThrownValue(@Nullable Object value) {
            super(message(value));
            this.value = value;
        }

        private static String message(@Nullable Object value) {
            if (value instanceof JsError error && RuntimeValues.get(error, "message") instanceof String message) {
                return message;
            }
            return RuntimeValues.text(value);
        }
    }

    static Object throwRenderError(String message) {
        if (RuntimeValues.IS_JAVASCRIPT) {
            return throwRawJavaScript(new NativeError(message));
        }
        throw new IllegalArgumentException(message);
    }

    @JsMethod
    static native ReactElement retarget(ReactElement element, Object target, JsPropertyMap<@Nullable Object> inputs);

    static ReactElement retarget(ReactElement element, Object target) {
        final var inputs = withDefaultProps(element.inputs(), target);
        return RuntimeValues.IS_JAVASCRIPT ? retarget(element, target, inputs) : element.retarget(target, inputs);
    }

    static JsPropertyMap<@Nullable Object> withDefaultProps(JsPropertyMap<@Nullable Object> inputs, Object target) {
        final var defaults = RuntimeValues.properties(target).get("defaultProps");
        if (null == defaults) {
            return inputs;
        }
        final var resolved = RuntimeValues.properties();
        inputs.forEach(key -> resolved.set(key, inputs.get(key)));
        final var defaultInputs = RuntimeValues.properties(defaults);
        defaultInputs.forEach(key -> {
            if ("undefined".equals(RuntimeValues.typeof(RuntimeValues.get(resolved, key)))) {
                resolved.set(key, defaultInputs.get(key));
            }
        });
        return resolved;
    }

    static void checkForwardRefProps(
            ReactElement element, Object type, JsPropertyMap<@Nullable Object> inputs, PropTypeValidator.Stack stack) {
        if (DEVELOPMENT) {
            final var name = Objects.requireNonNullElse(RenderFailure.frameName(type), "ForwardRef");
            PropTypeValidator.checkWrappedElement(element, type, inputs, name, stack);
        }
    }

    private static final int LAZY_UNINITIALIZED = -1;
    private static final int LAZY_PENDING = 0;
    private static final int LAZY_RESOLVED = 1;
    private static final int LAZY_REJECTED = 2;

    static Object resolveLazy(JsPropertyMap<@Nullable Object> descriptor) {
        if (LAZY_UNINITIALIZED == lazyStatus(descriptor)) {
            final var loader = Objects.requireNonNull(descriptor.get("_ctor"));
            final var wakeable = RuntimeValues.IS_JAVASCRIPT
                    ? Js.<LazyLoader>uncheckedCast(loader).load()
                    : Objects.requireNonNull(ClassInvocation.apply(loader, null, new Object[0]));
            descriptor.set("_status", LAZY_PENDING);
            descriptor.set("_result", wakeable);
            then(wakeable, module -> resolveLazyModule(descriptor, module), error -> {
                if (LAZY_PENDING == lazyStatus(descriptor)) {
                    descriptor.set("_status", LAZY_REJECTED);
                    descriptor.set("_result", error);
                }
            });
        }
        final var result = descriptor.get("_result");
        if (LAZY_RESOLVED != lazyStatus(descriptor)) {
            return throwRaw(result);
        }
        final var convert = descriptor.get("_resolveType");
        final var type = null == convert
                ? result
                : RuntimeValues.IS_JAVASCRIPT
                        ? Js.<LazyTypeAdapter>uncheckedCast(convert).adapt(result)
                        : ClassInvocation.apply(convert, null, new Object[] {result});
        final var marker = null == type ? null : RuntimeValues.properties(type).get("$$typeof");
        if (null != type
                && ("function".equals(RuntimeValues.typeof(type))
                        || React.ForwardRef == marker
                        || React.Memo == marker)) {
            return type;
        }
        return throwRenderError("Element type is invalid. Received a promise that resolves to: "
                + RuntimeValues.text(result) + ". Lazy element type must resolve to a class or function.");
    }

    private static int lazyStatus(JsPropertyMap<@Nullable Object> descriptor) {
        return RuntimeValues.coerceToInt(descriptor.get("_status"));
    }

    private static void resolveLazyModule(JsPropertyMap<@Nullable Object> descriptor, @Nullable Object module) {
        if (LAZY_PENDING != lazyStatus(descriptor)) {
            return;
        }
        final var resolved = null == module ? RuntimeValues.undefined() : RuntimeValues.get(module, "default");
        if (DEVELOPMENT && "undefined".equals(RuntimeValues.typeof(resolved))) {
            consoleError("Warning: lazy: Expected the result of a dynamic import() call. Instead received: "
                    + RuntimeValues.text(module)
                    + "\n\nYour code should look like: \n  const MyComponent = lazy(() => import('./MyComponent'))");
        }
        descriptor.set("_status", LAZY_RESOLVED);
        descriptor.set("_result", resolved);
    }

    @JsFunction
    private interface LazyLoader {
        Object load();
    }

    @JsFunction
    private interface LazyTypeAdapter {
        @Nullable
        Object adapt(@Nullable Object type);
    }

    @JsFunction
    interface PropsComparison {
        boolean equal(Object previous, Object next);
    }

    @JsFunction
    interface RefRender {
        @Nullable
        Object render(JsPropertyMap<@Nullable Object> inputs, @Nullable Object ref);
    }

    @JsFunction
    interface ProfileReport {
        void report(
                @Nullable Object id,
                String phase,
                double actualDuration,
                double baseDuration,
                double startTime,
                double commitTime);
    }

    @JsFunction
    interface TracingProfileReport {
        void report(
                @Nullable Object id,
                String phase,
                double actualDuration,
                double baseDuration,
                double startTime,
                double commitTime,
                ProfilerInteractions interactions);
    }

    @JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "Set")
    public static final class ProfilerInteractions {
        @JsOverlay
        private static final WeakKeys<ProfilerInteractions, ArrayList<@Nullable Object>> INTERACTIONS =
                new WeakKeys<>();

        @JsMethod(name = "forEach")
        private native void forEachJavaScript(Continuation action);

        @JsMethod(name = "add")
        private native void addJavaScript(@Nullable Object interaction);

        @JsOverlay
        final void forEach(Continuation action) {
            if (RuntimeValues.IS_JAVASCRIPT) {
                forEachJavaScript(action);
            } else {
                final var interactions = INTERACTIONS.get(this);
                if (null != interactions) {
                    interactions.forEach(action::call);
                }
            }
        }

        @JsOverlay
        public final void add(@Nullable Object interaction) {
            if (RuntimeValues.IS_JAVASCRIPT) {
                addJavaScript(interaction);
            } else {
                var interactions = INTERACTIONS.get(this);
                if (null == interactions) {
                    interactions = new ArrayList<>();
                    INTERACTIONS.set(this, interactions);
                }
                for (final var value : interactions) {
                    if (RuntimeValues.same(value, interaction) || RuntimeValues.sameValue(value, interaction)) {
                        return;
                    }
                }
                interactions.add(interaction);
            }
        }
    }

    static @Nullable ProfilerInteractions mergeProfilerInteractions(
            @Nullable ProfilerInteractions current, @Nullable ProfilerInteractions additional) {
        if (null == additional) {
            return current;
        }
        final var result = null == current ? new ProfilerInteractions() : current;
        additional.forEach(result::add);
        return result;
    }

    @JsFunction
    interface Ref {
        void set(@Nullable Object value);
    }

    @JsFunction
    public interface Batch {
        void call() throws Throwable;
    }

    public static void batchedUpdates(Batch action) {
        WorkScheduler.batchedUpdates(action);
    }

    public static void flushSync(Batch action) {
        WorkScheduler.flushSync(action);
    }

    public static void flushControlled(Batch action) {
        WorkScheduler.flushControlled(action);
    }

    public static void deferredUpdates(Batch action) {
        WorkScheduler.deferredUpdates(action);
    }

    public static void unbatchedUpdates(Batch action) {
        WorkScheduler.unbatchedUpdates(action);
    }

    public static void flushExpired(ReconcilerScheduler scheduler) {
        WorkScheduler.flushExpired(scheduler);
    }

    public static void interactiveUpdates(Runnable action) {
        WorkScheduler.interactiveUpdates(action);
    }

    public static void flushInteractive() {
        WorkScheduler.flushInteractive();
    }

    static void rollback(List<Runnable> undo, int checkpoint) {
        for (int i = undo.size() - 1; i >= checkpoint; i--) {
            undo.get(i).run();
        }
        undo.subList(checkpoint, undo.size()).clear();
    }

    static RuntimeException unchecked(Throwable error) {
        return Reconciler.<RuntimeException>throwUnchecked(error);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Throwable> RuntimeException throwUnchecked(Throwable error) throws T {
        throw (T) error;
    }

    @JsFunction
    @FunctionalInterface
    public interface Task {
        void run();
    }

    @JsMethod(namespace = JsPackage.GLOBAL, name = "console.error")
    private static native void consoleErrorJavaScript(@Nullable Object message);

    static void consoleError(@Nullable Object message) {
        if (RuntimeValues.IS_JAVASCRIPT) {
            consoleErrorJavaScript(message);
        } else {
            System.err.println(message);
        }
    }

    static <T> @Nullable T unset() {
        return RuntimeValues.IS_JAVASCRIPT ? Js.uncheckedCast(Js.undefined()) : null;
    }

    static boolean isArray(Object value) {
        return RuntimeValues.isArray(value);
    }

    @JsMethod
    static native UserTiming.@Nullable Performance userTimingReporter();

    @JsMethod
    static native Object nativeThrown(Task action);

    @JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "?")
    interface Thenable {
        void then(Continuation success, Continuation failure);
    }

    @JsFunction
    @FunctionalInterface
    interface Continuation {
        void call(@Nullable Object value);
    }

    static void then(Object value, Continuation success, Continuation failure) {
        if (RuntimeValues.IS_JAVASCRIPT) {
            Js.<Thenable>uncheckedCast(value).then(success, failure);
        } else {
            final var callback =
                    Objects.requireNonNull(RuntimeValues.properties(value).get("then"));
            ClassInvocation.apply(callback, value, new Object[] {success, failure});
        }
    }

    @JsFunction
    interface ContextConstructor {
        NativeView construct(JsPropertyMap<@Nullable Object> inputs, @Nullable Object context);
    }

    /** A renderer root. Hosts receive this same handle for every commit. */
    public static final class Root {
        final RootWorkLoop work;

        public <N> Root(
                N container, boolean concurrent, ReconcilerHost<N, ?, ?, ?, ?, ?> host, ReconcilerScheduler scheduler) {
            work = new RootWorkLoop(this, container, concurrent, host, scheduler);
        }

        public void render(@Nullable ReactNode children, @Nullable Task callback) {
            work.submit(children, callback);
        }

        public void render(@Nullable ReactNode children) {
            render(children, null);
        }

        public void unmount(@Nullable Task callback) {
            work.submit(null, callback);
        }

        public void unmount() {
            unmount(null);
        }

        public void remove(Task unregister) {
            work.remove(unregister);
        }

        public @Nullable Object firstHost() {
            return work.firstHost();
        }

        public @Nullable Object publicInstance() {
            return work.publicInstance();
        }
    }

    enum Kind {
        ROOT,
        TEXT,
        HOST,
        VIEW,
        FRAGMENT,
        PROVIDER,
        CONSUMER,
        PORTAL
    }

    static final class LegacySuspense {
        final List<RenderFailure> failures = new ArrayList<>();
    }

    static final class Wakeable {
        final LinkedHashSet<Fiber> _boundaries = new LinkedHashSet<>();

        @Nullable
        RootWorkLoop _root;

        boolean _rendering;
        boolean _settled;

        void resolve() {
            final var root = _root;
            _root = null;
            _settled = true;
            if (null != root) {
                root.ping(this);
                _boundaries.clear();
            }
        }

        void endRender() {
            _rendering = false;
            release();
        }

        void release() {
            if (!_rendering && _boundaries.isEmpty()) {
                _root = null;
            }
        }
    }

    @JsFunction
    @FunctionalInterface
    interface Completion {
        @SuppressWarnings("unusable-by-js")
        void finish(@Nullable RenderFailure failure);
    }

    record Scope(
            @Nullable Scope parent,
            Object context,
            @Nullable Object value,
            int changedBits) {
        static @Nullable Scope find(@Nullable Scope scope, Object context) {
            for (var current = scope; null != current; current = current.parent) {
                if (context == current.context) {
                    return current;
                }
            }
            return null;
        }
    }

    static final class RenderFailure extends RuntimeException {
        final Fiber source;
        final Throwable error;

        @Nullable
        List<RenderFailure> _siblings;

        RenderFailure(Fiber source, Throwable error) {
            super(error);
            this.source = source;
            this.error = error;
        }

        static @Nullable RenderFailure combine(@Nullable RenderFailure first, @Nullable RenderFailure next) {
            if (null == first) {
                return next;
            }
            if (null != next) {
                final var firstSuspends = first.isSuspension();
                if (firstSuspends != next.isSuspension()) {
                    return firstSuspends ? next : first;
                }
                if (null == first._siblings) {
                    first._siblings = new ArrayList<>();
                }
                first._siblings.add(next);
            }
            return first;
        }

        void collectThenables(LinkedHashSet<Object> thenables) {
            thenables.add(Objects.requireNonNull(thrown()));
            if (null != _siblings) {
                for (final var sibling : _siblings) {
                    sibling.collectThenables(thenables);
                }
            }
        }

        void report(Fiber boundary, @Nullable OnComponentDidCatch catcher) {
            final var componentStack = stack();
            final var thrown = thrown();
            logError(boundary, componentStack, thrown);
            if (null != catcher) {
                final var info = ReactErrorInfo.fromStack(componentStack);
                boundary._catchScheduled = false;
                catcher.componentDidCatch(Js.uncheckedCast(JsError.fromThrown(thrown)), info);
                if (DEVELOPMENT
                        && !boundary._catchScheduled
                        && boundary.root.pendingExpiration() > 0
                        && null == boundary.errorHandler()) {
                    consoleError("Warning: " + frameName(boundary.type)
                            + ": Error boundaries should implement getDerivedStateFromError(). In that method,"
                            + " return a state update to display an error message or fallback UI.");
                }
            }
            if (null != _siblings) {
                for (final var sibling : _siblings) {
                    sibling.report(boundary, catcher);
                }
            }
        }

        void logUnhandled() {
            logError(null, null, thrown());
            if (null != _siblings) {
                for (final var sibling : _siblings) {
                    sibling.logUnhandled();
                }
            }
        }

        private void logError(@Nullable Fiber boundary, @Nullable String componentStack, @Nullable Object thrown) {
            try {
                if (!DEVELOPMENT) {
                    consoleError(thrown);
                    return;
                }
                if (null != thrown
                        && RuntimeValues.truthy(RuntimeValues.properties(thrown).get("_suppressLogging"))) {
                    if (null != boundary) {
                        return;
                    }
                    consoleError(thrown);
                }
                final var sourceName = frameName(source.type);
                final var message = null == sourceName
                        ? "The above error occurred in one of your React components:"
                        : "The above error occurred in the <" + sourceName + "> component:";
                final var boundaryName = null == boundary ? null : frameName(boundary.type);
                final var recovery = null == boundaryName
                        ? "Consider adding an error boundary to your tree to customize error handling behavior.\n"
                                + "Visit https://fb.me/react-error-boundaries to learn more about error boundaries."
                        : "React will try to recreate this component tree from scratch using the error boundary you"
                                + " provided, "
                                + boundaryName + ".";
                consoleError(message + (null == componentStack ? stack() : componentStack) + "\n\n" + recovery);
            } catch (Throwable loggingFailure) {
                source.root.scheduler.schedule(
                        () -> {
                            throw unchecked(loggingFailure);
                        },
                        1);
            }
        }

        boolean isSuspension() {
            final var thrown = thrown();
            final var type = RuntimeValues.typeof(thrown);
            return null != thrown
                    && ("object".equals(type) || "function".equals(type))
                    && "function"
                            .equals(RuntimeValues.typeof(
                                    RuntimeValues.properties(thrown).get("then")));
        }

        @Nullable
        Object thrown() {
            return thrownValue(error);
        }

        String stack() {
            return stackFrom(source);
        }

        static @Nullable String elementOwnerName(ReactElement element) {
            final var owner = element.owner();
            final var ownerType = owner instanceof Fiber source
                    ? source.type
                    : null == owner ? null : ClassComponent.properties(owner).get("type");
            return null == ownerType ? null : frameName(ownerType);
        }

        static String ownerName(final Fiber source, final ReactElement element) {
            final var owner = elementOwnerName(element);
            if (null != owner) {
                return owner;
            }
            for (var parent = source.parent; null != parent; parent = parent.parent) {
                if (Kind.VIEW == parent.kind) {
                    final var name = frameName(parent.type);
                    if (null != name) {
                        return name;
                    }
                }
            }
            return "A component";
        }

        static String stackFrom(Fiber source) {
            final var stack = new StringBuilder();
            for (var fiber = source; null != fiber && Kind.ROOT != fiber.kind; fiber = fiber.parent) {
                if (Fiber.hasMarker(fiber.type, React.Lazy) || Fiber.hasMarker(fiber.type, React.Memo)) {
                    continue;
                }
                if (Kind.VIEW == fiber.kind
                        || Kind.HOST == fiber.kind
                        || React.StrictMode == fiber.type
                        || React.ConcurrentMode == fiber.type) {
                    final var name = frameName(fiber.type);
                    stack.append("\n    in ").append(null == name ? "Unknown" : name);
                    if (DEVELOPMENT && null != fiber.node) {
                        final var location = sourceLocation(fiber.node);
                        if (null != location) {
                            stack.append(" (at ").append(location).append(')');
                        } else {
                            final var ownerName = elementOwnerName(fiber.node);
                            if (null != ownerName) {
                                stack.append(" (created by ").append(ownerName).append(')');
                            }
                        }
                    }
                }
            }
            return stack.toString();
        }

        static @Nullable String sourceLocation(final ReactElement element) {
            final var source = RuntimeValues.properties(element).get("_source");
            if (null == source) {
                return null;
            }
            final var location = RuntimeValues.properties(source);
            final var line = location.get("lineNumber");
            if (!(location.get("fileName") instanceof String path) || !"number".equals(RuntimeValues.typeof(line))) {
                return null;
            }
            final var normalized = path.replace('\\', '/');
            final int slash = normalized.lastIndexOf('/');
            final var file = normalized.substring(slash + 1);
            final var name = file.startsWith("index.") && 0 < slash
                    ? normalized.substring(normalized.lastIndexOf('/', slash - 1) + 1)
                    : file;
            return name + ":" + RuntimeValues.text(Objects.requireNonNull(line));
        }

        static @Nullable String frameName(Object type) {
            if (React.StrictMode == type) {
                return "StrictMode";
            }
            if (React.ConcurrentMode == type) {
                return "ConcurrentMode";
            }
            if (type instanceof String name) {
                return name;
            }
            if ("function".equals(RuntimeValues.typeof(type))) {
                final var function = RuntimeValues.properties(type);
                final var displayName = function.get("displayName");
                if (displayName instanceof String name && !name.isEmpty()) {
                    return name;
                }
                final var nativeName = function.get("name");
                return nativeName instanceof String name && !name.isEmpty() ? name : null;
            }
            if (type instanceof Context.Consumer<?>) {
                return "Context.Consumer";
            }
            if (Fiber.hasMarker(type, React.ForwardRef)) {
                final var descriptor = RuntimeValues.properties(type);
                final var displayName = descriptor.get("displayName");
                if (displayName instanceof String name && !name.isEmpty()) {
                    return name;
                }
                final var render = descriptor.get("render");
                final var name = null == render ? null : frameName(render);
                return null == name ? "ForwardRef" : "ForwardRef(" + name + ")";
            }
            return null;
        }
    }

    @JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "Error")
    private static final class NativeError {
        NativeError(String message) {}
    }
}
