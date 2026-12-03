package react4j.dom.events;

import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsPackage;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;

public class SyntheticEvent<E extends Event> {
    private static final boolean DEVELOPMENT = "development".equals(System.getProperty("react4j.environment"));
    private boolean bubbles;
    private boolean cancelable;
    private @Nullable Element currentTarget;
    private boolean defaultPrevented;
    private int eventPhase;
    private boolean trusted;
    private @Nullable E nativeEvent;
    private @Nullable Element target;
    private double timeStamp;
    private @Nullable String type;
    private boolean propagationStopped;
    private boolean persistent;
    private boolean released;

    void initialize(
            final Element target,
            final String type,
            final E event,
            @Nullable final EventTarget relatedTarget,
            @Nullable final Object data) {
        final var source = Js.<JsPropertyMap<@Nullable Object>>uncheckedCast(event);
        this.target = target;
        this.type = type;
        nativeEvent = event;
        bubbles = flag(source, "bubbles");
        cancelable = flag(source, "cancelable");
        eventPhase = number(source, "eventPhase");
        trusted = flag(source, "isTrusted");
        final var stamp = source.get("timeStamp");
        timeStamp = Js.isTruthy(stamp) ? Js.asDouble(stamp) : now();
        final var prevented = source.get("defaultPrevented");
        defaultPrevented =
                null != prevented ? Js.isTruthy(prevented) : Js.isTripleEqual(false, source.get("returnValue"));
        propagationStopped = false;
        persistent = false;
        released = false;
    }

    void setCurrentTarget(@Nullable final Element target) {
        currentTarget = target;
    }

    boolean isPersistent() {
        return persistent;
    }

    void release() {
        bubbles = false;
        cancelable = false;
        currentTarget = null;
        defaultPrevented = false;
        eventPhase = 0;
        trusted = false;
        nativeEvent = null;
        target = null;
        timeStamp = 0;
        type = null;
        propagationStopped = false;
        released = true;
    }

    public void preventDefault() {
        checkReleased("preventDefault", true);
        final var event = nativeEvent;
        if (null != event) {
            final var source = Js.<JsPropertyMap<@Nullable Object>>uncheckedCast(event);
            if (flag(source, "preventDefault")) {
                event.preventDefault();
            } else {
                source.set("returnValue", false);
            }
            defaultPrevented = true;
        }
    }

    public boolean isDefaultPrevented() {
        checkReleased("isDefaultPrevented", true);
        return defaultPrevented;
    }

    public boolean isPropagationStopped() {
        checkReleased("isPropagationStopped", true);
        return propagationStopped;
    }

    public void stopPropagation() {
        checkReleased("stopPropagation", true);
        final var event = nativeEvent;
        if (null != event) {
            final var source = Js.<JsPropertyMap<@Nullable Object>>uncheckedCast(event);
            if (flag(source, "stopPropagation")) {
                event.stopPropagation();
            } else {
                source.set("cancelBubble", true);
            }
            propagationStopped = true;
        }
    }

    public void persist() {
        persistent = true;
    }

    public final boolean isBubbles() {
        checkReleased("bubbles", false);
        return bubbles;
    }

    public final boolean isCancelable() {
        checkReleased("cancelable", false);
        return cancelable;
    }

    public final Element getCurrentTarget() {
        checkReleased("currentTarget", false);
        return Js.uncheckedCast(currentTarget);
    }

    public final int getEventPhase() {
        checkReleased("eventPhase", false);
        return eventPhase;
    }

    public final boolean isTrusted() {
        checkReleased("isTrusted", false);
        return trusted;
    }

    public final E getNativeEvent() {
        checkReleased("nativeEvent", false);
        return Js.uncheckedCast(nativeEvent);
    }

    public final Element getTarget() {
        checkReleased("target", false);
        return Js.uncheckedCast(target);
    }

    public final double getTimeStamp() {
        checkReleased("timeStamp", false);
        return timeStamp;
    }

    public final String getType() {
        checkReleased("type", false);
        return Js.uncheckedCast(type);
    }

    final boolean modifierState(final String key) {
        checkReleased("getModifierState", true);
        final var event = nativeEvent;
        if (null == event) {
            return false;
        }
        final var source = Js.<JsPropertyMap<@Nullable Object>>uncheckedCast(event);
        if ("function".equals(Js.typeof(source.get("getModifierState")))) {
            return event.getModifierState(key);
        }
        return switch (key) {
            case "Alt" -> flag(source, "altKey");
            case "Control" -> flag(source, "ctrlKey");
            case "Meta" -> flag(source, "metaKey");
            case "Shift" -> flag(source, "shiftKey");
            default -> false;
        };
    }

    static int number(final JsPropertyMap<@Nullable Object> source, final String property) {
        final var value = source.get(property);
        return "number".equals(Js.typeof(value)) ? (int) Js.asDouble(value) : 0;
    }

    static boolean flag(final JsPropertyMap<@Nullable Object> source, final String property) {
        return Js.isTruthy(source.get(property));
    }

    final void checkReleased(final String name, final boolean method) {
        if (DEVELOPMENT && released) {
            final var action = method ? "method" : "property";
            final var result = method ? "This is a no-op function" : "The value has been cleared";
            warn("Warning: This synthetic event is reused for performance reasons. If you're seeing this, you're "
                    + "accessing the " + action + " `" + name + "` on a released/nullified synthetic event. " + result
                    + ". If you must keep the original synthetic event around, use event.persist()."
                    + " See https://fb.me/react-event-pooling for more information.");
        }
    }

    @JsMethod(namespace = JsPackage.GLOBAL, name = "Date.now")
    private static native double now();

    @JsMethod(namespace = JsPackage.GLOBAL, name = "console.error")
    private static native void warn(String message);
}
