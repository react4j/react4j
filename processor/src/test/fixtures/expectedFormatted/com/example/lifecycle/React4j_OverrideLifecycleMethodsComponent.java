package com.example.lifecycle;

import arez.Disposable;
import arez.annotations.ArezComponent;
import arez.annotations.Feature;
import arez.annotations.SuppressArezWarnings;
import javax.annotation.processing.Generated;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.JsError;
import react4j.ReactErrorInfo;
import react4j.ReactNode;
import react4j.Renderable;
import react4j.internal.GeneratedView;
import react4j.internal.OnComponentDidCatch;
import react4j.internal.OnComponentDidMount;
import react4j.internal.OnComponentDidUpdate;
import react4j.internal.OnGetSnapshotBeforeUpdate;
import react4j.internal.ViewConstructorFunction;

@NullMarked
@SuppressArezWarnings({"Arez:UnnecessaryDefault", "Arez:UnnecessaryAllowEmpty"})
@ArezComponent(
    name = "com_example_lifecycle_OverrideLifecycleMethodsComponent",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_OverrideLifecycleMethodsComponent extends OverrideLifecycleMethodsComponent
    implements GeneratedView.Component {
  React4j_OverrideLifecycleMethodsComponent(
      final react4j.internal.NativeView $$react4j$$_nativeView) {}

  private void $$react4j$$_componentDidMount() {
    afterCommit();
    postMount();
  }

  private void $$react4j$$_componentPreUpdate() {
    preUpdate();
  }

  private void $$react4j$$_componentDidUpdate() {
    afterCommit();
    postUpdate();
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_OverrideLifecycleMethodsComponent) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("OverrideLifecycleMethodsComponent", NativeView::new);

    private Factory() {}
  }

  private static final class NativeView
      extends GeneratedView<React4j_OverrideLifecycleMethodsComponent>
      implements OnComponentDidMount,
          OnComponentDidUpdate,
          OnGetSnapshotBeforeUpdate,
          OnComponentDidCatch {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          ($$react4j$$_nativeView, inputs) ->
              new Arez_React4j_OverrideLifecycleMethodsComponent($$react4j$$_nativeView),
          false);
    }

    @Override
    public final void componentDidMount() {
      final var view = activeView();
      if (null != view) {
        view.$$react4j$$_componentDidMount();
      }
    }

    @Override
    public final @Nullable Object getSnapshotBeforeUpdate(
        final JsPropertyMap<@Nullable Object> prevInputs) {
      final var view = activeView();
      if (null != view) {
        view.$$react4j$$_componentPreUpdate();
      }
      return null;
    }

    @Override
    public final void componentDidUpdate(final JsPropertyMap<@Nullable Object> prevInputs) {
      final var view = activeView();
      if (null != view) {
        view.$$react4j$$_componentDidUpdate();
      }
    }

    @Override
    public final void componentDidCatch(final JsError error, final ReactErrorInfo info) {
      final var view = activeView();
      if (null != view) {
        view.onError(error, info);
      }
    }
  }
}
