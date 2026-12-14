# CS-5: How a database index answers range queries (databases)

| Field | Value |
|---|---|
| Type | Task · Level **Engineer I** |
| File | `cs-foundations/src/main/java/ie/liffeylabs/cs/SortedIndex.java` |

## Learn first (30 minutes)
- Without an index, `WHERE amount BETWEEN 15 AND 50` scans every row: O(n).
- A B-tree index keeps keys sorted, so the database jumps to the first match in O(log n) and reads forward: O(log n + k) for k results.
- You will build the simplest version: a sorted array + binary search (lower bound).
- Then compare with MySQL: `EXPLAIN SELECT ... WHERE next_run_date = ?` in NIM-109, before and after adding the index.

## Task
Implement `range(from, to)` in O(log n + k) and `contains(key)` in O(log n). Values may repeat.

## Check
`./corrib verify CS-5` (100,000 range queries on 1,000,000 values in under 3 seconds).

## Interview practice
- Why do indexes make writes slower?
- When does the database ignore your index? (low selectivity, functions on the column, leading wildcard LIKE)

## Paste into Seravyn
The code from `./corrib verify CS-5`.
