package react4j.reconciler;

import java.util.ArrayList;
import org.jspecify.annotations.NullMarked;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@NullMarked
public final class IsolatedJvmSuite {
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        final var mode = System.getProperty("react4j.environment", "production");
        final var cases = new ArrayList<Object[]>();
        IsolatedCasesRunner.runCases("development".equals(mode), (name, browserFeature, action) -> {
            if (null == browserFeature) {
                cases.add(new Object[] {new Scenario(name, action)});
            }
        });
        return cases.toArray(Object[][]::new);
    }

    @Test(dataProvider = "scenarios")
    public void isolatedScenario(Scenario scenario) {
        scenario.action().run();
    }

    record Scenario(String name, Reconciler.Task action) {
        @Override
        public String toString() {
            return name;
        }
    }
}
