
package banking.service;

import banking.Account;
import banking.InterestPayable;
import banking.Transaction;
import banking.database.InterestPaymentDAO;

import java.time.YearMonth;

public class InterestService {

    private final InterestPaymentDAO paymentDAO =
        new InterestPaymentDAO();

    /**
     * Pays monthly interest to eligible accounts.
     * Each account can receive interest only once per calendar month.
     */
    public void payMonthlyInterest(Account account) {

        if (!(account instanceof InterestPayable interestAccount)) {
            return;
        }

        YearMonth currentMonth = YearMonth.now();

        if (paymentDAO.hasBeenPaid(
                account.getAccountNumber(), currentMonth)) {
            return;
        }

        double interest = interestAccount.calculateInterest();

        if (!Double.isFinite(interest) || interest <= 0) {
            return;
        }

        interestAccount.payInterest();

        Transaction transaction = account.getLatestTransaction();

        if (transaction == null) {
            throw new IllegalStateException(
                "Interest transaction could not be created."
            );
        }

        try {
            paymentDAO.savePayment(
                account, transaction, currentMonth
            );
        } catch (RuntimeException e) {
            // Restore the in-memory balance if saving fails.
            // Interest transaction is also removed from the account.
            account.undoLatestInterest(interest);
            throw e;
        }
    }
}
