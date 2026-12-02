
package banking.controller;

import banking.Account;
import banking.Transaction;
import banking.service.BankingSession;
import banking.service.ViewNavigator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.format.DateTimeFormatter;

public class TransactionHistoryController {

    @FXML private Label accountLabel;
    @FXML private Label messageLabel;

    @FXML private TableView<Transaction> transactionTable;

    @FXML private TableColumn<Transaction, String> idColumn;
    @FXML private TableColumn<Transaction, String> typeColumn;
    @FXML private TableColumn<Transaction, Double> amountColumn;
    @FXML private TableColumn<Transaction, String> dateColumn;
    @FXML private TableColumn<Transaction, String> descriptionColumn;

    @FXML
    private void initialize() {
        Account account = TransactionHistorySession.getSelectedAccount();

        if (account == null) {
            messageLabel.setText("No account selected.");
            return;
        }

        accountLabel.setText(
            "Account: " + account.getAccountNumber()
            + " | Type: " + account.getAccountType()
        );

        idColumn.setCellValueFactory(
            new PropertyValueFactory<>("transactionId")
        );

        typeColumn.setCellValueFactory(
            new PropertyValueFactory<>("type")
        );

        amountColumn.setCellValueFactory(
            new PropertyValueFactory<>("amount")
        );

        dateColumn.setCellValueFactory(cell ->
            new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getTransactionDate()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            )
        );

        descriptionColumn.setCellValueFactory(
            new PropertyValueFactory<>("description")
        );

        transactionTable.setItems(
            FXCollections.observableArrayList(account.getTransactions())
        );

        if (transactionTable.getItems().isEmpty()) {
            messageLabel.setText("No transactions found.");
        } else {
            messageLabel.setText(
                transactionTable.getItems().size() + " transaction(s) found."
            );
        }
    }

    @FXML
    private void backToDashboard() {
        TransactionHistorySession.clear();
        ViewNavigator.show(
            transactionTable,
            "dashboard.fxml",
            "Banking System - Dashboard"
        );
    }
}
