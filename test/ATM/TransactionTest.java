package ATM;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TransactionTest {
    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setID(1000001);
    }

    @AfterEach
    void tearDown() {
        user = null;
    }

    @Test
    void constructorStoresDepositAmountAndUser() {
        Transaction transaction = new Transaction(50.0, user);
        assertEquals(50.0, transaction.getAmount(), 0.000001);
        assertSame(user, transaction.getUser());
    }

    @Test
    void persistenceHydrationUpdatesEveryMutableField() {
        Transaction transaction = new Transaction();
        transaction.setID(42);
        transaction.setAmount(-20.0);
        transaction.setUser(user);
        transaction.setDateTime("2026-30-11 08:15");

        assertAll(
                () -> assertEquals(42, transaction.getID()),
                () -> assertEquals(-20.0, transaction.getAmount(), 0.000001),
                () -> assertSame(user, transaction.getUser()),
                () -> assertEquals("2026-30-11 08:15", transaction.getDateTime())
        );
    }

    @Test
    void rejectsImpossibleCalendarDate() {
        Transaction transaction = new Transaction();
        assertThrows(java.time.format.DateTimeParseException.class,
                () -> transaction.setDateTime("2026-32-11 14:05"));
    }

    @Test
    void parsesAndFormatsDateTime() {
        Transaction transaction = new Transaction();
        transaction.setDateTime("2026-30-11 14:05");
        assertEquals("2026-30-11 14:05", transaction.getDateTime());
        assertEquals("2026-30-11", transaction.getDate());
        assertEquals("14:05", transaction.getTime());
    }

    @Test
    void rejectsInvalidDateTime() {
        Transaction transaction = new Transaction();
        assertThrows(java.time.format.DateTimeParseException.class,
                () -> transaction.setDateTime("not-a-date"));
    }
}
