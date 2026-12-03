FixtureConsole.nativeWarnings = function(action) {
  const messages = [];
  FixtureConsole.nativeObserveErrors(action, (...args) => messages.push(args.join(' ')));
  return messages.join('\u001e');
};

FixtureConsole.nativeLowPriorityWarnings = function(action) {
  const previous = console.warn;
  const warnings = [];
  console.warn = message => { warnings.push(String(message)); };
  try {
    action();
  } finally {
    console.warn = previous;
  }
  return warnings.join('\u001e');
};

FixtureConsole.nativeObserveErrors = function(action, log) {
  const previous = console.error;
  console.error = log;
  try {
    action();
  } finally {
    console.error = previous;
  }
};
