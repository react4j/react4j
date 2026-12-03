package com.example.jspecify;

import arez.Disposable;
import arez.annotations.ArezComponent;
import arez.annotations.Feature;
import arez.annotations.SuppressArezWarnings;
import java.util.Objects;
import javax.annotation.processing.Generated;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.React;
import react4j.ReactNode;
import react4j.Renderable;
import react4j.internal.GeneratedView;
import react4j.internal.ViewConstructorFunction;

@NullMarked
@SuppressArezWarnings({"Arez:UnnecessaryDefault", "Arez:UnnecessaryAllowEmpty"})
@ArezComponent(
    name = "com_example_jspecify_ParametricConstructorView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_ParametricConstructorView<T extends @Nullable Object>
    extends ParametricConstructorView<T> implements GeneratedView.Component {
  React4j_ParametricConstructorView(
      final react4j.internal.NativeView $$react4j$$_nativeView, final T value) {
    super(value);
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_ParametricConstructorView) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("ParametricConstructor", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String value = React.shouldMinimizeInputKeys() ? "a" : "value";

    private Inputs() {}
  }

  private static final class NativeView<T extends @Nullable Object>
      extends GeneratedView<React4j_ParametricConstructorView<T>> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            assert null != inputs;
            final T value =
                Objects.requireNonNull(inputs.getAsAny(Inputs.value)).cast();
            return new Arez_React4j_ParametricConstructorView<T>($$react4j$$_nativeView, value);
          },
          false);
    }
  }
}
