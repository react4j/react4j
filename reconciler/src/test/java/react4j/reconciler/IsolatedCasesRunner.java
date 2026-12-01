package react4j.reconciler;

import jsinterop.annotations.JsType;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@JsType(namespace = "react4j.testing", name = "IsolatedCasesRunner")
public final class IsolatedCasesRunner {
    private IsolatedCasesRunner() {}

    public static int run(String mode) {
        final int[] count = {0};
        runCases("development".equals(mode), (name, platform, action) -> {
            try {
                action.run();
                count[0]++;
            } catch (Throwable error) {
                throw new AssertionError(mode + " " + name + ": " + error, error);
            }
        });
        return count[0];
    }

    static void runCases(boolean development, Runner runner) {
        for (int i = 0; i < 20; i++) {
            final int caseNumber = i;
            runner.accept("ReactFragment spec" + caseNumber, () -> IsolatedReconcilerTest.fragment(caseNumber));
        }
        for (int i = 0; i < 5; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactTopLevelFragment spec" + caseNumber,
                    () -> IsolatedReconcilerTest.topLevelFragment(caseNumber));
        }
        for (int i = 0; i < 2; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactTopLevelText spec" + caseNumber, () -> IsolatedReconcilerTest.topLevelText(1 == caseNumber));
        }
        for (int i = 0; i < 8; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ErrorBoundaryReconciliation spec" + caseNumber,
                    () -> IsolatedReconcilerTest.errorBoundary(
                            caseNumber < 4, (caseNumber % 4) >= 2, 0 == (caseNumber % 2)));
        }
        for (int i = 0; i < 4; i++) {
            final int caseNumber = i;
            runner.accept("ReactPersistent spec" + caseNumber, () -> IsolatedReconcilerTest.persistence(caseNumber));
        }
        for (int i = 0; i < 3; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactPersistentUpdatesMinimalism spec" + caseNumber,
                    () -> IsolatedReconcilerTest.minimalism(caseNumber, true));
        }
        for (int i = 0; i < 9; i++) {
            final int caseNumber = i;
            runner.accept("ReactLazy spec" + caseNumber, () -> IsolatedWrappedViewsTest.lazy(caseNumber, development));
        }
        for (int i = 0; i < 8; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactMemo " + (caseNumber < 4 ? "normal" : "lazy") + " case " + (caseNumber % 4),
                    () -> IsolatedWrappedViewsTest.memo(caseNumber >= 4, caseNumber % 4));
        }
        for (int i = 0; i < 2; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactFiberHostContext spec" + caseNumber,
                    () -> IsolatedSchedulingTest.hostContext(1 == caseNumber));
        }
        for (int i = 0; i < 4; i++) {
            final int caseNumber = i;
            runner.accept("ReactExpiration spec" + caseNumber, () -> IsolatedSchedulingTest.expiration(caseNumber));
        }
        for (int i = 0; i < 11; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactIncrementalScheduling spec" + caseNumber,
                    () -> IsolatedSchedulingTest.scheduling(caseNumber, development));
        }
        for (int i = 0; i < 3; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactIncrementalUpdatesMinimalism spec" + caseNumber,
                    () -> IsolatedReconcilerTest.minimalism(caseNumber, false));
        }
        for (int i = 0; i < 12; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactIncrementalUpdates spec" + caseNumber,
                    () -> IsolatedUpdateQueueTest.updates(caseNumber, development));
        }
        for (int i = 0; i < 4; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactSuspensePlaceholder spec" + caseNumber,
                    () -> IsolatedSuspenseTest.placeholder(caseNumber >= 2, caseNumber % 2 == 0));
        }
        for (int i = 0; i < 10; i++) {
            final int caseNumber = i;
            runner.accept("ReactSuspense spec" + caseNumber, () -> IsolatedSuspenseTest.suspense(caseNumber));
        }
        runner.accept(
                "Concurrent Suspense rolls back primary mutations", IsolatedSuspenseTest::rollbackPrimaryMutations);
        runner.accept(
                "ReactIncrementalReflection deferred mount", () -> IsolatedReflectionTest.deferredMount(development));
        runner.accept(
                "ReactIncrementalReflection deferred unmount",
                () -> IsolatedReflectionTest.deferredUnmount(development));
        runner.accept(
                "ReactIncrementalReflection committed host",
                () -> IsolatedReflectionTest.findCommittedHost(development));
        for (int i = 0; i < 4; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactIncrementalErrorLogging spec" + caseNumber,
                    () -> IsolatedErrorLoggingTest.errors(caseNumber, development));
        }
        runner.accept("ReactIncrementalErrorReplay host failure", () -> IsolatedErrorLoggingTest.replay(true));
        runner.accept("ReactIncrementalErrorReplay successful retry", () -> IsolatedErrorLoggingTest.replay(false));
        runner.accept("ReactSuspenseWithNoopRenderer spec0", () -> IsolatedSuspenseTest.noop(0));
        runner.accept("ReactSuspenseWithNoopRenderer spec1", () -> IsolatedSuspenseTest.noop(1));
        runner.accept("ReactSuspenseWithNoopRenderer spec2", () -> IsolatedSuspenseTest.noop(2));
        runner.accept("ReactSuspenseWithNoopRenderer spec8", () -> IsolatedSuspenseTest.noop(8));
        runner.accept("ReactSuspenseWithNoopRenderer spec13", () -> IsolatedSuspenseTest.noop(13));
        runner.accept("ReactSuspenseWithNoopRenderer spec14", () -> IsolatedSuspenseTest.noop(14));
        runner.accept("ReactSuspenseWithNoopRenderer spec15", () -> IsolatedSuspenseTest.noop(15));
        runner.accept("ReactSuspenseWithNoopRenderer spec16", () -> IsolatedSuspenseTest.noop(16));
        for (int i = 0; i < 4; i++) {
            final int caseNumber = i;
            runner.accept("ReactIncrementalTriangle spec" + caseNumber, () -> IsolatedTriangleTest.cases(caseNumber));
        }
        for (int i = 0; i <= 22; i++) {
            final int caseNumber = i;
            if (caseNumber <= 13 || caseNumber >= 16) {
                runner.accept(
                        "ReactIncrementalSideEffects spec" + caseNumber,
                        () -> IsolatedSideEffectsTest.cases(caseNumber, development));
            }
        }
        for (int i = 0; i <= 49; i++) {
            final int caseNumber = i;
            if (caseNumber <= 6
                    || (caseNumber >= 14 && caseNumber <= 21)
                    || 27 == caseNumber
                    || 28 == caseNumber
                    || 31 == caseNumber
                    || 32 == caseNumber
                    || caseNumber >= 47) {
                runner.accept("ReactIncremental spec" + caseNumber, () -> IsolatedIncrementalTest.cases(caseNumber));
            }
        }
        for (int i = 33; i <= 46; i++) {
            final int caseNumber = i;
            if (42 != caseNumber) {
                runner.accept(
                        "ReactIncremental legacy context spec" + caseNumber,
                        () -> IsolatedLegacyContextTest.cases(caseNumber, development));
            }
        }
        for (int i = 0; i < 45; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactNewContext spec" + caseNumber,
                    () -> IsolatedContextTest.cases(caseNumber % 15, caseNumber / 15));
        }
        for (int i = 45; i <= 56; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactNewContext spec" + caseNumber, () -> IsolatedContextTest.additional(caseNumber, development));
        }
        runner.browserOnly(
                "ReactNewContext spec57",
                "JavaScript Context.Consumer.Consumer accessor",
                () -> IsolatedContextTest.additional(57, development));
        runner.browserOnly(
                "ReactNewContext spec58",
                "JavaScript Context.Consumer.Provider accessor",
                () -> IsolatedContextTest.additional(58, development));
        runner.accept("ReactProfiler DevTools automatic profiling", () -> IsolatedProfilerDevToolsTest.autoProfile());
        runner.accept(
                "ReactProfiler DevTools recovery timing", () -> IsolatedProfilerDevToolsTest.recoverTimingAfterError());
        runner.accept(
                "ReactProfiler DevTools committed interactions",
                () -> IsolatedProfilerDevToolsTest.committedInteractions());
        runner.accept(
                "ReactProfiler interleaved automatic root profiling",
                () -> IsolatedProfilerDevToolsTest.interleavedRootTiming());
        for (int i = 0; i < 5; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactChildReconciler spec" + caseNumber,
                    () -> IsolatedChildDiagnosticsTest.childReconciler(caseNumber, development));
        }
        for (int i = 0; i < 3; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactChildren spec" + (29 + caseNumber),
                    () -> IsolatedChildDiagnosticsTest.arrayKeys(caseNumber, development));
        }
        for (int i = 0; i < 15; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactElementValidator key case " + caseNumber,
                    () -> IsolatedChildDiagnosticsTest.elementKeys(caseNumber, development));
        }
        runner.accept(
                "ReactElementValidator fragment props",
                () -> IsolatedChildDiagnosticsTest.fragmentAttributes(false, development));
        runner.accept(
                "ReactJSXElementValidator fragment refs",
                () -> IsolatedChildDiagnosticsTest.fragmentAttributes(true, development));
        runner.accept(
                "ReactElementValidator invalid types", () -> IsolatedChildDiagnosticsTest.invalidTypes(development));
        runner.accept("ReactElementValidator numeric children", () -> IsolatedChildDiagnosticsTest.numericChildren());
        runner.accept(
                "ReactElementClone foreign owner stack",
                () -> IsolatedChildDiagnosticsTest.clonedPropStack(development));
        runner.accept("ReactART mount and refs", () -> IsolatedOtherHostTest.artLifecycle(false));
        runner.accept("ReactART update refs", () -> IsolatedOtherHostTest.artLifecycle(true));
        runner.accept("ReactART renderer context isolation", () -> IsolatedOtherHostTest.artContext());
        runner.accept("ReactNative shared keyed ordering", () -> IsolatedOtherHostTest.reorder(false));
        runner.accept("ReactFabric shared persistent ordering", () -> IsolatedOtherHostTest.reorder(true));
        runner.accept("ReactFabric persistent property snapshots", () -> IsolatedOtherHostTest.persistentProps());
        runner.accept("ReactNative shared error stack", () -> IsolatedOtherHostTest.sharedErrorStack(development));
        runner.accept("ReactFabric shared commit order", () -> IsolatedOtherHostTest.persistentCommit());
        runner.accept("ReactNative empty state callback", () -> IsolatedOtherHostTest.emptyStateCallback(false));
        runner.accept("ReactFabric empty state callback", () -> IsolatedOtherHostTest.emptyStateCallback(true));
        runner.browserOnly(
                "ReactSymbols unique record markers",
                "JavaScript Symbol registry and record fields",
                IsolatedChildDiagnosticsTest::symbolUniqueness);
        runner.accept("ReactErrorLoggingRecovery console failure", () -> IsolatedErrorLoggingTest.consoleRecovery());
        runner.accept(
                "ReactElement captures its creating component instance", () -> IsolatedSideEffectsTest.elementOwner());
        runner.accept(
                "Child reconciliation preserves adjacent deletion order",
                IsolatedSideEffectsTest::adjacentDeletionOrder);
        runner.accept(
                "ReactCreateRef rejects invalid ref objects in development",
                () -> IsolatedSideEffectsTest.invalidRefObjects(development));
        runner.accept("ReactTestRenderer basic host output", () -> IsolatedTestRendererTest.basicOutput());
        runner.accept("ReactTestRenderer update on mount", () -> IsolatedTestRendererTest.updatingOnMount());
        runner.accept("ReactTestRenderer mounted class instance", () -> IsolatedTestRendererTest.classInstance());
        runner.accept("ReactTestRenderer host and keyed updates", () -> IsolatedTestRendererTest.hostUpdates());
        runner.accept("ReactTestRenderer complete lifecycle", () -> IsolatedTestRendererTest.lifecycle());
        runner.accept("ReactTestRenderer error boundary recovery", () -> IsolatedTestRendererTest.errorBoundary());
        runner.accept(
                "ReactTestRenderer text and root fragments", () -> IsolatedTestRendererTest.textAndRootFragments());
        for (int number = 17; number <= 29; number++) {
            final int caseNumber = number;
            if (23 != caseNumber && 25 != caseNumber && 26 != caseNumber) {
                runner.accept(
                        "ReactTestRenderer tree spec" + caseNumber,
                        () -> IsolatedTestRendererTest.treeSnapshots(caseNumber));
            }
        }
        runner.accept(
                "ReactTestRenderer function ref warning", () -> IsolatedTestRendererTest.functionRef(development));
        runner.accept(
                "ReactTestRendererTraversal transparent nodes", () -> IsolatedTestRendererTest.transparentNodes());
        runner.accept("ReactTestRendererTraversal special roots", () -> IsolatedTestRendererTest.specialRoots());
        runner.accept(
                "ReactTestRendererAsync scheduled host updates", () -> IsolatedTestRendererTest.flushPlainUpdates());
        runner.accept("ReactTestRendererAsync ordered yields", () -> IsolatedTestRendererTest.flushYields(false));
        runner.accept("ReactTestRendererAsync partial sibling work", () -> IsolatedTestRendererTest.flushYields(true));
        runner.accept("ReactTestRendererAsync urgent interruption", () -> IsolatedTestRendererTest.interruptedUpdate());
        runner.accept("ReactTestRendererAsync render errors", () -> IsolatedTestRendererTest.flushErrors());
        runner.accept(
                "ReactTestRenderer foreign portal container",
                () -> IsolatedProfilerDevToolsTest.foreignPortal(!development));
        runner.accept("ReactTestRenderer default host refs", () -> IsolatedProfilerDevToolsTest.nativeRefDefault());
        runner.accept("ReactTestRenderer host mocks", () -> IsolatedProfilerDevToolsTest.nodeMocks());
        runner.accept(
                "ReactTestRenderer mocked root instance", () -> IsolatedProfilerDevToolsTest.mockedRootInstance());
        runner.accept(
                "ReactTestRenderer mocked updates and unmount",
                () -> IsolatedProfilerDevToolsTest.mockedUpdatesAndUnmount());
        runner.accept(
                "ReactTestRenderer independent context",
                () -> IsolatedProfilerDevToolsTest.secondaryContext(!development));
        for (int i = 0; i <= 37; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactIncrementalErrorHandling spec" + caseNumber,
                    () -> IsolatedErrorHandlingTest.cases(caseNumber, development));
        }
        for (int i = 3; i <= 27; i++) {
            final int caseNumber = i;
            if (8 != caseNumber && (caseNumber < 13 || caseNumber > 16)) {
                runner.accept(
                        "ReactSuspenseWithNoopRenderer spec" + caseNumber,
                        () -> IsolatedSuspenseVariantsTest.cases(caseNumber));
            }
        }
        for (int i = 0; i < 20; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactIncrementalPerf spec" + caseNumber, () -> IsolatedTimingTest.cases(caseNumber, development));
        }
        for (int i = 0; i < 6; i++) {
            final int caseNumber = i;
            runner.accept(
                    "forwardRef protected spec" + caseNumber, () -> IsolatedForwardRefTest.protectedCases(caseNumber));
        }
        for (int i = 0; i < 15; i++) {
            final int caseNumber = i;
            if (caseNumber < 4 || caseNumber >= 11) {
                runner.accept(
                        "forwardRef public spec" + caseNumber,
                        () -> IsolatedForwardRefTest.publicCases(caseNumber, development));
            }
        }
        runner.accept(
                "ReactStrictMode replacing strict with fragment",
                () -> IsolatedStrictClassTest.reconciliation(true, false));
        runner.accept(
                "ReactStrictMode replacing fragment with strict",
                () -> IsolatedStrictClassTest.reconciliation(false, true));
        runner.accept("ReactStrictMode keeping strict", () -> IsolatedStrictClassTest.reconciliation(true, true));
        runner.accept(
                "Deprecated class lifecycle warnings", () -> IsolatedStrictClassTest.deprecationWarnings(development));
        runner.accept("ReactStrictMode subtree warnings", () -> IsolatedStrictClassTest.subtreeWarnings(development));
        runner.accept(
                "ReactStrictMode string ref warnings", () -> IsolatedStrictClassTest.stringRefWarnings(development));
        for (int i = 0; i < 3; i++) {
            final int caseNumber = i;
            runner.accept(
                    "ReactStrictMode precommit phases " + caseNumber,
                    () -> IsolatedStrictClassTest.phases(0 != caseNumber, 2 != caseNumber, development));
            runner.accept(
                    "ReactStrictMode functional state update " + caseNumber,
                    () -> IsolatedStrictClassTest.stateUpdater(0 != caseNumber, 2 != caseNumber, development));
        }
    }

    @FunctionalInterface
    interface Runner {
        void accept(String name, @Nullable String browserFeature, Reconciler.Task action);

        default void accept(String name, Reconciler.Task action) {
            accept(name, null, action);
        }

        default void browserOnly(String name, String browserFeature, Reconciler.Task action) {
            accept(name, browserFeature, action);
        }
    }
}
