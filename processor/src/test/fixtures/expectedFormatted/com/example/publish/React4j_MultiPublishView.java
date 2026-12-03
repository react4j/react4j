package com.example.publish;

import arez.Disposable;
import arez.annotations.ArezComponent;
import arez.annotations.Feature;
import arez.annotations.SuppressArezWarnings;
import javax.annotation.processing.Generated;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.Context;
import react4j.Contexts;
import react4j.ReactNode;
import react4j.Renderable;
import react4j.internal.GeneratedView;
import react4j.internal.ViewConstructorFunction;

@NullMarked
@SuppressArezWarnings({"Arez:UnnecessaryDefault", "Arez:UnnecessaryAllowEmpty"})
@ArezComponent(
    name = "com_example_publish_MultiPublishView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_MultiPublishView extends MultiPublishView
    implements GeneratedView.Component {
  React4j_MultiPublishView(final react4j.internal.NativeView $$react4j$$_nativeView) {}

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_MultiPublishView) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return ContextHolder.CONTEXT_getMyUnqualifiedContextVar.provide(
        getMyUnqualifiedContextVar(),
        ContextHolder.CONTEXT_getMyQualifiedContextVar.provide(
            getMyQualifiedContextVar(),
            ContextHolder.CONTEXT_getPrimitiveContextVar.provide(
                getPrimitiveContextVar(), Renderable.toReactNode(render()))));
  }

  private static final class ContextHolder {
    private static final Context<String> CONTEXT_getMyUnqualifiedContextVar =
        Contexts.get(String.class);

    private static final Context<String> CONTEXT_getMyQualifiedContextVar =
        Contexts.get(String.class, "X");

    private static final Context<Integer> CONTEXT_getPrimitiveContextVar =
        Contexts.get(Integer.class);

    private ContextHolder() {}
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("MultiPublish", NativeView::new);

    private Factory() {}
  }

  private static final class NativeView extends GeneratedView<React4j_MultiPublishView> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          ($$react4j$$_nativeView, inputs) ->
              new Arez_React4j_MultiPublishView($$react4j$$_nativeView),
          false);
    }
  }
}
