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
    name = "com_example_optional_props_RequiredChildrenWithManyRequired",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_RequiredChildrenWithManyRequired extends RequiredChildrenWithManyRequired
    implements GeneratedView.Component {
  private final react4j.internal.NativeView $$react4j$$_nativeView;

  React4j_RequiredChildrenWithManyRequired(
      final react4j.internal.NativeView $$react4j$$_nativeView) {
    this.$$react4j$$_nativeView = $$react4j$$_nativeView;
  }

  @Override
  @Nullable
  String getMyRequiredProp1() {
    if (React.shouldCheckInvariants()) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.myRequiredProp1);
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast(
          $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.myRequiredProp1));
    }
  }

  @Override
  @Nullable
  String getMyRequiredProp2() {
    if (React.shouldCheckInvariants()) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.myRequiredProp2);
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast(
          $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.myRequiredProp2));
    }
  }

  @Override
  @Nullable
  String getMyRequiredProp3() {
    if (React.shouldCheckInvariants()) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.myRequiredProp3);
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast(
          $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.myRequiredProp3));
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
    if (!Js.isTripleEqual(
        inputs.get(Inputs.myRequiredProp1), nextInputs.get(Inputs.myRequiredProp1))) {
      return true;
    }
    if (!Js.isTripleEqual(
        inputs.get(Inputs.myRequiredProp2), nextInputs.get(Inputs.myRequiredProp2))) {
      return true;
    }
    if (!Js.isTripleEqual(
        inputs.get(Inputs.myRequiredProp3), nextInputs.get(Inputs.myRequiredProp3))) {
      return true;
    }
    if (!Js.isTripleEqual(inputs.get(Inputs.children), nextInputs.get(Inputs.children))) {
      return true;
    }
    return false;
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_RequiredChildrenWithManyRequired) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("RequiredChildrenWithManyRequired", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String myRequiredProp1 = React.shouldMinimizeInputKeys() ? "a" : "myRequiredProp1";

    static final String myRequiredProp2 = React.shouldMinimizeInputKeys() ? "b" : "myRequiredProp2";

    static final String myRequiredProp3 = React.shouldMinimizeInputKeys() ? "c" : "myRequiredProp3";

    static final String children = "children";

    private Inputs() {}
  }

  private static final class NativeView
      extends GeneratedView<React4j_RequiredChildrenWithManyRequired> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          ($$react4j$$_nativeView, inputs) ->
              new Arez_React4j_RequiredChildrenWithManyRequired($$react4j$$_nativeView),
          false);
    }
  }
}
