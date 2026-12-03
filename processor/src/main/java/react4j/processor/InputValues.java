package react4j.processor;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.CodeBlock;
import java.util.List;
import java.util.Objects;
import javax.lang.model.element.Element;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;
import org.realityforge.proton.ProcessorException;

/** Emits conversions from native props to Java input values. */
final class InputValues {
    private static final ClassName REACT_CLASSNAME = ClassName.get("react4j", "React");
    private static final ClassName JS_CLASSNAME = ClassName.get("jsinterop.base", "Js");

    private InputValues() {}

    static CodeBlock convertedLocalType(final InputDescriptor input, final String converter) {
        return "cast".equals(converter)
                ? CodeBlock.of("$T", input.getTypeName().withoutAnnotations())
                : CodeBlock.of("var");
    }

    static String converter(final TypeMirror type, final Element element) {
        return switch (type.getKind()) {
            case BOOLEAN -> "asBoolean";
            case BYTE -> "asByte";
            case CHAR -> "asChar";
            case DOUBLE -> "asDouble";
            case FLOAT -> "asFloat";
            case INT -> "asInt";
            case LONG -> "asLong";
            case SHORT -> "asShort";
            case TYPEVAR, ARRAY -> "cast";
            case DECLARED ->
                "java.lang.String".equals(((DeclaredType) type).asElement().toString()) ? "asString" : "cast";
            default ->
                throw new ProcessorException(
                        "Return type of @Input method is not yet " + "handled. Type: " + type.getKind(), element);
        };
    }

    static CodeBlock constructorLocal(
            final InputDescriptor input,
            final String localName,
            final List<String> parameterNames,
            final CodeBlock property) {
        final var type = input.getType();
        final var converter = converter(type, input.getElement());
        if (type.getKind().isPrimitive() || Nullability.Nullness.NULLABLE != input.getNullness()) {
            return CodeBlock.builder()
                    .addStatement(
                            "final $L $N = $T.requireNonNull( $L ).$N()",
                            convertedLocalType(input, converter),
                            localName,
                            Objects.class,
                            property,
                            converter)
                    .build();
        }
        var rawName = "raw$" + localName;
        while (parameterNames.contains(rawName)) {
            rawName += "$";
        }
        return CodeBlock.builder()
                .addStatement("$T $N", input.getTypeName().withoutAnnotations(), localName)
                .beginControlFlow("if ( $T.shouldCheckInvariants() )", REACT_CLASSNAME)
                .addStatement("final var $N = $L", rawName, property)
                .addStatement("$N = null != $N ? $N.$N() : null", localName, rawName, rawName, converter)
                .nextControlFlow("else")
                .addStatement("$N = $T.uncheckedCast( $L )", localName, JS_CLASSNAME, property)
                .endControlFlow()
                .build();
    }

    static CodeBlock read(final InputDescriptor input, final String map) {
        final var type = input.getType();
        if (type.getKind().isPrimitive()) {
            return CodeBlock.of(
                    "$T.requireNonNull($N.getAsAny($T.Inputs.$N)).$N()",
                    Objects.class,
                    map,
                    input.getDescriptor().getEnhancedClassName(),
                    input.getConstantName(),
                    converter(type, input.getElement()));
        }
        return castReference(
                input,
                CodeBlock.of(
                        "$N.get($T.Inputs.$N)",
                        map,
                        input.getDescriptor().getEnhancedClassName(),
                        input.getConstantName()));
    }

    static CodeBlock readValue(final InputDescriptor input, final CodeBlock value) {
        final var type = input.getType();
        return type.getKind().isPrimitive()
                ? CodeBlock.of(
                        "$T.requireNonNull($T.asAny($L)).$N()",
                        Objects.class,
                        JS_CLASSNAME,
                        value,
                        converter(type, input.getElement()))
                : castReference(input, value);
    }

    private static CodeBlock castReference(final InputDescriptor input, final CodeBlock raw) {
        final var value = CodeBlock.of("$T.<$T>uncheckedCast($L)", JS_CLASSNAME, input.getTypeName(), raw);
        return input.isNonNull() ? CodeBlock.of("$T.requireNonNull($L)", Objects.class, value) : value;
    }
}
