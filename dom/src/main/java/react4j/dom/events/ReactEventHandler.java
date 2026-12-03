package react4j.dom.events;

import jsinterop.annotations.JsFunction;

@JsFunction
@FunctionalInterface
public interface ReactEventHandler {
    // JsFunction provides the callback ABI used by DOM props. The payload is a Java object.
    @SuppressWarnings("unusable-by-js")
    void onReactEvent(SyntheticEvent<?> event);
}
