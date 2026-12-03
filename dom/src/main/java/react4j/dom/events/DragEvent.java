package react4j.dom.events;

import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;

public class DragEvent extends SyntheticEvent<Event> {
    private @Nullable DataTransfer dataTransfer;

    @Override
    void initialize(
            final Element target,
            final String type,
            final Event event,
            @Nullable final EventTarget relatedTarget,
            @Nullable final Object data) {
        super.initialize(target, type, event, relatedTarget, data);
        final var source = Js.<JsPropertyMap<@Nullable Object>>uncheckedCast(event);
        dataTransfer = Js.uncheckedCast(source.get("dataTransfer"));
    }

    @Override
    void release() {
        super.release();
        dataTransfer = null;
    }

    public final DataTransfer getDataTransfer() {
        checkReleased("dataTransfer", false);
        return Js.uncheckedCast(dataTransfer);
    }
}
