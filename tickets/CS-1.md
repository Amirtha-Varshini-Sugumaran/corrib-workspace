# CS-1: Find duplicate booking ids fast (Big-O)

| Field | Value |
|---|---|
| Type | Task · Level **Intern** |
| Module | `cs-foundations` (plain Java 21, JUnit 5) |
| File | `src/main/java/ie/liffeylabs/cs/Duplicates.java` |

## Learn first (20 minutes)
- Big-O counts how work grows with the input size n. Two nested loops over n items = O(n²): 500,000 items is 125 billion comparisons.
- A `HashSet` checks "seen before?" in O(1) on average, so one pass is O(n).
- Space matters too: the HashSet uses O(n) extra memory. Say this trade-off out loud in interviews.

## Task
Implement `hasDuplicate(int[] values)` in O(n). Write your own unit tests in `src/test/java/ie/liffeylabs/cs/unit/`.

## Check
`./corrib verify CS-1` (it also runs your code on 500,000 numbers with a 3-second limit).

## Interview practice
- What is the time and space complexity of your solution? Could you do it with O(1) extra space? (Sort first: O(n log n) time.)

## Paste into Seravyn
The code from `./corrib verify CS-1`.
