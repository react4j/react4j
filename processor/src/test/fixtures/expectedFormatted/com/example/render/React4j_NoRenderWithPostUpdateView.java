package com.example.render;

import arez.annotations.ArezComponent;
import arez.annotations.Feature;
import arez.annotations.SuppressArezWarnings;
import javax.annotation.processing.Generated;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.internal.GeneratedView;
import react4j.internal.OnComponentDidUpdate;
import react4j.internal.ViewConstructorFunction;

@NullMarked
@SuppressArezWarnings({"Arez:UnnecessaryDefault", "Arez:UnnecessaryAllowEmpty"})
@ArezComponent(
    name = "com_example_render_NoRenderWithPostUpdateView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_NoRenderWithPostUpdateView extends NoRenderWithPostUpdateView
    implements GeneratedView.Component {
  React4j_NoRenderWithPostUpdateView(final react4j.internal.NativeView $$react4j$$_nativeView) {}

  private void $$react4j$$_componentDidUpdate() {
    postUpdate();
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_NoRenderWithPostUpdateView) this).dispose();
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("NoRenderWithPostUpdate", NativeView::new);

    private Factory() {}
  }

  private static final class NativeView extends GeneratedView<React4j_NoRenderWithPostUpdateView>
      implements OnComponentDidUpdate {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          ($$react4j$$_nativeView, inputs) ->
              new Arez_React4j_NoRenderWithPostUpdateView($$react4j$$_nativeView),
          false);
    }

    @Override
    public final void componentDidUpdate(final JsPropertyMap<@Nullable Object> prevInputs) {
      final var view = activeView();
      if (null != view) {
        view.$$react4j$$_componentDidUpdate();
      }
    }
  }
}
