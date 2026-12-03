package com.example.prop;

import arez.Disposable;
import arez.annotations.ArezComponent;
import arez.annotations.Feature;
import arez.annotations.SuppressArezWarnings;
import javax.annotation.processing.Generated;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.React;
import react4j.ReactNode;
import react4j.Renderable;
import react4j.internal.GeneratedView;
import react4j.internal.ViewConstructorFunction;

@NullMarked
@SuppressArezWarnings({
    "Arez:UnnecessaryDefault",
    "Arez:UnnecessaryAllowEmpty"
})
@ArezComponent(
    name = "com_example_prop_GenericTypeMultiPropModel",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true
)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_GenericTypeMultiPropModel<T> extends GenericTypeMultiPropModel<T> implements GeneratedView.Component {
  private final react4j.internal.NativeView $$react4j$$_nativeView;

  React4j_GenericTypeMultiPropModel(final react4j.internal.NativeView $$react4j$$_nativeView) {
    this.$$react4j$$_nativeView = $$react4j$$_nativeView;
  }

  @Override
  @Nullable T getValue() {
    if ( React.shouldCheckInvariants() ) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.value );
      return null != value ? value.cast() : null;
    } else {
      return Js.uncheckedCast( $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.value ) );
    }
  }

  @Override
  @Nullable String getValue2() {
    if ( React.shouldCheckInvariants() ) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.value2 );
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast( $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.value2 ) );
    }
  }

  @Override
  @Nullable String getValue3() {
    if ( React.shouldCheckInvariants() ) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.value3 );
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast( $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.value3 ) );
    }
  }

  @Override
  @Nullable String getValue4() {
    if ( React.shouldCheckInvariants() ) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.value4 );
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast( $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.value4 ) );
    }
  }

  @Override
  public boolean $$react4j$$_shouldUpdateView(final JsPropertyMap<@Nullable Object> nextInputs) {
    final JsPropertyMap<@Nullable Object> inputs = $$react4j$$_nativeView.requireInputs();
    if ( !Js.isTripleEqual( inputs.get( Inputs.value ), nextInputs.get( Inputs.value ) ) ) {
      return true;
    }
    if ( !Js.isTripleEqual( inputs.get( Inputs.value2 ), nextInputs.get( Inputs.value2 ) ) ) {
      return true;
    }
    if ( !Js.isTripleEqual( inputs.get( Inputs.value3 ), nextInputs.get( Inputs.value3 ) ) ) {
      return true;
    }
    if ( !Js.isTripleEqual( inputs.get( Inputs.value4 ), nextInputs.get( Inputs.value4 ) ) ) {
      return true;
    }
    return false;
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_GenericTypeMultiPropModel) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed( this );
    return Renderable.toReactNode( render() );
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE = ViewConstructorFunction.named("GenericTypeMultiPropModel", NativeView::new);

    private Factory() {
    }
  }

  static final class Inputs {
    static final String value = React.shouldMinimizeInputKeys() ? "a" : "value";

    static final String value2 = React.shouldMinimizeInputKeys() ? "b" : "value2";

    static final String value3 = React.shouldMinimizeInputKeys() ? "c" : "value3";

    static final String value4 = React.shouldMinimizeInputKeys() ? "d" : "value4";

    private Inputs() {
    }
  }

  private static final class NativeView<T> extends GeneratedView<React4j_GenericTypeMultiPropModel<T>> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super( $$react4j$$_inputs, ($$react4j$$_nativeView, inputs) -> new Arez_React4j_GenericTypeMultiPropModel<T>( $$react4j$$_nativeView ), false );
    }
  }
}
