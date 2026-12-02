
package banking.database;

import banking.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public void save(Transaction transaction) {

        String sql = """
            INSERT INTO transactions (
                transaction_id,
                account_number,
                amount,
                transaction_type,
                transaction_date,
                description
            )
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, transaction.getTransactionId());
            statement.setString(2, transaction.getAccountNumber());
            statement.setDouble(3, transaction.getAmount());
            statement.setString(4, transaction.getType());
            statement.setString(5, transaction.getTransactionDate().toString());
            statement.setString(6, transaction.getDescription());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Could not save transaction: " + e.getMessage(), e
            );
        }
    }

    public List<Transaction> findByAccount(String accountNumber) {

        List<Transaction> transactions = new ArrayList<>();

        String sql = """
            SELECT * FROM transactions
            WHERE account_number = ?
            ORDER BY transaction_date ASC, rowid ASC
            """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Transaction transaction = new Transaction(
                        result.getString("transaction_id"),
                        result.getDouble("amount"),
                        result.getString("transaction_type"),
                        result.getString("account_number"),
                        LocalDateTime.parse(
                            result.getString("transaction_date")
                        ),
                        result.getString("description")
                    );

                    transactions.add(transaction);
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Could not load transactions: " + e.getMessage(), e
            );
        }

        return transactions;
    }
}
