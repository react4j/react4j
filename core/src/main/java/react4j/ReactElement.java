package react4j;

import javaemul.internal.annotations.DoNotAutobox;
import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsProperty;
import jsinterop.annotations.JsType;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.Nullable;
import react4j.internal.CurrentOwner;
import react4j.internal.RuntimeValues;
import react4j.internal.ViewConstructorFunction;

/**
 * Element represents either a view or a host component.
 */
@SuppressWarnings("unused")
@JsType(isNative = true, name = "Object", namespace = JsPackage.GLOBAL)
public class ReactElement implements ReactNode {
    @JsProperty(name = "$$typeof")
    @SuppressWarnings("NullAway.Init")
    private Object typeof;

    @SuppressWarnings("NullAway.Init")
    private Object type;

    private @Nullable String key;
    private @Nullable Object ref;

    @JsProperty(name = "props")
    @SuppressWarnings("NullAway.Init")
    private JsPropertyMap<@Nullable Object> inputs;
    // The view responsible for creating this element.
    // can be null if create happens outside of a render method (i.e. at the top level).
    @Nullable
    private Object _owner;

    @JsOverlay
    @Contract(pure = true)
    public final ReactElement dup() {
        final var element = createRawNode(typeof, type);
        element.key = key;
        element.ref = ref;
        element.inputs = RuntimeValues.properties();
        inputs.forEach(key -> element.inputs.set(key, inputs.get(key)));
        return element;
    }

    @JsOverlay
    @Contract(pure = true)
    public static ReactElement createViewElement(final ViewConstructorFunction type) {
        @SuppressWarnings({"JavaExistingMethodCanBeUsed", "RedundantSuppression"})
        final var element = create(type);
        element.inputs = RuntimeValues.properties();
        element.key = null;
        element.ref = null;
        return element;
    }

    @JsOverlay
    @Contract(pure = true)
    static ReactElement createContextElement(final Object type) {
        final var element = create(type);
        element.inputs = RuntimeValues.properties();
        element.key = null;
        element.ref = null;
        return element;
    }

    @JsOverlay
    @Contract(pure = true)
    private static ReactElement create(final Object type) {
        return createRawNode(React.Element, type);
    }

    @JsOverlay
    @Contract(pure = true)
    private static ReactElement createRawNode(final Object typeof, final Object type) {
        final var element = new ReactElement();
        element.typeof = typeof;
        element.type = type;
        element._owner = CurrentOwner.get();
        return element;
    }

    @JsOverlay
    @Contract(pure = true)
    static ReactElement createRawElement(
            final Object type,
            @Nullable final String key,
            @Nullable final Object ref,
            final JsPropertyMap<@Nullable Object> inputs) {
        final var element = create(type);
        element.key = key;
        element.ref = ref;
        element.inputs = inputs;
        return element;
    }

    @JsOverlay
    public static ReactElement createFragment(@Nullable final String key, final @Nullable Renderable... children) {
        final var element = createRawNode(React.Element, React.Fragment);
        element.key = key;
        element.ref = null;
        element.inputs = RuntimeValues.properties();
        element.inputs.set("children", Renderable.toReactNodes(children));
        return element;
    }

    /**
     * Create a StrictMode component with the specified children.
     *
     * @param children the child nodes.
     * @return a new React.StrictMode component.
     */
    @JsOverlay
    public static ReactNode createStrictMode(final @Nullable Renderable... children) {
        final var inputs = RuntimeValues.properties();
        inputs.set("children", Renderable.toReactNodes(children));
        return createRawElement(React.StrictMode, null, null, inputs);
    }

    @JsOverlay
    public static ReactElement createSuspense(
            @Nullable final String key,
            @Nullable final Renderable fallback,
            final int maxTimeToFallback,
            final @Nullable Renderable... children) {
        final var fallbackNode = Renderable.toReactNode(fallback);
        final var childNodes = Renderable.toReactNodes(children);
        final var element = createRawNode(React.Element, React.Suspense);
        element.key = key;
        element.ref = null;
        element.inputs = RuntimeValues.properties();
        element.inputs.set("children", childNodes);
        element.inputs.set("fallback", fallbackNode);
        element.inputs.set("ms", maxTimeToFallback);
        return element;
    }

    @JsOverlay
    @Contract(pure = true)
    public static ReactElement createHostElement(
            final String type,
            @Nullable final String key,
            @Nullable final Object ref,
            final JsPropertyMap<@Nullable Object> inputs) {
        return createRawElement(type, key, ref, inputs);
    }

    @JsOverlay
    public static boolean isElement(@Nullable final Object node) {
        if (!RuntimeValues.IS_JAVASCRIPT) {
            return node instanceof ReactElement;
        }
        return null != node
                && "object".equals(Js.typeof(node))
                && React.Element == Js.<ReactElement>uncheckedCast(node).typeof;
    }

    /** Create the inner element for a resolved wrapper, preserving its creating owner and ref. */
    @JsOverlay
    public final ReactElement retarget(Object target, JsPropertyMap<@Nullable Object> props) {
        final var result = createRawElement(target, null, ref, props);
        result._owner = _owner;
        return result;
    }

    @JsOverlay
    public final Object type() {
        return type;
    }

    @JsOverlay
    public final @Nullable Object owner() {
        return _owner;
    }

    @JsOverlay
    public final @Nullable Object ref() {
        return ref;
    }

    @JsOverlay
    @Nullable
    @Contract(pure = true)
    public final String key() {
        return key;
    }

    @JsOverlay
    public final void setKey(@Nullable final String key) {
        this.key = key;
    }

    @JsOverlay
    @Contract(pure = true)
    public final JsPropertyMap<@Nullable Object> inputs() {
        return inputs;
    }

    @JsOverlay
    public final ReactElement input(final String key, @DoNotAutobox final @Nullable Object value) {
        inputs.set(key, value);
        return this;
    }

    @JsOverlay
    protected final void setInputs(final JsPropertyMap<@Nullable Object> inputs) {
        this.inputs = inputs;
    }
}
