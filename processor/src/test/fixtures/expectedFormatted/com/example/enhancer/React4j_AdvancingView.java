package com.example.enhancer;

import arez.Disposable;
import arez.annotations.ArezComponent;
import arez.annotations.Feature;
import arez.annotations.SuppressArezWarnings;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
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
    name = "com_example_enhancer_AdvancingView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_AdvancingView<T extends AtomicInteger> extends AdvancingView<T>
    implements GeneratedView.Component {
  private final react4j.internal.NativeView $$react4j$$_nativeView;

  React4j_AdvancingView(
      final react4j.internal.NativeView $$react4j$$_nativeView, final int initialCount) {
    super(initialCount);
    this.$$react4j$$_nativeView = $$react4j$$_nativeView;
  }

  @Override
  String label() {
    return Objects.requireNonNull($$react4j$$_nativeView.requireInputs().getAsAny(Inputs.label))
        .asString();
  }

  private static void $$react4j$$_validateInputValues(
      final JsPropertyMap<@Nullable Object> inputs) {
    final Object raw$count = inputs.get(Inputs.count);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$count,
          () ->
              "Required input named 'count' is missing from view named 'AdvancingView' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$label = inputs.get(Inputs.label);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$label,
          () ->
              "Required input named 'label' is missing from view named 'AdvancingView' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
  }

  @Override
  public boolean $$react4j$$_shouldUpdateView(final JsPropertyMap<@Nullable Object> nextInputs) {
    if (React.shouldValidateInputValues()) {
      $$react4j$$_validateInputValues(nextInputs);
    }
    final JsPropertyMap<@Nullable Object> inputs = $$react4j$$_nativeView.requireInputs();
    if (!Js.isTripleEqual(inputs.get(Inputs.label), nextInputs.get(Inputs.label))) {
      return true;
    }
    return false;
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_AdvancingView) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("Advancing", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String count = React.shouldMinimizeInputKeys() ? "a" : "count";

    static final String label = React.shouldMinimizeInputKeys() ? "b" : "label";

    private Inputs() {}
  }

  private static final class NativeView<T extends AtomicInteger>
      extends GeneratedView<React4j_AdvancingView<T>> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            assert null != inputs;
            final var count =
                Objects.requireNonNull(inputs.getAsAny(Inputs.count)).asInt();
            final React4j_AdvancingView<T> $$react4j$$_nativeView$view =
                new Arez_React4j_AdvancingView<T>($$react4j$$_nativeView, count);
            if (React.shouldValidateInputValues()) {
              assert null != inputs;
              React4j_AdvancingView.$$react4j$$_validateInputValues(inputs);
            }
            return $$react4j$$_nativeView$view;
          },
          false);
    }
  }
}
