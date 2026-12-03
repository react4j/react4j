package com.example.input_semantics;

import java.util.Objects;
import javax.annotation.processing.Generated;
import jsinterop.base.Js;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import react4j.Buildable;
import react4j.React;
import react4j.ReactElement;
import react4j.ReactNode;
import react4j.ViewElement;
import react4j.internal.ArrayKeyStrategy;
import react4j.internal.InputKeys;

@NullMarked
@Generated("react4j.processor.React4jProcessor")
final class DefaultArrayBuilder {
  private DefaultArrayBuilder() {}

  static Step1 newBuilder() {
    return new Builder();
  }

  @Contract(pure = true)
  static ReactNode values(final String... values) {
    return newBuilder().values(values);
  }

  @Contract(pure = true)
  static ReactNode build() {
    return newBuilder().build();
  }

  interface Step1 extends Buildable {
    @Contract(pure = true)
    ReactNode values(String... values);

    @Contract(pure = true)
    ReactNode build();
  }

  private static class Builder implements Step1 {
    private final ViewElement _element;

    Builder() {
      _element = ReactElement.createViewElement(React4j_DefaultArrayView.Factory.TYPE);
      _element.input(React4j_DefaultArrayView.Inputs.values, DefaultArrayView.getValuesDefault());
    }

    @Override
    @Contract(pure = true)
    public final ReactNode values(final String... values) {
      _element.input(React4j_DefaultArrayView.Inputs.values, values);
      return build();
    }

    @Override
    @Contract(pure = true)
    public final ReactNode build() {
      _element.setKey(InputKeys.frame(InputKeys.arrayKey(
              Objects.requireNonNull(Js.<String[]>uncheckedCast(
                  _element.input(React4j_DefaultArrayView.Inputs.values))),
              1,
              ArrayKeyStrategy.STRING))
          + (React.enableViewNames()
              ? "_DefaultArrayView_b0a0d405"
              : DefaultArrayView.class.getName()));
      return _element;
    }
  }
}
