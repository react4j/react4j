package com.example.jspecify;

import arez.Disposable;
import arez.annotations.ArezComponent;
import arez.annotations.Feature;
import arez.annotations.SuppressArezWarnings;
import java.util.List;
import java.util.Objects;
import javax.annotation.processing.Generated;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.NullUnmarked;
import org.jspecify.annotations.Nullable;
import org.realityforge.braincheck.Guards;
import react4j.React;
import react4j.ReactNode;
import react4j.Renderable;
import react4j.internal.GeneratedView;
import react4j.internal.OnGetSnapshotBeforeUpdate;
import react4j.internal.ViewConstructorFunction;

@NullMarked
@SuppressArezWarnings({"Arez:UnnecessaryDefault", "Arez:UnnecessaryAllowEmpty"})
@ArezComponent(
    name = "com_example_jspecify_NestedContractView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_NestedContractView extends NestedContractView
    implements GeneratedView.Component {
  private final react4j.internal.NativeView $$react4j$$_nativeView;

  React4j_NestedContractView(final react4j.internal.NativeView $$react4j$$_nativeView) {
    this.$$react4j$$_nativeView = $$react4j$$_nativeView;
  }

  @Override
  List<@Nullable String> data() {
    return Objects.requireNonNull($$react4j$$_nativeView.requireInputs().getAsAny(Inputs.data))
        .cast();
  }

  @Override
  NestedContractBase.Box<@Nullable String>.Item<@Nullable String> nested() {
    return Objects.requireNonNull($$react4j$$_nativeView.requireInputs().getAsAny(Inputs.nested))
        .cast();
  }

  @NullUnmarked
  @Override
  @NonNull
  List<String> unmarked() {
    return Objects.requireNonNull($$react4j$$_nativeView.requireInputs().getAsAny(Inputs.unmarked))
        .cast();
  }

  @Override
  String @Nullable [] nullableArray() {
    if (React.shouldCheckInvariants()) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.nullableArray);
      return null != value ? value.cast() : null;
    } else {
      return Js.uncheckedCast(
          $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.nullableArray));
    }
  }

  @Override
  @Nullable
  String[] nullableElements() {
    return Objects.requireNonNull(
            $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.nullableElements))
        .cast();
  }

  @Override
  List<? extends @Nullable String> wildcard() {
    return Objects.requireNonNull($$react4j$$_nativeView.requireInputs().getAsAny(Inputs.wildcard))
        .cast();
  }

  @Override
  List<? super @Nullable String> lowerWildcard() {
    return Objects.requireNonNull(
            $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.lowerWildcard))
        .cast();
  }

  @Override
  Object objectDefault() {
    return Objects.requireNonNull(
            $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.objectDefault))
        .cast();
  }

  @Override
  List<List<@Nullable String>> defaulted() {
    return Objects.requireNonNull($$react4j$$_nativeView.requireInputs().getAsAny(Inputs.defaulted))
        .cast();
  }

  private void $$react4j$$_validateInputValues(final JsPropertyMap<@Nullable Object> inputs) {
    final Object raw$data = inputs.get(Inputs.data);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$data,
          () ->
              "Required input named 'data' is missing from view named 'NestedContractView' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    if (null != raw$data) {
      final List<@Nullable String> typed$data = Js.cast(raw$data);
      validateData(typed$data);
    }
    final Object raw$nested = inputs.get(Inputs.nested);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$nested,
          () ->
              "Required input named 'nested' is missing from view named 'NestedContractView' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$unmarked = inputs.get(Inputs.unmarked);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$unmarked,
          () ->
              "Required input named 'unmarked' is missing from view named 'NestedContractView' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
  }

  @Override
  public boolean $$react4j$$_shouldUpdateView(final JsPropertyMap<@Nullable Object> nextInputs) {
    if (React.shouldValidateInputValues()) {
      $$react4j$$_validateInputValues(nextInputs);
    }
    final JsPropertyMap<@Nullable Object> inputs = $$react4j$$_nativeView.requireInputs();
    if (!Js.isTripleEqual(inputs.get(Inputs.data), nextInputs.get(Inputs.data))) {
      return true;
    }
    if (!Js.isTripleEqual(inputs.get(Inputs.nested), nextInputs.get(Inputs.nested))) {
      return true;
    }
    if (!Js.isTripleEqual(inputs.get(Inputs.unmarked), nextInputs.get(Inputs.unmarked))) {
      return true;
    }
    if (!Js.isTripleEqual(inputs.get(Inputs.nullableArray), nextInputs.get(Inputs.nullableArray))) {
      return true;
    }
    if (!Js.isTripleEqual(
        inputs.get(Inputs.nullableElements), nextInputs.get(Inputs.nullableElements))) {
      return true;
    }
    if (!Js.isTripleEqual(inputs.get(Inputs.wildcard), nextInputs.get(Inputs.wildcard))) {
      return true;
    }
    if (!Js.isTripleEqual(inputs.get(Inputs.lowerWildcard), nextInputs.get(Inputs.lowerWildcard))) {
      return true;
    }
    if (!Js.isTripleEqual(inputs.get(Inputs.objectDefault), nextInputs.get(Inputs.objectDefault))) {
      return true;
    }
    if (!Js.isTripleEqual(inputs.get(Inputs.defaulted), nextInputs.get(Inputs.defaulted))) {
      return true;
    }
    return false;
  }

  private void $$react4j$$_componentPreUpdate(
      final @Nullable JsPropertyMap<@Nullable Object> prevInputs) {
    if (null != prevInputs) {
      final JsPropertyMap<@Nullable Object> inputs = $$react4j$$_nativeView.requireInputs();
      final var data = !Js.isTripleEqual(prevInputs.get(Inputs.data), inputs.get(Inputs.data));
      if (data) {
        changed(Objects.requireNonNull(inputs.getAsAny(Inputs.data)).cast());
      }
    }
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_NestedContractView) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("NestedContract", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String data = React.shouldMinimizeInputKeys() ? "a" : "data";

    static final String nested = React.shouldMinimizeInputKeys() ? "b" : "nested";

    static final String unmarked = React.shouldMinimizeInputKeys() ? "c" : "unmarked";

    static final String nullableArray = React.shouldMinimizeInputKeys() ? "d" : "nullableArray";

    static final String nullableElements =
        React.shouldMinimizeInputKeys() ? "e" : "nullableElements";

    static final String wildcard = React.shouldMinimizeInputKeys() ? "f" : "wildcard";

    static final String lowerWildcard = React.shouldMinimizeInputKeys() ? "g" : "lowerWildcard";

    static final String objectDefault = React.shouldMinimizeInputKeys() ? "h" : "objectDefault";

    static final String defaulted = React.shouldMinimizeInputKeys() ? "i" : "defaulted";

    private Inputs() {}
  }

  private static final class NativeView extends GeneratedView<React4j_NestedContractView>
      implements OnGetSnapshotBeforeUpdate {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            final React4j_NestedContractView $$react4j$$_nativeView$view =
                new Arez_React4j_NestedContractView($$react4j$$_nativeView);
            if (React.shouldValidateInputValues()) {
              assert null != inputs;
              $$react4j$$_nativeView$view.$$react4j$$_validateInputValues(inputs);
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
  }
}
