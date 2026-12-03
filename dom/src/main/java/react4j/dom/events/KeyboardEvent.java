package react4j.dom.events;

import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsPackage;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;

public class KeyboardEvent extends SyntheticEvent<Event> {
    private boolean altKey;
    private int charCode;
    private boolean ctrlKey;
    private @Nullable String key;
    private int keyCode;
    private @Nullable String locale;
    private int location;
    private boolean metaKey;
    private boolean repeat;
    private boolean shiftKey;
    private int which;

    @Override
    void initialize(
            final Element target,
            final String type,
            final Event event,
            @Nullable final EventTarget relatedTarget,
            @Nullable final Object data) {
        super.initialize(target, type, event, relatedTarget, data);
        final var source = Js.<JsPropertyMap<@Nullable Object>>uncheckedCast(event);
        final boolean keyPress = "keypress".equals(type);
        final int code = keyPress ? charCode(source) : number(source, "keyCode");
        altKey = flag(source, "altKey");
        charCode = keyPress ? code : 0;
        ctrlKey = flag(source, "ctrlKey");
        key = eventKey(source, keyPress, code);
        keyCode = keyPress ? 0 : code;
        locale = Js.uncheckedCast(source.get("locale"));
        location = number(source, "location");
        metaKey = flag(source, "metaKey");
        repeat = flag(source, "repeat");
        shiftKey = flag(source, "shiftKey");
        which = code;
    }

    @Override
    void release() {
        super.release();
        altKey = false;
        charCode = 0;
        ctrlKey = false;
        key = null;
        keyCode = 0;
        locale = null;
        location = 0;
        metaKey = false;
        repeat = false;
        shiftKey = false;
        which = 0;
    }

    static int charCode(final JsPropertyMap<@Nullable Object> event) {
        final int keyCode = number(event, "keyCode");
        final int charCode = event.has("charCode") ? number(event, "charCode") : keyCode;
        if (10 == charCode || 0 == charCode && 13 == keyCode) {
            return 13;
        }
        return 32 <= charCode || 13 == charCode ? charCode : 0;
    }

    private static String eventKey(
            final JsPropertyMap<@Nullable Object> event, final boolean keyPress, final int code) {
        final var key = event.get("key");
        if (null != key && !"".equals(key)) {
            final var text = stringify(key);
            final var normalized =
                    switch (text) {
                        case "Esc" -> "Escape";
                        case "Spacebar" -> " ";
                        case "Left" -> "ArrowLeft";
                        case "Up" -> "ArrowUp";
                        case "Right" -> "ArrowRight";
                        case "Down" -> "ArrowDown";
                        case "Del" -> "Delete";
                        case "Win" -> "OS";
                        case "Menu", "Apps" -> "ContextMenu";
                        case "Scroll" -> "ScrollLock";
                        case "MozPrintableKey" -> "Unidentified";
                        default -> text;
                    };
            if (!"Unidentified".equals(normalized)) {
                return normalized;
            }
        }
        if (keyPress) {
            return 13 == code ? "Enter" : String.valueOf((char) code);
        }
        if (112 <= code && code <= 123) {
            return "F" + (code - 111);
        }
        return switch (code) {
            case 8 -> "Backspace";
            case 9 -> "Tab";
            case 12 -> "Clear";
            case 13 -> "Enter";
            case 16 -> "Shift";
            case 17 -> "Control";
            case 18 -> "Alt";
            case 19 -> "Pause";
            case 20 -> "CapsLock";
            case 27 -> "Escape";
            case 32 -> " ";
            case 33 -> "PageUp";
            case 34 -> "PageDown";
            case 35 -> "End";
            case 36 -> "Home";
            case 37 -> "ArrowLeft";
            case 38 -> "ArrowUp";
            case 39 -> "ArrowRight";
            case 40 -> "ArrowDown";
            case 45 -> "Insert";
            case 46 -> "Delete";
            case 144 -> "NumLock";
            case 145 -> "ScrollLock";
            case 224 -> "Meta";
            default -> "Unidentified";
        };
    }

    @JsMethod(namespace = JsPackage.GLOBAL, name = "String")
    private static native String stringify(Object value);

    public boolean getModifierState(final String key) {
        return modifierState(key);
    }

    public final boolean isAltKey() {
        checkReleased("altKey", false);
        return altKey;
    }

    public final int getCharCode() {
        checkReleased("charCode", false);
        return charCode;
    }

    public final boolean isCtrlKey() {
        checkReleased("ctrlKey", false);
        return ctrlKey;
    }

    public final String getKey() {
        checkReleased("key", false);
        return Js.uncheckedCast(key);
    }

    public final int getKeyCode() {
        checkReleased("keyCode", false);
        return keyCode;
    }

    public final String getLocale() {
        checkReleased("locale", false);
        return Js.uncheckedCast(locale);
    }

    public final int getLocation() {
        checkReleased("location", false);
        return location;
    }

    public final boolean isMetaKey() {
        checkReleased("metaKey", false);
        return metaKey;
    }

    public final boolean isRepeat() {
        checkReleased("repeat", false);
        return repeat;
    }

    public final boolean isShiftKey() {
        checkReleased("shiftKey", false);
        return shiftKey;
    }

    public final int getWhich() {
        checkReleased("which", false);
        return which;
    }
}
