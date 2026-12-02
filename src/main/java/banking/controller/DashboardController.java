
package banking.controller;

import banking.Account;
import banking.Customer;
import banking.service.BankingSession;
import banking.service.ViewNavigator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

public class DashboardController {

    @FXML private Label welcomeLabel, balanceLabel, accountNumberLabel, messageLabel;
    @FXML private ComboBox<String> accountChoice;

    private Customer customer;

    @FXML
    private void initialize() {
        customer = BankingSession.getCurrentCustomer();

        if (customer == null) {
            messageLabel.setText("Please log in first.");
            return;
        }

        welcomeLabel.setText("Welcome, " + customer.getFullName());

        accountChoice.setItems(FXCollections.observableArrayList(
            customer.getAccounts().stream()
                .map(Account::getAccountNumber)
                .toList()
        ));

        if (!accountChoice.getItems().isEmpty()) {
            accountChoice.getSelectionModel().selectFirst();
        }

        refreshAccount();
        accountChoice.setOnAction(event -> refreshAccount());
    }

    private Account selectedAccount() {
        if (customer == null || accountChoice.getValue() == null) {
            return null;
        }

        return customer.getAccounts().stream()
            .filter(a -> a.getAccountNumber().equals(accountChoice.getValue()))
            .findFirst()
            .orElse(null);
    }

    @FXML
    private void refreshAccount() {
        Account account = selectedAccount();

        if (account == null) {
            accountNumberLabel.setText("No accounts yet");
            balanceLabel.setText("BWP 0.00");
        } else {
            accountNumberLabel.setText(
                account.getAccountNumber() + " - " + account.getAccountType()
            );

            balanceLabel.setText(
                String.format("BWP %,.2f", account.getBalance())
            );
        }
    }

    @FXML
    private void openDeposit() {
        ViewNavigator.show(accountChoice, "deposit.fxml", "Banking System - Deposit");
    }

    @FXML
    private void openWithdrawal() {
        ViewNavigator.show(accountChoice, "withdrawal.fxml", "Banking System - Withdrawal");
    }

    @FXML
    private void openAccount() {
        ViewNavigator.show(accountChoice, "open-account.fxml", "Banking System - Open Account");
    }

    @FXML
    private void openTransactionHistory() {
        Account account = selectedAccount();

        if (account == null) {
            messageLabel.setText("Please open an account first.");
            return;
        }

        TransactionHistorySession.setSelectedAccount(account);

        ViewNavigator.show(
            accountChoice,
            "transaction-history.fxml",
            "Banking System - Transaction History"
        );
    }

    @FXML
    private void logout() {
        BankingSession.logout();
        ViewNavigator.show(welcomeLabel, "login.fxml", "Banking System - Login");
    }
}
