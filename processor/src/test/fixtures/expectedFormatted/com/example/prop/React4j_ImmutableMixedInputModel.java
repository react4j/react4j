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
    name = "com_example_prop_ImmutableMixedInputModel",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_ImmutableMixedInputModel extends ImmutableMixedInputModel
    implements GeneratedView.Component {
  private final react4j.internal.NativeView $$react4j$$_nativeView;

  React4j_ImmutableMixedInputModel(
      final react4j.internal.NativeView $$react4j$$_nativeView,
      final @Nullable String myImmutableProp) {
    super(myImmutableProp);
    this.$$react4j$$_nativeView = $$react4j$$_nativeView;
  }

  @Override
  @Nullable
  String getMyMutableProp() {
    if (React.shouldCheckInvariants()) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.myMutableProp);
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast(
          $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.myMutableProp));
    }
  }

  @Override
  public boolean $$react4j$$_shouldUpdateView(final JsPropertyMap<@Nullable Object> nextInputs) {
    final JsPropertyMap<@Nullable Object> inputs = $$react4j$$_nativeView.requireInputs();
    if (!Js.isTripleEqual(inputs.get(Inputs.myMutableProp), nextInputs.get(Inputs.myMutableProp))) {
      return true;
    }
    return false;
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_ImmutableMixedInputModel) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("ImmutableMixedInputModel", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String myImmutableProp = React.shouldMinimizeInputKeys() ? "a" : "myImmutableProp";

    static final String myMutableProp = React.shouldMinimizeInputKeys() ? "b" : "myMutableProp";

    private Inputs() {}
  }

  private static final class NativeView extends GeneratedView<React4j_ImmutableMixedInputModel> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            assert null != inputs;
            String myImmutableProp;
            if (React.shouldCheckInvariants()) {
              final var raw$myImmutableProp = inputs.getAsAny(Inputs.myImmutableProp);
              myImmutableProp = null != raw$myImmutableProp ? raw$myImmutableProp.asString() : null;
            } else {
              myImmutableProp = Js.uncheckedCast(inputs.getAsAny(Inputs.myImmutableProp));
            }
            return new Arez_React4j_ImmutableMixedInputModel(
                $$react4j$$_nativeView, myImmutableProp);
          },
          false);
    }
  }
}
