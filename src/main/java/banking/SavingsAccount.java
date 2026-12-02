
package banking;

/** Savings account earns 0.05 percent interest monthly and does not allow withdrawals. */
public class SavingsAccount extends Account implements InterestPayable {

    public static final double MONTHLY_INTEREST_RATE = 0.0005;

    public SavingsAccount(String accountNumber, String branch, double openingBalance) {
        this(accountNumber, branch, openingBalance, true);
    }

    /** Constructor used when restoring an account from the database. */
    public SavingsAccount(String accountNumber, String branch,
                          double openingBalance, boolean recordOpeningTransaction) {
        super(accountNumber, branch, openingBalance, recordOpeningTransaction);
    }

    @Override
    public void withdraw(double amount) {
        throw new UnsupportedOperationException(
            "Savings accounts do not allow withdrawals."
        );
    }

    @Override
    public void withdraw(double amount, String description) {
        throw new UnsupportedOperationException(
            "Savings accounts do not allow withdrawals."
        );
    }

    @Override
    public double calculateInterest() {
        return getBalance() * MONTHLY_INTEREST_RATE;
    }

    @Override
    public void payInterest() {
        double interest = calculateInterest();

        if (interest > 0) {
            updateBalance(interest);
            addTransaction(
                interest, "INTEREST", "Monthly savings interest"
            );
        }
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }
}
