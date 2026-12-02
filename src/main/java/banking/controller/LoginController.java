
package banking.controller;

import banking.service.BankingSession;
import banking.service.ViewNavigator;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    @FXML
    private void handleLogin() {

        System.out.println("LOGIN BUTTON CLICKED!");

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Enter your username and password.");
            return;
        }

        if (BankingSession.isLocked(username)) {
            messageLabel.setText("Account locked after 3 failed attempts.");
            return;
        }

        if (BankingSession.login(username, password)) {

            ViewNavigator.show(
                usernameField,
                "dashboard.fxml",
                "Banking System - Dashboard"
            );

        } else if (BankingSession.isLocked(username)) {

            messageLabel.setText("Account locked after 3 failed attempts.");

        } else {

            messageLabel.setText(
                "Invalid login. Attempts remaining: "
                + BankingSession.getRemainingAttempts(username)
            );
        }
    }

    @FXML
    private void openRegister() {

        ViewNavigator.show(
            usernameField,
            "register.fxml",
            "Banking System - Register"
        );
    }
}
