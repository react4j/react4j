package com.example.input;

import javax.annotation.processing.Generated;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import react4j.ReactElement;
import react4j.ReactNode;
import react4j.ViewElement;

@NullMarked
@Generated("react4j.processor.React4jProcessor")
final class BasicInputBuilder {
  private BasicInputBuilder() {
  }

  static Step1 newBuilder() {
    return new Builder();
  }

  @Contract(
      pure = true
  )
  static ReactNode someField(final boolean someField) {
    return newBuilder().someField( someField );
  }

  interface Step1 {
    @Contract(
        pure = true
    )
    ReactNode someField(boolean someField);
  }

  private static class Builder implements Step1 {
    private final ViewElement _element = ReactElement.createViewElement( React4j_BasicInputView.Factory.TYPE );

    @Override
    @Contract(
        pure = true
    )
    public final ReactNode someField(final boolean someField) {
      _element.input( React4j_BasicInputView.Inputs.someField, someField );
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
