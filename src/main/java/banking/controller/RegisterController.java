package banking.controller;

import banking.Customer;
import banking.service.BankingSession;
import banking.service.ViewNavigator;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegisterController {
    @FXML private TextField firstNameField, surnameField, addressField, phoneField, identityCardField, emailField, usernameField;
    @FXML private PasswordField passwordField, confirmPasswordField;
    @FXML private Label messageLabel;

    @FXML private void handleRegister() {
        try {
            String password = passwordField.getText();
            if (!password.equals(confirmPasswordField.getText())) throw new IllegalArgumentException("Passwords do not match.");
            if (password.length() < 6) throw new IllegalArgumentException("Password must contain at least 6 characters.");
            Customer customer = new Customer(firstNameField.getText(), surnameField.getText(), addressField.getText(),
                    phoneField.getText(), identityCardField.getText(), emailField.getText(), usernameField.getText(), password);
            BankingSession.register(customer);
            messageLabel.setText("Registration successful. You can now log in.");
        } catch (IllegalArgumentException ex) { messageLabel.setText(ex.getMessage()); }
    }

    @FXML private void openLogin() { ViewNavigator.show(firstNameField, "login.fxml", "Banking System - Login"); }
}
