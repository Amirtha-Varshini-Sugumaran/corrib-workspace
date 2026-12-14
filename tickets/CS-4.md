# CS-4: A bounded buffer, the heart of every thread pool (operating systems)

| Field | Value |
|---|---|
| Type | Task · Level **Engineer I** |
| File | `cs-foundations/src/main/java/ie/liffeylabs/cs/BoundedBuffer.java` |

## Learn first (30 minutes)
- Producer/consumer: producers add work, consumers take it. A **bounded** buffer stops producers when it is full (back-pressure) instead of eating all memory.
- `wait()` releases the lock and sleeps; `notifyAll()` wakes waiting threads. Always wait **in a while loop** (spurious wake-ups, other threads got there first).
- This is how `ArrayBlockingQueue`, `ThreadPoolExecutor` queues and the OS pipe buffer work.

## Task
Implement `put`, `take` and `size` yourself with `synchronized` + `wait/notifyAll` (or `ReentrantLock` with two `Condition`s). Do not wrap `ArrayBlockingQueue`.

## Check
`./corrib verify CS-4` (4 producers and 4 consumers pass 80,000 items; nothing lost, never over capacity, no hang).

## Interview practice
- Why `while` and not `if` around `wait()`?
- What happens in a web server when its request queue is unbounded and traffic spikes?

## Paste into Seravyn
The code from `./corrib verify CS-4`.
