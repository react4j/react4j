package com.example.inject;

import arez.Disposable;
import arez.annotations.ArezComponent;
import arez.annotations.Feature;
import arez.annotations.SuppressArezWarnings;
import java.util.Objects;
import javax.annotation.processing.Generated;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.realityforge.braincheck.Guards;
import react4j.React;
import react4j.ReactNode;
import react4j.Renderable;
import react4j.internal.GeneratedView;
import react4j.internal.ViewConstructorFunction;

@NullMarked
@SuppressArezWarnings({"Arez:UnnecessaryDefault", "Arez:UnnecessaryAllowEmpty"})
@ArezComponent(
    name = "com_example_inject_ConstructorInputAndInjectArezComponentTypeComponent",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_ConstructorInputAndInjectArezComponentTypeComponent
    extends ConstructorInputAndInjectArezComponentTypeComponent implements GeneratedView.Component {
  React4j_ConstructorInputAndInjectArezComponentTypeComponent(
      final react4j.internal.NativeView $$react4j$$_nativeView,
      final String someParam,
      final ConstructorInputAndInjectArezComponentTypeComponent.Model model) {
    super(someParam, model);
  }

  private static void $$react4j$$_validateInputValues(
      final JsPropertyMap<@Nullable Object> inputs) {
    final Object raw$model = inputs.get(Inputs.model);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$model,
          () ->
              "Required input named 'model' is missing from view named 'ConstructorInputAndInjectArezComponentTypeComponent' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
  }

  @Override
  public boolean $$react4j$$_shouldUpdateView(final JsPropertyMap<@Nullable Object> nextInputs) {
    if (React.shouldValidateInputValues()) {
      $$react4j$$_validateInputValues(nextInputs);
    }
    return false;
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_ConstructorInputAndInjectArezComponentTypeComponent) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE = ViewConstructorFunction.named(
        "ConstructorInputAndInjectArezComponentTypeComponent", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String model = React.shouldMinimizeInputKeys() ? "a" : "model";

    private Inputs() {}
  }

  private static final class NativeView
      extends GeneratedView<React4j_ConstructorInputAndInjectArezComponentTypeComponent> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            assert null != inputs;
            final React4j_ConstructorInputAndInjectArezComponentTypeComponent
                $$react4j$$_nativeView$view = Disposable.isDisposed(
                        Objects.requireNonNull(inputs.getAsAny(Inputs.model)).cast())
                    ? null
                    : React4j_ConstructorInputAndInjectArezComponentTypeComponentFactory.create(
                        $$react4j$$_nativeView);
            if (React.shouldValidateInputValues()) {
              assert null != inputs;
              React4j_ConstructorInputAndInjectArezComponentTypeComponent
                  .$$react4j$$_validateInputValues(inputs);
            }
            return $$react4j$$_nativeView$view;
          },
          true);
    }
  }
}
