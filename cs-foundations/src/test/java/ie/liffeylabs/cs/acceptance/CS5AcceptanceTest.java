package ie.liffeylabs.cs.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ie.liffeylabs.cs.SortedIndex;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

/** CS-5 acceptance: an index answers range queries in O(log n + k), like a database B-tree. */
class CS5AcceptanceTest {

    @Test
    void rangeAndContains() {
        SortedIndex ix = new SortedIndex(new long[] {50, 10, 30, 30, 70, 20});
        assertEquals(List.of(20L, 30L, 30L, 50L), ix.range(15, 50));
        assertEquals(List.of(), ix.range(80, 90));
        assertEquals(List.of(), ix.range(50, 10));
        assertTrue(ix.contains(70));
        assertFalse(ix.contains(40));
    }

    @Test
    void manySmallQueriesOnABigIndexAreFast() {
        long[] v = new long[1_000_000];
        for (int i = 0; i < v.length; i++) v[i] = (i * 2_654_435_761L) % 10_000_000;
        SortedIndex ix = new SortedIndex(v);
        assertTimeoutPreemptively(Duration.ofSeconds(3), () -> {
            for (int q = 0; q < 100_000; q++) ix.range(q * 97L, q * 97L + 20);
        }, "each query scans the whole array: use binary search to find the start");
    }
}
