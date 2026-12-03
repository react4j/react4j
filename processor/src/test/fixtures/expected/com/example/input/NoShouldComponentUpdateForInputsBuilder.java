package com.example.input;

import java.util.Objects;
import javax.annotation.processing.Generated;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import react4j.React;
import react4j.ReactElement;
import react4j.ReactNode;
import react4j.ViewElement;

@NullMarked
@Generated("react4j.processor.React4jProcessor")
final class NoShouldComponentUpdateForInputsBuilder {
  private NoShouldComponentUpdateForInputsBuilder() {
  }

  static Step1 newBuilder() {
    return new Builder();
  }

  @Contract(
      pure = true
  )
  static Step2 paramZ(final boolean paramZ) {
    return newBuilder().paramZ( paramZ );
  }

  interface Step1 {
    @Contract(
        pure = true
    )
    Step2 paramZ(boolean paramZ);
  }

  interface Step2 {
    @Contract(
        pure = true
    )
    ReactNode paramP(boolean paramP);
  }

  private static class Builder implements Step1, Step2 {
    private final ViewElement _element = ReactElement.createViewElement( React4j_NoShouldComponentUpdateForInputsView.Factory.TYPE );

    @Override
    @Contract(
        pure = true
    )
    public final Step2 paramZ(final boolean paramZ) {
      _element.input( React4j_NoShouldComponentUpdateForInputsView.Inputs.paramZ, paramZ );
      return this;
    }

    @Override
    @Contract(
        pure = true
    )
    public final ReactNode paramP(final boolean paramP) {
      _element.input( React4j_NoShouldComponentUpdateForInputsView.Inputs.paramP, paramP );
      return build();
    }

    @Contract(
        pure = true
    )
    private final ReactNode build() {
      _element.setKey( String.valueOf( (boolean) Objects.requireNonNull( _element.input( React4j_NoShouldComponentUpdateForInputsView.Inputs.paramZ ) ) ) + "-" + String.valueOf( (boolean) Objects.requireNonNull( _element.input( React4j_NoShouldComponentUpdateForInputsView.Inputs.paramP ) ) ) + ( React.enableViewNames() ? "_NoShouldComponentUpdateForInputsView_4a12cafd" : NoShouldComponentUpdateForInputsView.class.getName() ) );
      return _element;
    }
  }
}
