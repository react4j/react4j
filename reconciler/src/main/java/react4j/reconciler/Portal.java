package react4j.reconciler;

import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsProperty;
import jsinterop.annotations.JsType;
import jsinterop.base.Js;
import org.jspecify.annotations.Nullable;
import react4j.ReactNode;
import react4j.internal.RuntimeValues;

@SuppressWarnings("NullAway.Init")
@JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "Object")
public final class Portal implements ReactNode {
    @Nullable
    public String key;

    public Object containerInfo;

    public @Nullable ReactNode children;

    @JsProperty(name = "$$typeof")
    private Object marker;

    @JsOverlay
    public static Portal create(@Nullable ReactNode children, Object container) {
        final var portal = new Portal();
        portal.marker = RuntimeValues.symbol("react.portal");
        portal.key = null;
        portal.containerInfo = container;
        portal.children = children;
        return portal;
    }

    @JsOverlay
    public static boolean isPortal(Object candidate) {
        if (!RuntimeValues.IS_JAVASCRIPT) {
            return candidate instanceof Portal;
        }
        return "object".equals(Js.typeof(candidate))
                && RuntimeValues.symbol("react.portal") == Js.<Portal>uncheckedCast(candidate).marker;
    }

    /**
     * Objects of this class cannot be directly instantiated by the user.
     */
    private Portal() {}
}
