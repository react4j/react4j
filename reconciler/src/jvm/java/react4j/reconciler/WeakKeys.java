package react4j.reconciler;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import org.jspecify.annotations.Nullable;

final class WeakKeys<K, V> {
    private final ReferenceQueue<K> _collected = new ReferenceQueue<>();
    private final HashMap<Key<K>, V> _entries = new HashMap<>();

    @Nullable
    V get(K key) {
        purgeCollected();
        return _entries.get(new Key<>(key, null));
    }

    void set(K key, V value) {
        purgeCollected();
        _entries.put(new Key<>(key, _collected), value);
    }

    void delete(K key) {
        purgeCollected();
        _entries.remove(new Key<>(key, null));
    }

    private void purgeCollected() {
        for (var collected = _collected.poll(); null != collected; collected = _collected.poll()) {
            _entries.remove(collected);
        }
    }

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
