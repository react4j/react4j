package react4j.reconciler;

import org.jspecify.annotations.Nullable;
import react4j.ReactElement;

/**
 * Platform operations for the shared reconciler. Rendering can yield or restart. A host can
 * initialize detached instances during render, but changes to the visible tree belong in commit.
 */
public interface ReconcilerHost {
    interface HostFiber {
        /** React element type, or container for a root or portal. */
        Object type();

        /** Nearest ancestor host element, root, or portal. */
        @Nullable
        HostFiber parentHost();

        boolean isHostElement();

        @Nullable
        Object hostInstance();

        @Nullable
        Object childHostContext();

        String hostStack();

        String hostOwnerName(ReactElement element);
    }

    /** Builds new host snapshots while keeping previously published trees readable. */
    interface Persistence {
        boolean childrenMatch(Object parent, Object[] children);

        Object cloneElement(Object instance, ReactElement element, Object[] children, boolean keepChildren);

        Object cloneHidden(Object instance, @Nullable ReactElement element);

        void replaceChildren(Object container, Object[] children);
    }

    default @Nullable Persistence persistence() {
        return null;
    }

    /** A render-time decision about child traversal and the host work needed at commit. */
    interface HostPlan {
        boolean reconcileChildren();

        boolean resetContent();

        @Nullable
        Object childContext();

        @Nullable
        Object update();

        boolean needsMountEffect();
    }

    HostPlan planHost(HostFiber fiber, ReactElement element, @Nullable ReactElement previous, boolean mounting);

    Object createElement(HostFiber fiber, Object container, ReactElement element, HostPlan plan);

    /** Called after the reconciler assembles the new instance's children. The returned state belongs to the host. */
    @Nullable
    Object initializeElement(Object instance, ReactElement element, HostPlan plan);

    void updateElement(Object instance, @Nullable Object state, Object update);

    Object createText(HostFiber fiber, Object container, String text);

    boolean textMatches(Object instance, String text);

    void setText(Object instance, String text);

    default void setTextHidden(Object instance, String text, boolean hidden) {
        setText(instance, hidden ? "" : text);
    }

    void insert(Object parent, Object instance, @Nullable Object anchor);

    void remove(Object parent, Object instance);

    void resetContent(Object instance);

    void setHidden(Object instance, ReactElement element, boolean hidden);

    default Object mountParent(Object container) {
        return container;
    }

    default Object createPortalState(Object container) {
        return container;
    }

    default @Nullable Object containerAnchor(Object container) {
        return null;
    }

    default void onPortalPlacement(Object boundary, Object parent) {}

    default void attachElement(
            @Nullable Object state, Object container, Object rootContainer, @Nullable Object parentState) {}

    default void clearElement(Object instance) {}

    default void commitMount(Object instance) {}

    default void initializeRoot(Object container, boolean concurrent) {}

    default @Nullable Object publicHostInstance(Object instance) {
        return instance;
    }

    default boolean isPrimaryRenderer() {
        return true;
    }

    default boolean strictReplay() {
        return "development".equals(System.getProperty("react4j.environment"));
    }

    default boolean replayOutsideStrictMode() {
        return false;
    }

    default boolean warnDeprecatedLifecycles() {
        return false;
    }

    default boolean replayFailedRender() {
        return true;
    }

    default boolean isProfiling() {
        return false;
    }

    default boolean profilerEnabled() {
        return "development".equals(System.getProperty("react4j.environment"));
    }

    default Reconciler.@Nullable ProfilerInteractions profilerInteractions() {
        return null;
    }

    interface TimingReporter {
        void mark(String name);

        void measure(String name, String mark);

        void clearMarks(String name);

        void clearMeasures(String name);
    }

    default @Nullable TimingReporter timingReporter() {
        return null;
    }

    default boolean userTimingEnabled() {
        return false;
    }

    default boolean deferHiddenChildren(ReactElement element) {
        return false;
    }

    /**
     * Captures host state before snapshots and mutations. Once this returns, the reconciler calls
     * {@link #resetAfterCommit} in a finally block before running layout effects. The DOM host uses
     * the pair to preserve focus and pause event delivery while it mutates the tree.
     */
    default @Nullable Object prepareCommit(Object container) {
        return null;
    }

    default void resetAfterCommit(@Nullable Object state) {}

    default void onHostTreeCommitted(Reconciler.Root root) {}

    default void onCommitRoot(Reconciler.Root root) {}

    default void onCommitUnmount(HostFiber fiber) {}
}
