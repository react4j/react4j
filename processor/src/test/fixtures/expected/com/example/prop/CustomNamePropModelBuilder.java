package com.example.prop;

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
final class CustomNamePropModelBuilder {
  private CustomNamePropModelBuilder() {
  }

  static Step1 newBuilder() {
    return new Builder();
  }

  @Contract(
      pure = true
  )
  static ReactNode foo(final @Nullable String foo) {
    return newBuilder().foo( foo );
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
    ReactNode foo(@Nullable String foo);

    @Contract(
        pure = true
    )
    ReactNode build();
  }

  private static class Builder implements Step1 {
    private final ViewElement _element = ReactElement.createViewElement( React4j_CustomNamePropModel.Factory.TYPE );

    @Override
    @Contract(
        pure = true
    )
    public final ReactNode foo(final @Nullable String foo) {
      _element.input( React4j_CustomNamePropModel.Inputs.foo, foo );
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
