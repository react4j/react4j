package react4j.reconciler;

import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;
import org.jspecify.annotations.Nullable;

@JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "WeakMap")
final class WeakKeys<K, V> {
    native @Nullable V get(K key);

    native void set(K key, V value);

    native void delete(K key);
}
