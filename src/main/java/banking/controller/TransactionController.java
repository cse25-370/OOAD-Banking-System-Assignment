
package banking.controller;

import banking.Account;
import banking.Customer;
import banking.service.BankingSession;
import banking.service.ViewNavigator;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Shared controller for deposit.fxml and withdrawal.fxml. */
public class TransactionController {

    @FXML private TextField accountNumberField;
    @FXML private TextField amountField;
    @FXML private TextField descriptionField;

    @FXML private Label messageLabel;

    private boolean depositMode;

    public void setDepositMode(boolean depositMode) {
        this.depositMode = depositMode;
    }

    @FXML
    private void handleDeposit() {
        depositMode = true;
        performTransaction();
    }

    @FXML
    private void handleWithdrawal() {
        depositMode = false;
        performTransaction();
    }

    private void performTransaction() {

        try {
            Customer customer = BankingSession.getCurrentCustomer();

            if (customer == null) {
                throw new IllegalArgumentException(
                    "Please log in again."
                );
            }

            String accountNumber = accountNumberField.getText().trim();

            if (accountNumber.isEmpty()) {
                throw new IllegalArgumentException(
                    "Enter an account number."
                );
            }

            double amount;

            try {
                amount = Double.parseDouble(
                    amountField.getText().trim()
                );
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException(
                    "Enter a valid amount."
                );
            }

            Account account = customer.getAccounts().stream()
                .filter(a -> a.getAccountNumber()
                    .equalsIgnoreCase(accountNumber))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                    "Account not found under your profile."
                ));

            String description =
                descriptionField.getText().isBlank()
                    ? (depositMode ? "Deposit" : "Withdrawal")
                    : descriptionField.getText().trim();

            if (depositMode) {
                account.deposit(amount, description);
            } else {
                account.withdraw(amount, description);
            }

            // Save the transaction and updated balance in SQLite.
            BankingSession.recordTransaction(account);

            messageLabel.setText(
                (depositMode ? "Deposit" : "Withdrawal")
                + " successful. New balance: "
                + String.format("BWP %,.2f", account.getBalance())
            );

        } catch (IllegalArgumentException
                 | IllegalStateException
                 | UnsupportedOperationException ex) {

            messageLabel.setText(ex.getMessage());
        }
    }

    @FXML
    private void backToDashboard() {
        ViewNavigator.show(
            accountNumberField,
            "dashboard.fxml",
            "Banking System - Dashboard"
        );
    }
}
