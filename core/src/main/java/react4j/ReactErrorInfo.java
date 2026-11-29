package react4j;

import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "Object")
public class ReactErrorInfo {
    @JsOverlay
    public static ReactErrorInfo fromStack(String stack) {
        final var info = new ReactErrorInfo();
        info.componentStack = stack;
        return info;
    }

    @SuppressWarnings({"NullAway.Init", "unused"})
    public String componentStack;
}
