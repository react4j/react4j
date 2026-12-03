package react4j.dom.events;

import jsinterop.annotations.JsFunction;

@JsFunction
@FunctionalInterface
public interface DragEventHandler {
    @SuppressWarnings("unusable-by-js")
    void onDragEvent(DragEvent event);
}
