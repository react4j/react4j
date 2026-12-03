package react4j.dom.events;

import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;

public class MouseEvent extends SyntheticEvent<Event> {
    private boolean altKey;
    private int button;
    private int buttons;
    private int clientX;
    private int clientY;
    private boolean ctrlKey;
    private boolean metaKey;
    private int pageX;
    private int pageY;
    private @Nullable EventTarget relatedTarget;
    private int screenX;
    private int screenY;
    private boolean shiftKey;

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
        button = number(source, "button");
        buttons = number(source, "buttons");
        clientX = number(source, "clientX");
        clientY = number(source, "clientY");
        ctrlKey = flag(source, "ctrlKey");
        metaKey = flag(source, "metaKey");
        pageX = number(source, "pageX");
        pageY = number(source, "pageY");
        this.relatedTarget = relatedTarget;
        if (null == this.relatedTarget) {
            final var related = source.get("relatedTarget");
            if (Js.isTruthy(related)) {
                this.relatedTarget = Js.uncheckedCast(related);
            } else {
                final var from = source.get("fromElement");
                this.relatedTarget = Js.uncheckedCast(
                        Js.isTripleEqual(from, source.get("srcElement")) ? source.get("toElement") : from);
            }
        }
        screenX = number(source, "screenX");
        screenY = number(source, "screenY");
        shiftKey = flag(source, "shiftKey");
    }

    @Override
    void release() {
        super.release();
        altKey = false;
        button = 0;
        buttons = 0;
        clientX = 0;
        clientY = 0;
        ctrlKey = false;
        metaKey = false;
        pageX = 0;
        pageY = 0;
        relatedTarget = null;
        screenX = 0;
        screenY = 0;
        shiftKey = false;
    }

    public boolean getModifierState(final String key) {
        return modifierState(key);
    }

    public final boolean isAltKey() {
        checkReleased("altKey", false);
        return altKey;
    }

    public final int getButton() {
        checkReleased("button", false);
        return button;
    }

    public final int getButtons() {
        checkReleased("buttons", false);
        return buttons;
    }

    public final int getClientX() {
        checkReleased("clientX", false);
        return clientX;
    }

    public final int getClientY() {
        checkReleased("clientY", false);
        return clientY;
    }

    public final boolean isCtrlKey() {
        checkReleased("ctrlKey", false);
        return ctrlKey;
    }

    public final boolean isMetaKey() {
        checkReleased("metaKey", false);
        return metaKey;
    }

    public final int getPageX() {
        checkReleased("pageX", false);
        return pageX;
    }

    public final int getPageY() {
        checkReleased("pageY", false);
        return pageY;
    }

    public final @Nullable EventTarget getRelatedTarget() {
        checkReleased("relatedTarget", false);
        return relatedTarget;
    }

    public final int getScreenX() {
        checkReleased("screenX", false);
        return screenX;
    }

    public final int getScreenY() {
        checkReleased("screenY", false);
        return screenY;
    }

    public final boolean isShiftKey() {
        checkReleased("shiftKey", false);
        return shiftKey;
    }
}
