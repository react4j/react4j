package react4j;

import jsinterop.base.JsPropertyMap;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.Nullable;

/**
 * Host element factory for React4j renderers.
 *
 * @hidden
 */
@ApiStatus.Internal
public final class HostElements {
    private HostElements() {}

    @Contract(pure = true)
    public static ReactElement create(
            final String type,
            @Nullable final String key,
            @Nullable final Object ref,
            final JsPropertyMap<@Nullable Object> inputs) {
        return ReactElement.createRawElement(type, key, ref, inputs);
    }
}
