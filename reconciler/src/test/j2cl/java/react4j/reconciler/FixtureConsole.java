package react4j.reconciler;

import jsinterop.annotations.JsMethod;
import org.jspecify.annotations.NullMarked;

@NullMarked
final class FixtureConsole {
    private FixtureConsole() {}

    @JsMethod
    static native String warnings(Reconciler.Task action);

    @JsMethod
    static native String lowPriorityWarnings(Reconciler.Task action);

    @JsMethod
    static native void observeErrors(Reconciler.Task action, IsolatedErrorLoggingTest.ErrorLog log);
}
