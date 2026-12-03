package react4j.dom.events;

import jsinterop.annotations.JsFunction;

@JsFunction
@FunctionalInterface
public interface FormEventHandler {
    @SuppressWarnings("unusable-by-js")
    void onFormEvent(FormEvent event);
}
