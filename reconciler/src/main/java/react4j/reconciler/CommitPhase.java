package react4j.reconciler;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;
import react4j.internal.OnComponentDidCatch;
import react4j.reconciler.Reconciler.RenderFailure;
import react4j.reconciler.Reconciler.Task;

/** Owns the ordered snapshot, host mutation, and lifecycle passes for one root. */
final class CommitPhase {
    private final RootWorkLoop root;
    final List<Effect> layout = new ArrayList<>();
    final List<CommitEffect> mutations = new ArrayList<>();
    final List<Effect> snapshots = new ArrayList<>();
    private final List<CommitFailure> failures = new ArrayList<>();

    CommitPhase(RootWorkLoop root) {
        this.root = root;
    }

    void queueDeletions(int position, Fiber[] children, int start) {
        if (start == children.length) {
            return;
        }
        final List<CommitEffect> deletions =
                position == mutations.size() ? mutations : new ArrayList<>(children.length - start);
        for (int i = start; i < children.length; i++) {
            deletions.add(new Deletion(children[i]));
        }
        if (mutations != deletions) {
            mutations.addAll(position, deletions);
        }
    }

    void queueDeletions(int position, Collection<Fiber> children) {
        if (children.isEmpty()) {
            return;
        }
        final List<CommitEffect> deletions =
                position == mutations.size() ? mutations : new ArrayList<>(children.size());
        for (final var child : children) {
            deletions.add(new Deletion(child));
        }
        if (mutations != deletions) {
            mutations.addAll(position, deletions);
        }
    }

    void clear() {
        layout.clear();
        mutations.clear();
        snapshots.clear();
        failures.clear();
    }

    void commit(List<Task> callbacks) {
        WorkScheduler.beginCommit(root);
        Reconciler._committing = true;
        root._profilerCommitTime = root.host.profilerEnabled() ? root.now() : 0;
        final var pendingWarnings = root._warnings;
        root._warnings = null;
        final var deprecations = root._deprecations;
        root._deprecations = null;
        try {
            if (Reconciler.DEVELOPMENT && null != deprecations) {
                deprecations.flush();
            }
            if (Reconciler.DEVELOPMENT && null != pendingWarnings) {
                pendingWarnings.forEach((component, warnings) -> warnings.flush(RenderFailure.stackFrom(component)));
            }
            final var failure = root._renderFailure;
            if (null != failure) {
                throw failure;
            }
            final var effectCount = null == root.timing ? null : countTimedEffects(callbacks);
            if (null != root.timing) {
                root.timing.startCommit();
            }
            try {
                final var commitState = root.host.prepareCommit(root.container);
                try {
                    commitPass(
                            "Committing Snapshot Effects",
                            null == effectCount ? 0 : effectCount.snapshots(),
                            () -> runEffects(snapshots));
                    commitPass("Committing Host Effects", null == effectCount ? 0 : effectCount.host(), () -> {
                        runEffects(mutations);
                        if (null != root.persistence) {
                            root.fiber.publishPersistentChildren();
                        }
                    });
                } finally {
                    root.host.resetAfterCommit(commitState);
                }
                root.host.onHostTreeCommitted(root.handle);
                root.fiber.updateDurations(0);
                commitPass("Calling Lifecycle Methods", null == effectCount ? 0 : effectCount.lifecycle(), () -> {
                    runEffects(layout);
                    root.host.onCommitRoot(root.handle);
                    if (!callbacks.isEmpty()) {
                        if (root._heldFallbacks.isEmpty()) {
                            runEffect(root.fiber, () -> callbacks.forEach(Task::run));
                        } else {
                            root._callbacks.addAll(0, callbacks);
                        }
                    }
                    deliverCommitFailures();
                });
            } finally {
                if (null != root.timing) {
                    root.timing.finishCommit();
                }
            }
        } catch (RenderFailure failure) {
            commitFailedRender(failure);
            throw Reconciler.unchecked(failure.error);
        } finally {
            Reconciler._committing = false;
        }
    }

    private void commitFailedRender(RenderFailure failure) {
        if (null != root.timing) {
            root.timing.startCommit();
        }
        try {
            commitPass("Committing Snapshot Effects", 0, () -> {});
            commitPass("Committing Host Effects", 1, () -> {
                root.node = null;
                root._committedNode = null;
                root.fiber.disposeChildren();
                if (null != root.persistence) {
                    root.fiber.publishPersistentChildren();
                }
                for (final var mutation : mutations) {
                    if (mutation instanceof Deletion deletion) {
                        deletion.fiber().dispose();
                    }
                }
            });
            commitPass("Calling Lifecycle Methods", 1, () -> {
                failure.logUnhandled();
                for (final var disposal : failures) {
                    if (failure.error != disposal.failure.error) {
                        disposal.failure.logUnhandled();
                        failure.error.addSuppressed(disposal.failure.error);
                    }
                }
                root.host.onHostTreeCommitted(root.handle);
                root.host.onCommitRoot(root.handle);
            });
        } finally {
            if (null != root.timing) {
                root.timing.finishCommit();
            }
        }
    }

    private void commitPass(String name, int count, Task action) {
        if (null == root.timing) {
            action.run();
        } else {
            root.timing.startCommitPass(name);
            try {
                action.run();
            } finally {
                root.timing.finishCommitPass(name, count);
            }
        }
    }

    private TimedEffects countTimedEffects(List<Task> callbacks) {
        final var layoutFibers = new HashSet<Fiber>();
        for (final var effect : snapshots) {
            layoutFibers.add(effect.fiber());
        }
        final var snapshotCount = layoutFibers.size();
        for (final var effect : layout) {
            layoutFibers.add(effect.fiber());
        }
        if (!callbacks.isEmpty()) {
            layoutFibers.add(root.fiber);
        }
        final var hostChanges = new HashSet<Fiber>();
        for (final var mutation : mutations) {
            if (mutation instanceof HostUpdate || mutation instanceof TextUpdate) {
                layoutFibers.add(mutation.fiber());
            } else if (mutation instanceof Placement
                    || mutation instanceof Deletion && mutation.fiber()._createdCommit != root._commitSequence) {
                hostChanges.add(mutation.fiber());
            }
        }
        hostChanges.addAll(layoutFibers);
        return new TimedEffects(snapshotCount, hostChanges.size(), layoutFibers.size());
    }

    private record TimedEffects(int snapshots, int host, int lifecycle) {}

    private void runEffects(List<? extends CommitEffect> effects) {
        for (int i = 0; i < effects.size(); i++) {
            final var effect = effects.get(i);
            final var source = effect.fiber();
            if (source.alive) {
                try {
                    effect.apply();
                } catch (Throwable error) {
                    captureCommitFailure(source, error);
                }
            }
        }
    }

    void runEffect(Fiber source, Task task) {
        try {
            task.run();
        } catch (Throwable error) {
            captureCommitFailure(source, error);
        }
    }

    private void captureCommitFailure(Fiber source, Throwable error) {
        var boundary = source.parent;
        while (null != boundary
                && null == boundary.errorHandler()
                && (!(boundary.view instanceof OnComponentDidCatch)
                        || Reconciler.FAILED_LEGACY_BOUNDARIES.contains(boundary))) {
            boundary = boundary.parent;
        }
        failures.add(new CommitFailure(new RenderFailure(source, error), boundary));
    }

    private void deliverCommitFailures() {
        Throwable unhandled = null;
        for (int i = 0; i < failures.size(); i++) {
            final var next = failures.get(i);
            final var boundary = next.boundary;
            if (null == boundary) {
                if (null == unhandled) {
                    unhandled = next.failure.error;
                    root.node = null;
                    root._committedNode = null;
                    root.fiber.disposeChildren();
                }
                next.failure.logUnhandled();
            } else if (boundary.alive && null != boundary.view) {
                final var instance = boundary.view;
                runEffect(boundary, () -> {
                    final var pending = new ArrayList<RenderFailure>();
                    if (null != boundary._commitErrors) {
                        pending.addAll(boundary._commitErrors);
                    }
                    pending.add(next.failure);
                    boundary._commitErrors = pending;
                    instance.forceUpdate();
                });
            }
        }
        if (null != unhandled) {
            if (null != root.persistence) {
                root.fiber.publishPersistentChildren();
            }
            root.host.onHostTreeCommitted(root.handle);
            root.host.onCommitRoot(root.handle);
            throw Reconciler.unchecked(unhandled);
        }
    }

    interface CommitEffect {
        Fiber fiber();

        void apply();
    }

    record Effect(Fiber fiber, Task task) implements CommitEffect {
        @Override
        public void apply() {
            task.run();
        }
    }

    record HostAttach(Fiber fiber, Object container) implements CommitEffect {
        @Override
        public void apply() {
            fiber.root.host.attachElement(fiber._hostState, container, fiber.root.container, fiber.hostParent());
        }
    }

    record Placement(Fiber fiber) implements CommitEffect {
        @Override
        public void apply() {
            fiber.place();
        }
    }

    record TextUpdate(Fiber fiber, Object instance, String text) implements CommitEffect {
        @Override
        public void apply() {
            fiber.root.host.setText(instance, text);
        }
    }

    record Deletion(Fiber fiber) implements CommitEffect {
        @Override
        public void apply() {
            fiber.dispose();
        }
    }

    record HostUpdate(Fiber fiber, ReconcilerHost.@Nullable HostPlan<Object> update, boolean detach, boolean place)
            implements CommitEffect {
        @Override
        public void apply() {
            final var instance = Objects.requireNonNull(fiber.hostInstance);
            fiber.resetContent(instance);
            if (detach) {
                fiber.detachRef();
            }
            if (place) {
                fiber.place();
            }
            if (null != update) {
                fiber.root.host.updateElement(instance, fiber._hostState, update);
            }
        }
    }

    private record CommitFailure(
            RenderFailure failure, @Nullable Fiber boundary) {}
}
