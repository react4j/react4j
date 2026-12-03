/** @param {function():void} throwError @return {*} */
Reconciler.nativeThrown = function(throwError) {
  try {
    throwError();
  } catch (error) {
    return error;
  }
};

/** @return {?Performance} */
Reconciler.userTimingReporter = function() {
  const timing = globalThis.performance;
  if (!timing || typeof timing.mark !== 'function' || typeof timing.measure !== 'function' ||
      typeof timing.clearMarks !== 'function' || typeof timing.clearMeasures !== 'function') return null;
  return timing;
};

/** @param {*} value @return {*} */
Reconciler.throwRawJavaScript = function(value) {
  throw value;
};

/** @param {!Object} element @param {*} target @param {!Object} props @return {!Object} */
Reconciler.retarget = function(element, target, props) {
  return {
    '$$typeof': element['$$typeof'],
    'type': target,
    'key': null,
    'ref': element['ref'],
    'props': props,
    '_owner': element['_owner'],
    '_source': element['_source'],
  };
};

/** @return {boolean} */
Reconciler.supportsNonExtensibleKeys = function() {
  try {
    const key = Object.preventExtensions({});
    return new Map([[key, true]]).get(key) === true && new Set([key]).has(key);
  } catch (error) {
    return false;
  }
};
