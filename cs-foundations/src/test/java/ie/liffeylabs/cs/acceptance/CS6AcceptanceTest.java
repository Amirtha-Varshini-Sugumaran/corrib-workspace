package ie.liffeylabs.cs.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ie.liffeylabs.cs.HashRing;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** CS-6 acceptance: consistent hashing moves few keys when a node is added. */
class CS6AcceptanceTest {

    static Map<String, String> assign(HashRing r, int keys) {
        Map<String, String> m = new HashMap<>();
        for (int i = 0; i < keys; i++) m.put("booking-" + i, r.nodeFor("booking-" + i));
        return m;
    }

    @Test
    void sameKeySameNode() {
        HashRing r = new HashRing(100);
        r.addNode("cache-a");
        r.addNode("cache-b");
        assertEquals(r.nodeFor("booking-42"), r.nodeFor("booking-42"));
    }

    @Test
    void keysAreSpreadFairly() {
        HashRing r = new HashRing(200);
        for (String n : new String[] {"cache-a", "cache-b", "cache-c", "cache-d"}) r.addNode(n);
        Map<String, Integer> count = new HashMap<>();
        assign(r, 20_000).values().forEach(n -> count.merge(n, 1, Integer::sum));
        assertEquals(4, count.size());
        count.values().forEach(c -> assertTrue(c > 3_000 && c < 7_000, "unbalanced: " + count));
    }

    @Test
    void addingANodeMovesOnlyAboutOneFifthOfKeys() {
        HashRing r = new HashRing(200);
        for (String n : new String[] {"cache-a", "cache-b", "cache-c", "cache-d"}) r.addNode(n);
        Map<String, String> before = assign(r, 20_000);
        r.addNode("cache-e");
        Map<String, String> after = assign(r, 20_000);
        long moved = before.keySet().stream().filter(k -> !before.get(k).equals(after.get(k))).count();
        assertTrue(moved > 2_000 && moved < 6_500, "moved " + moved + " of 20000 (hash % n would move about 80%)");
        before.keySet().stream().filter(k -> !before.get(k).equals(after.get(k)))
                .forEach(k -> assertEquals("cache-e", after.get(k), "keys may only move to the new node"));
    }
}
