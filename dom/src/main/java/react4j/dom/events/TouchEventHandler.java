package react4j.dom.events;

import jsinterop.annotations.JsFunction;

@JsFunction
@FunctionalInterface
public interface TouchEventHandler {
    @SuppressWarnings("unusable-by-js")
    void onTouchEvent(TouchEvent event);
}
