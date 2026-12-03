package react4j.dom.events;

import jsinterop.annotations.JsFunction;

@JsFunction
@FunctionalInterface
public interface MouseEventHandler {
    @SuppressWarnings("unusable-by-js")
    void onMouseEvent(MouseEvent event);
}
