package react4j.dom.events;

import jsinterop.annotations.JsFunction;

@JsFunction
@FunctionalInterface
public interface UIEventHandler {
    @SuppressWarnings("unusable-by-js")
    void onUIEvent(UIEvent event);
}
