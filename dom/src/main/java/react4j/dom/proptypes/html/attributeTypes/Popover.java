package react4j.dom.proptypes.html.attributeTypes;

import java.lang.annotation.Documented;
import org.intellij.lang.annotations.MagicConstant;

/** The display behavior of a popover. */
@Documented
@MagicConstant(valuesFromClass = Popover.class)
public @interface Popover {
    String auto = "auto";
    String manual = "manual";
    String hint = "hint";
}
