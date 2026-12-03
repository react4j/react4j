package com.example.lifecycle;

import arez.annotations.ArezComponent;
import arez.annotations.Feature;
import arez.annotations.SuppressArezWarnings;
import javax.annotation.processing.Generated;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.internal.GeneratedView;
import react4j.internal.OnComponentDidMount;
import react4j.internal.OnComponentDidUpdate;
import react4j.internal.OnGetSnapshotBeforeUpdate;
import react4j.internal.ViewConstructorFunction;

@NullMarked
@SuppressWarnings("deprecation")
@SuppressArezWarnings({"Arez:UnnecessaryDefault", "Arez:UnnecessaryAllowEmpty"})
@ArezComponent(
    name = "com_example_lifecycle_OrderedCallbacksView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_OrderedCallbacksView extends OrderedCallbacksView
    implements GeneratedView.Component {
  React4j_OrderedCallbacksView(final react4j.internal.NativeView $$react4j$$_nativeView) {}

  private void $$react4j$$_componentDidMount() {
    first();
    second();
    phaseAdded();
    restored();
    middle();
    root();
    extendedPhase();
    left();
    right();
    childFirst();
    dormant();
    nameTrap();
    localTrap();
  }

  private void $$react4j$$_componentPreUpdate() {
    first();
    second();
    restored();
    middle();
    root();
    left();
    extendedPhase();
    right();
    childFirst();
    phaseAdded();
    dormant();
    nameTrap();
    localTrap();
  }

  private void $$react4j$$_componentDidUpdate() {
    first();
    second();
    restored();
    middle();
    root();
    left();
    extendedPhase();
    right();
    childFirst();
    phaseAdded();
    dormant();
    nameTrap();
    localTrap();
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_OrderedCallbacksView) this).dispose();
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("OrderedCallbacks", NativeView::new);

    private Factory() {}
  }

  private static final class NativeView extends GeneratedView<React4j_OrderedCallbacksView>
      implements OnComponentDidMount, OnComponentDidUpdate, OnGetSnapshotBeforeUpdate {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          ($$react4j$$_nativeView, inputs) ->
              new Arez_React4j_OrderedCallbacksView($$react4j$$_nativeView),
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
  }
}
