package ATM;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;

public class Database implements AutoCloseable {

	private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/atm";
	private static final String DEFAULT_USER = "root";
	private static final String DEFAULT_PASSWORD = "root123";

	private final Connection connection;
	private final Statement statement;

	public Database() {
		this(openConnection(DEFAULT_URL, DEFAULT_USER, DEFAULT_PASSWORD));
	}

	public Database(String url, String user, String password) {
		this(openConnection(url, user, password));
	}

	public Database(Connection connection) {
		this.connection = Objects.requireNonNull(connection, "connection");
		try {
			this.statement = connection.createStatement(
					ResultSet.TYPE_SCROLL_INSENSITIVE,
					ResultSet.CONCUR_READ_ONLY);
		} catch (SQLException e) {
			try {
				connection.close();
			} catch (SQLException closeError) {
				e.addSuppressed(closeError);
			}
			throw new IllegalStateException("Could not create database statement", e);
		}
	}

	private static Connection openConnection(String url, String user, String password) {
		try {
			return DriverManager.getConnection(url, user, password);
		} catch (SQLException e) {
			throw new IllegalStateException("Could not connect to database: " + url, e);
		}
	}

	public Statement getStatement() {
		return statement;
	}

	@Override
	public void close() throws SQLException {
		try {
			statement.close();
		} finally {
			connection.close();
		}
	}
}
