package react4j.reconciler;

import java.io.PrintStream;
import java.util.ArrayList;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
final class FixtureConsole {
    private FixtureConsole() {}

    static String warnings(Reconciler.Task action) {
        final var messages = new ArrayList<String>();
        observeErrors(action, message -> messages.add(String.valueOf(message)));
        return String.join("\u001E", messages);
    }

    static String lowPriorityWarnings(Reconciler.Task action) {
        return warnings(action);
    }

    static void observeErrors(Reconciler.Task action, IsolatedErrorLoggingTest.ErrorLog log) {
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
