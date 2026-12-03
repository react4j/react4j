package com.example.prop;

import arez.Disposable;
import arez.annotations.ArezComponent;
import arez.annotations.Feature;
import arez.annotations.SuppressArezWarnings;
import java.util.Objects;
import javax.annotation.processing.Generated;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.realityforge.braincheck.Guards;
import react4j.React;
import react4j.ReactNode;
import react4j.Renderable;
import react4j.internal.GeneratedView;
import react4j.internal.ViewConstructorFunction;

@NullMarked
@SuppressArezWarnings({"Arez:UnnecessaryDefault", "Arez:UnnecessaryAllowEmpty"})
@ArezComponent(
    name = "com_example_prop_ImmutablePropTypeMultiple",
    disposeNotifier = Feature.DISABLE,
    defaultSkipIfDisposed = Feature.ENABLE,
    sting = Feature.DISABLE,
    allowEmpty = true)
@Generated("react4j.processor.React4jProcessor")
abstract class React4j_ImmutablePropTypeMultiple extends ImmutablePropTypeMultiple
    implements GeneratedView.Component {
  React4j_ImmutablePropTypeMultiple(
      final react4j.internal.NativeView $$react4j$$_nativeView,
      final boolean booleanProp,
      final byte byteProp,
      final char charProp,
      final double doubleProp,
      final float floatProp,
      final int intProp,
      final long longProp,
      final short shortProp,
      final ImmutablePropTypeMultiple.MyEnum enumProp,
      final ImmutablePropTypeMultiple.KeyedComponent keyedComponentProp,
      final ImmutablePropTypeMultiple.IdentifiableComponent identifiableProp,
      final Object objectProp,
      final ImmutablePropTypeMultiple.ArezComponentLikeComponent arezComponentLikeProp,
      final ImmutablePropTypeMultiple.ArezComponentComponent arezComponentProp,
      final ImmutablePropTypeMultiple.ArezComponentWithExplicitRequireIdComponent
          arezComponentWithExplicitRequireIdProp,
      final ImmutablePropTypeMultiple.@Nullable MyEnum nullableEnumProp,
      final ImmutablePropTypeMultiple.@Nullable KeyedComponent nullableKeyedComponentProp,
      final ImmutablePropTypeMultiple.@Nullable IdentifiableComponent nullableIdentifiableProp,
      final @Nullable Boolean nullableBoxedBooleanProp,
      final @Nullable Byte nullableBoxedByteProp,
      final @Nullable Double nullableBoxedDoubleProp,
      final @Nullable Float nullableBoxedFloatProp,
      final @Nullable Integer nullableBoxedIntProp,
      final @Nullable Long nullableBoxedLongProp,
      final @Nullable Short nullableBoxedShortProp,
      final @Nullable Object nullableObjectProp,
      final ImmutablePropTypeMultiple.@Nullable ArezComponentLikeComponent
          nullableArezComponentLikeProp,
      final ImmutablePropTypeMultiple.@Nullable ArezComponentComponent nullableArezComponentProp,
      final ImmutablePropTypeMultiple.@Nullable ArezComponentWithExplicitRequireIdComponent
          nullableArezComponentWithExplicitRequireIdProp) {
    super(
        booleanProp,
        byteProp,
        charProp,
        doubleProp,
        floatProp,
        intProp,
        longProp,
        shortProp,
        enumProp,
        keyedComponentProp,
        identifiableProp,
        objectProp,
        arezComponentLikeProp,
        arezComponentProp,
        arezComponentWithExplicitRequireIdProp,
        nullableEnumProp,
        nullableKeyedComponentProp,
        nullableIdentifiableProp,
        nullableBoxedBooleanProp,
        nullableBoxedByteProp,
        nullableBoxedDoubleProp,
        nullableBoxedFloatProp,
        nullableBoxedIntProp,
        nullableBoxedLongProp,
        nullableBoxedShortProp,
        nullableObjectProp,
        nullableArezComponentLikeProp,
        nullableArezComponentProp,
        nullableArezComponentWithExplicitRequireIdProp);
  }

  private static void $$react4j$$_validateInputValues(
      final JsPropertyMap<@Nullable Object> inputs) {
    final Object raw$booleanProp = inputs.get(Inputs.booleanProp);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$booleanProp,
          () ->
              "Required input named 'booleanProp' is missing from view named 'ImmutablePropTypeMultiple' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$byteProp = inputs.get(Inputs.byteProp);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$byteProp,
          () ->
              "Required input named 'byteProp' is missing from view named 'ImmutablePropTypeMultiple' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$charProp = inputs.get(Inputs.charProp);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$charProp,
          () ->
              "Required input named 'charProp' is missing from view named 'ImmutablePropTypeMultiple' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$doubleProp = inputs.get(Inputs.doubleProp);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$doubleProp,
          () ->
              "Required input named 'doubleProp' is missing from view named 'ImmutablePropTypeMultiple' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$floatProp = inputs.get(Inputs.floatProp);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$floatProp,
          () ->
              "Required input named 'floatProp' is missing from view named 'ImmutablePropTypeMultiple' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$intProp = inputs.get(Inputs.intProp);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$intProp,
          () ->
              "Required input named 'intProp' is missing from view named 'ImmutablePropTypeMultiple' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$longProp = inputs.get(Inputs.longProp);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$longProp,
          () ->
              "Required input named 'longProp' is missing from view named 'ImmutablePropTypeMultiple' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$shortProp = inputs.get(Inputs.shortProp);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$shortProp,
          () ->
              "Required input named 'shortProp' is missing from view named 'ImmutablePropTypeMultiple' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$enumProp = inputs.get(Inputs.enumProp);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$enumProp,
          () ->
              "Required input named 'enumProp' is missing from view named 'ImmutablePropTypeMultiple' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$keyedComponentProp = inputs.get(Inputs.keyedComponentProp);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$keyedComponentProp,
          () ->
              "Required input named 'keyedComponentProp' is missing from view named 'ImmutablePropTypeMultiple' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$identifiableProp = inputs.get(Inputs.identifiableProp);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$identifiableProp,
          () ->
              "Required input named 'identifiableProp' is missing from view named 'ImmutablePropTypeMultiple' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$objectProp = inputs.get(Inputs.objectProp);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$objectProp,
          () ->
              "Required input named 'objectProp' is missing from view named 'ImmutablePropTypeMultiple' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$arezComponentLikeProp = inputs.get(Inputs.arezComponentLikeProp);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$arezComponentLikeProp,
          () ->
              "Required input named 'arezComponentLikeProp' is missing from view named 'ImmutablePropTypeMultiple' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$arezComponentProp = inputs.get(Inputs.arezComponentProp);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$arezComponentProp,
          () ->
              "Required input named 'arezComponentProp' is missing from view named 'ImmutablePropTypeMultiple' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
    final Object raw$arezComponentWithExplicitRequireIdProp =
        inputs.get(Inputs.arezComponentWithExplicitRequireIdProp);
    if (React.shouldCheckInvariants()) {
      Guards.apiInvariant(
          () -> null != raw$arezComponentWithExplicitRequireIdProp,
          () ->
              "Required input named 'arezComponentWithExplicitRequireIdProp' is missing from view named 'ImmutablePropTypeMultiple' so it was either incorrectly omitted or a null value has been incorrectly specified.");
    }
  }

  @Override
  public boolean $$react4j$$_shouldUpdateView(final JsPropertyMap<@Nullable Object> nextInputs) {
    if (React.shouldValidateInputValues()) {
      $$react4j$$_validateInputValues(nextInputs);
    }
    return false;
  }

  @Override
  public void $$react4j$$_componentWillUnmount() {
    ((Arez_React4j_ImmutablePropTypeMultiple) this).dispose();
  }

  @Override
  public @Nullable ReactNode $$react4j$$_renderView() {
    assert Disposable.isNotDisposed(this);
    return Renderable.toReactNode(render());
  }

  static final class Factory {
    static final ViewConstructorFunction TYPE =
        ViewConstructorFunction.named("ImmutablePropTypeMultiple", NativeView::new);

    private Factory() {}
  }

  static final class Inputs {
    static final String booleanProp = React.shouldMinimizeInputKeys() ? "a" : "booleanProp";

    static final String byteProp = React.shouldMinimizeInputKeys() ? "b" : "byteProp";

    static final String charProp = React.shouldMinimizeInputKeys() ? "c" : "charProp";

    static final String doubleProp = React.shouldMinimizeInputKeys() ? "d" : "doubleProp";

    static final String floatProp = React.shouldMinimizeInputKeys() ? "e" : "floatProp";

    static final String intProp = React.shouldMinimizeInputKeys() ? "f" : "intProp";

    static final String longProp = React.shouldMinimizeInputKeys() ? "g" : "longProp";

    static final String shortProp = React.shouldMinimizeInputKeys() ? "h" : "shortProp";

    static final String enumProp = React.shouldMinimizeInputKeys() ? "i" : "enumProp";

    static final String keyedComponentProp =
        React.shouldMinimizeInputKeys() ? "j" : "keyedComponentProp";

    static final String identifiableProp =
        React.shouldMinimizeInputKeys() ? "k" : "identifiableProp";

    static final String objectProp = React.shouldMinimizeInputKeys() ? "l" : "objectProp";

    static final String arezComponentLikeProp =
        React.shouldMinimizeInputKeys() ? "m" : "arezComponentLikeProp";

    static final String arezComponentProp =
        React.shouldMinimizeInputKeys() ? "n" : "arezComponentProp";

    static final String arezComponentWithExplicitRequireIdProp =
        React.shouldMinimizeInputKeys() ? "o" : "arezComponentWithExplicitRequireIdProp";

    static final String nullableEnumProp =
        React.shouldMinimizeInputKeys() ? "p" : "nullableEnumProp";

    static final String nullableKeyedComponentProp =
        React.shouldMinimizeInputKeys() ? "q" : "nullableKeyedComponentProp";

    static final String nullableIdentifiableProp =
        React.shouldMinimizeInputKeys() ? "r" : "nullableIdentifiableProp";

    static final String nullableBoxedBooleanProp =
        React.shouldMinimizeInputKeys() ? "s" : "nullableBoxedBooleanProp";

    static final String nullableBoxedByteProp =
        React.shouldMinimizeInputKeys() ? "t" : "nullableBoxedByteProp";

    static final String nullableBoxedDoubleProp =
        React.shouldMinimizeInputKeys() ? "u" : "nullableBoxedDoubleProp";

    static final String nullableBoxedFloatProp =
        React.shouldMinimizeInputKeys() ? "v" : "nullableBoxedFloatProp";

    static final String nullableBoxedIntProp =
        React.shouldMinimizeInputKeys() ? "w" : "nullableBoxedIntProp";

    static final String nullableBoxedLongProp =
        React.shouldMinimizeInputKeys() ? "x" : "nullableBoxedLongProp";

    static final String nullableBoxedShortProp =
        React.shouldMinimizeInputKeys() ? "y" : "nullableBoxedShortProp";

    static final String nullableObjectProp =
        React.shouldMinimizeInputKeys() ? "z" : "nullableObjectProp";

    static final String nullableArezComponentLikeProp =
        React.shouldMinimizeInputKeys() ? "{" : "nullableArezComponentLikeProp";

    static final String nullableArezComponentProp =
        React.shouldMinimizeInputKeys() ? "|" : "nullableArezComponentProp";

    static final String nullableArezComponentWithExplicitRequireIdProp =
        React.shouldMinimizeInputKeys() ? "}" : "nullableArezComponentWithExplicitRequireIdProp";

    private Inputs() {}
  }

  private static final class NativeView extends GeneratedView<React4j_ImmutablePropTypeMultiple> {
    NativeView(final @Nullable JsPropertyMap<@Nullable Object> $$react4j$$_inputs) {
      super(
          $$react4j$$_inputs,
          (react4j.internal.NativeView $$react4j$$_nativeView,
              @Nullable JsPropertyMap<@Nullable Object> inputs) -> {
            assert null != inputs;
            final var booleanProp =
                Objects.requireNonNull(inputs.getAsAny(Inputs.booleanProp)).asBoolean();
            final var byteProp =
                Objects.requireNonNull(inputs.getAsAny(Inputs.byteProp)).asByte();
            final var charProp =
                Objects.requireNonNull(inputs.getAsAny(Inputs.charProp)).asChar();
            final var doubleProp =
                Objects.requireNonNull(inputs.getAsAny(Inputs.doubleProp)).asDouble();
            final var floatProp =
                Objects.requireNonNull(inputs.getAsAny(Inputs.floatProp)).asFloat();
            final var intProp =
                Objects.requireNonNull(inputs.getAsAny(Inputs.intProp)).asInt();
            final var longProp =
                Objects.requireNonNull(inputs.getAsAny(Inputs.longProp)).asLong();
            final var shortProp =
                Objects.requireNonNull(inputs.getAsAny(Inputs.shortProp)).asShort();
            final ImmutablePropTypeMultiple.MyEnum enumProp =
                Objects.requireNonNull(inputs.getAsAny(Inputs.enumProp)).cast();
            final ImmutablePropTypeMultiple.KeyedComponent keyedComponentProp =
                Objects.requireNonNull(inputs.getAsAny(Inputs.keyedComponentProp))
                    .cast();
            final ImmutablePropTypeMultiple.IdentifiableComponent identifiableProp =
                Objects.requireNonNull(inputs.getAsAny(Inputs.identifiableProp)).cast();
            final Object objectProp =
                Objects.requireNonNull(inputs.getAsAny(Inputs.objectProp)).cast();
            final ImmutablePropTypeMultiple.ArezComponentLikeComponent arezComponentLikeProp =
                Objects.requireNonNull(inputs.getAsAny(Inputs.arezComponentLikeProp))
                    .cast();
            final ImmutablePropTypeMultiple.ArezComponentComponent arezComponentProp =
                Objects.requireNonNull(inputs.getAsAny(Inputs.arezComponentProp))
                    .cast();
            final ImmutablePropTypeMultiple.ArezComponentWithExplicitRequireIdComponent
                arezComponentWithExplicitRequireIdProp = Objects.requireNonNull(
                        inputs.getAsAny(Inputs.arezComponentWithExplicitRequireIdProp))
                    .cast();
            ImmutablePropTypeMultiple.MyEnum nullableEnumProp;
            if (React.shouldCheckInvariants()) {
              final var raw$nullableEnumProp = inputs.getAsAny(Inputs.nullableEnumProp);
              nullableEnumProp = null != raw$nullableEnumProp ? raw$nullableEnumProp.cast() : null;
            } else {
              nullableEnumProp = Js.uncheckedCast(inputs.getAsAny(Inputs.nullableEnumProp));
            }
            ImmutablePropTypeMultiple.KeyedComponent nullableKeyedComponentProp;
            if (React.shouldCheckInvariants()) {
              final var raw$nullableKeyedComponentProp =
                  inputs.getAsAny(Inputs.nullableKeyedComponentProp);
              nullableKeyedComponentProp = null != raw$nullableKeyedComponentProp
                  ? raw$nullableKeyedComponentProp.cast()
                  : null;
            } else {
              nullableKeyedComponentProp =
                  Js.uncheckedCast(inputs.getAsAny(Inputs.nullableKeyedComponentProp));
            }
            ImmutablePropTypeMultiple.IdentifiableComponent nullableIdentifiableProp;
            if (React.shouldCheckInvariants()) {
              final var raw$nullableIdentifiableProp =
                  inputs.getAsAny(Inputs.nullableIdentifiableProp);
              nullableIdentifiableProp =
                  null != raw$nullableIdentifiableProp ? raw$nullableIdentifiableProp.cast() : null;
            } else {
              nullableIdentifiableProp =
                  Js.uncheckedCast(inputs.getAsAny(Inputs.nullableIdentifiableProp));
            }
            Boolean nullableBoxedBooleanProp;
            if (React.shouldCheckInvariants()) {
              final var raw$nullableBoxedBooleanProp =
                  inputs.getAsAny(Inputs.nullableBoxedBooleanProp);
              nullableBoxedBooleanProp =
                  null != raw$nullableBoxedBooleanProp ? raw$nullableBoxedBooleanProp.cast() : null;
            } else {
              nullableBoxedBooleanProp =
                  Js.uncheckedCast(inputs.getAsAny(Inputs.nullableBoxedBooleanProp));
            }
            Byte nullableBoxedByteProp;
            if (React.shouldCheckInvariants()) {
              final var raw$nullableBoxedByteProp = inputs.getAsAny(Inputs.nullableBoxedByteProp);
              nullableBoxedByteProp =
                  null != raw$nullableBoxedByteProp ? raw$nullableBoxedByteProp.cast() : null;
            } else {
              nullableBoxedByteProp =
                  Js.uncheckedCast(inputs.getAsAny(Inputs.nullableBoxedByteProp));
            }
            Double nullableBoxedDoubleProp;
            if (React.shouldCheckInvariants()) {
              final var raw$nullableBoxedDoubleProp =
                  inputs.getAsAny(Inputs.nullableBoxedDoubleProp);
              nullableBoxedDoubleProp =
                  null != raw$nullableBoxedDoubleProp ? raw$nullableBoxedDoubleProp.cast() : null;
            } else {
              nullableBoxedDoubleProp =
                  Js.uncheckedCast(inputs.getAsAny(Inputs.nullableBoxedDoubleProp));
            }
            Float nullableBoxedFloatProp;
            if (React.shouldCheckInvariants()) {
              final var raw$nullableBoxedFloatProp = inputs.getAsAny(Inputs.nullableBoxedFloatProp);
              nullableBoxedFloatProp =
                  null != raw$nullableBoxedFloatProp ? raw$nullableBoxedFloatProp.cast() : null;
            } else {
              nullableBoxedFloatProp =
                  Js.uncheckedCast(inputs.getAsAny(Inputs.nullableBoxedFloatProp));
            }
            Integer nullableBoxedIntProp;
            if (React.shouldCheckInvariants()) {
              final var raw$nullableBoxedIntProp = inputs.getAsAny(Inputs.nullableBoxedIntProp);
              nullableBoxedIntProp =
                  null != raw$nullableBoxedIntProp ? raw$nullableBoxedIntProp.cast() : null;
            } else {
              nullableBoxedIntProp = Js.uncheckedCast(inputs.getAsAny(Inputs.nullableBoxedIntProp));
            }
            Long nullableBoxedLongProp;
            if (React.shouldCheckInvariants()) {
              final var raw$nullableBoxedLongProp = inputs.getAsAny(Inputs.nullableBoxedLongProp);
              nullableBoxedLongProp =
                  null != raw$nullableBoxedLongProp ? raw$nullableBoxedLongProp.cast() : null;
            } else {
              nullableBoxedLongProp =
                  Js.uncheckedCast(inputs.getAsAny(Inputs.nullableBoxedLongProp));
            }
            Short nullableBoxedShortProp;
            if (React.shouldCheckInvariants()) {
              final var raw$nullableBoxedShortProp = inputs.getAsAny(Inputs.nullableBoxedShortProp);
              nullableBoxedShortProp =
                  null != raw$nullableBoxedShortProp ? raw$nullableBoxedShortProp.cast() : null;
            } else {
              nullableBoxedShortProp =
                  Js.uncheckedCast(inputs.getAsAny(Inputs.nullableBoxedShortProp));
            }
            Object nullableObjectProp;
            if (React.shouldCheckInvariants()) {
              final var raw$nullableObjectProp = inputs.getAsAny(Inputs.nullableObjectProp);
              nullableObjectProp =
                  null != raw$nullableObjectProp ? raw$nullableObjectProp.cast() : null;
            } else {
              nullableObjectProp = Js.uncheckedCast(inputs.getAsAny(Inputs.nullableObjectProp));
            }
            ImmutablePropTypeMultiple.ArezComponentLikeComponent nullableArezComponentLikeProp;
            if (React.shouldCheckInvariants()) {
              final var raw$nullableArezComponentLikeProp =
                  inputs.getAsAny(Inputs.nullableArezComponentLikeProp);
              nullableArezComponentLikeProp = null != raw$nullableArezComponentLikeProp
                  ? raw$nullableArezComponentLikeProp.cast()
                  : null;
            } else {
              nullableArezComponentLikeProp =
                  Js.uncheckedCast(inputs.getAsAny(Inputs.nullableArezComponentLikeProp));
            }
            ImmutablePropTypeMultiple.ArezComponentComponent nullableArezComponentProp;
            if (React.shouldCheckInvariants()) {
              final var raw$nullableArezComponentProp =
                  inputs.getAsAny(Inputs.nullableArezComponentProp);
              nullableArezComponentProp = null != raw$nullableArezComponentProp
                  ? raw$nullableArezComponentProp.cast()
                  : null;
            } else {
              nullableArezComponentProp =
                  Js.uncheckedCast(inputs.getAsAny(Inputs.nullableArezComponentProp));
            }
            ImmutablePropTypeMultiple.ArezComponentWithExplicitRequireIdComponent
                nullableArezComponentWithExplicitRequireIdProp;
            if (React.shouldCheckInvariants()) {
              final var raw$nullableArezComponentWithExplicitRequireIdProp =
                  inputs.getAsAny(Inputs.nullableArezComponentWithExplicitRequireIdProp);
              nullableArezComponentWithExplicitRequireIdProp =
                  null != raw$nullableArezComponentWithExplicitRequireIdProp
                      ? raw$nullableArezComponentWithExplicitRequireIdProp.cast()
                      : null;
            } else {
              nullableArezComponentWithExplicitRequireIdProp = Js.uncheckedCast(
                  inputs.getAsAny(Inputs.nullableArezComponentWithExplicitRequireIdProp));
            }
            final React4j_ImmutablePropTypeMultiple $$react4j$$_nativeView$view =
                Disposable.isDisposed(
                            Objects.requireNonNull(inputs.getAsAny(Inputs.arezComponentLikeProp))
                                .cast())
                        || Disposable.isDisposed(
                            Objects.requireNonNull(inputs.getAsAny(Inputs.arezComponentProp))
                                .cast())
                        || Disposable.isDisposed(Objects.requireNonNull(
                                inputs.getAsAny(Inputs.arezComponentWithExplicitRequireIdProp))
                            .cast())
                        || Disposable.isDisposed(
                            Js.uncheckedCast(inputs.getAsAny(Inputs.nullableArezComponentLikeProp)))
                        || Disposable.isDisposed(
                            Js.uncheckedCast(inputs.getAsAny(Inputs.nullableArezComponentProp)))
                        || Disposable.isDisposed(Js.uncheckedCast(
                            inputs.getAsAny(Inputs.nullableArezComponentWithExplicitRequireIdProp)))
                    ? null
                    : new Arez_React4j_ImmutablePropTypeMultiple(
                        $$react4j$$_nativeView,
                        booleanProp,
                        byteProp,
                        charProp,
                        doubleProp,
                        floatProp,
                        intProp,
                        longProp,
                        shortProp,
                        enumProp,
                        keyedComponentProp,
                        identifiableProp,
                        objectProp,
                        arezComponentLikeProp,
                        arezComponentProp,
                        arezComponentWithExplicitRequireIdProp,
                        nullableEnumProp,
                        nullableKeyedComponentProp,
                        nullableIdentifiableProp,
                        nullableBoxedBooleanProp,
                        nullableBoxedByteProp,
                        nullableBoxedDoubleProp,
                        nullableBoxedFloatProp,
                        nullableBoxedIntProp,
                        nullableBoxedLongProp,
                        nullableBoxedShortProp,
                        nullableObjectProp,
                        nullableArezComponentLikeProp,
                        nullableArezComponentProp,
                        nullableArezComponentWithExplicitRequireIdProp);
            if (React.shouldValidateInputValues()) {
              assert null != inputs;
              React4j_ImmutablePropTypeMultiple.$$react4j$$_validateInputValues(inputs);
            }
            return $$react4j$$_nativeView$view;
          },
          true);
    }
  }
}
