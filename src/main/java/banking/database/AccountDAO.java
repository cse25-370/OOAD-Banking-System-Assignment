
package banking.database;

import banking.Account;
import banking.ChequeAccount;
import banking.Customer;
import banking.InvestmentAccount;
import banking.SavingsAccount;
import banking.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AccountDAO {

    private final TransactionDAO transactionDAO = new TransactionDAO();

    public void save(Account account, Customer customer) {

        String sql = """
            INSERT INTO accounts (
                account_number, customer_id, branch,
                account_type, balance, employer_name, employer_address
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, account.getAccountNumber());
            statement.setString(2, customer.getCustomerId());
            statement.setString(3, account.getBranch());
            statement.setString(4, account.getAccountType());
            statement.setDouble(5, account.getBalance());

            if (account instanceof ChequeAccount cheque) {
                statement.setString(6, cheque.getEmployerName());
                statement.setString(7, cheque.getEmployerAddress());
            } else {
                statement.setNull(6, java.sql.Types.VARCHAR);
                statement.setNull(7, java.sql.Types.VARCHAR);
            }

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Could not save account: " + e.getMessage(), e
            );
        }
    }

    public void updateBalance(Account account) {

        String sql = """
            UPDATE accounts
            SET balance = ?
            WHERE account_number = ?
            """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDouble(1, account.getBalance());
            statement.setString(2, account.getAccountNumber());

            int updated = statement.executeUpdate();

            if (updated == 0) {
                throw new IllegalStateException("Account was not found in the database.");
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Could not update account balance: " + e.getMessage(), e
            );
        }
    }

    public void loadAccounts(Customer customer) {

        String sql = """
            SELECT * FROM accounts
            WHERE customer_id = ?
            """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customer.getCustomerId());

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    String type = result.getString("account_type");
                    String number = result.getString("account_number");
                    String branch = result.getString("branch");
                    double balance = result.getDouble("balance");

                    Account account;

                    switch (type) {
                        case "Savings" ->
                            account = new SavingsAccount(
                                number, branch, balance, false
                            );

                        case "Investment" ->
                            account = new InvestmentAccount(
                                number, branch, balance, false
                            );

                        case "Cheque" ->
                            account = new ChequeAccount(
                                number, branch, balance,
                                result.getString("employer_name"),
                                result.getString("employer_address"),
                                false
                            );

                        default ->
                            throw new IllegalStateException(
                                "Unknown account type: " + type
                            );
                    }

                    for (Transaction transaction :
                            transactionDAO.findByAccount(number)) {
                        account.restoreTransaction(transaction);
                    }

                    customer.addAccount(account);
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Could not load accounts: " + e.getMessage(), e
            );
        }
    }
}
