
package banking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Common abstract parent for all bank account types. */
public abstract class Account {

    private final String accountNumber;
    private final String branch;
    private double balance;

    private final List<Transaction> transactions = new ArrayList<>();

    protected Account(String accountNumber, String branch, double openingBalance) {
        this(accountNumber, branch, openingBalance, true);
    }

    protected Account(String accountNumber, String branch,
                      double openingBalance, boolean recordOpeningTransaction) {

        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number is required.");
        }

        if (branch == null || branch.isBlank()) {
            throw new IllegalArgumentException("Branch is required.");
        }

        if (!Double.isFinite(openingBalance) || openingBalance < 0) {
            throw new IllegalArgumentException("Opening balance cannot be negative.");
        }

        this.accountNumber = accountNumber.trim();
        this.branch = branch.trim();
        this.balance = openingBalance;

        if (recordOpeningTransaction && openingBalance > 0) {
            addTransaction(openingBalance, "OPENING_DEPOSIT", "Opening balance");
        }
    }

    public void deposit(double amount) {
        deposit(amount, "Deposit");
    }

    public void deposit(double amount, String description) {
        validatePositive(amount);
        updateBalance(amount);
        addTransaction(amount, "DEPOSIT", description);
    }

    public void withdraw(double amount) {
        withdraw(amount, "Withdrawal");
    }

    public void withdraw(double amount, String description) {
        validatePositive(amount);

        if (amount > balance) {
            throw new IllegalArgumentException("Insufficient funds.");
        }

        updateBalance(-amount);
        addTransaction(amount, "WITHDRAWAL", description);
    }

    protected final void updateBalance(double amount) {
        balance += amount;
    }

    protected final void addTransaction(
            double amount, String type, String description) {

        transactions.add(
            new Transaction(amount, type, accountNumber, description)
        );
    }

    /** Restores a saved transaction without changing the balance. */
    public final void restoreTransaction(Transaction transaction) {

        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null.");
        }

        if (!accountNumber.equals(transaction.getAccountNumber())) {
            throw new IllegalArgumentException(
                "Transaction belongs to a different account."
            );
        }

        transactions.add(transaction);
    }

    /** Reverses an interest payment if saving it to the database fails. */
    public final void undoLatestInterest(double interest) {

        Transaction latest = getLatestTransaction();

        if (latest == null
                || !"INTEREST".equals(latest.getType())
                || Double.compare(latest.getAmount(), interest) != 0) {
            throw new IllegalStateException(
                "The latest transaction is not the expected interest payment."
            );
        }

        balance -= interest;
        transactions.remove(transactions.size() - 1);
    }

    public final Transaction getLatestTransaction() {
        if (transactions.isEmpty()) {
            return null;
        }

        return transactions.get(transactions.size() - 1);
    }

    protected final void validatePositive(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                "Amount must be greater than zero."
            );
        }
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getBranch() {
        return branch;
    }

    public double getBalance() {
        return balance;
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public abstract String getAccountType();

    @Override
    public String toString() {
        return String.format(
            "%s (%s) - BWP %,.2f",
            accountNumber, getAccountType(), balance
        );
    }
}
