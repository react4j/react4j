package com.example.on_prop_change;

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
import react4j.internal.OnGetSnapshotBeforeUpdate;
import react4j.internal.ViewConstructorFunction;

@NullMarked
@SuppressArezWarnings({"Arez:UnnecessaryDefault", "Arez:UnnecessaryAllowEmpty"})
@ArezComponent(
    name = "com_example_on_prop_change_CustomNamingOnPropChange",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_CustomNamingOnPropChange extends CustomNamingOnPropChange
    implements GeneratedView.Component {
  private final react4j.internal.NativeView $$react4j$$_nativeView;

  React4j_CustomNamingOnPropChange(final react4j.internal.NativeView $$react4j$$_nativeView) {
    this.$$react4j$$_nativeView = $$react4j$$_nativeView;
  }

  @Override
  boolean getMyProp1() {
    return Objects.requireNonNull($$react4j$$_nativeView.requireInputs().getAsAny(Inputs.myProp1))
        .asBoolean();
  }

  @Override
  int getMyProp3() {
    return Objects.requireNonNull($$react4j$$_nativeView.requireInputs().getAsAny(Inputs.myProp3))
        .asInt();
  }

  @Override
  @Nullable
  String getMyProp2() {
    if (React.shouldCheckInvariants()) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.myProp2);
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast($$react4j$$_nativeView.requireInputs().getAsAny(Inputs.myProp2));
    }
  }

  private static void $$react4j$$_validateInputValues(
      final JsPropertyMap<@Nullable Object> inputs) {
    final Object raw$myProp1 = inputs.get(Inputs.myProp1);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$myProp1,
          () ->
              "Required input named 'myProp1' is missing from view named 'CustomNamingOnPropChange' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$myProp3 = inputs.get(Inputs.myProp3);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$myProp3,
          () ->
              "Required input named 'myProp3' is missing from view named 'CustomNamingOnPropChange' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
  }

  @Override
  public boolean $$react4j$$_shouldUpdateView(final JsPropertyMap<@Nullable Object> nextInputs) {
    if (React.shouldValidateInputValues()) {
      $$react4j$$_validateInputValues(nextInputs);
    }
    final JsPropertyMap<@Nullable Object> inputs = $$react4j$$_nativeView.requireInputs();
    if (!Js.isTripleEqual(inputs.get(Inputs.myProp1), nextInputs.get(Inputs.myProp1))) {
      return true;
    }
    if (!Js.isTripleEqual(inputs.get(Inputs.myProp3), nextInputs.get(Inputs.myProp3))) {
      return true;
    }
    if (!Js.isTripleEqual(inputs.get(Inputs.myProp2), nextInputs.get(Inputs.myProp2))) {
      return true;
    }
    return false;
  }

  private void $$react4j$$_componentPreUpdate(
      final @Nullable JsPropertyMap<@Nullable Object> prevInputs) {
    if (null != prevInputs) {
      final JsPropertyMap<@Nullable Object> inputs = $$react4j$$_nativeView.requireInputs();
      final var myProp1 =
          !Js.isTripleEqual(prevInputs.get(Inputs.myProp1), inputs.get(Inputs.myProp1));
      final var myProp2 =
          !Js.isTripleEqual(prevInputs.get(Inputs.myProp2), inputs.get(Inputs.myProp2));
      final var myProp3 =
          !Js.isTripleEqual(prevInputs.get(Inputs.myProp3), inputs.get(Inputs.myProp3));
      if (myProp1) {
        onPropChange(Objects.requireNonNull(inputs.getAsAny(Inputs.myProp1)).asBoolean());
      }
      if (myProp2) {
        onPropChange(Js.uncheckedCast(inputs.getAsAny(Inputs.myProp2)));
      }
      if (myProp3) {
        onPropChange(Objects.requireNonNull(inputs.getAsAny(Inputs.myProp3)).asInt());
      }
    }
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_CustomNamingOnPropChange) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("CustomNamingOnPropChange", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String myProp1 = React.shouldMinimizeInputKeys() ? "a" : "myProp1";

    static final String myProp3 = React.shouldMinimizeInputKeys() ? "b" : "myProp3";

    static final String myProp2 = React.shouldMinimizeInputKeys() ? "c" : "myProp2";

    private Inputs() {}
  }

  private static final class NativeView extends GeneratedView<React4j_CustomNamingOnPropChange>
      implements OnGetSnapshotBeforeUpdate {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            final React4j_CustomNamingOnPropChange $$react4j$$_nativeView$view =
                new Arez_React4j_CustomNamingOnPropChange($$react4j$$_nativeView);
            if (React.shouldValidateInputValues()) {
              assert null != inputs;
              React4j_CustomNamingOnPropChange.$$react4j$$_validateInputValues(inputs);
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
