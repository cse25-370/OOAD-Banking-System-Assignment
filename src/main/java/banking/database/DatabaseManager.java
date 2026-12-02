
package banking.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages the SQLite database connection and creates database tables.
 */
public final class DatabaseManager {

    private static final String DATABASE_URL = "jdbc:sqlite:banking.db";

    private DatabaseManager() {
    }

    public static Connection getConnection() throws SQLException {

        Connection connection = DriverManager.getConnection(DATABASE_URL);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }

        return connection;
    }

    public static void initialize() {

        String customersTable = """
            CREATE TABLE IF NOT EXISTS customers (
                customer_id TEXT PRIMARY KEY,
                first_name TEXT NOT NULL,
                surname TEXT NOT NULL,
                address TEXT NOT NULL,
                phone_number TEXT NOT NULL,
                identity_card TEXT NOT NULL UNIQUE,
                email TEXT NOT NULL,
                username TEXT NOT NULL UNIQUE,
                password TEXT NOT NULL,
                registered INTEGER NOT NULL DEFAULT 0
            )
            """;

        String accountsTable = """
            CREATE TABLE IF NOT EXISTS accounts (
                account_number TEXT PRIMARY KEY,
                customer_id TEXT NOT NULL,
                branch TEXT NOT NULL,
                account_type TEXT NOT NULL,
                balance REAL NOT NULL CHECK (balance >= 0),
                employer_name TEXT,
                employer_address TEXT,
                FOREIGN KEY (customer_id)
                    REFERENCES customers(customer_id),
                CHECK (account_type IN ('Savings', 'Investment', 'Cheque'))
            )
            """;

        String transactionsTable = """
            CREATE TABLE IF NOT EXISTS transactions (
                transaction_id TEXT PRIMARY KEY,
                account_number TEXT NOT NULL,
                amount REAL NOT NULL CHECK (amount > 0),
                transaction_type TEXT NOT NULL,
                transaction_date TEXT NOT NULL,
                description TEXT,
                FOREIGN KEY (account_number)
                    REFERENCES accounts(account_number)
            )
            """;

        String interestPaymentsTable = """
            CREATE TABLE IF NOT EXISTS interest_payments (
                account_number TEXT NOT NULL,
                payment_month TEXT NOT NULL,
                interest_amount REAL NOT NULL,
                paid_at TEXT NOT NULL,
                PRIMARY KEY (account_number, payment_month),
                FOREIGN KEY (account_number)
                    REFERENCES accounts(account_number)
            )
            """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(customersTable);
            statement.execute(accountsTable);
            statement.execute(transactionsTable);
            statement.execute(interestPaymentsTable);

            System.out.println("SQLite database initialized successfully.");

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Could not initialize the banking database.", e
            );
        }
    }
}
