package com.example.prop;

import arez.Disposable;
import arez.annotations.ArezComponent;
import arez.annotations.Feature;
import arez.annotations.SuppressArezWarnings;
import java.util.Objects;
import javax.annotation.processing.Generated;
import jsinterop.base.Js;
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
    name = "com_example_prop_ImmutablePropTypes",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_ImmutablePropTypes extends ImmutablePropTypes
    implements GeneratedView.Component {
  React4j_ImmutablePropTypes(
      final react4j.internal.NativeView $$react4j$$_nativeView,
      final ImmutablePropTypes.@Nullable MyComponent myProp,
      final @Nullable String myOtherProp,
      final int stillAnotherProp,
      final ImmutablePropTypes.@Nullable KeyedComponent bobsProp,
      final ImmutablePropTypes.@Nullable Foo someProp,
      final @Nullable Object object) {
    super(myProp, myOtherProp, stillAnotherProp, bobsProp, someProp, object);
  }

  private static void $$react4j$$_validateInputValues(
      final JsPropertyMap<@Nullable Object> inputs) {
    final Object raw$stillAnotherProp = inputs.get(Inputs.stillAnotherProp);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$stillAnotherProp,
          () ->
              "Required input named 'stillAnotherProp' is missing from view named 'ImmutablePropTypes' so it was either incorrectly omitted or a null value has been incorrectly specified.");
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
    ((Arez_React4j_ImmutablePropTypes) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("ImmutablePropTypes", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String stillAnotherProp =
        React.shouldMinimizeInputKeys() ? "a" : "stillAnotherProp";

    static final String myProp = React.shouldMinimizeInputKeys() ? "b" : "myProp";

    static final String myOtherProp = React.shouldMinimizeInputKeys() ? "c" : "myOtherProp";

    static final String bobsProp = React.shouldMinimizeInputKeys() ? "d" : "bobsProp";

    static final String someProp = React.shouldMinimizeInputKeys() ? "e" : "someProp";

    static final String object = React.shouldMinimizeInputKeys() ? "f" : "object";

    private Inputs() {}
  }

  private static final class NativeView extends GeneratedView<React4j_ImmutablePropTypes> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            assert null != inputs;
            ImmutablePropTypes.MyComponent myProp;
            if (React.shouldCheckInvariants()) {
              final var raw$myProp = inputs.getAsAny(Inputs.myProp);
              myProp = null != raw$myProp ? raw$myProp.cast() : null;
            } else {
              myProp = Js.uncheckedCast(inputs.getAsAny(Inputs.myProp));
            }
            String myOtherProp;
            if (React.shouldCheckInvariants()) {
              final var raw$myOtherProp = inputs.getAsAny(Inputs.myOtherProp);
              myOtherProp = null != raw$myOtherProp ? raw$myOtherProp.asString() : null;
            } else {
              myOtherProp = Js.uncheckedCast(inputs.getAsAny(Inputs.myOtherProp));
            }
            final var stillAnotherProp =
                Objects.requireNonNull(inputs.getAsAny(Inputs.stillAnotherProp)).asInt();
            ImmutablePropTypes.KeyedComponent bobsProp;
            if (React.shouldCheckInvariants()) {
              final var raw$bobsProp = inputs.getAsAny(Inputs.bobsProp);
              bobsProp = null != raw$bobsProp ? raw$bobsProp.cast() : null;
            } else {
              bobsProp = Js.uncheckedCast(inputs.getAsAny(Inputs.bobsProp));
            }
            ImmutablePropTypes.Foo someProp;
            if (React.shouldCheckInvariants()) {
              final var raw$someProp = inputs.getAsAny(Inputs.someProp);
              someProp = null != raw$someProp ? raw$someProp.cast() : null;
            } else {
              someProp = Js.uncheckedCast(inputs.getAsAny(Inputs.someProp));
            }
            Object object;
            if (React.shouldCheckInvariants()) {
              final var raw$object = inputs.getAsAny(Inputs.object);
              object = null != raw$object ? raw$object.cast() : null;
            } else {
              object = Js.uncheckedCast(inputs.getAsAny(Inputs.object));
            }
            final React4j_ImmutablePropTypes $$react4j$$_nativeView$view =
                Disposable.isDisposed(Js.uncheckedCast(inputs.getAsAny(Inputs.myProp)))
                    ? null
                    : new Arez_React4j_ImmutablePropTypes(
                        $$react4j$$_nativeView,
                        myProp,
                        myOtherProp,
                        stillAnotherProp,
                        bobsProp,
                        someProp,
                        object);
            if (React.shouldValidateInputValues()) {
              assert null != inputs;
              React4j_ImmutablePropTypes.$$react4j$$_validateInputValues(inputs);
            }
            return $$react4j$$_nativeView$view;
          },
          true);
    }
  }
}
