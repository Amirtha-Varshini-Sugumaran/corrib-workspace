package ie.liffeylabs.cs.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ie.liffeylabs.cs.BoundedBuffer;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

/** CS-4 acceptance: a bounded producer/consumer buffer (how thread pools and queues work inside). */
class CS4AcceptanceTest {

    @Test
    void keepsOrderAndRejectsZeroCapacity() throws Exception {
        BoundedBuffer<String> b = new BoundedBuffer<>(3);
        b.put("a");
        b.put("b");
        assertEquals("a", b.take());
        assertEquals("b", b.take());
        assertThrows(IllegalArgumentException.class, () -> new BoundedBuffer<String>(0));
    }

    @Test
    void producersAndConsumersExchangeEverythingWithoutOverfilling() {
        assertTimeoutPreemptively(Duration.ofSeconds(20), () -> {
            BoundedBuffer<Integer> b = new BoundedBuffer<>(10);
            AtomicLong sum = new AtomicLong();
            int perProducer = 20_000, producers = 4;
            Thread[] ps = new Thread[producers], cs = new Thread[producers];
            for (int p = 0; p < producers; p++) {
                ps[p] = new Thread(() -> {
                    try { for (int i = 1; i <= perProducer; i++) { b.put(i); assertTrue(b.size() <= 10); } }
                    catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                });
                cs[p] = new Thread(() -> {
                    try { for (int i = 0; i < perProducer; i++) sum.addAndGet(b.take()); }
                    catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                });
            }
            for (int p = 0; p < producers; p++) { ps[p].start(); cs[p].start(); }
            for (int p = 0; p < producers; p++) { ps[p].join(); cs[p].join(); }
            long expected = (long) producers * perProducer * (perProducer + 1) / 2;
            assertEquals(expected, sum.get(), "items were lost or duplicated");
            assertEquals(0, b.size());
        }, "timed out: a thread is waiting forever (check your wait/notifyAll or conditions)");
    }
}
