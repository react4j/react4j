package react4j.dom;

import static react4j.ElementInputs.inputs;

import java.util.Objects;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsPackage;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;
import org.jspecify.annotations.Nullable;
import react4j.ReactElement;
import react4j.dom.DomHost.Element;
import react4j.dom.DomHost.HostElement;
import react4j.dom.DomHost.HostNode;
import react4j.dom.DomHost.Node;
import react4j.reconciler.FiberDevTools;
import react4j.reconciler.Reconciler;
import react4j.reconciler.ReconcilerHost;

final class DomReconcilerHost
        implements ReconcilerHost<
                HostNode, HostElement, DomEvents.State, String, DomReconcilerHost.DomPlan, DomHost.Focus> {
    private static final FiberDevTools DEV_TOOLS = FiberDevTools.connect("react4j-dom");

    static final DomReconcilerHost INSTANCE = new DomReconcilerHost();
    private static final boolean DEVELOPMENT = "development".equals(System.getProperty("react4j.environment"));

    private DomReconcilerHost() {}

    @Override
    public boolean userTimingEnabled() {
        return DEVELOPMENT;
    }

    @Override
    public boolean deferHiddenChildren(ReactElement element) {
        return Js.isTruthy(inputs(element).get("hidden"));
    }

    @Override
    public DomPlan planHost(
            HostFiber<HostNode, HostElement, String> fiber,
            ReactElement element,
            @Nullable ReactElement previousElement,
            boolean mounting) {
        final var inputs = inputs(element);
        final var tag = Js.asString(fiber.type());
        final var content = inputs.get("children");
        final var previous = null == previousElement ? null : inputs(previousElement);
        final var oldContent = null == previous ? null : previous.get("children");
        if (DEVELOPMENT) {
            final var text = isText(content) && (mounting || !Js.typeof(content).equals(Js.typeof(oldContent)))
                    ? stringValue(Objects.requireNonNull(content))
                    : null;
            if (mounting || null != text) {
                DomNesting.checkHost(fiber, tag, mounting, text, fiber::hostStack);
            }
            final var host = mounting ? null : fiber.hostElement();
            DomHost.warnProperties(
                    tag, inputs, null == host ? null : host.element(), fiber.hostOwnerName(element), fiber::hostStack);
        }
        final var hasHtml = DomHost.validateAndHasHtml(tag, inputs, content, DEVELOPMENT ? fiber::hostStack : null);
        final var namespace = mounting ? DomHost.elementNamespace(parentNamespace(fiber), tag) : null;
        final var childContext = null == namespace ? null : DomHost.childNamespace(namespace, tag);
        final var option = "option".equals(tag);
        final var tracksChildren = !hasHtml && !"textarea".equals(tag);
        final var directText = tracksChildren && (option || isText(content));
        final var reconcile = tracksChildren && !directText && !"noscript".equals(tag);
        final var properties = !mounting && !Js.isTripleEqual(previous, inputs);
        final String text;
        if (directText && (mounting || !Js.isTripleEqual(oldContent, content))) {
            if (option) {
                final var nextText = DomHost.optionText(content);
                text = Js.isTripleEqual(DomHost.optionText(oldContent), nextText) ? null : nextText;
            } else {
                text = stringValue(Objects.requireNonNull(content));
            }
        } else {
            text = null;
        }
        final var reset =
                properties && reconcile && null != previous && (isText(oldContent) || DomHost.hasHtml(previous));
        final var restoreControl = !mounting && previousElement != element && DomHost.isControlTag(tag);
        final var autofocus = mounting
                && Boolean.TRUE.equals(inputs.get("autoFocus"))
                && ("button".equals(tag) || DomHost.isControlTag(tag));
        return new DomPlan(
                reconcile, reset, childContext, namespace, text, properties ? inputs : null, restoreControl, autofocus);
    }

    record DomPlan(
            boolean reconcileChildren,
            boolean resetContent,
            @Nullable String childContext,
            @Nullable String namespace,
            @Nullable String text,
            @Nullable JsPropertyMap<@Nullable Object> inputs,
            boolean restoreControl,
            boolean needsMountEffect)
            implements HostPlan<String> {
        @Override
        public boolean hasUpdate() {
            return null != inputs || restoreControl;
        }
    }

    private String parentNamespace(HostFiber<HostNode, HostElement, String> fiber) {
        final var parent = Objects.requireNonNull(fiber.parentHost());
        if (parent.isHostElement()) {
            return Objects.requireNonNull(parent.childHostContext());
        }
        return DomHost.rootNamespace(mountParent(parent.hostContainer()));
    }

    @Override
    public Element createElement(
            HostFiber<HostNode, HostElement, String> fiber, HostNode container, ReactElement element, DomPlan plan) {
        final var tag = Js.asString(fiber.type());
        final var inputs = inputs(element);
        final var namespace = Objects.requireNonNull(plan.namespace());
        final var host = DomHost.createElement(container.node(), namespace, tag, inputs);
        if (DEVELOPMENT) {
            DomHost.warnTag(host, namespace, tag, inputs, fiber::hostStack);
            DomHost.warnShadyDom(host, tag, inputs, fiber.hostOwnerName(element), fiber::hostStack);
        }
        return host;
    }

    @Override
    public DomEvents.State initializeElement(HostElement instance, ReactElement element, DomPlan plan) {
        return DomHost.prepareInitial(instance.element(), Js.asString(element.type()), inputs(element), plan.text());
    }

    @Override
    public void updateElement(HostElement instance, DomEvents.State state, DomPlan plan) {
        if (null != plan.inputs()) {
            DomHost.update(instance.element(), state, plan.inputs(), plan.text());
        }
        if (plan.restoreControl()) {
            DomHost.restoreControlled(instance.element(), state);
        }
    }

    @Override
    public Node createText(HostFiber<HostNode, HostElement, String> fiber, HostNode container, String text) {
        if (DEVELOPMENT) {
            DomNesting.checkText(fiber, text, fiber::hostStack);
        }
        return DomHost.createText(container.node(), text);
    }

    @Override
    public boolean textMatches(HostNode instance, String text) {
        return text.equals(instance.node().nodeValue);
    }

    @Override
    public void setText(HostNode instance, String text) {
        instance.node().nodeValue = text;
    }

    @Override
    public void insert(HostNode parent, HostNode instance, @Nullable HostNode anchor) {
        if (null == anchor) {
            parent.node().appendChild(instance.node());
        } else {
            parent.node().insertBefore(instance.node(), anchor.node());
        }
    }

    @Override
    public void remove(HostNode parent, HostNode instance) {
        parent.node().removeChild(instance.node());
    }

    @Override
    public void resetContent(HostElement instance) {
        instance.element().textContent = "";
    }

    @Override
    public void setHidden(HostElement instance, ReactElement element, boolean hidden) {
        if (hidden) {
            instance.element().style.setProperty("display", "none");
        } else {
            final var style = inputs(element).get("style");
            final var display = null == style
                    ? null
                    : Js.<JsPropertyMap<@Nullable Object>>uncheckedCast(style).get("display");
            instance.element().style.setProperty("display", null == display ? "" : stringValue(display));
        }
    }

    @Override
    public Node mountParent(HostNode container) {
        final var node = container.node();
        return 8 == node.nodeType ? DomHost.requireNode(node.parentNode) : node;
    }

    @Override
    public @Nullable HostNode containerAnchor(HostNode container) {
        return 8 == container.node().nodeType ? container : null;
    }

    @Override
    public Object createPortalState(HostNode container) {
        return JsPropertyMap.of("containerInfo", container, "pendingChildren", null, "implementation", null);
    }

    @Override
    public void onPortalPlacement(HostNode boundary, HostNode parent) {
        if (!Renderer.isRoot(boundary.node())) {
            DomHost.trapPortalClick(parent.node());
        }
    }

    @Override
    public void attachElement(
            DomEvents.State state, HostNode container, HostNode rootContainer, DomEvents.@Nullable State parentState) {
        DomEvents.attach(state, container.node(), rootContainer.node(), parentState);
    }

    @Override
    public void clearElement(HostElement instance) {
        DomHost.clear(instance.element());
    }

    @Override
    public void commitMount(HostElement instance) {
        instance.element().focus(null);
    }

    @Override
    public void initializeRoot(HostNode container, boolean concurrent) {
        if (!concurrent) {
            final var node = container.node();
            for (var child = node.firstChild; null != child; child = node.firstChild) {
                node.removeChild(child);
            }
        }
    }

    @Override
    public boolean isProfiling() {
        return DEV_TOOLS.isActive();
    }

    @Override
    public DomHost.@Nullable Focus prepareCommit(HostNode container) {
        final var focus = DomHost.Focus.read(container.node().document());
        DomEvents.pause();
        return focus;
    }

    @Override
    public void resetAfterCommit(DomHost.@Nullable Focus state) {
        try {
            if (null != state) {
                state.restore();
            }
        } finally {
            DomEvents.resume();
        }
    }

    @Override
    public void onCommitRoot(Reconciler.Root root) {
        if (DEV_TOOLS.isActive()) {
            DEV_TOOLS.onCommitRoot(root);
        }
    }

    @Override
    public void onCommitUnmount(HostFiber<?, ?, ?> fiber) {
        DEV_TOOLS.onCommitUnmount(fiber);
    }

    private static boolean isText(@Nullable Object value) {
        final var type = Js.typeof(value);
        return "string".equals(type) || "number".equals(type);
    }

    @JsMethod(namespace = JsPackage.GLOBAL, name = "String")
    private static native String stringValue(Object value);
}
