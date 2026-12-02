
package banking;

/** Investment account requires BWP 500 to open and earns 5 percent monthly interest. */
public class InvestmentAccount extends Account implements InterestPayable {

    public static final double MINIMUM_OPENING_DEPOSIT = 500.00;
    public static final double MONTHLY_INTEREST_RATE = 0.05;

    public InvestmentAccount(String accountNumber, String branch, double openingBalance) {
        this(accountNumber, branch, validateOpeningBalance(openingBalance), true);
    }

    /** Constructor used when restoring an account from the database. */
    public InvestmentAccount(String accountNumber, String branch,
                             double balance, boolean recordOpeningTransaction) {
        super(
            accountNumber,
            branch,
            recordOpeningTransaction ? validateOpeningBalance(balance) : balance,
            recordOpeningTransaction
        );
    }

    private static double validateOpeningBalance(double amount) {
        if (amount < MINIMUM_OPENING_DEPOSIT) {
            throw new IllegalArgumentException(
                "An investment account requires an opening deposit of at least BWP 500.00."
            );
        }

        return amount;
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
                interest, "INTEREST", "Monthly investment interest"
            );
        }
    }

    @Override
    public String getAccountType() {
        return "Investment";
    }
}
