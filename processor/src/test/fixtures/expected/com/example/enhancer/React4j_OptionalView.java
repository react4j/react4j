package com.example.enhancer;

import arez.Disposable;
import arez.annotations.ArezComponent;
import arez.annotations.Feature;
import arez.annotations.SuppressArezWarnings;
import java.util.Set;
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
    name = "com_example_enhancer_OptionalView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true
)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_OptionalView extends OptionalView implements GeneratedView.Component {
  private final react4j.internal.NativeView $$react4j$$_nativeView;

  React4j_OptionalView(final react4j.internal.NativeView $$react4j$$_nativeView) {
    this.$$react4j$$_nativeView = $$react4j$$_nativeView;
  }

  @Override
  @Nullable Set<Class<?>> panelTypes() {
    if ( React.shouldCheckInvariants() ) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.panelTypes );
      return null != value ? value.cast() : null;
    } else {
      return Js.uncheckedCast( $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.panelTypes ) );
    }
  }

  @Override
  @Nullable String title() {
    if ( React.shouldCheckInvariants() ) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.title );
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast( $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.title ) );
    }
  }

  @Override
  @Nullable ReactNode node() {
    if ( React.shouldCheckInvariants() ) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.node );
      return null != value ? value.cast() : null;
    } else {
      return Js.uncheckedCast( $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.node ) );
    }
  }

  @Override
  @Nullable ReactNode @Nullable [] nodes() {
    if ( React.shouldCheckInvariants() ) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.nodes );
      return null != value ? value.cast() : null;
    } else {
      return Js.uncheckedCast( $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.nodes ) );
    }
  }

  @Override
  public boolean $$react4j$$_shouldUpdateView(final JsPropertyMap<@Nullable Object> nextInputs) {
    final JsPropertyMap<@Nullable Object> inputs = $$react4j$$_nativeView.requireInputs();
    if ( !Js.isTripleEqual( inputs.get( Inputs.panelTypes ), nextInputs.get( Inputs.panelTypes ) ) ) {
      return true;
    }
    if ( !Js.isTripleEqual( inputs.get( Inputs.title ), nextInputs.get( Inputs.title ) ) ) {
      return true;
    }
    if ( !Js.isTripleEqual( inputs.get( Inputs.node ), nextInputs.get( Inputs.node ) ) ) {
      return true;
    }
    if ( !Js.isTripleEqual( inputs.get( Inputs.nodes ), nextInputs.get( Inputs.nodes ) ) ) {
      return true;
    }
    return false;
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_OptionalView) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed( this );
    return Renderable.toReactNode( render() );
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE = ViewConstructorFunction.named("Optional", NativeView::new);

    private Factory() {
    }
  }

  static final class Inputs {
    static final String panelTypes = React.shouldMinimizeInputKeys() ? "a" : "panelTypes";

    static final String title = React.shouldMinimizeInputKeys() ? "b" : "title";

    static final String node = React.shouldMinimizeInputKeys() ? "c" : "node";

    static final String nodes = React.shouldMinimizeInputKeys() ? "d" : "nodes";

    private Inputs() {
    }
  }

  private static final class NativeView extends GeneratedView<React4j_OptionalView> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super( $$react4j$$_inputs, ($$react4j$$_nativeView, inputs) -> new Arez_React4j_OptionalView( $$react4j$$_nativeView ), false );
    }
  }
}
