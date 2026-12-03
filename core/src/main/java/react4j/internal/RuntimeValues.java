package react4j.internal;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javaemul.internal.annotations.DoNotAutobox;
import jsinterop.annotations.JsFunction;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsPackage;
import jsinterop.base.Js;
import jsinterop.base.JsForEachCallbackFn;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;
import react4j.ReactNode;
import react4j.Renderable;

/** Operations at the boundary between the renderer and JavaScript values. */
public final class RuntimeValues {
    private static final ValueProvider PROVIDER = new ValueProvider();
    public static final boolean IS_JAVASCRIPT = ValueProvider.IS_JAVASCRIPT;

    private RuntimeValues() {}

    public static Object symbol(String name) {
        return PROVIDER.symbol(name);
    }

    public static JsPropertyMap<@Nullable Object> properties(String key, @DoNotAutobox @Nullable Object value) {
        final var props = properties();
        props.set(key, value);
        return props;
    }

    public static JsPropertyMap<@Nullable Object> properties(
            String first,
            @DoNotAutobox @Nullable Object firstValue,
            String second,
            @DoNotAutobox @Nullable Object secondValue,
            String third,
            @DoNotAutobox @Nullable Object thirdValue) {
        final var props = properties(first, firstValue);
        props.set(second, secondValue);
        props.set(third, thirdValue);
        return props;
    }

    public static JsPropertyMap<@Nullable Object> properties() {
        return PROVIDER.properties();
    }

    public static JsPropertyMap<@Nullable Object> properties(Object value) {
        return PROVIDER.properties(value);
    }

    public static @Nullable Object get(Object value, String key) {
        return PROVIDER.get(value, key);
    }

    public static @Nullable Object undefined() {
        return PROVIDER.undefined();
    }

    public static String typeof(@Nullable Object value) {
        return PROVIDER.typeof(value);
    }

    public static boolean same(@Nullable Object first, @Nullable Object second) {
        return PROVIDER.same(first, second);
    }

    public static boolean sameValue(@Nullable Object first, @Nullable Object second) {
        return PROVIDER.sameValue(first, second);
    }

    public static String text(@Nullable Object value) {
        return PROVIDER.text(value);
    }

    public static String[] objectKeys(Object value) {
        return PROVIDER.objectKeys(value);
    }

    public static boolean ownsProperty(Object value, String key) {
        return PROVIDER.ownsProperty(value, key);
    }

    public static boolean isArray(@Nullable Object value) {
        return PROVIDER.isArray(value);
    }

    public static boolean truthy(@Nullable Object value) {
        return PROVIDER.truthy(value);
    }

    public static int coerceToInt(@Nullable Object value) {
        return PROVIDER.coerceToInt(value);
    }

    public static ReactNode node(@DoNotAutobox @Nullable Object value) {
        return PROVIDER.node(value);
    }

    public static @Nullable Object nodeValue(@Nullable Object node) {
        return PROVIDER.nodeValue(node);
    }

    public static @Nullable ReactNode[] nodeArray(@Nullable Renderable[] values) {
        return PROVIDER.nodeArray(values);
    }

    private static final class ValueProvider extends AbstractValueProvider {
        // J2CL strips this field and resolves the inherited compile-time constant.
        @GwtIncompatible
        static final boolean IS_JAVASCRIPT = false;

        @GwtIncompatible
        private static final Object UNDEFINED = new Object();

        @GwtIncompatible
        private static final Map<String, Symbol> SYMBOLS = new HashMap<>();

        @GwtIncompatible
        private static final Map<Key, Properties> ATTACHED = new HashMap<>();

        @GwtIncompatible
        private static final ReferenceQueue<Object> COLLECTED = new ReferenceQueue<>();

        @GwtIncompatible
        private static final ClassValue<Boolean> FUNCTIONS = new ClassValue<>() {
            @Override
            protected Boolean computeValue(Class<?> type) {
                if (type.isAnnotationPresent(JsFunction.class)) {
                    return true;
                }
                for (var parent : type.getInterfaces()) {
                    if (get(parent)) {
                        return true;
                    }
                }
                final var parent = type.getSuperclass();
                return null != parent && get(parent);
            }
        };

        @GwtIncompatible
        private record Symbol(String name) {}

        @GwtIncompatible
        private record NodeValue(@Nullable Object value) implements ReactNode {}

        @GwtIncompatible
        private static final class Key extends WeakReference<Object> {
            private final int hash;

            Key(Object owner) {
                super(owner, COLLECTED);
                hash = System.identityHashCode(owner);
            }

            @Override
            public int hashCode() {
                return hash;
            }

            @Override
            public boolean equals(@Nullable Object other) {
                final var owner = get();
                return this == other || (null != owner && other instanceof Key key && key.refersTo(owner));
            }
        }

        @GwtIncompatible
        private static final class Properties implements JsPropertyMap<@Nullable Object> {
            private final Map<String, @Nullable Object> values = new LinkedHashMap<>();

            @Override
            public @Nullable Object get(String name) {
                return values.get(name);
            }

            @Override
            public boolean has(String name) {
                return values.containsKey(name);
            }

            @Override
            public void set(String name, @Nullable Object value) {
                values.put(name, value);
            }

            @Override
            public boolean delete(String name) {
                values.remove(name);
                return true;
            }

            @Override
            public void forEach(JsForEachCallbackFn callback) {
                values.keySet().forEach(callback::onKey);
            }
        }

        @GwtIncompatible
        @Override
        synchronized Object symbol(String name) {
            return SYMBOLS.computeIfAbsent(name, Symbol::new);
        }

        @GwtIncompatible
        @Override
        JsPropertyMap<@Nullable Object> properties() {
            return new Properties();
        }

        @SuppressWarnings("unchecked")
        @GwtIncompatible
        @Override
        synchronized JsPropertyMap<@Nullable Object> properties(Object owner) {
            if (owner instanceof JsPropertyMap<?> bag) {
                return (JsPropertyMap<@Nullable Object>) bag;
            }
            for (var dead = COLLECTED.poll(); null != dead; dead = COLLECTED.poll()) {
                ATTACHED.remove(dead);
            }
            return ATTACHED.computeIfAbsent(new Key(owner), key -> new Properties());
        }

        @GwtIncompatible
        @Override
        @Nullable
        Object get(Object owner, String key) {
            final var bag = properties(owner);
            return bag.has(key) ? bag.get(key) : UNDEFINED;
        }

        @GwtIncompatible
        @Override
        Object undefined() {
            return UNDEFINED;
        }

        @GwtIncompatible
        @Override
        String typeof(@Nullable Object value) {
            if (UNDEFINED == value) {
                return "undefined";
            }
            if (value instanceof String) {
                return "string";
            }
            if (value instanceof Number) {
                return "number";
            }
            if (value instanceof Boolean) {
                return "boolean";
            }
            if (value instanceof Symbol) {
                return "symbol";
            }
            return null != value && FUNCTIONS.get(value.getClass()) ? "function" : "object";
        }

        @GwtIncompatible
        @Override
        boolean same(@Nullable Object first, @Nullable Object second) {
            if (first instanceof Number a && second instanceof Number b) {
                return a.doubleValue() == b.doubleValue();
            }
            return first == second || ((first instanceof String || first instanceof Boolean) && first.equals(second));
        }

        @GwtIncompatible
        @Override
        boolean sameValue(@Nullable Object first, @Nullable Object second) {
            if (first instanceof Number a && second instanceof Number b) {
                return Double.doubleToLongBits(a.doubleValue()) == Double.doubleToLongBits(b.doubleValue());
            }
            return same(first, second);
        }

        @GwtIncompatible
        @Override
        String text(@Nullable Object value) {
            if (UNDEFINED == value) {
                return "undefined";
            }
            if (value instanceof Symbol tag) {
                return "Symbol(" + tag.name() + ")";
            }
            if (value instanceof Number num) {
                return numberText(num.doubleValue());
            }
            if (value instanceof JsPropertyMap<?>) {
                return "[object Object]";
            }
            return String.valueOf(value);
        }

        @GwtIncompatible
        private static String numberText(double value) {
            if (0 == value) {
                return "0";
            }
            if (!Double.isFinite(value)) {
                return Double.toString(value);
            }
            var decimal = BigDecimal.valueOf(value).stripTrailingZeros();
            if (2 == decimal.precision()) {
                // Double.toString can choose two significant digits even if one digit round-trips.
                final var oneDigit = new BigDecimal(value, new MathContext(1, RoundingMode.HALF_EVEN));
                if (value == oneDigit.doubleValue()) {
                    decimal = oneDigit;
                }
            }
            final int exponent = decimal.precision() - decimal.scale() - 1;
            return -6 <= exponent && 21 > exponent
                    ? decimal.toPlainString()
                    : decimal.toString().replace('E', 'e');
        }

        @GwtIncompatible
        @Override
        String[] objectKeys(Object value) {
            final var keys = new ArrayList<String>();
            properties(value).forEach(keys::add);
            return keys.toArray(String[]::new);
        }

        @GwtIncompatible
        @Override
        boolean ownsProperty(Object value, String key) {
            return properties(value).has(key);
        }

        @GwtIncompatible
        @Override
        boolean isArray(@Nullable Object value) {
            return value instanceof Object[];
        }

        @GwtIncompatible
        @Override
        boolean truthy(@Nullable Object value) {
            if (value instanceof Number number) {
                final double n = number.doubleValue();
                return 0 != n && !Double.isNaN(n);
            }
            return null != value && UNDEFINED != value && !Boolean.FALSE.equals(value) && !"".equals(value);
        }

        @GwtIncompatible
        @Override
        int coerceToInt(@Nullable Object value) {
            if (value instanceof Boolean bool) {
                return bool ? 1 : 0;
            }
            double n;
            if (value instanceof Number number) {
                n = number.doubleValue();
            } else if (value instanceof String s) {
                try {
                    n = Double.parseDouble(s.trim());
                } catch (NumberFormatException ignored) {
                    return 0;
                }
            } else {
                return 0;
            }
            return (int) (long) (n % 0x1p32);
        }

        @GwtIncompatible
        @Override
        ReactNode node(@Nullable Object value) {
            return value instanceof ReactNode node ? node : new NodeValue(value);
        }

        @GwtIncompatible
        @Override
        @Nullable
        Object nodeValue(@Nullable Object node) {
            return node instanceof NodeValue wrapped ? wrapped.value() : node;
        }

        @GwtIncompatible
        @Override
        @Nullable
        ReactNode[] nodeArray(@Nullable Renderable[] values) {
            if (values instanceof ReactNode[] nodes) {
                return nodes;
            }
            final var result = new @Nullable ReactNode[values.length];
            for (int i = 0; i < values.length; i++) {
                result[i] = Renderable.toReactNode(values[i]);
            }
            return result;
        }
    }

    @SuppressWarnings("unused")
    private abstract static class AbstractValueProvider {
        static final boolean IS_JAVASCRIPT = true;

        Object symbol(String name) {
            return nativeSymbol(name);
        }

        JsPropertyMap<@Nullable Object> properties() {
            return Js.uncheckedCast(JsPropertyMap.of());
        }

        JsPropertyMap<@Nullable Object> properties(Object value) {
            return Js.uncheckedCast(value);
        }

        @Nullable
        Object get(Object value, String key) {
            return properties(value).get(key);
        }

        @Nullable
        Object undefined() {
            return Js.undefined();
        }

        String typeof(@Nullable Object value) {
            return Js.typeof(value);
        }

        boolean same(@Nullable Object first, @Nullable Object second) {
            return Js.isTripleEqual(first, second);
        }

        boolean sameValue(@Nullable Object first, @Nullable Object second) {
            return nativeSameValue(first, second);
        }

        String text(@Nullable Object value) {
            return nativeText(value);
        }

        String[] objectKeys(Object value) {
            return keys(properties(value));
        }

        boolean ownsProperty(Object value, String key) {
            return hasOwn(properties(value), key);
        }

        boolean isArray(@Nullable Object value) {
            return nativeIsArray(value);
        }

        boolean truthy(@Nullable Object value) {
            return Js.isTruthy(value);
        }

        int coerceToInt(@Nullable Object value) {
            return Js.coerceToInt(value);
        }

        ReactNode node(@DoNotAutobox @Nullable Object value) {
            return Js.uncheckedCast(value);
        }

        @Nullable
        Object nodeValue(@Nullable Object node) {
            return node;
        }

        @Nullable
        ReactNode[] nodeArray(@Nullable Renderable[] values) {
            return Js.uncheckedCast(values);
        }

        @JsMethod(namespace = JsPackage.GLOBAL, name = "Symbol.for")
        private static native Object nativeSymbol(String name);

        @JsMethod(namespace = JsPackage.GLOBAL, name = "Object.is")
        private static native boolean nativeSameValue(@Nullable Object first, @Nullable Object second);

        @JsMethod(namespace = JsPackage.GLOBAL, name = "String")
        private static native String nativeText(@Nullable Object value);

        @JsMethod(namespace = JsPackage.GLOBAL, name = "Object.keys")
        private static native String[] keys(JsPropertyMap<?> value);

        @JsMethod(namespace = JsPackage.GLOBAL, name = "Object.prototype.hasOwnProperty.call")
        private static native boolean hasOwn(JsPropertyMap<?> value, String key);

        @JsMethod(namespace = JsPackage.GLOBAL, name = "Array.isArray")
        private static native boolean nativeIsArray(@Nullable Object value);
    }
}
