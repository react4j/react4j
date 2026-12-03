package react4j.dom.events;

import jsinterop.annotations.JsFunction;

@JsFunction
@FunctionalInterface
public interface ClipboardEventHandler {
    @SuppressWarnings("unusable-by-js")
    void onClipboardEvent(ClipboardEvent event);
}
