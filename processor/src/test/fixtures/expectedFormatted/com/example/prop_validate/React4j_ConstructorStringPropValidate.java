package com.example.prop_validate;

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
    name = "com_example_prop_validate_ConstructorStringPropValidate",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_ConstructorStringPropValidate extends ConstructorStringPropValidate
    implements GeneratedView.Component {
  React4j_ConstructorStringPropValidate(
      final react4j.internal.NativeView $$react4j$$_nativeView, final @Nullable String myProp) {
    super(myProp);
  }

  private void $$react4j$$_validateInputValues(final JsPropertyMap<@Nullable Object> inputs) {
    final Object raw$myProp = inputs.get(Inputs.myProp);
    if (null != raw$myProp) {
      final var typed$myProp = Js.asString(raw$myProp);
      validateMyProp(typed$myProp);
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
    ((Arez_React4j_ConstructorStringPropValidate) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("ConstructorStringPropValidate", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String myProp = React.shouldMinimizeInputKeys() ? "a" : "myProp";

    private Inputs() {}
  }

  private static final class NativeView
      extends GeneratedView<React4j_ConstructorStringPropValidate> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            assert null != inputs;
            String myProp;
            if (React.shouldCheckInvariants()) {
              final var raw$myProp = inputs.getAsAny(Inputs.myProp);
              myProp = null != raw$myProp ? raw$myProp.asString() : null;
            } else {
              myProp = Js.uncheckedCast(inputs.getAsAny(Inputs.myProp));
            }
            final React4j_ConstructorStringPropValidate $$react4j$$_nativeView$view =
                new Arez_React4j_ConstructorStringPropValidate($$react4j$$_nativeView, myProp);
            if (React.shouldValidateInputValues()) {
              assert null != inputs;
              $$react4j$$_nativeView$view.$$react4j$$_validateInputValues(inputs);
            }
            return $$react4j$$_nativeView$view;
          },
          false);
    }
  }
}
