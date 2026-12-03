package react4j.reconciler;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import jsinterop.annotations.JsConstructor;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;
import org.jspecify.annotations.Nullable;

final class WeakKeys<K, V> {
    private final KeysProvider<K, V> _provider = new KeysProvider<>();

    @Nullable
    V get(K key) {
        return _provider.get(key);
    }

    void set(K key, V value) {
        _provider.set(key, value);
    }

    void delete(K key) {
        _provider.delete(key);
    }

    private static final class KeysProvider<K, V> extends AbstractKeysProvider<K, V> {
        @GwtIncompatible
        private final ReferenceQueue<K> _collected = new ReferenceQueue<>();

        @GwtIncompatible
        private final HashMap<Key<K>, V> _entries = new HashMap<>();

        @JsConstructor
        private KeysProvider() {}

        @GwtIncompatible
        @Override
        @Nullable
        V get(K key) {
            purgeCollected();
            return _entries.get(new Key<>(key, null));
        }

        @GwtIncompatible
        @Override
        void set(K key, V value) {
            purgeCollected();
            _entries.put(new Key<>(key, _collected), value);
        }

        @GwtIncompatible
        @Override
        void delete(K key) {
            purgeCollected();
            _entries.remove(new Key<>(key, null));
        }

        @GwtIncompatible
        private void purgeCollected() {
            for (var collected = _collected.poll(); null != collected; collected = _collected.poll()) {
                _entries.remove(collected);
            }
        }

        @GwtIncompatible
        private static final class Key<K> extends WeakReference<K> {
            private final int _hash;

            private Key(K key, @Nullable ReferenceQueue<? super K> queue) {
                super(key, queue);
                _hash = System.identityHashCode(key);
            }

            @Override
            public int hashCode() {
                return _hash;
            }

            @Override
            public boolean equals(@Nullable Object other) {
                final var key = get();
                return this == other || null != key && other instanceof Key<?> reference && key == reference.get();
            }
        }
    }

    @JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "WeakMap")
    private abstract static class AbstractKeysProvider<K, V> {
        native @Nullable V get(K key);

        native void set(K key, V value);

        native void delete(K key);
    }
}
