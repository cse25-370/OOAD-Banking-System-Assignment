
package banking.database;

import banking.Account;
import banking.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.YearMonth;

public class InterestPaymentDAO {

    public boolean hasBeenPaid(String accountNumber, YearMonth month) {

        String sql = """
            SELECT COUNT(*)
            FROM interest_payments
            WHERE account_number = ?
            AND payment_month = ?
            """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);
            statement.setString(2, month.toString());

            try (var result = statement.executeQuery()) {
                return result.next() && result.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Could not check interest payment: " + e.getMessage(), e
            );
        }
    }

    public void savePayment(Account account, Transaction transaction,
                            YearMonth month) {

        String paymentSql = """
            INSERT INTO interest_payments (
                account_number, payment_month,
                interest_amount, paid_at
            )
            VALUES (?, ?, ?, ?)
            """;

        String transactionSql = """
            INSERT INTO transactions (
                transaction_id, account_number, amount,
                transaction_type, transaction_date, description
            )
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        String balanceSql = """
            UPDATE accounts
            SET balance = ?
            WHERE account_number = ?
            """;

        try (Connection connection = DatabaseManager.getConnection()) {

            connection.setAutoCommit(false);

            try {
                try (PreparedStatement payment =
                        connection.prepareStatement(paymentSql)) {

                    payment.setString(1, account.getAccountNumber());
                    payment.setString(2, month.toString());
                    payment.setDouble(3, transaction.getAmount());
                    payment.setString(4, LocalDateTime.now().toString());

                    payment.executeUpdate();
                }

                try (PreparedStatement transactionStatement =
                        connection.prepareStatement(transactionSql)) {

                    transactionStatement.setString(
                        1, transaction.getTransactionId()
                    );
                    transactionStatement.setString(
                        2, transaction.getAccountNumber()
                    );
                    transactionStatement.setDouble(
                        3, transaction.getAmount()
                    );
                    transactionStatement.setString(
                        4, transaction.getType()
                    );
                    transactionStatement.setString(
                        5, transaction.getTransactionDate().toString()
                    );
                    transactionStatement.setString(
                        6, transaction.getDescription()
                    );

                    transactionStatement.executeUpdate();
                }

                try (PreparedStatement balanceStatement =
                        connection.prepareStatement(balanceSql)) {

                    balanceStatement.setDouble(1, account.getBalance());
                    balanceStatement.setString(
                        2, account.getAccountNumber()
                    );

                    if (balanceStatement.executeUpdate() == 0) {
                        throw new SQLException("Account was not found.");
                    }
                }

                connection.commit();

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Could not save interest payment: " + e.getMessage(), e
            );
        }
    }
}
