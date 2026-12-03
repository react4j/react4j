package com.example.arez;

import arez.Arez;
import arez.Disposable;
import arez.ObservableValue;
import arez.Observer;
import arez.annotations.Action;
import arez.annotations.ArezComponent;
import arez.annotations.ComponentIdRef;
import arez.annotations.ComponentNameRef;
import arez.annotations.DepType;
import arez.annotations.Executor;
import arez.annotations.Feature;
import arez.annotations.Observable;
import arez.annotations.ObservableValueRef;
import arez.annotations.Observe;
import arez.annotations.ObserverRef;
import arez.annotations.Priority;
import arez.annotations.SuppressArezWarnings;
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
    name = "com_example_arez_InputAndMemoizeComponent",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    defaultPriority = Priority.LOWEST)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_InputAndMemoizeComponent extends InputAndMemoizeComponent
    implements GeneratedView.Component {
  private final react4j.internal.NativeView $$react4j$$_nativeView;

  private int $$react4j$$_state;

  React4j_InputAndMemoizeComponent(final react4j.internal.NativeView $$react4j$$_nativeView) {
    this.$$react4j$$_nativeView = $$react4j$$_nativeView;
  }

  @Override
  @Observable(name = "value", expectSetter = false, readOutsideTransaction = Feature.ENABLE)
  @Nullable
  String getValue() {
    if (React.shouldCheckInvariants()) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.value);
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast($$react4j$$_nativeView.requireInputs().getAsAny(Inputs.value));
    }
  }

  @ObservableValueRef
  abstract ObservableValue<?> getValueObservableValue();

  @Action(verifyRequired = false, skipIfDisposed = Feature.DISABLE, reportParameters = false)
  boolean $$react4j$$_shouldComponentUpdate(final JsPropertyMap<@Nullable Object> nextInputs) {
    final JsPropertyMap<@Nullable Object> inputs = $$react4j$$_nativeView.requireInputs();
    var modified = false;
    if (!Js.isTripleEqual(inputs.get(Inputs.value), nextInputs.get(Inputs.value))) {
      getValueObservableValue().reportChanged();
      modified = true;
    }
    return modified || ViewState.SCHEDULED == $$react4j$$_state;
  }

  @Override
  public boolean $$react4j$$_shouldUpdateView(final JsPropertyMap<@Nullable Object> nextInputs) {
    return $$react4j$$_shouldComponentUpdate(nextInputs);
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
    ((Arez_React4j_InputAndMemoizeComponent) this).dispose();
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
    SchedulerUtil.pauseUntilRenderLoopComplete();
    final var result = Renderable.toReactNode(render());
    if (Arez.shouldCheckInvariants() && Arez.areSpiesEnabled()) {
      Guards.invariant(
          () -> !$$react4j$$_getRenderObserver()
              .getContext()
              .getSpy()
              .asObserverInfo($$react4j$$_getRenderObserver())
              .getDependencies()
              .isEmpty(),
          () -> "View render completed on '" + this
              + "' without accessing any Arez dependencies but has a type set to TRACKING. The render method needs to access an Arez dependency or the type should be changed to STATEFUL or MAYBE_TRACKING.");
    }
    return result;
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    return $$react4j$$_render();
  }

  void onRenderDepsChange() {
    if (ViewState.IDLE == $$react4j$$_state) {
      $$react4j$$_state = ViewState.SCHEDULED;
      $$react4j$$_nativeView.requestRender(false);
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
        "InputAndMemoizeComponent",
        (React.shouldStoreDebugDataAsState() || React.shouldValidateInputValues())
            ? NativeView::new
            : LiteNativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String value = React.shouldMinimizeInputKeys() ? "a" : "value";

    private Inputs() {}
  }

  private static class LiteNativeView extends GeneratedView<React4j_InputAndMemoizeComponent> {
    LiteNativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          ($$react4j$$_nativeView, inputs) ->
              new Arez_React4j_InputAndMemoizeComponent($$react4j$$_nativeView),
          false);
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
