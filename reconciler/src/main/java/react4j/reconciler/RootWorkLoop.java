package react4j.reconciler;

import static react4j.reconciler.Reconciler.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;
import react4j.ReactNode;
import react4j.internal.RuntimeValues;
import react4j.reconciler.CommitPhase.Deletion;
import react4j.reconciler.CommitPhase.Effect;

/** Per-root work queue, interrupted render state, and fallback scheduling. */
final class RootWorkLoop {
    final Reconciler.Root handle;
    final Object container;
    final ReconcilerHost<Object, Object, @Nullable Object, Object, ReconcilerHost.HostPlan<Object>, Object> host;
    final ReconcilerScheduler scheduler;
    final Fiber fiber;
    final boolean concurrent;
    final CommitPhase effects = new CommitPhase(this);
    final List<Task> _callbacks = new ArrayList<>();
    final Completion _saveResult = this::saveResult;

    @Nullable
    RenderFailure _resultFailure;

    @Nullable
    LinkedHashMap<Fiber, ClassComponent.Warnings> _warnings;

    ClassComponent.@Nullable Deprecations _deprecations;
    final LinkedHashSet<Fiber> _heldFallbacks = new LinkedHashSet<>();

    @Nullable
    List<Runnable> _renderUndo;

    @Nullable
    WeakKeys<Object, Wakeable> _wakeables;

    private @Nullable List<Wakeable> _renderWakeables;
    private boolean _restartRender;

    @Nullable
    LegacySuspense _legacySuspense;

    boolean _concurrentSuspense;
    private boolean _initialized;
    private int _scheduled;
    double _activeExpiration = Double.POSITIVE_INFINITY;
    // Membership in the legacy FIFO is independent of concurrent slice and priority scheduling.
    boolean _queued;
    private boolean _preparedCommit;
    private boolean _interrupted;

    @Nullable
    Task _nextStep;

    private List<Task> _activeCallbacks = List.of();
    private List<Task> _heldCallbacks = List.of();
    private List<Runnable> _activeUpdates = List.of();
    private List<PendingWork> _activeWork = List.of();
    private final ArrayList<PendingWork> _work = new ArrayList<>();
    private int _nextSequence;
    private int _activeSequence;
    private int _committedSequence;
    boolean _activeUrgent;
    private int _fallbackTimer;
    double _fallbackDeadline;
    double _renderStarted;
    private @Nullable ReactNode _activeNode;

    @Nullable
    ReactNode _committedNode;

    @Nullable
    RenderFailure _renderFailure;

    boolean _renderErrored;
    boolean _profiling;
    double _profilerCommitTime;
    private @Nullable ProfilerInteractions _pendingProfilerInteractions;

    @Nullable
    ProfilerInteractions _activeProfilerInteractions;

    int _commitSequence;

    @Nullable
    ReactNode node;

    <N> RootWorkLoop(
            Reconciler.Root handle,
            N container,
            boolean concurrent,
            ReconcilerHost<N, ?, ?, ?, ?, ?> host,
            ReconcilerScheduler scheduler) {
        this.handle = handle;
        this.host = eraseHost(host);
        persistence = this.host.persistence();
        var reporter = host.timingReporter();
        if (null == reporter && RuntimeValues.IS_JAVASCRIPT && host.userTimingEnabled()) {
            final var performance = userTimingReporter();
            if (null != performance) {
                reporter = new UserTiming.BrowserReporter(performance);
            }
        }
        timing = null == reporter ? null : new UserTiming(reporter);
        this.scheduler = scheduler;
        this.container = container;
        this.concurrent = concurrent;
        fiber = new Fiber(this, null, Kind.ROOT, container, null);
    }

    final ReconcilerHost.@Nullable Persistence<Object, Object> persistence;
    final @Nullable UserTiming timing;

    // The work loop stores host values alongside JS-facing values in the tagged fiber tree.
    // Each root keeps one host, and only that host produces and consumes its plans and state.
    @SuppressWarnings("unchecked")
    private static ReconcilerHost<Object, Object, @Nullable Object, Object, ReconcilerHost.HostPlan<Object>, Object>
            eraseHost(ReconcilerHost<?, ?, ?, ?, ?, ?> host) {
        return (ReconcilerHost<Object, Object, @Nullable Object, Object, ReconcilerHost.HostPlan<Object>, Object>) host;
    }

    void submit(@Nullable ReactNode children, @Nullable Task callback) {
        if (DEVELOPMENT && _renderPhase && !_warnedNestedRender && null != currentFiber()) {
            final var owner = Objects.requireNonNull(currentFiber());
            _warnedNestedRender = true;
            consoleError("Warning: Render methods should be a pure function of props and state; triggering"
                    + " nested component updates from render is not allowed. If necessary, trigger nested updates"
                    + " in componentDidUpdate.\n\nCheck the render method of "
                    + Objects.requireNonNullElse(RenderFailure.frameName(owner.type), "Unknown") + ".");
        }
        UserTiming.scheduledUpdate();
        if (concurrent) {
            enqueueRender(children, callback);
        } else {
            recordLegacyProfilerInteractions();
            node = children;
            if (WorkScheduler.shouldBatch(_initialized)) {
                enqueue(callback);
            } else {
                commit(null == callback ? NO_CALLBACKS : List.of(callback));
            }
        }
    }

    double now() {
        return scheduler.now();
    }

    private record PendingWork(
            double expiration,
            boolean urgent,
            int sequence,
            @Nullable ReactNode children,
            @Nullable Runnable update,
            @Nullable Task callback,
            @Nullable ProfilerInteractions interactions) {}

    void queueOffscreen(Fiber child) {
        if (!child._offscreenPending) {
            child._offscreenPending = true;
            _work.add(new PendingWork(
                    OFFSCREEN_EXPIRATION_MS,
                    false,
                    0,
                    null,
                    () -> {
                        effects.mutations.add(new Effect(child, () -> child._offscreenPending = false));
                        if (child.alive && null != child.node && host.deferHiddenChildren(child.node)) {
                            child.markDirty();
                        }
                    },
                    null,
                    null));
        }
    }

    private void enqueueRender(@Nullable ReactNode children, @Nullable Task callback) {
        node = children;
        final var urgent = urgentUpdate();
        enqueueWork(new PendingWork(
                updateExpiration(urgent),
                urgent,
                ++_nextSequence,
                children,
                null,
                callback,
                host.profilerInteractions()));
    }

    void enqueue(@Nullable Task callback) {
        UserTiming.scheduledUpdate();
        recordLegacyProfilerInteractions();
        if (null != callback) {
            _callbacks.add(callback);
        }
        if (!_queued) {
            WorkScheduler.PENDING.addLast(this);
            _queued = true;
        }
        WorkScheduler.checkNestedUpdates();
        WorkScheduler.flush();
    }

    private void recordLegacyProfilerInteractions() {
        _pendingProfilerInteractions =
                mergeProfilerInteractions(_pendingProfilerInteractions, host.profilerInteractions());
    }

    static boolean urgentUpdate() {
        return !WorkScheduler.isDeferred()
                && (WorkScheduler.isSynchronous() || WorkScheduler.isInteractive() || _committing);
    }

    double updateExpiration(boolean urgent) {
        if (urgent && (WorkScheduler.isSynchronous() || _committing)) {
            return 0;
        }
        if (this == _renderingRoot && !_committing && !WorkScheduler.isDeferred()) {
            return _activeExpiration;
        }
        final var window = urgent ? INTERACTIVE_EXPIRATION_MS : NORMAL_EXPIRATION_MS;
        final var bucket = urgent ? 100 : 250;
        final var expiration = (Math.floor((WorkScheduler.eventTime(scheduler) + window) / bucket) + 1) * bucket;
        for (final var root : WorkScheduler.SCHEDULED) {
            if (root.scheduler == scheduler && root._activeExpiration == expiration && 0 == root._fallbackTimer) {
                // Keep this update out of the batch already rendering at that deadline.
                return expiration + 10;
            }
        }
        return expiration;
    }

    private void enqueueWork(PendingWork work) {
        _work.add(work);
        if (0 == work.expiration) {
            WorkScheduler.SYNCHRONOUS.add(this);
            WorkScheduler.flush();
        } else if (this != _renderingRoot || _committing) {
            if (work.urgent) {
                WorkScheduler.INTERACTIVE.add(this);
            }
            scheduleSlice();
        }
        WorkScheduler.checkNestedUpdates();
    }

    double pendingExpiration() {
        var expiration = Double.POSITIVE_INFINITY;
        for (final var work : _work) {
            expiration = Math.min(expiration, work.expiration);
        }
        return expiration;
    }

    double expiration() {
        return Math.min(_activeExpiration, pendingExpiration());
    }

    private void scheduleSlice() {
        if (0 == _scheduled) {
            WorkScheduler.SCHEDULED.add(this);
            if (null != timing) {
                timing.startWaiting((long) Math.max(0, expiration() - now()));
            }
            _scheduled = scheduler.schedule(this::runScheduled, 0);
        }
    }

    void cancelSlice() {
        cancelCallback();
        WorkScheduler.SCHEDULED.remove(this);
    }

    private void cancelCallback() {
        if (0 != _scheduled) {
            scheduler.cancel(_scheduled);
            _scheduled = 0;
        }
    }

    private void runScheduled() {
        _scheduled = 0;
        WorkScheduler.startEvent(scheduler);
        final var selected = WorkScheduler.selectRoot(scheduler, Double.POSITIVE_INFINITY);
        if (null != selected && selected != this) {
            selected.cancelCallback();
            scheduleSlice();
            final var expired = selected.expiration() <= selected.now();
            selected.endWait(expired);
            selected.runSlice(expired, false, expired);
        } else {
            final var expired = expiration() <= now();
            endWait(expired);
            runSlice(expired, false, expired);
        }
    }

    void endWait(boolean expired) {
        if (null != timing) {
            timing.finishWaiting(expired);
        }
    }

    void runLegacy() {
        if (_callbacks.isEmpty()) {
            commit(NO_CALLBACKS);
        } else {
            final var callbacks = List.copyOf(_callbacks);
            _callbacks.clear();
            commit(callbacks);
        }
    }

    void update(Runnable action, double expiration, boolean urgent) {
        UserTiming.scheduledUpdate();
        enqueueWork(new PendingWork(expiration, urgent, 0, null, action, null, host.profilerInteractions()));
    }

    void runSlice(boolean synchronous) {
        runSlice(synchronous, false, false);
    }

    void runSlice(boolean synchronous, boolean fallbackReady, boolean includeExpired) {
        if (null == _renderUndo && _work.isEmpty()) {
            WorkScheduler.SCHEDULED.remove(this);
            return;
        }
        if (fallbackReady) {
            WorkScheduler.startEvent(scheduler);
        }
        final var waitingForFallback = 0 != _fallbackTimer;
        final var supersededFallback = waitingForFallback && !_work.isEmpty();
        if (0 != _fallbackTimer) {
            scheduler.cancel(_fallbackTimer);
            _fallbackTimer = 0;
        }
        final var previousRoot = _renderingRoot;
        _renderingRoot = this;
        WorkScheduler.beginWork();
        try {
            final var earliest = supersededFallback ? pendingExpiration() : expiration();
            final var cutoff = includeExpired ? Math.max(earliest, now()) : earliest;
            final var deadline = synchronous ? Double.POSITIVE_INFINITY : now() + RENDER_BUDGET_MS;
            if (null != _renderUndo
                    && (pendingExpiration() < _activeExpiration
                            || _activeExpiration < cutoff && pendingExpiration() <= cutoff
                            || supersededFallback)) {
                abandonRender(!supersededFallback);
            }
            if (null == _renderUndo && !synchronous && scheduler.shouldYield(deadline)) {
                scheduleSlice();
                return;
            }
            if (!fallbackReady && null != timing) {
                timing.startRender();
            }
            if (_restartRender) {
                restartConcurrentRender();
                renderActiveNode();
            } else if (null == _renderUndo) {
                beginConcurrentRender(cutoff);
                if (!synchronous && null != _nextStep && scheduler.shouldYield(deadline)) {
                    if (null != timing) {
                        timing.finishRender(false, null);
                    }
                    scheduleSlice();
                    return;
                }
            }
            if (!_preparedCommit && !advanceRender(deadline)) {
                if (null != timing) {
                    timing.finishRender(false, null);
                }
                scheduleSlice();
                return;
            }
            _preparedCommit = true;
            if (!synchronous && !fallbackReady && scheduler.shouldYield(deadline)) {
                if (null != timing) {
                    timing.finishRender(false, null);
                }
                scheduleSlice();
                return;
            }
            if (null != timing) {
                timing.finishRender(true, _interrupted ? "A top-level update interrupted the previous render" : null);
            }
            _interrupted = false;
            if (OFFSCREEN_EXPIRATION_MS == _activeExpiration && _activeExpiration == pendingExpiration()) {
                abandonRender(false);
                scheduleSlice();
                return;
            }
            if (_renderErrored || null != _renderFailure) {
                final var hasLowerPriorityWork = !_work.isEmpty();
                if (hasLowerPriorityWork || !synchronous) {
                    if (null != timing) {
                        timing.startRender();
                    }
                    retryConcurrentRender(hasLowerPriorityWork);
                    if (null != timing) {
                        timing.finishRender(true, null);
                    }
                    completeConcurrentRender(true);
                    return;
                }
            }
            completeConcurrentRender(synchronous || fallbackReady);
        } finally {
            if (!_work.isEmpty() && 0 < pendingExpiration()) {
                scheduleSlice();
            } else if (0 == _scheduled) {
                WorkScheduler.SCHEDULED.remove(this);
                if (null == _renderUndo && _work.isEmpty()) {
                    endWait(false);
                }
            }
            WorkScheduler.endWork();
            _renderingRoot = previousRoot;
            WorkScheduler.flush();
        }
    }

    private boolean advanceRender(double deadline) {
        for (var step = _nextStep; null != step; step = _nextStep) {
            _nextStep = null;
            step.run();
            if (_restartRender) {
                if (deadline != Double.POSITIVE_INFINITY) {
                    return false;
                }
                restartConcurrentRender();
                renderActiveNode();
            } else if (null != _nextStep && deadline != Double.POSITIVE_INFINITY && scheduler.shouldYield(deadline)) {
                return false;
            }
        }
        return true;
    }

    private void restartConcurrentRender() {
        if (null != timing) {
            timing.abandonRender();
        }
        _nextStep = null;
        _preparedCommit = false;
        rollback(Objects.requireNonNull(_renderUndo), 0);
        clearEffects();
        _fallbackDeadline = 0;
    }

    private void retryConcurrentRender(boolean includeLowerPriorityWork) {
        restartConcurrentRender();
        if (includeLowerPriorityWork) {
            final var cutoff = pendingExpiration();
            requeueActiveWork();
            beginConcurrentRender(cutoff);
        } else {
            renderActiveNode();
        }
        advanceRender(Double.POSITIVE_INFINITY);
    }

    private void requeueActiveWork() {
        _work.addAll(0, _activeWork);
        _activeWork = List.of();
        if (!_heldCallbacks.isEmpty()) {
            _callbacks.addAll(0, _heldCallbacks);
            _heldCallbacks = List.of();
        }
    }

    private void abandonRender(boolean interrupted) {
        _interrupted = interrupted;
        restartConcurrentRender();
        requeueActiveWork();
        _renderUndo = null;
        _activeExpiration = Double.POSITIVE_INFINITY;
    }

    private void completeConcurrentRender(boolean synchronous) {
        if (0 < pendingExpiration()) {
            WorkScheduler.SYNCHRONOUS.remove(this);
        }
        if (_work.stream().noneMatch(work -> work.urgent && 0 < work.expiration)) {
            WorkScheduler.INTERACTIVE.remove(this);
        }
        final var delay = _fallbackDeadline - now();
        if (!synchronous && null == _renderFailure && 0 < delay) {
            _fallbackTimer = scheduler.schedule(() -> runSlice(false, true, false), (int) Math.ceil(delay));
            return;
        }
        _renderUndo = null;
        _preparedCommit = false;
        _committedNode = _activeNode;
        _committedSequence = _activeSequence;
        try {
            effects.commit(_activeCallbacks);
        } finally {
            _activeProfilerInteractions = null;
            _activeCallbacks = List.of();
            _heldCallbacks = List.of();
            _activeUpdates = List.of();
            _activeWork = List.of();
            _activeExpiration = Double.POSITIVE_INFINITY;
            _activeNode = null;
            _activeUrgent = false;
            clearEffects();
        }
    }

    private void beginConcurrentRender(double cutoff) {
        _activeExpiration = cutoff;
        _activeUrgent = false;
        _activeNode = _committedNode;
        _activeSequence = _committedSequence;
        _renderStarted = now();
        _fallbackDeadline = 0;
        if (!_interrupted) {
            _activeProfilerInteractions = null;
        }
        final var work = new ArrayList<PendingWork>();
        final var actions = new ArrayList<Runnable>();
        _heldCallbacks = List.copyOf(_callbacks);
        final var callbacks = new ArrayList<Task>();
        _callbacks.clear();
        for (final var iterator = _work.iterator(); iterator.hasNext(); ) {
            final var update = iterator.next();
            if (update.expiration <= cutoff) {
                work.add(update);
                iterator.remove();
                _activeProfilerInteractions =
                        mergeProfilerInteractions(_activeProfilerInteractions, update.interactions);
                _activeUrgent |= update.urgent;
                if (null != update.update) {
                    actions.add(update.update);
                } else if (update.sequence > _activeSequence) {
                    _activeNode = update.children;
                    _activeSequence = update.sequence;
                }
                if (null != update.callback) {
                    callbacks.add(update.callback);
                }
            }
        }
        callbacks.addAll(_activeUrgent ? callbacks.size() : 0, _heldCallbacks);
        _activeWork = work;
        _activeUpdates = actions;
        _activeCallbacks = callbacks;
        renderActiveNode();
    }

    private void renderActiveNode() {
        _renderUndo = new ArrayList<>();
        _renderUndo.add(fiber.checkpoint());
        _activeUpdates.forEach(Runnable::run);
        startRender(_activeNode);
    }

    void remove(Task unregister) {
        node = null;
        if (WorkScheduler.isWorking()) {
            enqueue(unregister);
        } else {
            if (_queued) {
                WorkScheduler.PENDING.remove(this);
                _queued = false;
            }
            _callbacks.add(unregister);
            runLegacy();
        }
    }

    private void commit(List<Task> callbacks) {
        WorkScheduler.beginWork();
        _activeProfilerInteractions = _pendingProfilerInteractions;
        _pendingProfilerInteractions = null;
        _renderStarted = host.profilerEnabled() ? now() : 0;
        try {
            if (null != timing) {
                timing.startRender();
            }
            startRender(node);
            if (null != timing) {
                timing.finishRender(true, null);
            }
            _committedNode = node;
            effects.commit(callbacks);
        } finally {
            _activeProfilerInteractions = null;
            clearEffects();
            WorkScheduler.endWork();
            WorkScheduler.flush();
        }
    }

    private void startRender(@Nullable ReactNode next) {
        initialize();
        _profiling = host.isProfiling();
        _commitSequence++;
        fiber._visitedCommit = _commitSequence;
        fiber.actualStartTime = _renderStarted;
        fiber._dirty = false;
        fiber.reconcileChildren(next, null, failure -> _renderFailure = failure);
    }

    private void clearEffects() {
        if (null != _renderWakeables) {
            _renderWakeables.forEach(Wakeable::endRender);
            _renderWakeables = null;
            _restartRender = false;
        }
        _deprecations = null;
        effects.clear();
        _renderFailure = null;
        _renderErrored = false;
        _resultFailure = null;
        _concurrentSuspense = false;
    }

    void observeWakeable(Object thenable) {
        if (null == _wakeables) {
            _wakeables = new WeakKeys<>();
        }
        var wakeable = _wakeables.get(thenable);
        if (null == wakeable) {
            final var pending = new Wakeable();
            final Continuation notify = ignored -> pending.resolve();
            then(thenable, notify, notify);
            _wakeables.set(thenable, pending);
            wakeable = pending;
        }
        // A synchronous callback cannot interrupt yielded work.
        if (!wakeable._settled && !wakeable._rendering) {
            if (null == _renderWakeables) {
                _renderWakeables = new ArrayList<>();
            }
            _renderWakeables.add(wakeable);
            wakeable._rendering = true;
            wakeable._root = this;
        }
    }

    void ping(Wakeable wakeable) {
        final var boundaries = wakeable._boundaries;
        if (wakeable._rendering && null != _renderUndo) {
            _restartRender = true;
            if (!boundaries.isEmpty()) {
                final var updates = new ArrayList<>(_activeUpdates);
                for (final var boundary : boundaries) {
                    updates.add(boundary::markDirty);
                }
                _activeUpdates = updates;
            }
            if (this != _renderingRoot) {
                scheduleSlice();
            }
        } else {
            for (final var boundary : boundaries) {
                final var urgent = urgentUpdate();
                update(boundary::markDirty, updateExpiration(urgent), urgent);
            }
        }
    }

    Completion synchronousCompletion() {
        return _saveResult;
    }

    @Nullable
    RenderFailure resultFailure() {
        return _resultFailure;
    }

    int mutationCount() {
        return effects.mutations.size();
    }

    void queueDeletion(Fiber child, int position) {
        effects.mutations.add(position, new Deletion(child));
    }

    void saveResult(@Nullable RenderFailure failure) {
        _resultFailure = failure;
    }

    private void initialize() {
        if (!_initialized) {
            _initialized = true;
            host.initializeRoot(container, concurrent);
        }
    }

    @Nullable
    Object firstHost() {
        return firstHost(fiber);
    }

    private static @Nullable Object firstHost(Fiber fiber) {
        if (Kind.PORTAL == fiber.kind) {
            return null;
        }
        if (null != fiber.hostInstance) {
            return fiber.hostInstance;
        }
        for (final var child : fiber.children) {
            final var host = firstHost(child);
            if (null != host) {
                return host;
            }
        }
        return null;
    }

    @Nullable
    Object publicInstance() {
        if (0 == fiber.children.length) {
            return null;
        }
        return fiber.children[0].publicInstance();
    }

    @Nullable
    ProfilerInteractions profilerInteractions() {
        return _activeProfilerInteractions;
    }
}
