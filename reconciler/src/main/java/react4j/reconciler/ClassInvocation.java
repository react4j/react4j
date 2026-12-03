package react4j.reconciler;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import jsinterop.annotations.JsFunction;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;
import jsinterop.base.Js;
import org.jspecify.annotations.Nullable;
import react4j.JsError;
import react4j.internal.RuntimeValues;

final class ClassInvocation {
    private static final InvocationProvider PROVIDER = new InvocationProvider();

    private ClassInvocation() {}

    static @Nullable Object apply(Object callback, @Nullable Object receiver, @Nullable Object[] arguments) {
        return PROVIDER.apply(callback, receiver, arguments);
    }

    private static final class InvocationProvider extends AbstractInvocationProvider {
        @GwtIncompatible
        @Override
        @Nullable
        Object apply(Object callback, @Nullable Object receiver, @Nullable Object[] arguments) {
            final var method = method(callback.getClass());
            if (null == method) {
                throw new IllegalArgumentException("Expected a function: " + callback);
            }
            return invoke(method, callback, arguments);
        }

        @GwtIncompatible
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

        @GwtIncompatible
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

    @SuppressWarnings("unused")
    private abstract static class AbstractInvocationProvider {
        @Nullable
        Object apply(Object callback, @Nullable Object receiver, @Nullable Object[] arguments) {
            return Js.<NativeMethod>uncheckedCast(callback).apply(receiver, arguments);
        }

        @JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "Function")
        private static final class NativeMethod {
            native @Nullable Object apply(@Nullable Object receiver, @Nullable Object[] args);
        }
    }
}
