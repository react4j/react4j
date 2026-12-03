package react4j.dom.events;

import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;

public class WheelEvent extends SyntheticEvent<Event> {
    private int deltaMode;
    private int deltaX;
    private int deltaY;
    private int deltaZ;

    @Override
    void initialize(
            final Element target,
            final String type,
            final Event event,
            @Nullable final EventTarget relatedTarget,
            @Nullable final Object data) {
        super.initialize(target, type, event, relatedTarget, data);
        final var source = Js.<JsPropertyMap<@Nullable Object>>uncheckedCast(event);
        deltaMode = number(source, "deltaMode");
        deltaX = wheelDelta(source, "deltaX", "wheelDeltaX");
        deltaY = wheelDelta(source, "deltaY", source.has("wheelDeltaY") ? "wheelDeltaY" : "wheelDelta");
        deltaZ = number(source, "deltaZ");
    }

    @Override
    void release() {
        super.release();
        deltaMode = 0;
        deltaX = 0;
        deltaY = 0;
        deltaZ = 0;
    }

    private static int wheelDelta(
            final JsPropertyMap<@Nullable Object> source, final String property, final String legacyProperty) {
        return source.has(property) ? number(source, property) : -number(source, legacyProperty);
    }

    public final int getDeltaMode() {
        checkReleased("deltaMode", false);
        return deltaMode;
    }

    public final int getDeltaX() {
        checkReleased("deltaX", false);
        return deltaX;
    }

    public final int getDeltaY() {
        checkReleased("deltaY", false);
        return deltaY;
    }

    public final int getDeltaZ() {
        checkReleased("deltaZ", false);
        return deltaZ;
    }
}
