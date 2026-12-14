# CS-2: An LRU cache in front of the database (data structures)

| Field | Value |
|---|---|
| Type | Task · Level **Graduate** |
| File | `cs-foundations/src/main/java/ie/liffeylabs/cs/LruCache.java` |

## Learn first (30 minutes)
- LRU = least recently used: when the cache is full, throw away what was used longest ago.
- A `HashMap` finds a key in O(1). A **doubly linked list** moves a node to the front or removes the tail in O(1). Together: O(1) get and put.
- Java has `LinkedHashMap(accessOrder=true)` for this; build it yourself here, then compare (interviewers ask both).

## Task
Implement `get`, `put` and `size` with O(1) operations, evicting the least recently used entry when full. Capacity ≤ 0 → `IllegalArgumentException`.

## Check
`./corrib verify CS-2` (includes 1 million operations in under 3 seconds).

## Interview practice
- Draw the map and the list after put a, put b, get a, put c with capacity 2.
- Where would you put a cache in Liffey Labs, and what could go wrong (stale data)?

## Paste into Seravyn
The code from `./corrib verify CS-2`.
