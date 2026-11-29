package react4j.reconciler;

import java.util.Arrays;
import java.util.Objects;
import javaemul.internal.annotations.DoNotAutobox;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.JsError;
import react4j.internal.NativeView;
import react4j.internal.RuntimeValues;
import react4j.internal.ViewConstructorFunction;

@NullMarked
final class FixtureValues {
    private FixtureValues() {}

    static ViewConstructorFunction distinctType(ViewConstructorFunction factory) {
        return new ViewConstructorFunction() {
            @Override
            public NativeView construct(JsPropertyMap<@Nullable Object> inputs) {
                return factory.construct(inputs);
            }
        };
    }

    static <T extends @Nullable Object> JsPropertyMap<T> of() {
        return Js.uncheckedCast(RuntimeValues.properties());
    }

    static <T extends @Nullable Object> JsPropertyMap<T> of(String key, @DoNotAutobox T value) {
        final JsPropertyMap<T> result = of();
        result.set(key, value);
        return result;
    }

    static <T extends @Nullable Object> JsPropertyMap<T> of(
            String first, @DoNotAutobox T firstValue, String second, @DoNotAutobox T secondValue) {
        final var result = of(first, firstValue);
        result.set(second, secondValue);
        return result;
    }

    static <T extends @Nullable Object> JsPropertyMap<T> of(
            String first,
            @DoNotAutobox T firstValue,
            String second,
            @DoNotAutobox T secondValue,
            String third,
            @DoNotAutobox T thirdValue) {
        final var result = of(first, firstValue, second, secondValue);
        result.set(third, thirdValue);
        return result;
    }

    static int intValue(@Nullable Object value) {
        return RuntimeValues.IS_JAVASCRIPT ? Js.asInt(value) : ((Number) Objects.requireNonNull(value)).intValue();
    }

    static double doubleValue(@Nullable Object value) {
        return RuntimeValues.IS_JAVASCRIPT
                ? Js.asDouble(value)
                : ((Number) Objects.requireNonNull(value)).doubleValue();
    }

    static String stringValue(@Nullable Object value) {
        return RuntimeValues.IS_JAVASCRIPT ? Js.asString(value) : (String) Objects.requireNonNull(value);
    }

    static JsError error(String message) {
        return RuntimeValues.IS_JAVASCRIPT
                ? Js.uncheckedCast(new NativeError(message))
                : Objects.requireNonNull(JsError.fromThrown(new IllegalStateException(message)));
    }

    static String message(Object error) {
        if (!RuntimeValues.IS_JAVASCRIPT && error instanceof Throwable cause) {
            return Objects.requireNonNull(cause.getMessage());
        }
        return stringValue(RuntimeValues.get(error, "message"));
    }

    static void defineHiddenProperty(JsPropertyMap<@Nullable Object> target, String name, @Nullable Object value) {
        if (RuntimeValues.IS_JAVASCRIPT) {
            defineProperty(target, name, of("value", value, "writable", true));
        } else {
            target.set(name, value);
        }
    }

    static Object[] splice(Object[] children, int start, int count, Object... values) {
        if (RuntimeValues.IS_JAVASCRIPT) {
            Js.<JsArray>uncheckedCast(children).splice(start, count, values);
            return children;
        }
        final var result = new Object[children.length - count + values.length];
        System.arraycopy(children, 0, result, 0, start);
        System.arraycopy(values, 0, result, start, values.length);
        System.arraycopy(children, start + count, result, start + values.length, children.length - start - count);
        return result;
    }

    static Object[] copyChildren(Object[] children) {
        return RuntimeValues.IS_JAVASCRIPT
                ? Js.<JsArray>uncheckedCast(children).slice()
                : Arrays.copyOf(children, children.length);
    }

    @JsMethod(namespace = JsPackage.GLOBAL, name = "Object.defineProperty")
    private static native void defineProperty(Object instance, String property, Object descriptor);

    @JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "Array")
    private static final class JsArray {
        native Object[] slice();

        native void splice(int start, int count, Object... values);
    }

    @JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "Error")
    private static final class NativeError {
        NativeError(String message) {}
    }
}
