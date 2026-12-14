# CS-6: Consistent hashing for a cache cluster (distributed systems)

| Field | Value |
|---|---|
| Type | Task · Level **Senior** |
| File | `cs-foundations/src/main/java/ie/liffeylabs/cs/HashRing.java` |

## Learn first (40 minutes)
- With `hash(key) % N`, adding one server to 4 moves about 80% of keys: the cache empties and the database is flooded.
- Consistent hashing puts servers on a ring; a key belongs to the next server clockwise. Adding a server only takes keys from its neighbours: about 1/N move.
- **Virtual nodes** (many points per server) spread keys evenly.
- Used by DynamoDB, Cassandra, Memcached clients and load balancers.

## Task
Implement `addNode`, `removeNode` and `nodeFor` with a `TreeMap<Long, String>` ring, virtual nodes, and a stable hash (MD5's first 8 bytes).

## Check
`./corrib verify CS-6` (fair spread over 4 nodes; adding a 5th moves 10–32% of keys, and only to the new node).

## Interview practice
- Design a cache layer for Liffey Labs reminders: how many nodes, what happens when one dies?
- CAP: during a network split, does your cache choose consistency or availability?

## Paste into Seravyn
The code from `./corrib verify CS-6`.
