# Banking System - OOAD with Java

This project contains the core banking model and a JavaFX controller layer. The controllers mediate between FXML views and the domain model. The current session storage is in-memory; JDBC/DAO persistence is a later assignment stage.

## Run in GitHub Codespaces / VS Code

Requirements: JDK 17+ and Maven.

```bash
mvn clean javafx:run
```

## Controller classes

- `LoginController`: validates login input and authenticates through `BankingSession`.
- `RegisterController`: validates registration fields and creates a `Customer`.
- `DashboardController`: displays the signed-in customer accounts and navigates to actions.
- `TransactionController`: finds an account by account number, validates amount, and calls deposit/withdraw on the model.
- `OpenAccountController`: creates Savings, Investment or Cheque accounts and attaches them to the customer.

## Separation of concerns

FXML views collect and display information. Controllers validate and coordinate requests. Model classes enforce banking rules. `BankingSession` temporarily stores registered customers in memory until the JDBC stage is implemented.

## Important assignment rule

Savings accounts do not allow withdrawals; investment accounts require an opening balance of at least BWP 500; cheque accounts require employer name and address.
