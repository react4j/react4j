package react4j.processor;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.CodeBlock;
import com.palantir.javapoet.FieldSpec;
import java.util.Objects;
import javax.lang.model.element.Modifier;
import javax.lang.model.type.TypeKind;
import org.jspecify.annotations.Nullable;

final class InputEquality {
    private enum Kind {
        STRICT,
        OBJECTS_EQUALS,
        OBJECTS_DEEP_EQUALS,
        CUSTOM
    }

    private InputEquality() {}

    private static Kind kind(final InputDescriptor input) {
        final var comparator = input.getEqualityComparator();
        if (null == comparator) {
            return Kind.STRICT;
        }
        return switch (comparator.getQualifiedName().toString()) {
            case Constants.OBJECTS_EQUALS_COMPARATOR_CLASSNAME -> Kind.OBJECTS_EQUALS;
            case Constants.OBJECTS_DEEP_EQUALS_COMPARATOR_CLASSNAME -> Kind.OBJECTS_DEEP_EQUALS;
            default -> Kind.CUSTOM;
        };
    }

    static boolean requiresArrayEqualsSuppression(final InputDescriptor input) {
        return TypeKind.ARRAY == input.getType().getKind() && Kind.OBJECTS_EQUALS == kind(input);
    }

    static @Nullable FieldSpec comparatorField(final InputDescriptor input) {
        return Kind.CUSTOM == kind(input)
                ? FieldSpec.builder(
                                ClassName.bestGuess(Constants.EQUALITY_COMPARATOR_CLASSNAME),
                                fieldName(input),
                                Modifier.PRIVATE,
                                Modifier.STATIC,
                                Modifier.FINAL)
                        .initializer("new $T()", ClassName.get(Objects.requireNonNull(input.getEqualityComparator())))
                        .build()
                : null;
    }

    private static String fieldName(final InputDescriptor input) {
        return "$inputComparator_" + input.getName();
    }

    static CodeBlock compare(final InputDescriptor input, final String oldMap, final String newMap) {
        final var kind = kind(input);
        if (Kind.STRICT == kind) {
            return CodeBlock.of(
                    "$T.isTripleEqual( $N.get( Inputs.$N ), $N.get( Inputs.$N ) )",
                    ClassName.get("jsinterop.base", "Js"),
                    oldMap,
                    input.getConstantName(),
                    newMap,
                    input.getConstantName());
        }
        final var oldValue = InputValues.read(input, oldMap);
        final var newValue = InputValues.read(input, newMap);
        if (Kind.CUSTOM == kind) {
            return CodeBlock.of("$N.areEqual($L, $L)", fieldName(input), oldValue, newValue);
        }
        final var method = Kind.OBJECTS_EQUALS == kind ? "equals" : "deepEquals";
        return CodeBlock.of("$T.$N($L, $L)", Objects.class, method, oldValue, newValue);
    }
}
