package ie.liffeylabs.cs;

/**
 * CS-2 (data structures). A least-recently-used cache, like the ones in front of databases.
 * - get(key): the value or null; using a key makes it "most recent".
 * - put(key, value): add or update (also makes it most recent); when full, remove the least recently used.
 * - get and put must be O(1). Hint: a HashMap plus a doubly linked list.
 * - capacity <= 0: IllegalArgumentException.
 */
public class LruCache<K, V> {

    public LruCache(int capacity) {
        throw new UnsupportedOperationException("CS-2");
    }

    public V get(K key) {
        throw new UnsupportedOperationException("CS-2");
    }

    public void put(K key, V value) {
        throw new UnsupportedOperationException("CS-2");
    }

    public int size() {
        throw new UnsupportedOperationException("CS-2");
    }
}
