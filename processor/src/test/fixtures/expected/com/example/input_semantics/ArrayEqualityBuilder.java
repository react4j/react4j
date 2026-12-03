package com.example.input_semantics;

import javax.annotation.processing.Generated;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import react4j.ReactElement;
import react4j.ReactNode;
import react4j.ViewElement;

@NullMarked
@Generated("react4j.processor.React4jProcessor")
final class ArrayEqualityBuilder {
  private ArrayEqualityBuilder() {
  }

  static Step1 newBuilder() {
    return new Builder();
  }

  @Contract(
      pure = true
  )
  static ReactNode values(final String... values) {
    return newBuilder().values( values );
  }

  interface Step1 {
    @Contract(
        pure = true
    )
    ReactNode values(String... values);
  }

  private static class Builder implements Step1 {
    private final ViewElement _element = ReactElement.createViewElement( React4j_ArrayEqualityView.Factory.TYPE );

    @Override
    @Contract(
        pure = true
    )
    public final ReactNode values(final String... values) {
      _element.input( React4j_ArrayEqualityView.Inputs.values, values );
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
