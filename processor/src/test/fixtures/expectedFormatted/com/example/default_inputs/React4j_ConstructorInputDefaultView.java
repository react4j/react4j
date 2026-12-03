package com.example.default_inputs;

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
    name = "com_example_default_inputs_ConstructorInputDefaultView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_ConstructorInputDefaultView extends ConstructorInputDefaultView
    implements GeneratedView.Component {
  React4j_ConstructorInputDefaultView(
      final react4j.internal.NativeView $$react4j$$_nativeView, final @Nullable String myInput) {
    super(myInput);
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_ConstructorInputDefaultView) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("ConstructorInputDefault", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String myInput = React.shouldMinimizeInputKeys() ? "a" : "myInput";

    private Inputs() {}
  }

  private static final class NativeView extends GeneratedView<React4j_ConstructorInputDefaultView> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            assert null != inputs;
            String myInput;
            if (React.shouldCheckInvariants()) {
              final var raw$myInput = inputs.getAsAny(Inputs.myInput);
              myInput = null != raw$myInput ? raw$myInput.asString() : null;
            } else {
              myInput = Js.uncheckedCast(inputs.getAsAny(Inputs.myInput));
            }
            return new Arez_React4j_ConstructorInputDefaultView($$react4j$$_nativeView, myInput);
          },
          false);
    }
  }
}
