package react4j.dom.events;

import jsinterop.annotations.JsFunction;

@JsFunction
@FunctionalInterface
public interface FocusEventHandler {
    @SuppressWarnings("unusable-by-js")
    void onFocusEvent(FocusEvent event);
}
