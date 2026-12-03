package react4j;

import static react4j.ElementInputs.inputs;

import javaemul.internal.annotations.DoNotAutobox;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.internal.CurrentOwner;

@NullMarked
public final class FixtureElement {
    private FixtureElement() {}

    @SuppressWarnings("NullAway")
    public static ReactElement create(
            @Nullable Object type, @Nullable String key, @Nullable Object ref, JsPropertyMap<@Nullable Object> inputs) {
        return ReactElement.createRawElement(type, key, ref, inputs);
    }

    public static ReactElement withType(ReactElement element, @Nullable Object type) {
        return derive(element, type, element.ref(), element.owner());
    }

    public static ReactElement withRef(ReactElement element, @Nullable Object ref) {
        return derive(element, element.type(), ref, element.owner());
    }

    public static <T extends ReactElement> T withInput(T element, String name, @DoNotAutobox @Nullable Object value) {
        inputs(element).set(name, value);
        return element;
    }

    public static ReactElement withOwner(ReactElement element, @Nullable Object owner) {
        return derive(element, element.type(), element.ref(), owner);
    }

    private static ReactElement derive(
            ReactElement element, @Nullable Object type, @Nullable Object ref, @Nullable Object owner) {
        final var previous = CurrentOwner.swap(owner);
        try {
            return create(type, element.key(), ref, inputs(element));
        } finally {
            CurrentOwner.swap(previous);
        }
    }
}
