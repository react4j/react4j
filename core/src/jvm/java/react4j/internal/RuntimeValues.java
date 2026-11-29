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
import jsinterop.base.JsForEachCallbackFn;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;
import react4j.ReactNode;
import react4j.Renderable;

/** JVM representations of the values that cross the renderer boundary. */
public final class RuntimeValues {
    public static final boolean IS_JAVASCRIPT = false;
    private static final Object UNDEFINED = new Object();
    private static final Map<String, Symbol> SYMBOLS = new HashMap<>();
    private static final Map<Key, Properties> ATTACHED = new HashMap<>();
    private static final ReferenceQueue<Object> COLLECTED = new ReferenceQueue<>();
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

    private RuntimeValues() {}

    private record Symbol(String name) {}

    private record NodeValue(@Nullable Object value) implements ReactNode {}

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

    public static synchronized Object symbol(String name) {
        return SYMBOLS.computeIfAbsent(name, Symbol::new);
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
        return new Properties();
    }

    @SuppressWarnings("unchecked")
    public static synchronized JsPropertyMap<@Nullable Object> properties(Object owner) {
        if (owner instanceof JsPropertyMap<?> bag) {
            return (JsPropertyMap<@Nullable Object>) bag;
        }
        for (var dead = COLLECTED.poll(); null != dead; dead = COLLECTED.poll()) {
            ATTACHED.remove(dead);
        }
        return ATTACHED.computeIfAbsent(new Key(owner), key -> new Properties());
    }

    public static @Nullable Object get(Object owner, String key) {
        final var bag = properties(owner);
        return bag.has(key) ? bag.get(key) : UNDEFINED;
    }

    public static Object undefined() {
        return UNDEFINED;
    }

    public static String typeof(@Nullable Object value) {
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

    public static boolean same(@Nullable Object first, @Nullable Object second) {
        if (first instanceof Number a && second instanceof Number b) {
            return a.doubleValue() == b.doubleValue();
        }
        return first == second || ((first instanceof String || first instanceof Boolean) && first.equals(second));
    }

    public static boolean sameValue(@Nullable Object first, @Nullable Object second) {
        if (first instanceof Number a && second instanceof Number b) {
            return Double.doubleToLongBits(a.doubleValue()) == Double.doubleToLongBits(b.doubleValue());
        }
        return same(first, second);
    }

    public static String text(@Nullable Object value) {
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

    public static String[] objectKeys(Object value) {
        final var keys = new ArrayList<String>();
        properties(value).forEach(keys::add);
        return keys.toArray(String[]::new);
    }

    public static boolean ownsProperty(Object value, String key) {
        return properties(value).has(key);
    }

    public static boolean isArray(@Nullable Object value) {
        return value instanceof Object[];
    }

    public static boolean truthy(@Nullable Object value) {
        if (value instanceof Number number) {
            final double n = number.doubleValue();
            return 0 != n && !Double.isNaN(n);
        }
        return null != value && UNDEFINED != value && !Boolean.FALSE.equals(value) && !"".equals(value);
    }

    public static int coerceToInt(@Nullable Object value) {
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

    public static ReactNode node(@Nullable Object value) {
        return value instanceof ReactNode node ? node : new NodeValue(value);
    }

    public static @Nullable Object nodeValue(@Nullable Object node) {
        return node instanceof NodeValue wrapped ? wrapped.value() : node;
    }

    public static @Nullable ReactNode[] nodeArray(@Nullable Renderable[] values) {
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
