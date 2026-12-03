package react4j.dom.events;

import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;

public class UIEvent extends SyntheticEvent<Event> {
    private int detail;

    private @Nullable AbstractView view;

    @Override
    void initialize(
            final Element target,
            final String type,
            final Event event,
            @Nullable final EventTarget relatedTarget,
            @Nullable final Object data) {
        super.initialize(target, type, event, relatedTarget, data);
        final var source = Js.<JsPropertyMap<@Nullable Object>>uncheckedCast(event);
        detail = number(source, "detail");
        view = Js.uncheckedCast(source.get("view"));
    }

    @Override
    void release() {
        super.release();
        detail = 0;
        view = null;
    }

    public final int getDetail() {
        checkReleased("detail", false);
        return detail;
    }

    public final AbstractView getView() {
        checkReleased("view", false);
        return Js.uncheckedCast(view);
    }
}
