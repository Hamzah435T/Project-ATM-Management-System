package ATM;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BankingOperationsTest {
    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setID(1000002);
        user.setBalance(100.0);
    }

    @AfterEach
    void tearDown() {
        user = null;
    }

    @Test
    void depositIncreasesBalanceAndCreatesPositiveTransaction() {
        Transaction transaction = BankingOperations.deposit(user, 25.50);
        assertEquals(125.50, user.getBalance(), 0.000001);
        assertEquals(25.50, transaction.getAmount(), 0.000001);
        assertSame(user, transaction.getUser());
    }

    @Test
    void depositRejectsNaNWithoutChangingBalance() {
        assertThrows(IllegalArgumentException.class,
                () -> BankingOperations.deposit(user, Double.NaN));
        assertEquals(100.0, user.getBalance(), 0.000001);
    }

    @Test
    void depositRejectsZeroWithoutChangingBalance() {
        assertThrows(IllegalArgumentException.class,
                () -> BankingOperations.deposit(user, 0.0));
        assertEquals(100.0, user.getBalance(), 0.000001);
    }

    @Test
    void depositRejectsNegativeAmountWithoutChangingBalance() {
        assertThrows(IllegalArgumentException.class,
                () -> BankingOperations.deposit(user, -10.0));
        assertEquals(100.0, user.getBalance(), 0.000001);
    }

    @Test
    void depositRejectsInfiniteAmountWithoutChangingBalance() {
        assertThrows(IllegalArgumentException.class,
                () -> BankingOperations.deposit(user, Double.POSITIVE_INFINITY));
        assertEquals(100.0, user.getBalance(), 0.000001);
    }

    @Test
    void withdrawReducesBalanceAndCreatesNegativeTransaction() {
        Transaction transaction = BankingOperations.withdraw(user, 30.0);
        assertEquals(70.0, user.getBalance(), 0.000001);
        assertEquals(-30.0, transaction.getAmount(), 0.000001);
        assertSame(user, transaction.getUser());
    }

    @Test
    void withdrawAllowsExactAvailableBalance() {
        Transaction transaction = BankingOperations.withdraw(user, 100.0);
        assertEquals(0.0, user.getBalance(), 0.000001);
        assertEquals(-100.0, transaction.getAmount(), 0.000001);
    }

    @Test
    void withdrawRejectsAmountAboveBalanceWithoutChangingBalance() {
        assertThrows(IllegalArgumentException.class,
                () -> BankingOperations.withdraw(user, 100.01));
        assertEquals(100.0, user.getBalance(), 0.000001);
    }

    @Test
    void withdrawRejectsZeroAndNegativeAmounts() {
        assertAll(
            () -> assertThrows(IllegalArgumentException.class,
                    () -> BankingOperations.withdraw(user, 0.0)),
            () -> assertThrows(IllegalArgumentException.class,
                    () -> BankingOperations.withdraw(user, -1.0))
        );
        assertEquals(100.0, user.getBalance(), 0.000001);
    }

    @Test
    void withdrawRejectsNullUser() {
        assertThrows(IllegalArgumentException.class,
                () -> BankingOperations.withdraw(null, 10.0));
    }

    @Test
    void rejectsNaNAmountWithoutChangingBalance() {
        assertThrows(IllegalArgumentException.class,
                () -> BankingOperations.withdraw(user, Double.NaN));
        assertEquals(100.0, user.getBalance(), 0.000001);
    }
}
