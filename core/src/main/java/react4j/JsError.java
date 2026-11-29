package react4j;

import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;
import jsinterop.base.Js;
import org.jspecify.annotations.Nullable;
import react4j.internal.RuntimeValues;

/**
 * Opaque binding for a JavaScript {@code Error}.
 *
 * <p>Use {@code Js.uncheckedCast(error)} to convert this value to the error type supplied by the
 * browser JsInterop library used by the application.</p>
 */
@JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "Error")
public class JsError {
    protected JsError() {}

    @JsOverlay
    public static @Nullable JsError fromThrown(@Nullable Object thrown) {
        if (RuntimeValues.IS_JAVASCRIPT || null == thrown || thrown instanceof JsError) {
            return Js.uncheckedCast(thrown);
        }
        final var error = new JsError();
        final var fields = RuntimeValues.properties(error);
        fields.set("message", thrown instanceof Throwable cause ? cause.getMessage() : RuntimeValues.text(thrown));
        fields.set("cause", thrown);
        return error;
    }
}
