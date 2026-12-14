package ie.liffeylabs.cs;

/**
 * CS-3 (concurrency). Accounts with balances, used by many threads at once.
 * - transfer(from, to, amount): move money if there is enough; return false if not.
 *   amount <= 0 or from == to: IllegalArgumentException.
 * - It must be thread-safe (no lost or created money) and must never deadlock,
 *   even when one thread sends 1→2 while another sends 2→1.
 */
public class Ledger {

    public Ledger(long[] openingBalances) {
        throw new UnsupportedOperationException("CS-3");
    }

    public boolean transfer(int from, int to, long amount) {
        throw new UnsupportedOperationException("CS-3");
    }

    public long balance(int account) {
        throw new UnsupportedOperationException("CS-3");
    }

    public long total() {
        throw new UnsupportedOperationException("CS-3");
    }
}
