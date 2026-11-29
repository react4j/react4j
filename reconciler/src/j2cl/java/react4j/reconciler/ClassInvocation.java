package react4j.reconciler;

import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;
import jsinterop.base.Js;
import org.jspecify.annotations.Nullable;

final class ClassInvocation {
    private ClassInvocation() {}

    @JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "Function")
    private static final class NativeMethod {
        native @Nullable Object apply(@Nullable Object receiver, @Nullable Object[] args);
    }

    static @Nullable Object apply(Object callback, @Nullable Object receiver, @Nullable Object[] arguments) {
        return Js.<NativeMethod>uncheckedCast(callback).apply(receiver, arguments);
    }
}
