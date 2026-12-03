package com.example.jspecify;

import arez.Disposable;
import arez.annotations.ArezComponent;
import arez.annotations.Feature;
import arez.annotations.SuppressArezWarnings;
import java.util.ArrayList;
import java.util.Objects;
import javax.annotation.processing.Generated;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.Context;
import react4j.Contexts;
import react4j.React;
import react4j.ReactNode;
import react4j.Renderable;
import react4j.internal.GeneratedView;
import react4j.internal.ViewConstructorFunction;

@NullMarked
@SuppressWarnings("deprecation")
@SuppressArezWarnings({"Arez:UnnecessaryDefault", "Arez:UnnecessaryAllowEmpty"})
@ArezComponent(
    name = "com_example_jspecify_PresenceView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_PresenceView extends PresenceView implements GeneratedView.Component {
  private final react4j.internal.NativeView $$react4j$$_nativeView;

  React4j_PresenceView(final react4j.internal.NativeView $$react4j$$_nativeView) {
    this.$$react4j$$_nativeView = $$react4j$$_nativeView;
  }

  @Override
  @Nullable
  String requiredNullable() {
    if (React.shouldCheckInvariants()) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.requiredNullable);
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast(
          $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.requiredNullable));
    }
  }

  @Override
  @Nullable
  String optionalNullable() {
    if (React.shouldCheckInvariants()) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.optionalNullable);
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast(
          $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.optionalNullable));
    }
  }

  @Override
  String defaulted() {
    return Objects.requireNonNull($$react4j$$_nativeView.requireInputs().getAsAny(Inputs.defaulted))
        .asString();
  }

  @SuppressWarnings("NonApiType")
  @Deprecated
  @Override
  @Nullable
  ArrayList<String> collection() {
    if (React.shouldCheckInvariants()) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny(Inputs.collection);
      return null != value ? value.cast() : null;
    } else {
      return Js.uncheckedCast($$react4j$$_nativeView.requireInputs().getAsAny(Inputs.collection));
    }
  }

  @Override
  public boolean $$react4j$$_shouldUpdateView(final JsPropertyMap<@Nullable Object> nextInputs) {
    final JsPropertyMap<@Nullable Object> inputs = $$react4j$$_nativeView.requireInputs();
    if (!Js.isTripleEqual(
        inputs.get(Inputs.requiredNullable), nextInputs.get(Inputs.requiredNullable))) {
      return true;
    }
    if (!Js.isTripleEqual(
        inputs.get(Inputs.optionalNullable), nextInputs.get(Inputs.optionalNullable))) {
      return true;
    }
    if (!Js.isTripleEqual(inputs.get(Inputs.defaulted), nextInputs.get(Inputs.defaulted))) {
      return true;
    }
    if (!Js.isTripleEqual(inputs.get(Inputs.collection), nextInputs.get(Inputs.collection))) {
      return true;
    }
    return false;
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_PresenceView) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return ContextHolder.CONTEXT_getPublished.provide(
        getPublished(), Renderable.toReactNode(render()));
  }

  private static final class ContextHolder {
    private static final Context<String> CONTEXT_getPublished = Contexts.get(String.class);

    private ContextHolder() {}
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("Presence", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String requiredNullable =
        React.shouldMinimizeInputKeys() ? "a" : "requiredNullable";

    static final String optionalNullable =
        React.shouldMinimizeInputKeys() ? "b" : "optionalNullable";

    static final String defaulted = React.shouldMinimizeInputKeys() ? "c" : "defaulted";

    static final String collection = React.shouldMinimizeInputKeys() ? "d" : "collection";

    private Inputs() {}
  }

  private static final class NativeView extends GeneratedView<React4j_PresenceView> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          ($$react4j$$_nativeView, inputs) -> new Arez_React4j_PresenceView($$react4j$$_nativeView),
          false);
    }
  }
}
