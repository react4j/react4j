package react4j;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public final class FixtureContext {
    private FixtureContext() {}

    public static Context<Object> withDefault(@Nullable Object value) {
        return new Context<>(value);
    }
}
