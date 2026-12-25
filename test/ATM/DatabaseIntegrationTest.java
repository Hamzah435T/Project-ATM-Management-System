package ATM;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Integration tests use a real MySQL server and the real JDBC/database-access
 * classes. They use a separate atm_test schema and never clear the application
 * database named atm.
 */
class DatabaseIntegrationTest {

    private static final String DB_USER = System.getProperty("atm.test.user", "root");
    private static final String DB_PASSWORD = System.getProperty("atm.test.password", "root123");
    private static final String ADMIN_URL = System.getProperty(
            "atm.test.adminUrl", "jdbc:mysql://localhost:3306/");
    private static final String TEST_URL = System.getProperty(
            "atm.test.url", "jdbc:mysql://localhost:3306/atm_test");

    private Database database;

    @BeforeAll
    static void createDedicatedTestSchema() throws SQLException {
        // Create an isolated schema. This is deliberately not the application's `atm` schema.
        try (Connection connection = DriverManager.getConnection(ADMIN_URL, DB_USER, DB_PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE IF NOT EXISTS atm_test");
        }

        try (Connection connection = DriverManager.getConnection(TEST_URL, DB_USER, DB_PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        ID INT PRIMARY KEY,
                        FirstName VARCHAR(50),
                        LastName VARCHAR(50),
                        BirthDate VARCHAR(20),
                        Email VARCHAR(100),
                        PhoneNumber VARCHAR(20),
                        PINCode INT,
                        Balance DOUBLE
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS transactions (
                        ID INT PRIMARY KEY,
                        Amount DOUBLE,
                        DateTime VARCHAR(50),
                        UserID INT,
                        FOREIGN KEY (UserID) REFERENCES users(ID)
                    )
                    """);
        }
    }

    @BeforeEach
    void setUp() throws SQLException {
        database = new Database(TEST_URL, DB_USER, DB_PASSWORD);
        // Deterministic setup: remove dependent rows before parent rows.
        database.getStatement().executeUpdate("DELETE FROM transactions");
        database.getStatement().executeUpdate("DELETE FROM users");
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (database != null) {
            database.close();
        }
    }

    @Test
    void createAccountThenRetrieveAllPersistedFields() {
        User input = sampleUser(1000001);
        UsersDatabase.CreateNewAcc(input, database);

        User actual = UsersDatabase.getUserByID(1000001, database);
        assertAll(
                () -> assertEquals(1000001, actual.getID()),
                () -> assertEquals("Amina", actual.getFirstName()),
                () -> assertEquals("Haddad", actual.getLastName()),
                () -> assertEquals("1999-15-04", actual.getBirthDate()),
                () -> assertEquals("amina@example.test", actual.getEmail()),
                () -> assertEquals("0790000001", actual.getPhoneNumber()),
                () -> assertEquals(1234, actual.getPINCode()),
                () -> assertEquals(0.0, actual.getBalance(), 0.000001)
        );
    }

    @Test
    void loginAcceptsCorrectPinAndRejectsWrongOrUnknownCredentials() {
        UsersDatabase.CreateNewAcc(sampleUser(1000002), database);

        assertAll(
                () -> assertTrue(UsersDatabase.login(1000002, 1234, database)),
                () -> assertFalse(UsersDatabase.login(1000002, 9999, database)),
                () -> assertFalse(UsersDatabase.login(9999999, 1234, database))
        );
    }

    @Test
    void nextUserIdStartsAtOneMillionAndIncrementsAfterAccountCreation() {
        assertEquals(1000000, UsersDatabase.getNextID(database));
        UsersDatabase.CreateNewAcc(sampleUser(1000000), database);
        assertEquals(1000001, UsersDatabase.getNextID(database));
    }

    @Test
    void updateUserDataIsVisibleWhenUserIsLoadedAgain() {
        User user = sampleUser(1000003);
        UsersDatabase.CreateNewAcc(user, database);
        user.setFirstName("Sara");
        user.setLastName("Naser");
        user.setEmail("sara@example.test");
        user.setPhoneNumber("0790000003");
        user.setPINCode(4321);
        UsersDatabase.updateUserData(user, database);

        User reloaded = UsersDatabase.getUserByID(1000003, database);
        assertAll(
                () -> assertEquals("Sara", reloaded.getFirstName()),
                () -> assertEquals("Naser", reloaded.getLastName()),
                () -> assertEquals("sara@example.test", reloaded.getEmail()),
                () -> assertEquals("0790000003", reloaded.getPhoneNumber()),
                () -> assertEquals(4321, reloaded.getPINCode())
        );
        assertTrue(UsersDatabase.login(1000003, 4321, database));
    }

    @Test
    void updateBalancePersistsAcrossUserReload() {
        User user = sampleUser(1000004);
        UsersDatabase.CreateNewAcc(user, database);
        user.setBalance(275.50);
        UsersDatabase.updateUserBalance(user, database);

        User reloaded = UsersDatabase.getUserByID(1000004, database);
        assertEquals(275.50, reloaded.getBalance(), 0.000001);
    }

    @Test
    void saveDepositAndReadItBackAsDepositHistoryRow() {
        User user = sampleUser(1000005);
        UsersDatabase.CreateNewAcc(user, database);
        Transaction transaction = transaction(1, 75.50, user);
        TransactionsDatabase.saveTransaction(transaction, database);

        String[][] history = TransactionsDatabase.getUserTransactions(database, user.getID());
        assertEquals(1, history.length);
        assertArrayEquals(new String[] {"1", "Deposit", "75.5", "2026-30-11", "14:05"}, history[0]);
    }

    @Test
    void saveWithdrawalAndReadBackPositiveDisplayAmount() {
        User user = sampleUser(1000006);
        UsersDatabase.CreateNewAcc(user, database);
        Transaction transaction = transaction(2, -20.0, user);
        TransactionsDatabase.saveTransaction(transaction, database);

        String[][] history = TransactionsDatabase.getUserTransactions(database, user.getID());
        assertEquals(1, history.length);
        assertEquals("Withdraw", history[0][1]);
        assertEquals("20.0", history[0][2]);
    }

    @Test
    void nextTransactionIdIncrementsFromPersistedTransaction() {
        User user = sampleUser(1000007);
        UsersDatabase.CreateNewAcc(user, database);
        TransactionsDatabase.saveTransaction(transaction(40, 10.0, user), database);

        assertEquals(41, TransactionsDatabase.getNextID(database));
    }

    @Test
    void transactionHistoryIsIsolatedByUserId() {
        User first = sampleUser(1000008);
        User second = sampleUser(1000009);
        UsersDatabase.CreateNewAcc(first, database);
        UsersDatabase.CreateNewAcc(second, database);
        TransactionsDatabase.saveTransaction(transaction(51, 10.0, first), database);
        TransactionsDatabase.saveTransaction(transaction(52, -5.0, second), database);

        String[][] firstHistory = TransactionsDatabase.getUserTransactions(database, first.getID());
        String[][] secondHistory = TransactionsDatabase.getUserTransactions(database, second.getID());
        assertAll(
                () -> assertEquals(1, firstHistory.length),
                () -> assertEquals("51", firstHistory[0][0]),
                () -> assertEquals(1, secondHistory.length),
                () -> assertEquals("52", secondHistory[0][0])
        );
    }

    @Test
    void databaseRejectsTransactionForNonexistentUserAndDoesNotPersistIt() throws SQLException {
        User missingUser = sampleUser(1999999); // deliberately not inserted
        TransactionsDatabase.saveTransaction(transaction(60, 10.0, missingUser), database);

        try (ResultSet rs = database.getStatement().executeQuery(
                "SELECT COUNT(*) AS total FROM transactions WHERE ID = 60")) {
            assertTrue(rs.next());
            assertEquals(0, rs.getInt("total"), "Foreign-key constraint must prevent orphan transaction");
        }
    }

    @Test
    void duplicateTransactionIdDoesNotReplaceExistingRecord() throws SQLException {
        User user = sampleUser(1000010);
        UsersDatabase.CreateNewAcc(user, database);
        TransactionsDatabase.saveTransaction(transaction(70, 15.0, user), database);
        TransactionsDatabase.saveTransaction(transaction(70, 99.0, user), database);

        try (ResultSet rs = database.getStatement().executeQuery(
                "SELECT Amount FROM transactions WHERE ID = 70")) {
            assertTrue(rs.next());
            assertEquals(15.0, rs.getDouble("Amount"), 0.000001);
            assertFalse(rs.next(), "Duplicate primary key must not create a second row");
        }
    }

    private static User sampleUser(int id) {
        User user = new User();
        user.setID(id);
        user.setFirstName("Amina");
        user.setLastName("Haddad");
        user.setBirthDate("1999-15-04");
        user.setEmail("amina@example.test");
        user.setPhoneNumber("0790000001");
        user.setPINCode(1234);
        user.setBalance(0.0);
        return user;
    }

    private static Transaction transaction(int id, double amount, User user) {
        Transaction transaction = new Transaction();
        transaction.setID(id);
        transaction.setAmount(amount);
        transaction.setDateTime("2026-30-11 14:05");
        transaction.setUser(user);
        return transaction;
    }
}
