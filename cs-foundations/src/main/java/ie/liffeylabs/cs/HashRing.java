package ie.liffeylabs.cs;

/**
 * CS-6 (distributed systems: consistent hashing). Decide which cache node holds a key.
 * - Put virtualNodes points per node on a ring (hash of node + "#" + i); a key goes to the first point clockwise.
 * - Adding a node must move only about 1/N of keys (hash(key) % nodes would move most of them).
 * - Use a stable hash (for example the first 8 bytes of MD5), not String.hashCode().
 * - nodeFor with no nodes: IllegalStateException.
 */
public class HashRing {

    public HashRing(int virtualNodes) {
        throw new UnsupportedOperationException("CS-6");
    }

    public void addNode(String node) {
        throw new UnsupportedOperationException("CS-6");
    }

    public void removeNode(String node) {
        throw new UnsupportedOperationException("CS-6");
    }

    public String nodeFor(String key) {
        throw new UnsupportedOperationException("CS-6");
    }
}
