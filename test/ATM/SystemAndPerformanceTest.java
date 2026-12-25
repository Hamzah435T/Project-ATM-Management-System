package ATM;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Database-backed end-to-end scenarios against the isolated atm_test schema.
 * All records are synthetic. Never point this suite at the application schema.
 */
class SystemAndPerformanceTest {
    private static final String URL = System.getProperty("atm.test.url", "jdbc:mysql://localhost:3306/atm_test");
    private static final String DB_USER = System.getProperty("atm.test.user", System.getenv().getOrDefault("ATM_TEST_USER", "root"));
    private static final String DB_PASSWORD = System.getProperty("atm.test.password", System.getenv().getOrDefault("ATM_TEST_PASSWORD", "root123"));
    private Database db;

    @BeforeAll
    static void ensureDedicatedTestSchema() throws SQLException {
        String adminUrl = System.getProperty("atm.test.adminUrl", "jdbc:mysql://localhost:3306/");
        try (Connection c = DriverManager.getConnection(adminUrl, DB_USER, DB_PASSWORD);
             Statement st = c.createStatement()) {
            st.execute("CREATE DATABASE IF NOT EXISTS atm_test");
        }
        try (Connection c = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
             Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS users (ID INT PRIMARY KEY, FirstName VARCHAR(50), LastName VARCHAR(50), BirthDate VARCHAR(20), Email VARCHAR(100), PhoneNumber VARCHAR(20), PINCode INT, Balance DOUBLE)");
            st.execute("CREATE TABLE IF NOT EXISTS transactions (ID INT PRIMARY KEY, Amount DOUBLE, DateTime VARCHAR(50), UserID INT, FOREIGN KEY (UserID) REFERENCES users(ID))");
        }
    }

    @BeforeEach
    void createKnownStartingState() throws SQLException {
        db = new Database(URL, DB_USER, DB_PASSWORD);
        db.getStatement().executeUpdate("DELETE FROM transactions");
        db.getStatement().executeUpdate("DELETE FROM users");
        User u1 = createUser(1000001, "TestOne", "User", 1234, 500.00);
        User u2 = createUser(1000002, "TestTwo", "User", 5678, 100.00);
        User u3 = createUser(1000003, "TestThree", "User", 4321, 0.00);
        UsersDatabase.CreateNewAcc(u1, db); UsersDatabase.updateUserBalance(u1, db);
        UsersDatabase.CreateNewAcc(u2, db); UsersDatabase.updateUserBalance(u2, db);
        UsersDatabase.CreateNewAcc(u3, db);
        save(1, 500.00, u1); save(2, 100.00, u2);
        System.out.println("TEST-STATE-START " + stateSnapshot());
    }

    @AfterEach
    void printFinalStateAndClose() throws SQLException {
        if (db != null) {
            System.out.println("TEST-STATE-FINAL " + stateSnapshot());
            db.close();
        }
    }

    @Test
    void sys01_existingSyntheticAccountsAreLoadedFromDatabase() {
        User a = UsersDatabase.getUserByID(1000001, db);
        User b = UsersDatabase.getUserByID(1000002, db);
        User c = UsersDatabase.getUserByID(1000003, db);
        assertAll(() -> assertEquals("TestOne", a.getFirstName()),
                () -> assertEquals(500.00, a.getBalance(), 0.001),
                () -> assertEquals(100.00, b.getBalance(), 0.001),
                () -> assertEquals(0.00, c.getBalance(), 0.001));
    }

    @Test
    void sys02_validPinAuthenticatesAndWrongPinIsRejected() {
        assertTrue(UsersDatabase.login(1000001, 1234, db));
        assertFalse(UsersDatabase.login(1000001, 9999, db));
        assertFalse(UsersDatabase.login(9999999, 1234, db));
    }

    @Test
    void sys03_depositPersistsBalanceAndLedgerEntry() throws SQLException {
        User u = UsersDatabase.getUserByID(1000001, db);
        Transaction tx = BankingOperations.deposit(u, 40.00);
        tx.setID(TransactionsDatabase.getNextID(db));
        TransactionsDatabase.saveTransaction(tx, db); UsersDatabase.updateUserBalance(u, db);
        assertEquals(540.00, UsersDatabase.getUserByID(1000001, db).getBalance(), 0.001);
        assertEquals(2, TransactionsDatabase.getUserTransactions(db, 1000001).length);
        assertEquals(40.00, amountFor(tx.getID()), 0.001);
    }

    @Test
    void sys04_withdrawalPersistsReducedBalanceAndNegativeLedgerEntry() throws SQLException {
        User u = UsersDatabase.getUserByID(1000001, db);
        Transaction tx = BankingOperations.withdraw(u, 75.00);
        tx.setID(TransactionsDatabase.getNextID(db));
        TransactionsDatabase.saveTransaction(tx, db); UsersDatabase.updateUserBalance(u, db);
        assertEquals(425.00, UsersDatabase.getUserByID(1000001, db).getBalance(), 0.001);
        assertEquals(-75.00, amountFor(tx.getID()), 0.001);
    }

    @Test
    void sys05_transactionHistoryIsScopedToRequestedAccount() {
        User u1 = UsersDatabase.getUserByID(1000001, db);
        User u2 = UsersDatabase.getUserByID(1000002, db);
        save(3, 15.00, u1); save(4, -5.00, u2);
        String[][] h1 = TransactionsDatabase.getUserTransactions(db, 1000001);
        String[][] h2 = TransactionsDatabase.getUserTransactions(db, 1000002);
        assertEquals(2, h1.length);
        assertEquals(2, h2.length);
        assertTrue(containsTransactionId(h1, "3"));
        assertFalse(containsTransactionId(h1, "4"));
        assertTrue(containsTransactionId(h2, "4"));
        assertFalse(containsTransactionId(h2, "3"));
    }

    @Test
    void sys06_pinUpdateInvalidatesOldCredentials() {
        User u = UsersDatabase.getUser(1000003, 4321, db);
        u.setPINCode(7788); UsersDatabase.updateUserData(u, db);
        assertFalse(UsersDatabase.login(1000003, 4321, db));
        assertTrue(UsersDatabase.login(1000003, 7788, db));
    }

    @Test
    void sys07_crossUserDataIsolation() {
        User u3 = UsersDatabase.getUserByID(1000003, db);
        Transaction tx = BankingOperations.deposit(u3, 300.00);
        tx.setID(TransactionsDatabase.getNextID(db));
        TransactionsDatabase.saveTransaction(tx, db); UsersDatabase.updateUserBalance(u3, db);
        assertEquals(300.00, UsersDatabase.getUserByID(1000003, db).getBalance(), 0.001);
        assertEquals(500.00, UsersDatabase.getUserByID(1000001, db).getBalance(), 0.001);
        assertEquals(100.00, UsersDatabase.getUserByID(1000002, db).getBalance(), 0.001);
        assertEquals(1, TransactionsDatabase.getUserTransactions(db, 1000003).length);
    }

    @Test
    void sys08_unknownAccountAndOrphanTransactionAreRejected() throws SQLException {
        assertFalse(UsersDatabase.login(9999999, 1234, db));
        User missing = createUser(9999999, "Missing", "User", 1111, 0.0);
        TransactionsDatabase.saveTransaction(new Transaction(50.0, missing), db);
        try (ResultSet rs = db.getStatement().executeQuery("SELECT COUNT(*) FROM transactions WHERE UserID=9999999")) {
            assertTrue(rs.next()); assertEquals(0, rs.getInt(1));
        }
    }

    @Test
    void sys09_multiStepOperationsKeepBalanceEqualToLedger() throws SQLException {
        User u = UsersDatabase.getUserByID(1000001, db);
        double[] deltas = {200.00, -75.50, 25.50};
        for (double delta : deltas) {
            Transaction tx = delta > 0 ? BankingOperations.deposit(u, delta)
                    : BankingOperations.withdraw(u, Math.abs(delta));
            tx.setID(TransactionsDatabase.getNextID(db));
            TransactionsDatabase.saveTransaction(tx, db); UsersDatabase.updateUserBalance(u, db);
        }
        double balance = UsersDatabase.getUserByID(1000001, db).getBalance();
        try (ResultSet rs = db.getStatement().executeQuery("SELECT SUM(Amount) FROM transactions WHERE UserID=1000001")) {
            assertTrue(rs.next()); assertEquals(650.00, balance, 0.001);
            assertEquals(balance, rs.getDouble(1), 0.001);
        }
    }

    @Test
    void sys10_overBalanceWithdrawalLeavesStoredStateUnchanged() {
        int countBefore = TransactionsDatabase.getUserTransactions(db, 1000002).length;
        User u = UsersDatabase.getUserByID(1000002, db);
        assertThrows(IllegalArgumentException.class, () -> BankingOperations.withdraw(u, 9999.00));
        assertEquals(100.00, UsersDatabase.getUserByID(1000002, db).getBalance(), 0.001);
        assertEquals(countBefore, TransactionsDatabase.getUserTransactions(db, 1000002).length);
    }

    @Test
    void reg01_zeroAndNegativeDepositsLeaveStoredStateUnchanged() {
        User u = UsersDatabase.getUserByID(1000002, db);
        int countBefore = TransactionsDatabase.getUserTransactions(db, 1000002).length;
        assertThrows(IllegalArgumentException.class, () -> BankingOperations.deposit(u, 0.0));
        assertThrows(IllegalArgumentException.class, () -> BankingOperations.deposit(u, -20.0));
        assertEquals(100.00, UsersDatabase.getUserByID(1000002, db).getBalance(), 0.001);
        assertEquals(countBefore, TransactionsDatabase.getUserTransactions(db, 1000002).length);
    }

    @Test
    void perf01_hundredSequentialTransactionsMeetDocumentedThresholds() {
        User u = UsersDatabase.getUserByID(1000001, db);
        long start = System.nanoTime();
        for (int i = 0; i < 100; i++) {
            Transaction tx = (i % 2 == 0) ? BankingOperations.deposit(u, 10.0)
                    : BankingOperations.withdraw(u, 5.0);
            tx.setID(TransactionsDatabase.getNextID(db));
            TransactionsDatabase.saveTransaction(tx, db); UsersDatabase.updateUserBalance(u, db);
        }
        long transactionMs = (System.nanoTime() - start) / 1_000_000;
        long queryStart = System.nanoTime();
        String[][] history = TransactionsDatabase.getUserTransactions(db, 1000001);
        long queryMs = (System.nanoTime() - queryStart) / 1_000_000;
        double finalBalance = UsersDatabase.getUserByID(1000001, db).getBalance();
        System.out.printf(Locale.ROOT, "PERF-01 workload=100 tx totalMs=%d avgMs=%.2f historyQueryMs=%d balance=%.2f historyRows=%d%n",
                transactionMs, transactionMs / 100.0, queryMs, finalBalance, history.length);
        assertEquals(750.00, finalBalance, 0.001);
        assertEquals(101, history.length);
        assertTrue(transactionMs < 3000, "100 transaction workload must be <3000ms");
        assertTrue(queryMs < 150, "history query must be <150ms");
    }

    private void save(int id, double amount, User user) {
        Transaction tx = new Transaction(amount, user); tx.setID(id);
        TransactionsDatabase.saveTransaction(tx, db);
    }

    private static boolean containsTransactionId(String[][] history, String id) {
        for (String[] row : history) if (id.equals(row[0])) return true;
        return false;
    }

    private double amountFor(int id) throws SQLException {
        try (ResultSet rs = db.getStatement().executeQuery("SELECT Amount FROM transactions WHERE ID=" + id)) {
            assertTrue(rs.next()); return rs.getDouble(1);
        }
    }

    private String stateSnapshot() throws SQLException {
        StringBuilder out = new StringBuilder("users=[");
        try (ResultSet rs = db.getStatement().executeQuery("SELECT ID,Balance FROM users ORDER BY ID")) {
            while (rs.next()) out.append(rs.getInt(1)).append(':').append(String.format(Locale.ROOT, "%.2f", rs.getDouble(2))).append(',');
        }
        out.append("] transactions=[");
        try (ResultSet rs = db.getStatement().executeQuery("SELECT ID,Amount,UserID FROM transactions ORDER BY ID")) {
            while (rs.next()) out.append(rs.getInt(1)).append(':').append(String.format(Locale.ROOT, "%.2f", rs.getDouble(2))).append('@').append(rs.getInt(3)).append(',');
        }
        return out.append(']').toString();
    }

    private static User createUser(int id, String first, String last, int pin, double balance) {
        User u = new User(); u.setID(id); u.setFirstName(first); u.setLastName(last);
        u.setBirthDate("2000-01-01"); u.setEmail(first.toLowerCase(Locale.ROOT) + "@example.test");
        u.setPhoneNumber("0790000000"); u.setPINCode(pin); u.setBalance(balance); return u;
    }
}
