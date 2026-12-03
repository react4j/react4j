package react4j.reconciler;

import static react4j.ElementInputs.inputs;
import static react4j.reconciler.Reconciler.CONTEXT_TYPE;
import static react4j.reconciler.Reconciler.DEVELOPMENT;
import static react4j.reconciler.Reconciler.NO_CHILDREN;
import static react4j.reconciler.Reconciler.consoleError;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Objects;
import jsinterop.annotations.JsMethod;
import jsinterop.base.Js;
import org.jspecify.annotations.Nullable;
import react4j.Context;
import react4j.React;
import react4j.ReactElement;
import react4j.internal.RuntimeValues;
import react4j.reconciler.Reconciler.Completion;
import react4j.reconciler.Reconciler.Kind;
import react4j.reconciler.Reconciler.RenderFailure;
import react4j.reconciler.Reconciler.Scope;

final class ChildReconciler {
    private static final Object PROVIDER_TYPE = RuntimeValues.symbol("react.provider");
    private static final WeakKeys<ReactElement, Boolean> CHECKED_FRAGMENT_PROPS = new WeakKeys<>();
    private static final HashSet<String> WARNED_MISSING_KEYS = new HashSet<>();
    private static boolean _warnedGeneratorChildren;
    private static boolean _warnedMapChildren;
    private static final HashSet<String> FUNCTION_CHILD_WARNINGS = new HashSet<>();

    private ChildReconciler() {}

    @JsMethod
    private static native @Nullable Object childIteratorJavaScript(Object value);

    private static @Nullable Object childIterator(Object value) {
        if (RuntimeValues.IS_JAVASCRIPT) {
            return childIteratorJavaScript(value);
        }
        return value instanceof Iterable<?> children ? children : null;
    }

    @JsMethod
    private static native boolean isGenerator(Object value);

    @JsMethod
    private static native @Nullable Object[] iterateChildrenJavaScript(Object value, Object iterator);

    private static @Nullable Object[] iterateChildren(Object value, Object iterator) {
        if (RuntimeValues.IS_JAVASCRIPT) {
            return iterateChildrenJavaScript(value, iterator);
        }
        final var children = new ArrayList<@Nullable Object>();
        for (final var child : (Iterable<?>) iterator) {
            children.add(RuntimeValues.nodeValue(child));
        }
        return children.toArray();
    }

    private static @Nullable Object[] normalizeChildren(@Nullable Object[] children) {
        final var result = new @Nullable Object[children.length];
        for (int i = 0; i < children.length; i++) {
            result[i] = RuntimeValues.nodeValue(children[i]);
        }
        return result;
    }

    @JsMethod
    private static native void invalidChildObjectJavaScript(Object value, String addendum);

    private static void invalidChildObject(Object value, String addendum) {
        if (RuntimeValues.IS_JAVASCRIPT) {
            invalidChildObjectJavaScript(value, addendum);
        } else {
            final var text = RuntimeValues.text(value);
            final var description = "[object Object]".equals(text)
                    ? "object with keys {" + String.join(", ", RuntimeValues.objectKeys(value)) + "}"
                    : text;
            throw new IllegalArgumentException(
                    "Objects are not valid as a React child (found: " + description + ")." + addendum);
        }
    }

    static void reconcile(Fiber parent, @Nullable Object next, @Nullable Scope scope, Completion complete) {
        final var previous = parent.children;
        var content = RuntimeValues.nodeValue(next);
        var element = ReactElement.isElement(content);
        if (element) {
            final var fragment = Js.<ReactElement>uncheckedCast(content);
            if (React.Fragment == fragment.type() && null == fragment.key()) {
                if (DEVELOPMENT) {
                    validateFragmentProps(parent, fragment);
                }
                content = RuntimeValues.nodeValue(inputs(fragment).get("children"));
                element = ReactElement.isElement(content);
            }
        }
        if (null == content || !isChild(parent, content)) {
            if (0 != previous.length) {
                parent.children = NO_CHILDREN;
                parent.queueDeletions(previous);
            }
            complete.finish(null);
            return;
        }
        final @Nullable Object[] values;
        try {
            if (RuntimeValues.isArray(content)) {
                values =
                        RuntimeValues.IS_JAVASCRIPT ? Js.uncheckedCast(content) : normalizeChildren((Object[]) content);
            } else if (element || Portal.isPortal(content)) {
                values = null;
            } else {
                final var iterator = childIterator(content);
                if (DEVELOPMENT && null != iterator) {
                    warnIterableChildren(parent, content, iterator);
                }
                values = null == iterator ? null : iterateChildren(content, iterator);
            }
        } catch (Throwable error) {
            parent.children = NO_CHILDREN;
            parent.queueDeletions(previous);
            complete.finish(new RenderFailure(parent, error));
            return;
        }
        if (null != values) {
            if (DEVELOPMENT) {
                validateChildKeys(parent, values);
            }
            if (1 != values.length || !reuseSingle(parent, values[0], scope, complete)) {
                final var deletionPosition = parent.root.mutationCount();
                if (parent.asynchronousRender() || parent.tracksLegacyReturns() || 0 == previous.length) {
                    new ChildList(parent, values, previous, scope, complete, 0, deletionPosition, null).advance();
                } else {
                    reconcileAlignedChildren(parent, values, previous, scope, complete, deletionPosition);
                }
            }
            return;
        }
        if (reuseSingle(parent, content, scope, complete)) {
            return;
        }
        final Fiber child;
        try {
            child = matchChild(parent, content, 0, null);
        } catch (Throwable error) {
            parent.children = NO_CHILDREN;
            parent.queueDeletions(previous);
            complete.finish(new RenderFailure(parent, error));
            return;
        }
        if (1 != previous.length || previous[0] != child) {
            parent.children = new Fiber[] {child};
        }
        parent.reuse(child, content, 0, 0, !child._initialized, scope, complete);
    }

    private static Fiber matchSingle(Fiber parent, Kind kind, Object type, @Nullable String key) {
        final var previous = parent.children;
        Fiber candidate = null;
        if (Kind.TEXT == kind) {
            if (0 != previous.length && matchesKindAndType(previous[0], kind, type)) {
                candidate = previous[0];
            }
        } else {
            for (final var child : previous) {
                if (sameKey(key, child.key)) {
                    if (matchesKindAndType(child, kind, type)) {
                        candidate = child;
                    }
                    break;
                }
            }
        }
        for (final var child : previous) {
            if (child != candidate) {
                parent.root.queueDeletion(child);
            }
        }
        return null != candidate ? candidate : new Fiber(parent.root, parent, kind, type, key);
    }

    private static void warnIterableChildren(Fiber parent, Object content, Object iterator) {
        if (RuntimeValues.IS_JAVASCRIPT && !_warnedGeneratorChildren && isGenerator(content)) {
            _warnedGeneratorChildren = true;
            consoleError("Warning: Using Generators as children is unsupported and will likely yield "
                    + "unexpected results because enumerating a generator mutates it. "
                    + "You may convert it to an array with `Array.from()` or the `[...spread]` operator "
                    + "before rendering. Keep in mind you might need to polyfill these features for older browsers."
                    + RenderFailure.stackFrom(parent));
        }
        if (RuntimeValues.IS_JAVASCRIPT
                && !_warnedMapChildren
                && iterator == ClassComponent.properties(content).get("entries")) {
            _warnedMapChildren = true;
            consoleError("Warning: Using Maps as children is unsupported and will likely yield "
                    + "unexpected results. Convert it to a sequence/iterable of keyed ReactElements instead."
                    + RenderFailure.stackFrom(parent));
        }
    }

    private static void validateChildKeys(Fiber parent, @Nullable Object[] values) {
        final var keys = new HashSet<String>();
        String stack = null;
        for (final var value : values) {
            if (null == value) {
                continue;
            }
            final String key;
            if (ReactElement.isElement(value)) {
                final var element = Js.<ReactElement>uncheckedCast(value);
                key = element.key();
                final var store = ClassComponent.properties(value).get("_store");
                if (null == key
                        && null != store
                        && !RuntimeValues.truthy(
                                ClassComponent.properties(store).get("validated"))) {
                    ClassComponent.properties(store).set("validated", true);
                    if (null == stack) {
                        stack = RenderFailure.stackFrom(parent);
                    }
                    if (WARNED_MISSING_KEYS.add(stack)) {
                        consoleError("Warning: Each child in an array or iterator should have a unique \"key\" prop."
                                + missingKeyOwner(parent, element)
                                + " See https://fb.me/react-warning-keys for more information."
                                + stack);
                    }
                }
            } else if (Portal.isPortal(value)) {
                key = Js.<Portal>uncheckedCast(value).key;
            } else {
                continue;
            }
            if ("string".equals(RuntimeValues.typeof(key)) && !keys.add(Objects.requireNonNull(key))) {
                if (null == stack) {
                    stack = RenderFailure.stackFrom(parent);
                }
                consoleError("Warning: Encountered two children with the same key, `"
                        + key
                        + "`. Keys should be unique so that components maintain their identity across updates."
                        + " Non-unique keys may cause children to be duplicated and/or omitted — the behavior is"
                        + " unsupported and could change in a future version." + stack);
            }
        }
    }

    private static String missingKeyOwner(Fiber parent, ReactElement child) {
        final var parentElement = parent.node;
        if (Kind.HOST != parent.kind || null == parentElement) {
            return "";
        }
        final var receiver = RenderFailure.elementOwnerName(parentElement);
        if (null == receiver) {
            return null == parentElement.owner()
                    ? "\n\nCheck the top-level render call using <" + parent.type + ">."
                    : "";
        }
        final var creator = RenderFailure.elementOwnerName(child);
        final var addendum = "\n\nCheck the render method of `" + receiver + "`.";
        return null != creator && child.owner() != parentElement.owner()
                ? addendum + " It was passed a child from " + creator + "."
                : addendum;
    }

    static void validateFragmentProps(Fiber parent, ReactElement fragment) {
        // Upstream JSX validates fragment attributes when it creates its development element record.
        if (null != ClassComponent.properties(fragment).get("_store") || null != CHECKED_FRAGMENT_PROPS.get(fragment)) {
            return;
        }
        CHECKED_FRAGMENT_PROPS.set(fragment, true);
        for (final var name : RuntimeValues.objectKeys(inputs(fragment))) {
            if (!"children".equals(name) && !"key".equals(name)) {
                consoleError("Warning: Invalid prop `" + name + "` supplied to `React.Fragment`. React.Fragment"
                        + " can only have `key` and `children` props." + RenderFailure.stackFrom(parent));
                break;
            }
        }
        if (null != fragment.ref()) {
            consoleError(
                    "Warning: Invalid attribute `ref` supplied to `React.Fragment`." + RenderFailure.stackFrom(parent));
        }
    }

    private static boolean reuseSingle(
            Fiber parent, @Nullable Object value, @Nullable Scope scope, Completion complete) {
        if (1 == parent.children.length && null != value && matchesSlot(parent.children[0], value, 0)) {
            final var child = parent.children[0];
            parent.reuse(child, value, 0, 0, !child._initialized, scope, complete);
            return true;
        }
        return false;
    }

    private static void reconcileAlignedChildren(
            Fiber parent,
            @Nullable Object[] values,
            Fiber[] previous,
            @Nullable Scope scope,
            Completion complete,
            int deletionPosition) {
        final var count = Math.min(values.length, previous.length);
        RenderFailure failure = null;
        int position = 0;
        while (position < count) {
            final var child = previous[position];
            final var value = values[position];
            if (null == value || !child._initialized || child._index != position || child._position != position) {
                break;
            }
            final var sameDescription = RuntimeValues.same(child._description, value);
            try {
                if (!sameDescription && !matchesElement(child, value)) {
                    break;
                }
            } catch (Throwable error) {
                failure = new RenderFailure(parent, error);
                break;
            }
            position++;
            if (sameDescription && child.canReuseInScope(scope)) {
                child.queuePlacement();
            } else {
                child.update(value, scope, parent.root.synchronousCompletion());
                failure = parent.root.resultFailure();
                if (null != failure) {
                    break;
                }
            }
        }
        if (position == values.length && position == previous.length) {
            complete.finish(failure);
        } else {
            new ChildList(parent, values, previous, scope, complete, position, deletionPosition, failure).advance();
        }
    }

    private static final class ChildList {
        private final Fiber _parent;
        private final @Nullable Object[] _values;
        private final Fiber[] _previous;
        private Fiber @Nullable [] _next;
        private final @Nullable Scope _scope;
        private final Completion _complete;
        private final Completion _completeChild;
        private int _index;
        private int _cursor;
        private int _position;
        private int _lastPlacedIndex;
        private int _deletionPosition;
        private @Nullable LinkedHashMap<Object, Fiber> _unmatched;
        private @Nullable RenderFailure _failure;

        private ChildList(
                Fiber parent,
                @Nullable Object[] values,
                Fiber[] previous,
                @Nullable Scope scope,
                Completion complete,
                int prefix,
                int deletionPosition,
                @Nullable RenderFailure failure) {
            _parent = parent;
            _values = values;
            _previous = previous;
            _scope = scope;
            _complete = complete;
            _completeChild = parent.asynchronousRender() ? this::completed : parent.root.synchronousCompletion();
            _index = prefix;
            _cursor = prefix;
            _position = prefix;
            _lastPlacedIndex = 0 == prefix ? 0 : prefix - 1;
            _deletionPosition = deletionPosition;
            _failure = failure;
        }

        private void advance() {
            while (_index < _values.length) {
                final var index = _index++;
                final var value = _values[index];
                if (null == value || !isChild(_parent, value)) {
                    continue;
                }
                final Fiber child;
                try {
                    child = match(value, index);
                } catch (Throwable error) {
                    _failure = RenderFailure.combine(_failure, new RenderFailure(_parent, error));
                    break;
                }
                var next = _next;
                if (null == next && (_position >= _previous.length || _previous[_position] != child)) {
                    next = 0 == _position ? new Fiber[_values.length] : Arrays.copyOf(_previous, _values.length);
                    _next = next;
                }
                if (null != next) {
                    next[_position] = child;
                }
                final boolean place;
                if (!child._initialized || child._index < _lastPlacedIndex) {
                    place = true;
                } else {
                    _lastPlacedIndex = child._index;
                    place = false;
                }
                _parent.reuse(child, value, index, _position++, place, _scope, _completeChild);
                if (_parent.asynchronousRender()) {
                    return;
                }
                completed(_parent.root.resultFailure());
            }
            // Finish matching before recording removals ahead of this list's child effects.
            final var unmatched = _unmatched;
            if (null != unmatched) {
                _parent.root.effects.queueDeletions(_deletionPosition, unmatched.values());
            } else {
                _parent.root.effects.queueDeletions(_deletionPosition, _previous, _cursor);
            }
            final var next = _next;
            if (null != next || _position != _previous.length) {
                _parent.children = Fiber.sliceChildren(null == next ? _previous : next, 0, _position);
            }
            _complete.finish(_failure);
        }

        private void completed(@Nullable RenderFailure failure) {
            _failure = RenderFailure.combine(_failure, failure);
            if (_parent.asynchronousRender()) {
                advance();
            }
        }

        private Fiber match(Object value, int index) {
            if (null == _unmatched && _cursor < _previous.length) {
                final var child = _previous[_cursor];
                if (matchesSlot(child, value, index)) {
                    _cursor++;
                    return child;
                }
            }
            return matchChild(_parent, value, index, this);
        }

        private Fiber match(Kind kind, Object type, @Nullable String key, int index) {
            if (null == _unmatched && _cursor == _previous.length) {
                return new Fiber(_parent.root, _parent, kind, type, key);
            }
            final Object lookupKey = null == key ? index : key;
            if (null == _unmatched) {
                final var child = _previous[_cursor];
                if (lookupKey.equals(reconciliationKey(child)) && matchesKindAndType(child, kind, type)) {
                    _cursor++;
                    return child;
                }
                final var unmatched = new LinkedHashMap<Object, Fiber>();
                ArrayList<Fiber> duplicates = null;
                for (; _cursor < _previous.length; _cursor++) {
                    final var leftover = _previous[_cursor];
                    final var duplicate = unmatched.put(reconciliationKey(leftover), leftover);
                    if (null != duplicate) {
                        if (null == duplicates) {
                            duplicates = new ArrayList<>();
                        }
                        duplicates.add(duplicate);
                    }
                }
                if (null != duplicates) {
                    _parent.root.effects.queueDeletions(_deletionPosition, duplicates);
                    _deletionPosition += duplicates.size();
                }
                _unmatched = unmatched;
            }
            final var unmatched = Objects.requireNonNull(_unmatched);
            final var child = unmatched.get(lookupKey);
            if (null != child && matchesKindAndType(child, kind, type)) {
                unmatched.remove(lookupKey);
                return child;
            }
            return new Fiber(_parent.root, _parent, kind, type, key);
        }
    }

    private static Fiber matchChild(Fiber parent, Object next, int index, @Nullable ChildList list) {
        final Kind kind;
        final Object type;
        final String key;
        if (ReactElement.isElement(next)) {
            final var element = Js.<ReactElement>uncheckedCast(next);
            type = element.type();
            if ("string".equals(RuntimeValues.typeof(type))) {
                kind = Kind.HOST;
            } else if (React.Fragment == type
                    || React.StrictMode == type
                    || React.ConcurrentMode == type
                    || React.Suspense == type
                    || React.Profiler == type) {
                kind = Kind.FRAGMENT;
            } else if (type instanceof Context.Provider<?> || Fiber.hasMarker(type, PROVIDER_TYPE)) {
                kind = Kind.PROVIDER;
            } else if (type instanceof Context.Consumer<?>
                    || !RuntimeValues.IS_JAVASCRIPT && type instanceof Context<?>
                    || Fiber.hasMarker(type, CONTEXT_TYPE)) {
                kind = Kind.CONSUMER;
            } else {
                kind = Kind.VIEW;
            }
            key = element.key();
        } else if (Portal.isPortal(next)) {
            final var portal = Js.<Portal>uncheckedCast(next);
            kind = Kind.PORTAL;
            type = portal.containerInfo;
            key = portal.key;
        } else if (RuntimeValues.isArray(next) || null != childIterator(next)) {
            kind = Kind.FRAGMENT;
            type = React.Fragment;
            key = null;
        } else {
            final var valueType = RuntimeValues.typeof(next);
            if ("object".equals(valueType)) {
                invalidChildObject(
                        next,
                        DEVELOPMENT
                                ? " If you meant to render a collection of children, use an array instead."
                                        + RenderFailure.stackFrom(parent)
                                : "");
            }
            kind = Kind.TEXT;
            type = Kind.TEXT;
            key = null;
        }
        return null == list ? matchSingle(parent, kind, type, key) : list.match(kind, type, key, index);
    }

    private static boolean matchesKindAndType(Fiber fiber, Kind kind, Object type) {
        return kind == fiber.kind && RuntimeValues.same(type, fiber.type);
    }

    private static boolean matchesDescription(Fiber fiber, Object value, int index) {
        return (null != fiber.key || fiber._index == index) && RuntimeValues.same(fiber._description, value);
    }

    private static boolean matchesSlot(Fiber fiber, Object value, int index) {
        if (matchesDescription(fiber, value, index)) {
            return true;
        }
        if (null == fiber.key && fiber._index != index) {
            return false;
        }
        return matchesElement(fiber, value);
    }

    private static boolean matchesElement(Fiber fiber, Object value) {
        if (!ReactElement.isElement(value)) {
            return false;
        }
        final var element = Js.<ReactElement>uncheckedCast(value);
        return RuntimeValues.same(fiber.type, element.type()) && sameKey(fiber.key, element.key());
    }

    private static boolean sameKey(@Nullable String a, @Nullable String b) {
        return RuntimeValues.same(a, b) || null == a && null == b;
    }

    private static Object reconciliationKey(Fiber fiber) {
        return null == fiber.key ? fiber._index : fiber.key;
    }

    private static boolean isChild(Fiber parent, Object value) {
        final var type = RuntimeValues.typeof(value);
        if (DEVELOPMENT && "function".equals(type)) {
            final var stack = RenderFailure.stackFrom(parent);
            if (FUNCTION_CHILD_WARNINGS.add(stack)) {
                consoleError("Warning: Functions are not valid as a React child. This may happen if you return a"
                        + " Component instead of <Component /> from render. Or maybe you meant to call this function"
                        + " rather than return it." + stack);
            }
        }
        return "object".equals(type) || "number".equals(type) || "string".equals(type);
    }
}
