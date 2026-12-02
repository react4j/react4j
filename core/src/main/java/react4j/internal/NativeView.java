package react4j.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import jsinterop.annotations.JsConstructor;
import jsinterop.annotations.JsFunction;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsProperty;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;
import react4j.ReactNode;

/** Component instance used by generated views. */
public abstract class NativeView {
    private static final boolean DEVELOPMENT = "development".equals(System.getProperty("react4j.environment"));
    private static final String EMPTY_REFS_MARKER = "react4j.emptyRefs";
    private static final Object EMPTY_REFS = emptyRefs();

    @JsProperty(name = "props")
    private @Nullable JsPropertyMap<@Nullable Object> _inputs;

    private @Nullable JsPropertyMap<@Nullable Object> _debugData;
    private @Nullable ArrayList<UpdateCallback> _callbacks;
    private @Nullable Runnable _legacyUpdate;
    private @Nullable UpdateScheduler _update;
    private @Nullable ArrayList<ScheduledUpdate> _concurrentUpdates;
    private boolean _invalidated;
    private boolean _forceUpdate;

    @JsConstructor
    protected NativeView(@Nullable final JsPropertyMap<@Nullable Object> inputs) {
        _inputs = inputs;
        RuntimeValues.properties(this).set("refs", EMPTY_REFS);
    }

    private static Object emptyRefs() {
        final var refs = RuntimeValues.properties();
        if (!RuntimeValues.IS_JAVASCRIPT) {
            return refs;
        }
        defineProperty(refs, EMPTY_REFS_MARKER, JsPropertyMap.of("value", refs));
        return DEVELOPMENT ? freeze(refs) : refs;
    }

    public static boolean isSharedEmptyRefs(Object refs) {
        return RuntimeValues.IS_JAVASCRIPT ? refs == RuntimeValues.get(refs, EMPTY_REFS_MARKER) : EMPTY_REFS == refs;
    }

    @JsMethod(namespace = JsPackage.GLOBAL, name = "Object.freeze")
    private static native Object freeze(Object value);

    @JsMethod(namespace = JsPackage.GLOBAL, name = "Object.defineProperty")
    private static native void defineProperty(Object target, String name, Object descriptor);

    public static NativeView construct(final Object type, final JsPropertyMap<@Nullable Object> inputs) {
        return Js.<ViewConstructorFunction>uncheckedCast(type).construct(inputs);
    }

    @JsMethod
    public abstract @Nullable ReactNode render();

    public final @Nullable JsPropertyMap<@Nullable Object> inputs() {
        return _inputs;
    }

    public final JsPropertyMap<@Nullable Object> requireInputs() {
        return Objects.requireNonNull(_inputs);
    }

    public final void publishDebugData(JsPropertyMap<@Nullable Object> snapshot) {
        _debugData = snapshot;
    }

    public final @Nullable JsPropertyMap<@Nullable Object> debugData() {
        return _debugData;
    }

    public final void attachLegacy(final Runnable update) {
        _update = null;
        _legacyUpdate = update;
    }

    public final void attach(final UpdateScheduler update) {
        _legacyUpdate = null;
        _update = update;
    }

    public final void detach() {
        _legacyUpdate = null;
        _update = null;
        _invalidated = false;
        _forceUpdate = false;
        _callbacks = null;
        _concurrentUpdates = null;
        _debugData = null;
    }

    public final void updateInputs(final JsPropertyMap<@Nullable Object> inputs) {
        _inputs = inputs;
    }

    @FunctionalInterface
    public interface UpdateScheduler {
        void schedule(Update update);
    }

    @JsFunction
    public interface UpdateCallback {
        void run();
    }

    public record Update(boolean force, @Nullable UpdateCallback callback) {}

    private record ScheduledUpdate(Update update, double expiration) {}

    public record PendingUpdate(
            boolean invalidated, boolean force, @Nullable List<UpdateCallback> callbacks) {}

    public record PreparedUpdate(PendingUpdate update, Runnable commit) {}

    public final void enqueueConcurrentUpdate(Update update, double expiration) {
        var updates = _concurrentUpdates;
        if (null == updates) {
            updates = new ArrayList<>();
            _concurrentUpdates = updates;
        }
        updates.add(new ScheduledUpdate(update, expiration));
    }

    public final @Nullable PreparedUpdate prepareConcurrentUpdate(double cutoff) {
        final var updates = _concurrentUpdates;
        if (null == updates) {
            return null;
        }
        final var remaining = new ArrayList<ScheduledUpdate>();
        ArrayList<UpdateCallback> callbacks = null;
        boolean invalidated = false;
        boolean force = false;
        for (final var entry : updates) {
            if (entry.expiration > cutoff) {
                remaining.add(entry);
            } else {
                final var update = entry.update;
                invalidated |= !update.force;
                force |= update.force;
                if (null != update.callback) {
                    if (null == callbacks) {
                        callbacks = new ArrayList<>();
                    }
                    callbacks.add(update.callback);
                }
            }
        }
        // Invalidation has no payload to replay after skipped work. Keep that work and any entries
        // scheduled while the render was in progress. Consume each callback only on commit.
        final var processed = updates.size();
        final var pending = new PendingUpdate(invalidated, force, callbacks);
        return new PreparedUpdate(pending, () -> {
            if (_concurrentUpdates == updates) {
                if (processed < updates.size()) {
                    remaining.addAll(updates.subList(processed, updates.size()));
                }
                _concurrentUpdates = remaining.isEmpty() ? null : remaining;
            }
        });
    }

    public final @Nullable PendingUpdate takeLegacyUpdate() {
        if (!_invalidated && !_forceUpdate) {
            return null;
        }
        final var update = new PendingUpdate(_invalidated, _forceUpdate, _callbacks);
        _invalidated = false;
        _forceUpdate = false;
        _callbacks = null;
        return update;
    }

    public final Runnable checkpoint() {
        final var inputs = _inputs;
        final var callbacks = _callbacks;
        final var callbackCount = null == callbacks ? 0 : callbacks.size();
        final var invalidated = _invalidated;
        final var forceUpdate = _forceUpdate;
        return () -> {
            _inputs = inputs;
            _invalidated = invalidated;
            _forceUpdate = forceUpdate;
            if (null != callbacks && callbackCount < callbacks.size()) {
                callbacks.subList(callbackCount, callbacks.size()).clear();
            }
            _callbacks = callbacks;
        };
    }

    public final void requestRender(boolean force) {
        scheduleUpdate(force, null);
    }

    @JsMethod
    public final void invalidate() {
        requestRender(false);
    }

    @JsMethod
    public final void forceUpdate() {
        requestRender(true);
    }

    @JsMethod
    public final void invalidateWithCallback(@Nullable final UpdateCallback callback) {
        scheduleUpdate(false, callback);
    }

    @JsMethod
    public final void forceUpdateWithCallback(@Nullable final UpdateCallback callback) {
        scheduleUpdate(true, callback);
    }

    private void scheduleUpdate(boolean force, @Nullable final UpdateCallback callback) {
        final var legacyUpdate = _legacyUpdate;
        if (null != legacyUpdate) {
            _invalidated |= !force;
            _forceUpdate |= force;
            if (null != callback) {
                var callbacks = _callbacks;
                if (null == callbacks) {
                    callbacks = new ArrayList<>();
                    _callbacks = callbacks;
                }
                callbacks.add(callback);
            }
            legacyUpdate.run();
        } else if (null != _update) {
            _update.schedule(new Update(force, callback));
        }
    }
}
