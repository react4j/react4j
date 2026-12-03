package com.example.optional_props;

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
    name = "com_example_optional_props_RequiredChildrenWithManyOptional",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true
)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_RequiredChildrenWithManyOptional extends RequiredChildrenWithManyOptional implements GeneratedView.Component {
  private final react4j.internal.NativeView $$react4j$$_nativeView;

  React4j_RequiredChildrenWithManyOptional(
      final react4j.internal.NativeView $$react4j$$_nativeView) {
    this.$$react4j$$_nativeView = $$react4j$$_nativeView;
  }

  @Override
  @Nullable String getMyPropA() {
    if ( React.shouldCheckInvariants() ) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.myPropA );
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast( $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.myPropA ) );
    }
  }

  @Override
  @Nullable String getMyPropB() {
    if ( React.shouldCheckInvariants() ) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.myPropB );
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast( $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.myPropB ) );
    }
  }

  @Override
  @Nullable String getMyPropC() {
    if ( React.shouldCheckInvariants() ) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.myPropC );
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast( $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.myPropC ) );
    }
  }

  @Override
  @Nullable String getMyPropD() {
    if ( React.shouldCheckInvariants() ) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.myPropD );
      return null != value ? value.asString() : null;
    } else {
      return Js.uncheckedCast( $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.myPropD ) );
    }
  }

  @Override
  ReactNode @Nullable [] getChildren() {
    if ( React.shouldCheckInvariants() ) {
      final var value = $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.children );
      return null != value ? value.cast() : null;
    } else {
      return Js.uncheckedCast( $$react4j$$_nativeView.requireInputs().getAsAny( Inputs.children ) );
    }
  }

  @Override
  public boolean $$react4j$$_shouldUpdateView(final JsPropertyMap<@Nullable Object> nextInputs) {
    final JsPropertyMap<@Nullable Object> inputs = $$react4j$$_nativeView.requireInputs();
    if ( !Js.isTripleEqual( inputs.get( Inputs.myPropA ), nextInputs.get( Inputs.myPropA ) ) ) {
      return true;
    }
    if ( !Js.isTripleEqual( inputs.get( Inputs.myPropB ), nextInputs.get( Inputs.myPropB ) ) ) {
      return true;
    }
    if ( !Js.isTripleEqual( inputs.get( Inputs.myPropC ), nextInputs.get( Inputs.myPropC ) ) ) {
      return true;
    }
    if ( !Js.isTripleEqual( inputs.get( Inputs.myPropD ), nextInputs.get( Inputs.myPropD ) ) ) {
      return true;
    }
    if ( !Js.isTripleEqual( inputs.get( Inputs.children ), nextInputs.get( Inputs.children ) ) ) {
      return true;
    }
    return false;
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_RequiredChildrenWithManyOptional) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed( this );
    return Renderable.toReactNode( render() );
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE = ViewConstructorFunction.named("RequiredChildrenWithManyOptional", NativeView::new);

    private Factory() {
    }
  }

  static final class Inputs {
    static final String myPropA = React.shouldMinimizeInputKeys() ? "a" : "myPropA";

    static final String myPropB = React.shouldMinimizeInputKeys() ? "b" : "myPropB";

    static final String myPropC = React.shouldMinimizeInputKeys() ? "c" : "myPropC";

    static final String myPropD = React.shouldMinimizeInputKeys() ? "d" : "myPropD";

    static final String children = "children";

    private Inputs() {
    }
  }

  private static final class NativeView extends GeneratedView<React4j_RequiredChildrenWithManyOptional> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super( $$react4j$$_inputs, ($$react4j$$_nativeView, inputs) -> new Arez_React4j_RequiredChildrenWithManyOptional( $$react4j$$_nativeView ), false );
    }
  }
}
