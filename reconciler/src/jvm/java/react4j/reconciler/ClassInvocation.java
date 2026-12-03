package react4j.reconciler;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import jsinterop.annotations.JsFunction;
import org.jspecify.annotations.Nullable;
import react4j.JsError;
import react4j.internal.RuntimeValues;

final class ClassInvocation {
    private ClassInvocation() {}

    static @Nullable Object apply(Object callback, @Nullable Object receiver, @Nullable Object[] arguments) {
        final var method = method(callback.getClass());
        if (null == method) {
            throw new IllegalArgumentException("Expected a function: " + callback);
        }
        return invoke(method, callback, arguments);
    }

    private static @Nullable Object invoke(Method method, Object receiver, @Nullable Object[] arguments) {
        final var parameters = method.getParameterTypes();
        final var inputs = Arrays.copyOf(arguments, parameters.length);
        for (int i = 0; i < parameters.length; i++) {
            if (i >= arguments.length && Object.class == parameters[i]) {
                inputs[i] = RuntimeValues.undefined();
            } else if (JsError.class == parameters[i]) {
                inputs[i] = JsError.fromThrown(inputs[i]);
            }
        }
        try {
            return method.invoke(receiver, inputs);
        } catch (InvocationTargetException error) {
            throw Reconciler.unchecked(error.getTargetException());
        } catch (IllegalAccessException error) {
            throw new IllegalStateException(error);
        }
    }

    private static @Nullable Method method(Class<?> type) {
        final var interfaces = type.getInterfaces();
        Arrays.sort(interfaces, Comparator.comparing(Class::getName));
        for (final var contract : interfaces) {
            if (contract.isAnnotationPresent(JsFunction.class)) {
                for (final var method : contract.getMethods()) {
                    if (Modifier.isAbstract(method.getModifiers()) && method.trySetAccessible()) {
                        return method;
                    }
                }
            }
            final var inherited = method(contract);
            if (null != inherited) {
                return inherited;
            }
        }
        final var parent = type.getSuperclass();
        return null == parent ? null : method(parent);
    }
}
