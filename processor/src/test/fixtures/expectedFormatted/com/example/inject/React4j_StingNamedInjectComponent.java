package com.example.inject;

import arez.Disposable;
import arez.annotations.ArezComponent;
import arez.annotations.Feature;
import arez.annotations.SuppressArezWarnings;
import javax.annotation.processing.Generated;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.ReactNode;
import react4j.Renderable;
import react4j.internal.GeneratedView;
import react4j.internal.ViewConstructorFunction;

@NullMarked
@SuppressArezWarnings({"Arez:UnnecessaryDefault", "Arez:UnnecessaryAllowEmpty"})
@ArezComponent(
    name = "com_example_inject_StingNamedInjectComponent",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_StingNamedInjectComponent extends StingNamedInjectComponent
    implements GeneratedView.Component {
  React4j_StingNamedInjectComponent(
      final react4j.internal.NativeView $$react4j$$_nativeView, final String someParam) {
    super(someParam);
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_StingNamedInjectComponent) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("StingNamedInjectComponent", NativeView::new);

    private Factory() {}
  }

  private static final class NativeView extends GeneratedView<React4j_StingNamedInjectComponent> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          ($$react4j$$_nativeView, inputs) ->
              React4j_StingNamedInjectComponentFactory.create($$react4j$$_nativeView),
          false);
    }
  }
}
