package ie.liffeylabs.cs.acceptance;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ie.liffeylabs.cs.Duplicates;
import java.time.Duration;
import org.junit.jupiter.api.Test;

/** CS-1 acceptance: correct, and O(n) instead of O(n^2). */
class CS1AcceptanceTest {

    @Test
    void findsDuplicates() {
        assertTrue(Duplicates.hasDuplicate(new int[] {3, 1, 4, 1, 5}));
        assertFalse(Duplicates.hasDuplicate(new int[] {3, 1, 4, 5}));
        assertFalse(Duplicates.hasDuplicate(new int[] {}));
        assertTrue(Duplicates.hasDuplicate(new int[] {-2, 7, -2}));
    }

    @Test
    void isFastOnHalfAMillionItems() {
        int[] big = new int[500_000];
        for (int i = 0; i < big.length; i++) big[i] = i * 7 - 1_000_000;
        assertTimeoutPreemptively(Duration.ofSeconds(3), () -> assertFalse(Duplicates.hasDuplicate(big)),
                "O(n^2) takes minutes here: use a HashSet");
    }
}
