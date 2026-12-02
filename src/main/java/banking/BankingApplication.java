package banking;

/** Small console demonstration of the class model. */
public class BankingApplication {
    public static void main(String[] args) {
        try {
            Customer customer = new Customer(
                    "Thato", "Molefe", "Gaborone", "+267 71 000 000",
                    "123456789", "thato@example.com", "thato", "change-this-password");
            customer.register();

            if (!customer.login("thato", "change-this-password")) {
                System.out.println("Login failed.");
                return;
            }
            System.out.println("Welcome, " + customer.getFullName() + "!");

            Account savings = new SavingsAccount("SAV-1001", "Gaborone", 2_000.00);
            Account investment = new InvestmentAccount("INV-2001", "Gaborone", 1_000.00);
            Account cheque = new ChequeAccount("CHQ-3001", "Gaborone", 500.00,
                    "Example Employer", "Plot 10, Gaborone");

            customer.addAccount(savings);
            customer.addAccount(investment);
            customer.addAccount(cheque);

            savings.deposit(250.00, "Monthly savings");
            investment.deposit(300.00, "Additional investment");
            cheque.deposit(1_500.00, "Salary");
            cheque.withdraw(200.00, "ATM withdrawal");

            // Polymorphism: only accounts implementing InterestPayable earn interest.
            for (Account account : customer.getAccounts()) {
                if (account instanceof InterestPayable interestAccount) {
                    interestAccount.payInterest();
                }
            }

            System.out.println("\nACCOUNTS");
            for (Account account : customer.getAccounts()) {
                System.out.printf("%s | balance: BWP %,.2f%n", account, account.getBalance());
                System.out.println("  TRANSACTIONS");
                for (Transaction transaction : account.getTransactions()) {
                    System.out.println("  " + transaction);
                }
            }

            try {
                savings.withdraw(50.00);
            } catch (UnsupportedOperationException ex) {
                System.out.println("\nExpected rule: " + ex.getMessage());
            }
        } catch (RuntimeException ex) {
            System.err.println("Banking application error: " + ex.getMessage());
        }
    }
}
