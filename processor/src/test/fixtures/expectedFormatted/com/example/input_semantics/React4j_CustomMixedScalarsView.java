package com.example.input_semantics;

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
    name = "com_example_input_semantics_CustomMixedScalarsView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_CustomMixedScalarsView extends CustomMixedScalarsView
    implements GeneratedView.Component {
  React4j_CustomMixedScalarsView(
      final react4j.internal.NativeView $$react4j$$_nativeView,
      final String[] values,
      final Object other) {
    super(values, other);
  }

  private static void $$react4j$$_validateInputValues(
      final JsPropertyMap<@Nullable Object> inputs) {
    final Object raw$values = inputs.get(Inputs.values);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$values,
          () ->
              "Required input named 'values' is missing from view named 'CustomMixedScalarsView' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$other = inputs.get(Inputs.other);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$other,
          () ->
              "Required input named 'other' is missing from view named 'CustomMixedScalarsView' so it was either incorrectly omitted or a null value has been incorrectly specified.");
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
    ((Arez_React4j_CustomMixedScalarsView) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("CustomMixedScalars", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String values = React.shouldMinimizeInputKeys() ? "a" : "values";

    static final String other = React.shouldMinimizeInputKeys() ? "b" : "other";

    private Inputs() {}
  }

  private static final class NativeView extends GeneratedView<React4j_CustomMixedScalarsView> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            assert null != inputs;
            final String[] values =
                Objects.requireNonNull(inputs.getAsAny(Inputs.values)).cast();
            final Object other =
                Objects.requireNonNull(inputs.getAsAny(Inputs.other)).cast();
            final React4j_CustomMixedScalarsView $$react4j$$_nativeView$view =
                new Arez_React4j_CustomMixedScalarsView($$react4j$$_nativeView, values, other);
            if (React.shouldValidateInputValues()) {
              assert null != inputs;
              React4j_CustomMixedScalarsView.$$react4j$$_validateInputValues(inputs);
            }
            return $$react4j$$_nativeView$view;
          },
          false);
    }
  }
}
