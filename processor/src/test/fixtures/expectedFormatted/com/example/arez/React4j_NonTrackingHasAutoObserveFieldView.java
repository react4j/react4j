package com.example.arez;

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
    name = "com_example_arez_NonTrackingHasAutoObserveFieldView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_NonTrackingHasAutoObserveFieldView extends NonTrackingHasAutoObserveFieldView
    implements GeneratedView.Component {
  React4j_NonTrackingHasAutoObserveFieldView(
      final react4j.internal.NativeView $$react4j$$_nativeView,
      final NonTrackingHasAutoObserveFieldView.@Nullable Model model) {
    super(model);
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_NonTrackingHasAutoObserveFieldView) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("NonTrackingHasAutoObserveField", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String model = React.shouldMinimizeInputKeys() ? "a" : "model";

    private Inputs() {}
  }

  private static final class NativeView
      extends GeneratedView<React4j_NonTrackingHasAutoObserveFieldView> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            assert null != inputs;
            NonTrackingHasAutoObserveFieldView.Model model;
            if (React.shouldCheckInvariants()) {
              final var raw$model = inputs.getAsAny(Inputs.model);
              model = null != raw$model ? raw$model.cast() : null;
            } else {
              model = Js.uncheckedCast(inputs.getAsAny(Inputs.model));
            }
            return new Arez_React4j_NonTrackingHasAutoObserveFieldView(
                $$react4j$$_nativeView, model);
          },
          false);
    }
  }
}
