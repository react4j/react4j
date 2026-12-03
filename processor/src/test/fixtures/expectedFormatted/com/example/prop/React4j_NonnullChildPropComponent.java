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
    name = "com_example_prop_NonnullChildPropComponent",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_NonnullChildPropComponent extends NonnullChildPropComponent
    implements GeneratedView.Component {
  private final react4j.internal.NativeView $$react4j$$_nativeView;

  React4j_NonnullChildPropComponent(final react4j.internal.NativeView $$react4j$$_nativeView) {
    this.$$react4j$$_nativeView = $$react4j$$_nativeView;
  }

  @Override
  ReactNode getChild() {
    return Objects.requireNonNull($$react4j$$_nativeView.requireInputs().getAsAny(Inputs.child))
        .cast();
  }

  private static void $$react4j$$_validateInputValues(
      final JsPropertyMap<@Nullable Object> inputs) {
    final Object raw$child = inputs.get(Inputs.child);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$child,
          () ->
              "Required input named 'child' is missing from view named 'NonnullChildPropComponent' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
  }

  @Override
  public boolean $$react4j$$_shouldUpdateView(final JsPropertyMap<@Nullable Object> nextInputs) {
    if (React.shouldValidateInputValues()) {
      $$react4j$$_validateInputValues(nextInputs);
    }
    final JsPropertyMap<@Nullable Object> inputs = $$react4j$$_nativeView.requireInputs();
    if (!Js.isTripleEqual(inputs.get(Inputs.child), nextInputs.get(Inputs.child))) {
      return true;
    }
    return false;
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_NonnullChildPropComponent) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("NonnullChildPropComponent", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String child = "children";

    private Inputs() {}
  }

  private static final class NativeView extends GeneratedView<React4j_NonnullChildPropComponent> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            final React4j_NonnullChildPropComponent $$react4j$$_nativeView$view =
                new Arez_React4j_NonnullChildPropComponent($$react4j$$_nativeView);
            if (React.shouldValidateInputValues()) {
              assert null != inputs;
              React4j_NonnullChildPropComponent.$$react4j$$_validateInputValues(inputs);
            }
            return $$react4j$$_nativeView$view;
          },
          false);
    }
  }
}
