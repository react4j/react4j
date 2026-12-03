package react4j.dom.proptypes.html.attributeTypes;

import java.lang.annotation.Documented;
import org.intellij.lang.annotations.MagicConstant;

/** A true, false, mixed or undefined ARIA state. */
@Documented
@MagicConstant(valuesFromClass = AriaTristate.class)
public @interface AriaTristate {
    String trueValue = "true";
    String falseValue = "false";
    String mixed = "mixed";
    String undefined = "undefined";
}
