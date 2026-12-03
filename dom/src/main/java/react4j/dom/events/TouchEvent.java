package react4j.dom.events;

import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;

public class TouchEvent extends SyntheticEvent<Event> {
    private boolean altKey;

    private @Nullable TouchList changedTouches;

    private boolean ctrlKey;
    private boolean metaKey;
    private boolean shiftKey;

    private @Nullable TouchList targetTouches;

    private @Nullable TouchList touches;

    @Override
    void initialize(
            final Element target,
            final String type,
            final Event event,
            @Nullable final EventTarget relatedTarget,
            @Nullable final Object data) {
        super.initialize(target, type, event, relatedTarget, data);
        final var source = Js.<JsPropertyMap<@Nullable Object>>uncheckedCast(event);
        altKey = flag(source, "altKey");
        changedTouches = Js.uncheckedCast(source.get("changedTouches"));
        ctrlKey = flag(source, "ctrlKey");
        metaKey = flag(source, "metaKey");
        shiftKey = flag(source, "shiftKey");
        targetTouches = Js.uncheckedCast(source.get("targetTouches"));
        touches = Js.uncheckedCast(source.get("touches"));
    }

    @Override
    void release() {
        super.release();
        altKey = false;
        changedTouches = null;
        ctrlKey = false;
        metaKey = false;
        shiftKey = false;
        targetTouches = null;
        touches = null;
    }

    public boolean getModifierState(final String key) {
        return modifierState(key);
    }

    public final boolean isAltKey() {
        checkReleased("altKey", false);
        return altKey;
    }

    public final TouchList getChangedTouches() {
        checkReleased("changedTouches", false);
        return Js.uncheckedCast(changedTouches);
    }

    public final boolean isCtrlKey() {
        checkReleased("ctrlKey", false);
        return ctrlKey;
    }

    public final boolean isMetaKey() {
        checkReleased("metaKey", false);
        return metaKey;
    }

    public final boolean isShiftKey() {
        checkReleased("shiftKey", false);
        return shiftKey;
    }

    public final TouchList getTargetTouches() {
        checkReleased("targetTouches", false);
        return Js.uncheckedCast(targetTouches);
    }

    public final TouchList getTouches() {
        checkReleased("touches", false);
        return Js.uncheckedCast(touches);
    }
}
