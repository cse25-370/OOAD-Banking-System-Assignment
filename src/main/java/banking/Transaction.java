
package banking;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/** Records a deposit, withdrawal or interest payment. */
public class Transaction {

    private final String transactionId;
    private final double amount;
    private final String type;
    private final String accountNumber;
    private final LocalDateTime transactionDate;
    private final String description;

    /** Creates a new transaction. */
    public Transaction(double amount, String type, String accountNumber) {
        this(amount, type, accountNumber, "");
    }

    public Transaction(double amount, String type,
                       String accountNumber, String description) {

        this(
            UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
            amount,
            type,
            accountNumber,
            LocalDateTime.now(),
            description
        );
    }

    /** Restores an existing transaction from the database. */
    public Transaction(String transactionId, double amount, String type,
                       String accountNumber, LocalDateTime transactionDate,
                       String description) {

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                "Transaction amount must be greater than zero."
            );
        }

        this.transactionId = transactionId;
        this.amount = amount;
        this.type = type;
        this.accountNumber = accountNumber;
        this.transactionDate = transactionDate;
        this.description = description == null ? "" : description;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public double getAmount() {
        return amount;
    }

    public String getType() {
        return type;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return String.format(
            "%s | %-9s | BWP %,.2f | %s | %s",
            transactionId,
            type,
            amount,
            transactionDate.format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            ),
            description
        );
    }
}
