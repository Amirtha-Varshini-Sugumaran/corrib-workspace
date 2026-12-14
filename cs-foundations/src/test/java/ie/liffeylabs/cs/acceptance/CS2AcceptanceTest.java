package ie.liffeylabs.cs.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import ie.liffeylabs.cs.LruCache;
import java.time.Duration;
import org.junit.jupiter.api.Test;

/** CS-2 acceptance: an LRU cache with O(1) get and put. */
class CS2AcceptanceTest {

    @Test
    void evictsTheLeastRecentlyUsed() {
        LruCache<String, Integer> c = new LruCache<>(2);
        c.put("a", 1);
        c.put("b", 2);
        assertEquals(1, c.get("a"));      // a is now most recent
        c.put("c", 3);                    // evicts b
        assertNull(c.get("b"));
        assertEquals(1, c.get("a"));
        assertEquals(3, c.get("c"));
        assertEquals(2, c.size());
    }

    @Test
    void updatingAKeyMakesItRecent() {
        LruCache<String, Integer> c = new LruCache<>(2);
        c.put("a", 1);
        c.put("b", 2);
        c.put("a", 10);
        c.put("c", 3);                    // evicts b, not a
        assertEquals(10, c.get("a"));
        assertNull(c.get("b"));
    }

    @Test
    void rejectsZeroCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new LruCache<String, Integer>(0));
    }

    @Test
    void isConstantTimePerOperation() {
        assertTimeoutPreemptively(Duration.ofSeconds(3), () -> {
            LruCache<Integer, Integer> c = new LruCache<>(100_000);
            for (int i = 0; i < 1_000_000; i++) {
                c.put(i, i);
                c.get(i / 2);
            }
        }, "a list scan per operation is too slow: use a HashMap plus a linked list");
    }
}
