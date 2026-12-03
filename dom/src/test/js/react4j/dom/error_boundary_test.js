goog.module('react4j.dom.ErrorBoundaryTest');
const Boundaries = goog.require('react4j.dom.ErrorBoundariesBrowserTest');
const Mode = goog.require('react4j.browser.Mode');
const testSuite = goog.require('goog.testing.testSuite');

const production = 'production' === Mode.environment;
/** @type {!Object<string, function():void>} */
const tests = {
  'testMountWithoutBoundary'() { Boundaries.mountWithoutBoundary(); },
  'testUpdateWithoutBoundary'() { Boundaries.updateWithoutBoundary(); },
  'testUnmountWithoutBoundary'() { Boundaries.unmountWithoutBoundary(); },
  'testRejectsBadRoot'() { Boundaries.rejectsBadRoot(); },
  'testFirstLayoutError'() { Boundaries.firstCommitError(false); },
  'testUnbatchedInitialMountError'() { Boundaries.unbatchedInitialMountError(); },
  'testFirstSnapshotError'() { Boundaries.firstCommitError(true); },
  'testWarnsWithoutFallbackRender'() { Boundaries.warnsWithoutFallbackRender(production); },
  'testReportsThrownError'() { Boundaries.reportsThrownError(); },
  'testLegacyIsolatedRoots'() { Boundaries.isolatedRoots(); },
  'testLegacyCaptureRender'() { Boundaries.recoverMountError(production, 'render'); },
  'testLegacyCaptureConstructor'() { Boundaries.recoverMountError(production, 'constructor'); },
  'testLegacyCaptureWillMount'() { Boundaries.recoverMountError(production, 'componentWillMount'); },
  'testLegacyCaptureContextProviderMount'() { Boundaries.captureContextProviderMount(false); },
  'testLegacyCaptureModuleProviderMount'() { Boundaries.captureContextProviderMount(true); },
  'testLegacyMountErrorMessage'() { Boundaries.mountErrorMessage(production); },
  'testLegacyUnhandledBoundary'() { Boundaries.unhandledBoundary(production); },
  'testLegacySuccessfulMount'() { Boundaries.successfulMount(); },
  'testLegacyAbortedCallbackRefs'() { Boundaries.abortedRefs(production, false); },
  'testLegacyAbortedObjectRefs'() { Boundaries.abortedRefs(production, true); },
  'testLegacyUpdateRefs'() { Boundaries.updateRefs(production); },
  'testLegacyUnmountErrorDuringUpdate'() { Boundaries.unmountErrorDuringUpdate(production, false); },
  'testLegacyNestedUnmountErrorDuringUpdate'() { Boundaries.unmountErrorDuringUpdate(production, true); },
  'testLegacyNestedUnmountBoundary'() { Boundaries.nestedUnmountBoundary(production); },
  'testLegacyRecoverFromError'() { Boundaries.repeatAndRetry(production, true); },
  'testLegacyRepeatedErrors'() { Boundaries.repeatAndRetry(production, false); },
};
const prefix = 'testLegacy';
for (let index = 10; index <= 13; index++) {
  tests[prefix + 'NestedMount' + index] = () => Boundaries.nestedMountError(production, index);
}
for (let index = 17; index <= 21; index++) {
  tests[prefix + 'UpdateRenderError' + index] = () => Boundaries.updateRenderError(production, index);
}
for (let index = 28; index <= 30; index++) {
  tests[prefix + 'ConsistentChildren' + index] = () => Boundaries.consistentChildren(production, index);
}
for (let index = 31; index <= 35; index++) {
  tests[prefix + 'DownstreamOrCommitError' + index] = () => Boundaries.downstreamAndCommitError(production, index);
}
testSuite(tests);
