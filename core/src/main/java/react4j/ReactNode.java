package react4j;

import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;
import org.jspecify.annotations.Nullable;
import react4j.internal.RuntimeValues;

/**
 * Union type representing possible output of render method.
 */
@JsType(isNative = true, name = "?", namespace = JsPackage.GLOBAL)
public interface ReactNode extends Renderable {
    @JsOverlay
    static ReactNode of(final byte value) {
        return RuntimeValues.node(value);
    }

    @JsOverlay
    static ReactNode of(final short value) {
        return RuntimeValues.node(value);
    }

    @JsOverlay
    static ReactNode of(final int value) {
        return RuntimeValues.node(value);
    }

    @JsOverlay
    static ReactNode of(final long value) {
        return of(Long.toString(value));
    }

    @JsOverlay
    static ReactNode of(final float value) {
        return RuntimeValues.node(value);
    }

    @JsOverlay
    static ReactNode of(final double value) {
        return RuntimeValues.node(value);
    }

    @JsOverlay
    static ReactNode of(final String string) {
        return RuntimeValues.node(string);
    }

    @JsOverlay
    static ReactNode of(final @Nullable Renderable... elements) {
        return RuntimeValues.node(Renderable.toReactNodes(elements));
    }
}
