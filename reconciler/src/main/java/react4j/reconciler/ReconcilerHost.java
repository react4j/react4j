package react4j.reconciler;

import java.util.List;
import org.jspecify.annotations.Nullable;
import react4j.ReactElement;

/**
 * Platform operations for the shared reconciler. Rendering can yield or restart. A host can
 * initialize detached instances during render, but changes to the visible tree belong in commit.
 *
 * @param <N> host node, including text nodes and containers
 * @param <E> host element
 * @param <S> mounted element state
 * @param <C> child host context
 * @param <P> render plan, including any commit update
 * @param <K> state captured before commit and restored afterward
 */
public interface ReconcilerHost<
        N,
        E extends N,
        S extends @Nullable Object,
        C extends @Nullable Object,
        P extends ReconcilerHost.HostPlan<C>,
        K extends @Nullable Object> {
    interface HostFiber<N, E extends N, C extends @Nullable Object> {
        /** React element type, or container for a root or portal. */
        Object type();

        /** Nearest ancestor host element, root, or portal. */
        @Nullable
        HostFiber<N, E, C> parentHost();

        /** Container associated with this fiber, including a portal when applicable. */
        N hostContainer();

        boolean isHostElement();

        /** Mounted element, if this fiber represents one. */
        @Nullable
        E hostElement();

        @Nullable
        C childHostContext();

        String hostStack();

        String hostOwnerName(ReactElement element);
    }

    /** Builds new host snapshots while keeping previously published trees readable. */
    interface Persistence<N, E extends N> {
        boolean childrenMatch(N parent, List<N> children);

        E cloneElement(E instance, ReactElement element, List<N> children, boolean keepChildren);

        N cloneHidden(N instance, @Nullable ReactElement element);

        void replaceChildren(N container, List<N> children);
    }

    default @Nullable Persistence<N, E> persistence() {
        return null;
    }

    /** A render-time decision about child traversal and the host work needed at commit. */
    interface HostPlan<C extends @Nullable Object> {
        boolean reconcileChildren();

        boolean resetContent();

        @Nullable
        C childContext();

        boolean hasUpdate();

        boolean needsMountEffect();
    }

    P planHost(HostFiber<N, E, C> fiber, ReactElement element, @Nullable ReactElement previous, boolean mounting);

    E createElement(HostFiber<N, E, C> fiber, N container, ReactElement element, P plan);

    /** Called after the reconciler assembles the new instance's children. The returned state belongs to the host. */
    S initializeElement(E instance, ReactElement element, P plan);

    void updateElement(E instance, S state, P plan);

    N createText(HostFiber<N, E, C> fiber, N container, String text);

    boolean textMatches(N instance, String text);

    void setText(N instance, String text);

    default void setTextHidden(N instance, String text, boolean hidden) {
        setText(instance, hidden ? "" : text);
    }

    void insert(N parent, N instance, @Nullable N anchor);

    void remove(N parent, N instance);

    void resetContent(E instance);

    void setHidden(E instance, ReactElement element, boolean hidden);

    default N mountParent(N container) {
        return container;
    }

    default Object createPortalState(N container) {
        return container;
    }

    default @Nullable N containerAnchor(N container) {
        return null;
    }

    default void onPortalPlacement(N boundary, N parent) {}

    default void attachElement(S state, N container, N rootContainer, @Nullable S parentState) {}

    default void clearElement(E instance) {}

    default void commitMount(E instance) {}

    default void initializeRoot(N container, boolean concurrent) {}

    default @Nullable Object publicHostInstance(E instance) {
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
    default @Nullable K prepareCommit(N container) {
        return null;
    }

    default void resetAfterCommit(@Nullable K state) {}

    default void onHostTreeCommitted(Reconciler.Root root) {}

    default void onCommitRoot(Reconciler.Root root) {}

    default void onCommitUnmount(HostFiber<?, ?, ?> fiber) {}
}
