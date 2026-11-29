package react4j.internal;

import javaemul.internal.annotations.DoNotAutobox;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsPackage;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;
import react4j.ReactNode;
import react4j.Renderable;

/** Operations at the boundary between the renderer and JavaScript values. */
public final class RuntimeValues {
    public static final boolean IS_JAVASCRIPT = true;

    private RuntimeValues() {}

    @JsMethod(namespace = JsPackage.GLOBAL, name = "Symbol.for")
    public static native Object symbol(String name);

    public static JsPropertyMap<@Nullable Object> properties() {
        return Js.uncheckedCast(JsPropertyMap.of());
    }

    public static JsPropertyMap<@Nullable Object> properties(Object value) {
        return Js.uncheckedCast(value);
    }

    public static @Nullable Object get(Object value, String key) {
        return properties(value).get(key);
    }

    public static @Nullable Object undefined() {
        return Js.undefined();
    }

    public static String typeof(@Nullable Object value) {
        return Js.typeof(value);
    }

    public static boolean same(@Nullable Object first, @Nullable Object second) {
        return Js.isTripleEqual(first, second);
    }

    @JsMethod(namespace = JsPackage.GLOBAL, name = "Object.is")
    public static native boolean sameValue(@Nullable Object first, @Nullable Object second);

    @JsMethod(namespace = JsPackage.GLOBAL, name = "String")
    public static native String text(@Nullable Object value);

    @JsMethod(namespace = JsPackage.GLOBAL, name = "Object.keys")
    public static native String[] objectKeys(Object value);

    @JsMethod(namespace = JsPackage.GLOBAL, name = "Object.prototype.hasOwnProperty.call")
    public static native boolean ownsProperty(Object value, String key);

    @JsMethod(namespace = JsPackage.GLOBAL, name = "Array.isArray")
    public static native boolean isArray(@Nullable Object value);

    public static boolean truthy(@Nullable Object value) {
        return Js.isTruthy(value);
    }

    public static int coerceToInt(@Nullable Object value) {
        return Js.coerceToInt(value);
    }

    public static ReactNode node(@DoNotAutobox @Nullable Object value) {
        return Js.uncheckedCast(value);
    }

    public static @Nullable Object nodeValue(@Nullable Object node) {
        return node;
    }

    public static @Nullable ReactNode[] nodeArray(@Nullable Renderable[] values) {
        return Js.uncheckedCast(values);
    }
}
