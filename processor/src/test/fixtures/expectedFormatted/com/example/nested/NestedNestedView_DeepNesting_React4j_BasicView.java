package com.example.nested;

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
    name = "com_example_nested_NestedNestedView_DeepNesting_BasicView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class NestedNestedView_DeepNesting_React4j_BasicView
    extends NestedNestedView.DeepNesting.BasicView implements GeneratedView.Component {
  NestedNestedView_DeepNesting_React4j_BasicView(
      final react4j.internal.NativeView $$react4j$$_nativeView) {}

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_NestedNestedView_DeepNesting_React4j_BasicView) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("Basic", NativeView::new);

    private Factory() {}
  }

  private static final class NativeView
      extends GeneratedView<NestedNestedView_DeepNesting_React4j_BasicView> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          ($$react4j$$_nativeView, inputs) ->
              new Arez_NestedNestedView_DeepNesting_React4j_BasicView($$react4j$$_nativeView),
          false);
    }
  }
}
