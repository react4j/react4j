package react4j;

import jsinterop.base.JsPropertyMap;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.Nullable;

/**
 * Element input access for React4j renderers.
 *
 * @hidden
 */
@ApiStatus.Internal
public final class ElementInputs {
    private ElementInputs() {}

    @Contract(pure = true)
    public static JsPropertyMap<@Nullable Object> inputs(final ReactElement element) {
        return element.inputs;
    }

    public static ReactElement retarget(
            final ReactElement element, final Object target, final JsPropertyMap<@Nullable Object> inputs) {
        return element.retarget(target, inputs);
    }
}
