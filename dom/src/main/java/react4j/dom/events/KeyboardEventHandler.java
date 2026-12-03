package react4j.dom.events;

import jsinterop.annotations.JsFunction;

@JsFunction
@FunctionalInterface
public interface KeyboardEventHandler {
    @SuppressWarnings("unusable-by-js")
    void onKeyboardEvent(KeyboardEvent event);
}
