package react4j.reconciler;

import static react4j.FixtureElement.withInput;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.testng.annotations.Test;
import react4j.HostElements;
import react4j.ReactElement;
import react4j.internal.RuntimeValues;

@NullMarked
public final class KeyedRootJvmTest {
    @Test
    public void keyedReorderPreservesHostInstances() {
        final var root = new MemoryRenderer(new SynchronousScheduler()).createRoot(false);
        final var trace = new ArrayList<String>();
        root.render(ReactElement.createFragment(null, entry("a", "A"), entry("b", "B")), () -> trace.add("mount"));
        final var mounted = (Object[]) root.getChildren();
        equal(2, mounted.length);
        final var a = mounted[0];
        final var b = mounted[1];
        equal("A", RuntimeValues.get(a, "text"));
        equal("B", RuntimeValues.get(b, "text"));

        root.render(ReactElement.createFragment(null, entry("b", "B2"), entry("a", "A")), () -> trace.add("update"));
        final var reordered = (Object[]) root.getChildren();
        equal(2, reordered.length);
        if (reordered[0] != b || reordered[1] != a) {
            throw new AssertionError("A keyed reorder must retain host instances");
        }
        equal("B2", RuntimeValues.get(b, "text"));
        equal("B2", RuntimeValues.get(b, "prop"));
        equal("A", RuntimeValues.get(a, "text"));

        root.unmount(() -> trace.add("unmount"));
        equal(0, ((Object[]) root.getChildren()).length);
        equal(List.of("mount", "update", "unmount"), trace);
    }

    private static ReactElement entry(String key, String text) {
        return withInput(
                withInput(HostElements.create("span", key, null, RuntimeValues.properties()), "children", text),
                "prop",
                text);
    }

    private static void equal(Object expected, @Nullable Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }

    private static final class SynchronousScheduler implements MemoryRenderer.SchedulerCallbacks {
        @Override
        public double now() {
            return 0;
        }

        @Override
        public boolean strictReplay() {
            return false;
        }

        @Override
        public boolean userTimingEnabled() {
            return false;
        }

        @Override
        public boolean replayFailedRender() {
            return false;
        }

        @Override
        public boolean profilerEnabled() {
            return false;
        }

        @Override
        public Reconciler.@Nullable ProfilerInteractions profilerInteractions() {
            return null;
        }

        @Override
        public boolean shouldYield(double deadline) {
            return false;
        }

        @Override
        public int schedule(Reconciler.Task task, int delay) {
            throw new AssertionError("Synchronous root scheduled background work");
        }

        @Override
        public void cancel(int handle) {
            throw new AssertionError("Unexpected cancellation");
        }
    }
}
