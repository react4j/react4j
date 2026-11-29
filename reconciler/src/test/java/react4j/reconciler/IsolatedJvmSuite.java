package react4j.reconciler;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public final class IsolatedJvmSuite implements IsolatedCasesRunner.Runner {
    private final String _mode;
    private int _passed;
    private int _browserOnly;
    private int _failed;

    private IsolatedJvmSuite(String mode) {
        _mode = mode;
    }

    public static void main(String[] args) {
        final var mode = System.getProperty("react4j.environment", "production");
        final var suite = new IsolatedJvmSuite(mode);
        IsolatedCasesRunner.runCases("development".equals(mode), suite);
        System.out.printf(
                "%s: %d passed, %d browser-only, %d failed%n", mode, suite._passed, suite._browserOnly, suite._failed);
        if (0 != suite._failed) {
            throw new AssertionError(suite._failed + " isolated cases failed in " + mode);
        }
    }

    @Override
    public void accept(String name, @Nullable String browserFeature, Reconciler.Task action) {
        if (null != browserFeature) {
            _browserOnly++;
            System.out.println("BROWSER-ONLY " + name + " (" + browserFeature + ")");
            return;
        }
        try {
            action.run();
            _passed++;
            System.out.println("PASS " + name);
        } catch (Throwable error) {
            _failed++;
            new AssertionError(_mode + " " + name, error).printStackTrace(System.err);
        }
    }
}
