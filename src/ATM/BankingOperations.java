package ATM;

/**
 * Contains the ATM's deposit and withdrawal business rules.
 * This class deliberately has no Swing or database dependency so it can be
 * unit-tested without opening windows or connecting to MySQL.
 */
public final class BankingOperations {

    private BankingOperations() {
        // Utility class
    }

    /** Deposits a positive, finite amount and returns the matching transaction. */
    public static Transaction deposit(User user, double amount) {
        validateUser(user);
        validateAmount(amount);

        Transaction transaction = new Transaction(amount, user);
        user.setBalance(user.getBalance() + amount);
        return transaction;
    }

    /** Withdraws a positive, finite amount if sufficient funds are available. */
    public static Transaction withdraw(User user, double amount) {
        validateUser(user);
        validateAmount(amount);

        if (amount > user.getBalance()) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        Transaction transaction = new Transaction(-amount, user);
        user.setBalance(user.getBalance() - amount);
        return transaction;
    }

    private static void validateUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
    }

    private static void validateAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Amount must be a positive finite number");
        }
    }
}
