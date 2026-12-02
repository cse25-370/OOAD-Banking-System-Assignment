
package banking;

/** Cheque account for employed customers; stores employer details. */
public class ChequeAccount extends Account {

    private final String employerName;
    private final String employerAddress;

    public ChequeAccount(String accountNumber, String branch,
                         double openingBalance,
                         String employerName, String employerAddress) {
        this(accountNumber, branch, openingBalance,
             employerName, employerAddress, true);
    }

    /** Constructor used when restoring an account from the database. */
    public ChequeAccount(String accountNumber, String branch,
                         double openingBalance,
                         String employerName, String employerAddress,
                         boolean recordOpeningTransaction) {

        super(accountNumber, branch, openingBalance, recordOpeningTransaction);

        if (employerName == null || employerName.isBlank()) {
            throw new IllegalArgumentException("Employer name is required.");
        }

        if (employerAddress == null || employerAddress.isBlank()) {
            throw new IllegalArgumentException("Employer address is required.");
        }

        this.employerName = employerName.trim();
        this.employerAddress = employerAddress.trim();
    }

    public String getEmployerName() {
        return employerName;
    }

    public String getEmployerAddress() {
        return employerAddress;
    }

    @Override
    public String getAccountType() {
        return "Cheque";
    }
}
