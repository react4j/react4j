package react4j.dom.events;

import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;

public class ClipboardEvent extends SyntheticEvent<Event> {
    private @Nullable DataTransfer clipboardData;

    @Override
    void initialize(
            final Element target,
            final String type,
            final Event event,
            @Nullable final EventTarget relatedTarget,
            @Nullable final Object data) {
        super.initialize(target, type, event, relatedTarget, data);
        final var source = Js.<JsPropertyMap<@Nullable Object>>uncheckedCast(event);
        clipboardData = Js.uncheckedCast(
                source.has("clipboardData")
                        ? source.get("clipboardData")
                        : Js.global().get("clipboardData"));
    }

    @Override
    void release() {
        super.release();
        clipboardData = null;
    }

    public final DataTransfer getClipboardData() {
        checkReleased("clipboardData", false);
        return Js.uncheckedCast(clipboardData);
    }
}
