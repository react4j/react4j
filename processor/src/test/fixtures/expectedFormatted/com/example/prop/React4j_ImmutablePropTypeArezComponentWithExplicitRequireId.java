package com.example.prop;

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
    name = "com_example_prop_ImmutablePropTypeArezComponentWithExplicitRequireId",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_ImmutablePropTypeArezComponentWithExplicitRequireId
    extends ImmutablePropTypeArezComponentWithExplicitRequireId implements GeneratedView.Component {
  React4j_ImmutablePropTypeArezComponentWithExplicitRequireId(
      final react4j.internal.NativeView $$react4j$$_nativeView,
      final ImmutablePropTypeArezComponentWithExplicitRequireId.@Nullable MyComponent myProp) {
    super(myProp);
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_ImmutablePropTypeArezComponentWithExplicitRequireId) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE = ViewConstructorFunction.named(
        "ImmutablePropTypeArezComponentWithExplicitRequireId", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String myProp = React.shouldMinimizeInputKeys() ? "a" : "myProp";

    private Inputs() {}
  }

  private static final class NativeView
      extends GeneratedView<React4j_ImmutablePropTypeArezComponentWithExplicitRequireId> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            assert null != inputs;
            ImmutablePropTypeArezComponentWithExplicitRequireId.MyComponent myProp;
            if (React.shouldCheckInvariants()) {
              final var raw$myProp = inputs.getAsAny(Inputs.myProp);
              myProp = null != raw$myProp ? raw$myProp.cast() : null;
            } else {
              myProp = Js.uncheckedCast(inputs.getAsAny(Inputs.myProp));
            }
            return Disposable.isDisposed(Js.uncheckedCast(inputs.getAsAny(Inputs.myProp)))
                ? null
                : new Arez_React4j_ImmutablePropTypeArezComponentWithExplicitRequireId(
                    $$react4j$$_nativeView, myProp);
          },
          true);
    }
  }
}
