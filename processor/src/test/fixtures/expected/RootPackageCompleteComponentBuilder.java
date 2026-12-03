import javax.annotation.processing.Generated;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import react4j.Buildable;
import react4j.ReactElement;
import react4j.ReactNode;
import react4j.ViewElement;

@NullMarked
@Generated("react4j.processor.React4jProcessor")
final class RootPackageCompleteComponentBuilder {
  private RootPackageCompleteComponentBuilder() {
  }

  static Step1 newBuilder() {
    return new Builder();
  }

  @Contract(
      pure = true
  )
  static ReactNode myProp(final int myProp) {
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
    ReactNode myProp(int myProp);

    @Contract(
        pure = true
    )
    ReactNode build();
  }

  private static class Builder implements Step1 {
    private final ViewElement _element;

    Builder() {
      _element = ReactElement.createViewElement( React4j_RootPackageCompleteComponent.Factory.TYPE );
      _element.input( React4j_RootPackageCompleteComponent.Inputs.myProp, RootPackageCompleteComponent.MY_PROP );
    }

    @Override
    @Contract(
        pure = true
    )
    public final ReactNode myProp(final int myProp) {
      _element.input( React4j_RootPackageCompleteComponent.Inputs.myProp, myProp );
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
