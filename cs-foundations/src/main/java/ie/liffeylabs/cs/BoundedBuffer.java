package ie.liffeylabs.cs;

/**
 * CS-4 (operating systems: producer/consumer). A first-in-first-out buffer with a fixed capacity.
 * - put(item): waits while the buffer is full.
 * - take(): waits while it is empty, then returns the oldest item.
 * - It must be thread-safe and must never hold more than capacity items.
 * - Write it yourself with synchronized + wait/notifyAll (or ReentrantLock + Conditions);
 *   do not just wrap java.util.concurrent.ArrayBlockingQueue.
 */
public class BoundedBuffer<T> {

    public BoundedBuffer(int capacity) {
        throw new UnsupportedOperationException("CS-4");
    }

    public void put(T item) throws InterruptedException {
        throw new UnsupportedOperationException("CS-4");
    }

    public T take() throws InterruptedException {
        throw new UnsupportedOperationException("CS-4");
    }

    public int size() {
        throw new UnsupportedOperationException("CS-4");
    }
}
