package com.example.optional_props;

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
    name = "com_example_optional_props_RequiredChildrenWithOptionalAndRequired",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_RequiredChildrenWithOptionalAndRequired
    extends RequiredChildrenWithOptionalAndRequired implements GeneratedView.Component {
  private final react4j.internal.NativeView $$react4j$$_nativeView;

  React4j_RequiredChildrenWithOptionalAndRequired(
      final react4j.internal.NativeView $$react4j$$_nativeView) {
    this.$$react4j$$_nativeView = $$react4j$$_nativeView;
  }

  @Override
  @Nullable
  String getMyProp() {
    if (React.shouldCheckInvariants()) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.myProp);
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast($$react4j$$_nativeView.requireInputs().getAsAny(Inputs.myProp));
    }
  }

  @Override
  @Nullable
  String getMyRequiredProp() {
    if (React.shouldCheckInvariants()) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.myRequiredProp);
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast(
          $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.myRequiredProp));
    }
  }

  @Override
  ReactNode @Nullable [] getChildren() {
    if (React.shouldCheckInvariants()) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.children);
      return null != value ? value.cast() : null;
    } else {
      return Js.uncheckedCast($$react4j$$_nativeView.requireInputs().getAsAny(Inputs.children));
    }
  }

  @Override
  public boolean $$react4j$$_shouldUpdateView(final JsPropertyMap<@Nullable Object> nextInputs) {
    final JsPropertyMap<@Nullable Object> inputs = $$react4j$$_nativeView.requireInputs();
    if (!Js.isTripleEqual(inputs.get(Inputs.myProp), nextInputs.get(Inputs.myProp))) {
      return true;
    }
    if (!Js.isTripleEqual(
        inputs.get(Inputs.myRequiredProp), nextInputs.get(Inputs.myRequiredProp))) {
      return true;
    }
    if (!Js.isTripleEqual(inputs.get(Inputs.children), nextInputs.get(Inputs.children))) {
      return true;
    }
    return false;
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_RequiredChildrenWithOptionalAndRequired) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("RequiredChildrenWithOptionalAndRequired", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String myProp = React.shouldMinimizeInputKeys() ? "a" : "myProp";

    static final String myRequiredProp = React.shouldMinimizeInputKeys() ? "b" : "myRequiredProp";

    static final String children = "children";

    private Inputs() {}
  }

  private static final class NativeView
      extends GeneratedView<React4j_RequiredChildrenWithOptionalAndRequired> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          ($$react4j$$_nativeView, inputs) ->
              new Arez_React4j_RequiredChildrenWithOptionalAndRequired($$react4j$$_nativeView),
          false);
    }
  }
}
