package com.example.arez;

import arez.Arez;
import arez.Disposable;
import arez.Observer;
import arez.annotations.ArezComponent;
import arez.annotations.ComponentIdRef;
import arez.annotations.ComponentNameRef;
import arez.annotations.DepType;
import arez.annotations.Executor;
import arez.annotations.Feature;
import arez.annotations.Observe;
import arez.annotations.ObserverRef;
import arez.annotations.Priority;
import arez.annotations.SuppressArezWarnings;
import arez.component.ComponentObservable;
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
import react4j.internal.IntrospectUtil;
import react4j.internal.OnComponentDidMount;
import react4j.internal.OnComponentDidUpdate;
import react4j.internal.SchedulerUtil;
import react4j.internal.ViewConstructorFunction;
import react4j.internal.ViewState;

@NullMarked
@SuppressArezWarnings("Arez:UnnecessaryDefault")
@ArezComponent(
    name = "com_example_arez_MaybeTrackingHasComponentDependencyFieldView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_MaybeTrackingHasComponentDependencyFieldView
    extends MaybeTrackingHasComponentDependencyFieldView implements GeneratedView.Component {
  private final react4j.internal.NativeView $$react4j$$_nativeView;

  private int $$react4j$$_state;

  React4j_MaybeTrackingHasComponentDependencyFieldView(
      final react4j.internal.NativeView $$react4j$$_nativeView,
      final MaybeTrackingHasComponentDependencyFieldView.Model model) {
    super(model);
    this.$$react4j$$_nativeView = $$react4j$$_nativeView;
  }

  private static void $$react4j$$_validateInputValues(
      final JsPropertyMap<@Nullable Object> inputs) {
    final Object raw$model = inputs.get(Inputs.model);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$model,
          () ->
              "Required input named 'model' is missing from view named 'MaybeTrackingHasComponentDependencyFieldView' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
  }

  @Override
  public boolean $$react4j$$_shouldUpdateView(final JsPropertyMap<@Nullable Object> nextInputs) {
    if (React.shouldValidateInputValues()) {
      $$react4j$$_validateInputValues(nextInputs);
    }
    return ViewState.SCHEDULED == $$react4j$$_state;
  }

  private void $$react4j$$_componentDidMount() {
    if (React.shouldStoreDebugDataAsState() && Arez.areSpiesEnabled()) {
      $$react4j$$_publishDebugData();
    }
  }

  private void $$react4j$$_componentDidUpdate() {
    if (React.shouldStoreDebugDataAsState() && Arez.areSpiesEnabled()) {
      $$react4j$$_publishDebugData();
    }
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_MaybeTrackingHasComponentDependencyFieldView) this).dispose();
    $$react4j$$_state = ViewState.UNMOUNTED;
  }

  @Observe(
      name = "render",
      priority = Priority.LOW,
      executor = Executor.EXTERNAL,
      depType = DepType.AREZ_OR_NONE,
      observeLowerPriorityDependencies = true,
      reportResult = false)
  @Nullable
  ReactNode $$react4j$$_render() {
    $$react4j$$_state = ViewState.IDLE;
    assert Disposable.isNotDisposed(this);
    final var $$react4jv$$_candidate0 = model;
    if (!ComponentObservable.observe($$react4jv$$_candidate0)) {
      return null;
    }
    SchedulerUtil.pauseUntilRenderLoopComplete();
    return Renderable.toReactNode(render());
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    return $$react4j$$_render();
  }

  void onRenderDepsChange() {
    if (ViewState.IDLE == $$react4j$$_state) {
      $$react4j$$_state = ViewState.SCHEDULED;
      $$react4j$$_nativeView.requestRender(true);
    }
  }

  @ObserverRef(name = "render")
  abstract Observer $$react4j$$_getRenderObserver();

  @ComponentIdRef
  abstract int $$react4j$$_getComponentId();

  @ComponentNameRef
  abstract String $$react4j$$_getComponentName();

  private void $$react4j$$_publishDebugData() {
    final var debugData = Js.<JsPropertyMap<@Nullable Object>>uncheckedCast(JsPropertyMap.of());
    debugData.set("Arez.id", $$react4j$$_getComponentId());
    debugData.set("Arez.name", $$react4j$$_getComponentName());
    IntrospectUtil.collectDependencyDebugData($$react4j$$_getRenderObserver(), debugData);
    $$react4j$$_nativeView.publishDebugData(debugData);
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE = ViewConstructorFunction.named(
        "MaybeTrackingHasComponentDependencyField",
        (React.shouldStoreDebugDataAsState() || React.shouldValidateInputValues())
            ? NativeView::new
            : LiteNativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String model = React.shouldMinimizeInputKeys() ? "a" : "model";

    private Inputs() {}
  }

  private static class LiteNativeView
      extends GeneratedView<React4j_MaybeTrackingHasComponentDependencyFieldView> {
    LiteNativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            assert null != inputs;
            final MaybeTrackingHasComponentDependencyFieldView.Model model =
                Objects.requireNonNull(inputs.getAsAny(Inputs.model)).cast();
            final React4j_MaybeTrackingHasComponentDependencyFieldView $$react4j$$_nativeView$view =
                Disposable.isDisposed(
                        Objects.requireNonNull(inputs.getAsAny(Inputs.model)).cast())
                    ? null
                    : new Arez_React4j_MaybeTrackingHasComponentDependencyFieldView(
                        $$react4j$$_nativeView, model);
            if (React.shouldValidateInputValues()) {
              assert null != inputs;
              React4j_MaybeTrackingHasComponentDependencyFieldView.$$react4j$$_validateInputValues(
                  inputs);
            }
            return $$react4j$$_nativeView$view;
          },
          true);
    }
  }

  private static final class NativeView extends LiteNativeView
      implements OnComponentDidMount, OnComponentDidUpdate {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> inputs) {
      super(inputs);
    }

    @Override
    public final void componentDidMount() {
      final var view = activeView();
      if (null != view) {
        view.$$react4j$$_componentDidMount();
      }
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
