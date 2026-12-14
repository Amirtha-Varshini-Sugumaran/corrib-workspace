# CS-3: Thread-safe money transfers without deadlock (concurrency)

| Field | Value |
|---|---|
| Type | Task · Level **Engineer I** |
| File | `cs-foundations/src/main/java/ie/liffeylabs/cs/Ledger.java` |

## Learn first (30 minutes)
- `balance -= amount` is read-modify-write. Two threads can interleave and lose an update: a **race condition**.
- `synchronized` gives one thread at a time per lock. Locking two accounts in the order (from, to) can **deadlock** when another thread does (to, from).
- Fix: always lock in a fixed global order (e.g. the lower account number first).
- Real systems do this in the database: `SELECT ... FOR UPDATE` (Hibernate pessimistic locking, NIM-117) in id order.

## Task
Implement `Ledger` so transfers are atomic, never lose or create money, never go negative, and never deadlock.

## Check
`./corrib verify CS-3` (8 threads × 100,000 random transfers in both directions; times out if it deadlocks).

## Interview practice
- Explain the deadlock with two threads and two accounts, then your fix.
- Why is `volatile` not enough here?

## Paste into Seravyn
The code from `./corrib verify CS-3`.
