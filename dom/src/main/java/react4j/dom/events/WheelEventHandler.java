package react4j.dom.events;

import jsinterop.annotations.JsFunction;

@JsFunction
@FunctionalInterface
public interface WheelEventHandler {
    @SuppressWarnings("unusable-by-js")
    void onWheelEvent(WheelEvent event);
}
