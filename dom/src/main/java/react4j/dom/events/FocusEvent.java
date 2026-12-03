package react4j.dom.events;

import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;

public class FocusEvent extends SyntheticEvent<Event> {
    private @Nullable EventTarget relatedTarget;

    @Override
    void initialize(
            final Element target,
            final String type,
            final Event event,
            @Nullable final EventTarget relatedTarget,
            @Nullable final Object data) {
        super.initialize(target, type, event, relatedTarget, data);
        final var source = Js.<JsPropertyMap<@Nullable Object>>uncheckedCast(event);
        this.relatedTarget = Js.uncheckedCast(source.get("relatedTarget"));
    }

    @Override
    void release() {
        super.release();
        relatedTarget = null;
    }

    public final @Nullable EventTarget getRelatedTarget() {
        checkReleased("relatedTarget", false);
        return relatedTarget;
    }
}
