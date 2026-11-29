/** @param {*} value @return {*} */
ChildReconciler.childIteratorJavaScript = function(value) {
  if (typeof value !== 'object' || value == null) return null;
  const iterator = value[Symbol.iterator] || value['@@iterator'];
  return typeof iterator === 'function' ? iterator : null;
};

/** @param {*} value @return {boolean} */
ChildReconciler.isGenerator = function(value) {
  return typeof Symbol === 'function' && value[Symbol.toStringTag] === 'Generator';
};

/** @param {*} value @param {*} iterator @return {!Array<*>} */
ChildReconciler.iterateChildrenJavaScript = function(value, iterator) {
  const cursor = iterator.call(value);
  if (cursor == null) throw new Error('An iterable object provided no iterator.');
  const children = [];
  for (;;) {
    const step = cursor.next();
    if (step == null || (typeof step !== 'object' && typeof step !== 'function')) {
      throw new TypeError('Iterator result is not an object.');
    }
    if (step.done) break;
    children.push(step.value);
  }
  return children;
};

/** @param {*} value @param {string} addendum */
ChildReconciler.invalidChildObjectJavaScript = function(value, addendum) {
  const description = Object.prototype.toString.call(value) === '[object Object]'
      ? 'object with keys {' + Object.keys(/** @type {!Object} */ (value)).join(', ') + '}'
      : String(value);
  throw new Error('Objects are not valid as a React child (found: ' + description + ').' + addendum);
};
