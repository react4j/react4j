package react4j.dom.proptypes.html.attributeTypes;

import java.lang.annotation.Documented;
import org.intellij.lang.annotations.MagicConstant;

/** The action performed on a target popover. */
@Documented
@MagicConstant(valuesFromClass = PopoverTargetAction.class)
public @interface PopoverTargetAction {
    String toggle = "toggle";
    String show = "show";
    String hide = "hide";
}
