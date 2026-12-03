package com.example.input_semantics;

import arez.Disposable;
import arez.annotations.ArezComponent;
import arez.annotations.Feature;
import arez.annotations.SuppressArezWarnings;
import javax.annotation.processing.Generated;
import jsinterop.base.Js;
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
    name = "com_example_input_semantics_NullableArrayView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_NullableArrayView extends NullableArrayView
    implements GeneratedView.Component {
  React4j_NullableArrayView(
      final react4j.internal.NativeView $$react4j$$_nativeView,
      final @Nullable String @Nullable [] values) {
    super(values);
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_NullableArrayView) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("NullableArray", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String values = React.shouldMinimizeInputKeys() ? "a" : "values";

    private Inputs() {}
  }

  private static final class NativeView extends GeneratedView<React4j_NullableArrayView> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            assert null != inputs;
            @Nullable String[] values;
            if (React.shouldCheckInvariants()) {
              final var raw$values = inputs.getAsAny(Inputs.values);
              values = null != raw$values ? raw$values.cast() : null;
            } else {
              values = Js.uncheckedCast(inputs.getAsAny(Inputs.values));
            }
            return new Arez_React4j_NullableArrayView($$react4j$$_nativeView, values);
          },
          false);
    }
  }
}
