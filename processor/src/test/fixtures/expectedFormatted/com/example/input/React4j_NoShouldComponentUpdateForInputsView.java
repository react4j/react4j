package com.example.input;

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
    name = "com_example_input_NoShouldComponentUpdateForInputsView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_NoShouldComponentUpdateForInputsView
    extends NoShouldComponentUpdateForInputsView implements GeneratedView.Component {
  React4j_NoShouldComponentUpdateForInputsView(
      final react4j.internal.NativeView $$react4j$$_nativeView,
      final boolean paramZ,
      final boolean paramP) {
    super(paramZ, paramP);
  }

  private static void $$react4j$$_validateInputValues(
      final JsPropertyMap<@Nullable Object> inputs) {
    final Object raw$paramZ = inputs.get(Inputs.paramZ);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$paramZ,
          () ->
              "Required input named 'paramZ' is missing from view named 'NoShouldComponentUpdateForInputsView' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$paramP = inputs.get(Inputs.paramP);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$paramP,
          () ->
              "Required input named 'paramP' is missing from view named 'NoShouldComponentUpdateForInputsView' so it was either incorrectly omitted or a null value has been incorrectly specified.");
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
    ((Arez_React4j_NoShouldComponentUpdateForInputsView) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("NoShouldComponentUpdateForInputs", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String paramZ = React.shouldMinimizeInputKeys() ? "a" : "paramZ";

    static final String paramP = React.shouldMinimizeInputKeys() ? "b" : "paramP";

    private Inputs() {}
  }

  private static final class NativeView
      extends GeneratedView<React4j_NoShouldComponentUpdateForInputsView> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            assert null != inputs;
            final var paramZ =
                Objects.requireNonNull(inputs.getAsAny(Inputs.paramZ)).asBoolean();
            final var paramP =
                Objects.requireNonNull(inputs.getAsAny(Inputs.paramP)).asBoolean();
            final React4j_NoShouldComponentUpdateForInputsView $$react4j$$_nativeView$view =
                new Arez_React4j_NoShouldComponentUpdateForInputsView(
                    $$react4j$$_nativeView, paramZ, paramP);
            if (React.shouldValidateInputValues()) {
              assert null != inputs;
              React4j_NoShouldComponentUpdateForInputsView.$$react4j$$_validateInputValues(inputs);
            }
            return $$react4j$$_nativeView$view;
          },
          false);
    }
  }
}
