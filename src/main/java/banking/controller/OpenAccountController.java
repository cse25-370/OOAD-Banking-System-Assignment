
package banking.controller;

import banking.Account;
import banking.ChequeAccount;
import banking.InvestmentAccount;
import banking.SavingsAccount;
import banking.service.BankingSession;
import banking.service.ViewNavigator;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class OpenAccountController {

    @FXML private ComboBox<String> accountTypeChoice;

    @FXML private TextField accountNumberField;
    @FXML private TextField branchField;
    @FXML private TextField openingBalanceField;
    @FXML private TextField employerNameField;
    @FXML private TextField employerAddressField;

    @FXML private Label messageLabel;

    @FXML
    private void initialize() {
        accountTypeChoice.getItems().setAll(
            "Savings", "Investment", "Cheque"
        );

        accountTypeChoice.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleOpenAccount() {

        try {
            double openingBalance;

            try {
                openingBalance = Double.parseDouble(
                    openingBalanceField.getText().trim()
                );
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException(
                    "Enter a valid opening balance."
                );
            }

            String type = accountTypeChoice.getValue();

            if (type == null) {
                throw new IllegalArgumentException(
                    "Choose an account type."
                );
            }

            Account account;

            switch (type) {

                case "Savings" ->
                    account = new SavingsAccount(
                        accountNumberField.getText(),
                        branchField.getText(),
                        openingBalance
                    );

                case "Investment" ->
                    account = new InvestmentAccount(
                        accountNumberField.getText(),
                        branchField.getText(),
                        openingBalance
                    );

                case "Cheque" ->
                    account = new ChequeAccount(
                        accountNumberField.getText(),
                        branchField.getText(),
                        openingBalance,
                        employerNameField.getText(),
                        employerAddressField.getText()
                    );

                default ->
                    throw new IllegalArgumentException(
                        "Choose a valid account type."
                    );
            }

            // Save the account and opening transaction in SQLite.
            BankingSession.openAccount(account);

            messageLabel.setText(
                type + " account opened successfully."
            );

        } catch (IllegalArgumentException | IllegalStateException ex) {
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
