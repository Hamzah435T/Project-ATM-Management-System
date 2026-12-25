package ATM;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserTest {
    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
    }

    @AfterEach
    void tearDown() {
        user = null;
    }

    @Test
    void storesAndReturnsId() {
        user.setID(1000000);
        assertEquals(1000000, user.getID());
    }

    @Test
    void customerProfileFieldsRoundTripTogether() {
        user.setFirstName("Maya");
        user.setLastName("Ali");
        user.setEmail("maya@example.test");
        user.setPhoneNumber("0790000001");
        user.setPINCode(1234);
        assertAll(
            () -> assertEquals("Maya", user.getFirstName()),
            () -> assertEquals("Ali", user.getLastName()),
            () -> assertEquals("maya@example.test", user.getEmail()),
            () -> assertEquals("0790000001", user.getPhoneNumber()),
            () -> assertEquals(1234, user.getPINCode())
        );
    }

    @Test
    void storesAndReturnsBirthDateInProjectFormat() {
        user.setBirthDate("2000-25-12");
        assertEquals("2000-25-12", user.getBirthDate());
    }

    @Test
    void rejectsInvalidBirthDate() {
        assertThrows(java.time.format.DateTimeParseException.class,
                () -> user.setBirthDate("2000-99-99"));
    }

    @Test
    void rejectsBirthDateWithWrongFormat() {
        assertThrows(java.time.format.DateTimeParseException.class,
                () -> user.setBirthDate("25/12/2000"));
    }

    @Test
    void storesAndReturnsBalanceIncludingZeroBoundary() {
        user.setBalance(0.0);
        assertEquals(0.0, user.getBalance(), 0.000001);
        user.setBalance(125.75);
        assertEquals(125.75, user.getBalance(), 0.000001);
    }
}
