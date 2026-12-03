package react4j.internal;

import arez.Disposable;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;
import react4j.ReactNode;

/** Common bridge between generated component implementations and the renderer. */
public class GeneratedView<V extends GeneratedView.Component> extends NativeView
        implements OnShouldComponentUpdate, OnComponentWillUnmount {
    private final @Nullable V view;
    private final boolean checkDisposed;

    protected GeneratedView(
            @Nullable JsPropertyMap<@Nullable Object> inputs, Factory<V> factory, boolean checkDisposed) {
        super(inputs);
        this.view = factory.create(this, inputs);
        this.checkDisposed = checkDisposed;
    }

    protected final @Nullable V activeView() {
        return null != view && (!checkDisposed || Disposable.isNotDisposed(view)) ? view : null;
    }

    @Override
    public final @Nullable ReactNode render() {
        final var active = activeView();
        return null == active ? null : active.$$react4j$$_renderView();
    }

    @Override
    public final boolean shouldComponentUpdate(JsPropertyMap<@Nullable Object> inputs) {
        final var active = activeView();
        return null != active && active.$$react4j$$_shouldUpdateView(inputs);
    }

    @Override
    public final void componentWillUnmount() {
        final var active = activeView();
        if (null != active) {
            active.$$react4j$$_componentWillUnmount();
        }
    }

    @FunctionalInterface
    public interface Factory<V extends Component> {
        @Nullable
        V create(NativeView nativeView, @Nullable JsPropertyMap<@Nullable Object> inputs);
    }

    public interface Component {
        default @Nullable ReactNode $$react4j$$_renderView() {
            return null;
        }

        default boolean $$react4j$$_shouldUpdateView(JsPropertyMap<@Nullable Object> inputs) {
            return false;
        }

        void $$react4j$$_componentWillUnmount();
    }
}
