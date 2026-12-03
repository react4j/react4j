package com.example.input_semantics;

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
import react4j.internal.OnComponentDidUpdate;
import react4j.internal.OnGetSnapshotBeforeUpdate;
import react4j.internal.ViewConstructorFunction;

@NullMarked
@SuppressArezWarnings({"Arez:UnnecessaryDefault", "Arez:UnnecessaryAllowEmpty"})
@ArezComponent(
    name = "com_example_input_semantics_DeepEqualityView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_DeepEqualityView extends DeepEqualityView
    implements GeneratedView.Component {
  private final react4j.internal.NativeView $$react4j$$_nativeView;

  React4j_DeepEqualityView(final react4j.internal.NativeView $$react4j$$_nativeView) {
    this.$$react4j$$_nativeView = $$react4j$$_nativeView;
  }

  @Override
  String[] values() {
    return Objects.requireNonNull($$react4j$$_nativeView.requireInputs().getAsAny(Inputs.values))
        .cast();
  }

  private static void $$react4j$$_validateInputValues(
      final JsPropertyMap<@Nullable Object> inputs) {
    final Object raw$values = inputs.get(Inputs.values);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$values,
          () ->
              "Required input named 'values' is missing from view named 'DeepEqualityView' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
  }

  @Override
  public boolean $$react4j$$_shouldUpdateView(final JsPropertyMap<@Nullable Object> nextInputs) {
    if (React.shouldValidateInputValues()) {
      $$react4j$$_validateInputValues(nextInputs);
    }
    final JsPropertyMap<@Nullable Object> inputs = $$react4j$$_nativeView.requireInputs();
    if (!Objects.deepEquals(
        Objects.requireNonNull(
            Js.<String[]>uncheckedCast(inputs.get(React4j_DeepEqualityView.Inputs.values))),
        Objects.requireNonNull(
            Js.<String[]>uncheckedCast(nextInputs.get(React4j_DeepEqualityView.Inputs.values))))) {
      return true;
    }
    return false;
  }

  private void $$react4j$$_componentPreUpdate(
      final @Nullable JsPropertyMap<@Nullable Object> prevInputs) {
    if (null != prevInputs) {
      final JsPropertyMap<@Nullable Object> inputs = $$react4j$$_nativeView.requireInputs();
      final var values = !Objects.deepEquals(
          Objects.requireNonNull(
              Js.<String[]>uncheckedCast(prevInputs.get(React4j_DeepEqualityView.Inputs.values))),
          Objects.requireNonNull(
              Js.<String[]>uncheckedCast(inputs.get(React4j_DeepEqualityView.Inputs.values))));
      if (values) {
        changed(Objects.requireNonNull(inputs.getAsAny(Inputs.values)).cast());
      }
    }
  }

  private void $$react4j$$_componentDidUpdate(
      final @Nullable JsPropertyMap<@Nullable Object> prevInputs) {
    if (null != prevInputs) {
      final JsPropertyMap<@Nullable Object> inputs = $$react4j$$_nativeView.requireInputs();
      final var values = !Objects.deepEquals(
          Objects.requireNonNull(
              Js.<String[]>uncheckedCast(prevInputs.get(React4j_DeepEqualityView.Inputs.values))),
          Objects.requireNonNull(
              Js.<String[]>uncheckedCast(inputs.get(React4j_DeepEqualityView.Inputs.values))));
      if (values) {
        after(Objects.requireNonNull(inputs.getAsAny(Inputs.values)).cast());
      }
    }
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_DeepEqualityView) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("DeepEquality", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String values = React.shouldMinimizeInputKeys() ? "a" : "values";

    private Inputs() {}
  }

  private static final class NativeView extends GeneratedView<React4j_DeepEqualityView>
      implements OnComponentDidUpdate, OnGetSnapshotBeforeUpdate {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            final React4j_DeepEqualityView $$react4j$$_nativeView$view =
                new Arez_React4j_DeepEqualityView($$react4j$$_nativeView);
            if (React.shouldValidateInputValues()) {
              assert null != inputs;
              React4j_DeepEqualityView.$$react4j$$_validateInputValues(inputs);
            }
            return $$react4j$$_nativeView$view;
          },
          false);
    }

    @Override
    public final @Nullable Object getSnapshotBeforeUpdate(
        final JsPropertyMap<@Nullable Object> prevInputs) {
      final var view = activeView();
      if (null != view) {
        view.$$react4j$$_componentPreUpdate(prevInputs);
      }
      return null;
    }

    @Override
    public final void componentDidUpdate(final JsPropertyMap<@Nullable Object> prevInputs) {
      final var view = activeView();
      if (null != view) {
        view.$$react4j$$_componentDidUpdate(prevInputs);
      }
    }
  }
}
