package react4j.dom.events;

import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;

/** Internal bridge between the DOM dispatcher and Java synthetic events. */
public final class SyntheticEvents {
    private SyntheticEvents() {}

    public static void initialize(
            final SyntheticEvent<Event> event,
            final Element target,
            final String type,
            final Event nativeEvent,
            @Nullable final EventTarget relatedTarget,
            @Nullable final Object data) {
        event.initialize(target, type, nativeEvent, relatedTarget, data);
    }

    public static void setCurrentTarget(final SyntheticEvent<?> event, @Nullable final Element target) {
        event.setCurrentTarget(target);
    }

    public static boolean recycle(final SyntheticEvent<?> event) {
        if (event.isPersistent()) {
            return false;
        }
        event.release();
        return true;
    }

    public static int keyPressCharacterCode(final Event nativeEvent) {
        return KeyboardEvent.charCode(Js.<JsPropertyMap<@Nullable Object>>uncheckedCast(nativeEvent));
    }
}
