package ie.liffeylabs.cs;

import java.util.List;

/**
 * CS-5 (databases: how an index works). Build once from values (they may repeat).
 * - range(from, to): all values with from <= v <= to, ascending (empty if from > to).
 *   Must be O(log n + k): find the start with binary search, then walk forward.
 * - contains(key): O(log n).
 */
public class SortedIndex {

    public SortedIndex(long[] values) {
        throw new UnsupportedOperationException("CS-5");
    }

    public List<Long> range(long from, long to) {
        throw new UnsupportedOperationException("CS-5");
    }

    public boolean contains(long key) {
        throw new UnsupportedOperationException("CS-5");
    }
}
