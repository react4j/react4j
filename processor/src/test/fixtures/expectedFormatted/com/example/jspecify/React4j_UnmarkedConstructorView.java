package com.example.jspecify;

import arez.Disposable;
import arez.annotations.ArezComponent;
import arez.annotations.Feature;
import arez.annotations.SuppressArezWarnings;
import java.util.List;
import javax.annotation.processing.Generated;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.NullUnmarked;
import org.jspecify.annotations.Nullable;
import react4j.React;
import react4j.ReactNode;
import react4j.Renderable;
import react4j.internal.GeneratedView;
import react4j.internal.ViewConstructorFunction;

@NullMarked
@SuppressArezWarnings({"Arez:UnnecessaryDefault", "Arez:UnnecessaryAllowEmpty"})
@ArezComponent(
    name = "com_example_jspecify_UnmarkedConstructorView",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_UnmarkedConstructorView extends UnmarkedConstructorView
    implements GeneratedView.Component {
  @NullUnmarked
  React4j_UnmarkedConstructorView(
      final react4j.internal.@NonNull NativeView $$react4j$$_nativeView,
      final @NonNull List<@NonNull String> dependencies,
      final @NonNull String service,
      final @Nullable String @Nullable [] values) {
    super(dependencies, service, values);
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_UnmarkedConstructorView) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("UnmarkedConstructor", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String values = React.shouldMinimizeInputKeys() ? "a" : "values";

    private Inputs() {}
  }

  private static final class NativeView extends GeneratedView<React4j_UnmarkedConstructorView> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            assert null != inputs;
            return React4j_UnmarkedConstructorViewFactory.create($$react4j$$_nativeView);
          },
          false);
    }
  }
}
