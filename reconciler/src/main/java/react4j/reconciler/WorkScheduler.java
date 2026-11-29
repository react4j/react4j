package react4j.reconciler;

import java.util.ArrayDeque;
import java.util.LinkedHashSet;
import org.jspecify.annotations.Nullable;
import react4j.reconciler.Reconciler.Batch;

/** Selects work across roots and owns the execution modes shared by nested updates. */
final class WorkScheduler {
    private static final int NESTED_UPDATE_LIMIT = 50;
    private static int _batchDepth;
    private static boolean _flushing;
    private static boolean _working;
    private static boolean _interactive;
    private static boolean _synchronous;
    private static boolean _deferred;
    private static boolean _unbatched;
    private static @Nullable RootWorkLoop _lastCommittedRoot;
    private static int _nestedUpdateCount;
    static final ArrayDeque<RootWorkLoop> PENDING = new ArrayDeque<>();
    static final LinkedHashSet<RootWorkLoop> INTERACTIVE = new LinkedHashSet<>();
    static final LinkedHashSet<RootWorkLoop> SYNCHRONOUS = new LinkedHashSet<>();
    static final LinkedHashSet<RootWorkLoop> SCHEDULED = new LinkedHashSet<>();
    private static final WeakKeys<ReconcilerScheduler, Double> EVENT_TIMES = new WeakKeys<>();

    private WorkScheduler() {}

    static boolean isWorking() {
        return _working;
    }

    static boolean isDeferred() {
        return _deferred;
    }

    static boolean isSynchronous() {
        return _synchronous;
    }

    static boolean isInteractive() {
        return _interactive;
    }

    static boolean shouldBatch(boolean initialized) {
        return _working || 0 != _batchDepth && !_unbatched && (initialized || _synchronous);
    }

    static void beginWork() {
        _working = true;
        _batchDepth++;
    }

    static void endWork() {
        _batchDepth--;
        _working = false;
    }

    static void beginCommit(RootWorkLoop root) {
        if (_lastCommittedRoot == root) {
            _nestedUpdateCount++;
        } else {
            _lastCommittedRoot = root;
            _nestedUpdateCount = 0;
        }
    }

    static void startEvent(ReconcilerScheduler scheduler) {
        EVENT_TIMES.set(scheduler, scheduler.now());
    }

    static void batchedUpdates(Batch action) {
        _batchDepth++;
        try {
            action.call();
        } catch (Throwable error) {
            throw Reconciler.unchecked(error);
        } finally {
            _batchDepth--;
            flush();
        }
    }

    static void flushSync(Batch action) {
        if (_working) {
            throw new IllegalStateException(
                    "flushSync was called from inside a lifecycle method. It cannot be called when React is already"
                            + " rendering.");
        }
        final var previousSync = _synchronous;
        final var previousDeferred = _deferred;
        _synchronous = true;
        _deferred = false;
        _batchDepth++;
        try {
            action.call();
        } catch (Throwable error) {
            throw Reconciler.unchecked(error);
        } finally {
            _batchDepth--;
            _synchronous = previousSync;
            _deferred = previousDeferred;
            flushNow();
        }
    }

    static void flushControlled(Batch action) {
        final var previousSync = _synchronous;
        final var previousDeferred = _deferred;
        _synchronous = true;
        _deferred = false;
        try {
            batchedUpdates(action);
        } finally {
            _synchronous = previousSync;
            _deferred = previousDeferred;
        }
    }

    static void deferredUpdates(Batch action) {
        final var previous = _deferred;
        _deferred = true;
        try {
            action.call();
        } catch (Throwable error) {
            throw Reconciler.unchecked(error);
        } finally {
            _deferred = previous;
        }
    }

    static void unbatchedUpdates(Batch action) {
        final var previous = _unbatched;
        _unbatched = true;
        try {
            action.call();
        } catch (Throwable error) {
            throw Reconciler.unchecked(error);
        } finally {
            _unbatched = previous;
        }
    }

    static void flushExpired(ReconcilerScheduler scheduler) {
        EVENT_TIMES.set(scheduler, scheduler.now());
        for (var root = selectRoot(scheduler, scheduler.now());
                null != root;
                root = selectRoot(scheduler, scheduler.now())) {
            root.cancelSlice();
            root.endWait(true);
            root.runSlice(true, false, true);
        }
    }

    static double eventTime(ReconcilerScheduler scheduler) {
        final var previous = EVENT_TIMES.get(scheduler);
        // Pending ordinary work may have been scheduled earlier in this same event.
        if (null != previous && null != selectRoot(scheduler, Reconciler.OFFSCREEN_EXPIRATION_MS - 1)) {
            return previous;
        }
        final var now = scheduler.now();
        EVENT_TIMES.set(scheduler, now);
        return now;
    }

    static @Nullable RootWorkLoop selectRoot(ReconcilerScheduler scheduler, double latest) {
        RootWorkLoop selected = null;
        for (final var root : SCHEDULED) {
            if (root.scheduler == scheduler) {
                final var expiration = root.expiration();
                if (expiration < Double.POSITIVE_INFINITY
                        && expiration <= latest
                        && (null == selected || expiration < selected.expiration())) {
                    selected = root;
                }
            }
        }
        return selected;
    }

    static void interactiveUpdates(Runnable action) {
        if (_interactive) {
            action.run();
            return;
        }
        if (0 == _batchDepth && !_working) {
            flushInteractive();
        }
        _interactive = true;
        try {
            action.run();
        } finally {
            _interactive = false;
        }
    }

    static void flushInteractive() {
        if (!_working) {
            flushPriority(INTERACTIVE);
        }
    }

    private static void flushPriority(LinkedHashSet<RootWorkLoop> roots) {
        while (!roots.isEmpty()) {
            final var root = roots.iterator().next();
            roots.remove(root);
            root.cancelSlice();
            root.runSlice(true);
        }
    }

    static void flush() {
        if (!_working && (0 == _batchDepth || _unbatched)) {
            flushNow();
        }
    }

    private static void flushNow() {
        if (_flushing) {
            return;
        }
        _flushing = true;
        try {
            while (!PENDING.isEmpty() || !SYNCHRONOUS.isEmpty()) {
                flushPriority(SYNCHRONOUS);
                final var root = PENDING.pollFirst();
                if (null != root) {
                    root._queued = false;
                    root.runLegacy();
                }
            }
        } finally {
            _flushing = false;
            _lastCommittedRoot = null;
            _nestedUpdateCount = 0;
            Reconciler.FAILED_LEGACY_BOUNDARIES.clear();
        }
    }

    static void checkNestedUpdates() {
        if (_nestedUpdateCount > NESTED_UPDATE_LIMIT) {
            _nestedUpdateCount = 0;
            throw new IllegalStateException("Maximum update depth exceeded");
        }
    }
}
