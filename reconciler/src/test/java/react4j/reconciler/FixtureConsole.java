package react4j.reconciler;

import java.io.PrintStream;
import java.util.ArrayList;
import jsinterop.annotations.JsMethod;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
final class FixtureConsole {
    private static final ConsoleProvider PROVIDER = new ConsoleProvider();

    private FixtureConsole() {}

    static String warnings(Reconciler.Task action) {
        return PROVIDER.warnings(action);
    }

    static String lowPriorityWarnings(Reconciler.Task action) {
        return PROVIDER.lowPriorityWarnings(action);
    }

    static void observeErrors(Reconciler.Task action, IsolatedErrorLoggingTest.ErrorLog log) {
        PROVIDER.observeErrors(action, log);
    }

    private static final class ConsoleProvider extends AbstractConsoleProvider {
        @GwtIncompatible
        @Override
        String warnings(Reconciler.Task action) {
            final var messages = new ArrayList<String>();
            observeErrors(action, message -> messages.add(String.valueOf(message)));
            return String.join("\u001E", messages);
        }

        @GwtIncompatible
        @Override
        String lowPriorityWarnings(Reconciler.Task action) {
            return warnings(action);
        }

        @GwtIncompatible
        @Override
        void observeErrors(Reconciler.Task action, IsolatedErrorLoggingTest.ErrorLog log) {
            final var previous = System.err;
            System.setErr(new PrintStream(previous) {
                @Override
                public void println(@Nullable Object value) {
                    log.log(value);
                }

                @Override
                public void println(@Nullable String value) {
                    log.log(value);
                }
            });
            try {
                action.run();
            } finally {
                System.setErr(previous);
            }
        }
    }

    @SuppressWarnings("unused")
    private abstract static class AbstractConsoleProvider {
        String warnings(Reconciler.Task action) {
            return nativeWarnings(action);
        }

        String lowPriorityWarnings(Reconciler.Task action) {
            return nativeLowPriorityWarnings(action);
        }

        void observeErrors(Reconciler.Task action, IsolatedErrorLoggingTest.ErrorLog log) {
            nativeObserveErrors(action, log);
        }
    }

    @JsMethod
    private static native String nativeWarnings(Reconciler.Task action);

    @JsMethod
    private static native String nativeLowPriorityWarnings(Reconciler.Task action);

    @JsMethod
    private static native void nativeObserveErrors(Reconciler.Task action, IsolatedErrorLoggingTest.ErrorLog log);
}
