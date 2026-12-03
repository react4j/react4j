package react4j;

import javaemul.internal.annotations.DoNotAutobox;
import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.Nullable;

/** A view element under construction. */
@JsType(isNative = true, name = "Object", namespace = JsPackage.GLOBAL)
public final class ViewElement extends ReactElement {
    ViewElement() {}

    @JsOverlay
    public final ViewElement input(final String key, @DoNotAutobox final @Nullable Object value) {
        inputs.set(key, value);
        return this;
    }

    @JsOverlay
    @Contract(pure = true)
    public final @Nullable Object input(final String key) {
        return inputs.get(key);
    }

    @JsOverlay
    @Contract(pure = true)
    public final ViewElement dupView() {
        final var copy = new ViewElement();
        copyTo(copy);
        return copy;
    }
}
