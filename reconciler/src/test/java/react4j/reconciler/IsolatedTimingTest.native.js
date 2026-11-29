IsolatedTimingTest.captureTimeline = function(exercise, mark, measure, clearMarks, clearMeasures) {
  const previous = Object.getOwnPropertyDescriptor(globalThis, 'performance');
  Object.defineProperty(globalThis, 'performance', {
    configurable: true,
    value: {mark, measure, clearMarks, clearMeasures},
  });
  try {
    exercise();
  } finally {
    if (previous) Object.defineProperty(globalThis, 'performance', previous);
    else delete globalThis.performance;
  }
};
