package com.example.default_inputs;

import javax.annotation.processing.Generated;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import react4j.Buildable;
import react4j.ReactElement;
import react4j.ReactNode;
import react4j.ViewElement;

@NullMarked
@Generated("react4j.processor.React4jProcessor")
@SuppressWarnings("deprecation")
final class DeprecatedMethodInputDefaultBuilder {
  private DeprecatedMethodInputDefaultBuilder() {
  }

  static Step1 newBuilder() {
    return new Builder();
  }

  @Contract(
      pure = true
  )
  static ReactNode myProp(final @Nullable String myProp) {
    return newBuilder().myProp( myProp );
  }

  @Contract(
      pure = true
  )
  static ReactNode build() {
    return newBuilder().build();
  }

  interface Step1 extends Buildable {
    @Contract(
        pure = true
    )
    ReactNode myProp(@Nullable String myProp);

    @Contract(
        pure = true
    )
    ReactNode build();
  }

  private static class Builder implements Step1 {
    private final ViewElement _element;

    Builder() {
      _element = ReactElement.createViewElement( React4j_DeprecatedMethodInputDefaultView.Factory.TYPE );
      _element.input( React4j_DeprecatedMethodInputDefaultView.Inputs.myProp, DeprecatedMethodInputDefaultView.getMyPropDefault() );
    }

    @Override
    @Contract(
        pure = true
    )
    public final ReactNode myProp(final @Nullable String myProp) {
      _element.input( React4j_DeprecatedMethodInputDefaultView.Inputs.myProp, myProp );
      return build();
    }

    @Override
    @Contract(
        pure = true
    )
    public final ReactNode build() {
      return _element;
    }
  }
}
