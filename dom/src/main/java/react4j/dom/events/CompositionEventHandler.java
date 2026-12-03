package react4j.dom.events;

import jsinterop.annotations.JsFunction;

@JsFunction
@FunctionalInterface
public interface CompositionEventHandler {
    @SuppressWarnings("unusable-by-js")
    void onCompositionEvent(CompositionEvent event);
}
