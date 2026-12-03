package com.example.on_prop_change;

import javax.annotation.processing.Generated;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import react4j.ReactElement;
import react4j.ReactNode;
import react4j.ViewElement;

@NullMarked
@Generated("react4j.processor.React4jProcessor")
final class ExplicitNameOnPropChangeBuilder {
  private ExplicitNameOnPropChangeBuilder() {
  }

  static Step1 newBuilder() {
    return new Builder();
  }

  @Contract(
      pure = true
  )
  static ReactNode myProp(final double myProp) {
    return newBuilder().myProp( myProp );
  }

  interface Step1 {
    @Contract(
        pure = true
    )
    ReactNode myProp(double myProp);
  }

  private static class Builder implements Step1 {
    private final ViewElement _element = ReactElement.createViewElement( React4j_ExplicitNameOnPropChange.Factory.TYPE );

    @Override
    @Contract(
        pure = true
    )
    public final ReactNode myProp(final double myProp) {
      _element.input( React4j_ExplicitNameOnPropChange.Inputs.myProp, myProp );
      return build();
    }

    @Contract(
        pure = true
    )
    private final ReactNode build() {
      return _element;
    }
  }
}
