package react4j.dom.events;

import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;

public class CompositionEvent extends SyntheticEvent<Event> {
    private @Nullable String data;

    @Override
    void initialize(
            final Element target,
            final String type,
            final Event event,
            @Nullable final EventTarget relatedTarget,
            @Nullable final Object data) {
        super.initialize(target, type, event, relatedTarget, data);
        final var source = Js.<JsPropertyMap<@Nullable Object>>uncheckedCast(event);
        this.data = Js.uncheckedCast(null != data ? data : source.get("data"));
    }

    @Override
    void release() {
        super.release();
        data = null;
    }

    public final String getData() {
        checkReleased("data", false);
        return Js.uncheckedCast(data);
    }
}
