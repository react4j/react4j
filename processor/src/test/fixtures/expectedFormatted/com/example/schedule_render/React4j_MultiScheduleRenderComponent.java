package com.example.schedule_render;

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
    name = "com_example_schedule_render_MultiScheduleRenderComponent",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_MultiScheduleRenderComponent extends MultiScheduleRenderComponent
    implements GeneratedView.Component {
  private final react4j.internal.NativeView $$react4j$$_nativeView;

  React4j_MultiScheduleRenderComponent(final react4j.internal.NativeView $$react4j$$_nativeView) {
    this.$$react4j$$_nativeView = $$react4j$$_nativeView;
  }

  @Override
  void myScheduleRender1() {
    $$react4j$$_nativeView.requestRender(true);
  }

  @Override
  void myScheduleRender2() {
    $$react4j$$_nativeView.requestRender(true);
  }

  @Override
  void myScheduleRender3() {
    $$react4j$$_nativeView.requestRender(false);
  }

  @Override
  void myScheduleRender4() {
    $$react4j$$_nativeView.requestRender(false);
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_MultiScheduleRenderComponent) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("MultiScheduleRenderComponent", NativeView::new);

    private Factory() {}
  }

  private static final class NativeView
      extends GeneratedView<React4j_MultiScheduleRenderComponent> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          ($$react4j$$_nativeView, inputs) ->
              new Arez_React4j_MultiScheduleRenderComponent($$react4j$$_nativeView),
          false);
    }
  }
}
