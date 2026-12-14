package ie.liffeylabs.cs.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ie.liffeylabs.cs.Ledger;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** CS-3 acceptance: thread-safe transfers, no lost money, no deadlock. */
class CS3AcceptanceTest {

    @Test
    void basicRules() {
        Ledger l = new Ledger(new long[] {100, 0});
        assertTrue(l.transfer(0, 1, 40));
        assertFalse(l.transfer(0, 1, 1000), "not enough money");
        assertEquals(60, l.balance(0));
        assertEquals(40, l.balance(1));
        assertThrows(IllegalArgumentException.class, () -> l.transfer(0, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> l.transfer(1, 1, 5));
    }

    @Test
    void manyThreadsNeverLoseMoneyOrDeadlock() {
        assertTimeoutPreemptively(Duration.ofSeconds(20), () -> {
            long[] open = new long[5];
            java.util.Arrays.fill(open, 10_000);
            Ledger l = new Ledger(open);
            List<Thread> threads = new ArrayList<>();
            for (int t = 0; t < 8; t++) {
                final int seed = t;
                threads.add(new Thread(() -> {
                    Random r = new Random(seed);
                    for (int i = 0; i < 100_000; i++) {
                        int a = r.nextInt(5), b = (a + 1 + r.nextInt(4)) % 5;
                        l.transfer(a, b, 1 + r.nextInt(50));
                    }
                }));
            }
            threads.forEach(Thread::start);
            for (Thread th : threads) th.join();
            assertEquals(50_000, l.total(), "money was created or lost: a race condition");
            for (int i = 0; i < 5; i++) assertTrue(l.balance(i) >= 0, "negative balance");
        }, "timed out: probably a deadlock (lock the two accounts in a fixed order)");
    }
}
