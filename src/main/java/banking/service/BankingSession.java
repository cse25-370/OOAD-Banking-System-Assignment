
package banking.service;

import banking.Account;
import banking.Customer;
import banking.Transaction;
import banking.database.AccountDAO;
import banking.database.CustomerDAO;
import banking.database.TransactionDAO;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class BankingSession {

    private static final List<Customer> CUSTOMERS = new ArrayList<>();

    private static final Map<String, Integer> FAILED_ATTEMPTS =
        new HashMap<>();

    private static final Set<String> LOCKED_USERS = new HashSet<>();

    private static final CustomerDAO CUSTOMER_DAO = new CustomerDAO();
    private static final AccountDAO ACCOUNT_DAO = new AccountDAO();
    private static final TransactionDAO TRANSACTION_DAO =
        new TransactionDAO();

    private static final InterestService INTEREST_SERVICE =
        new InterestService();

    private static Customer currentCustomer;

    static {
        CUSTOMERS.addAll(CUSTOMER_DAO.findAll());

        System.out.println(
            "Loaded " + CUSTOMERS.size() + " customer(s) from database."
        );
    }

    private BankingSession() {
    }

    public static void register(Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException("Customer is required.");
        }

        boolean exists = CUSTOMERS.stream()
            .anyMatch(c -> c.getUsername().equalsIgnoreCase(
                customer.getUsername()
            ));

        if (exists) {
            throw new IllegalArgumentException(
                "That username is already registered."
            );
        }

        customer.register();
        CUSTOMER_DAO.save(customer);
        CUSTOMERS.add(customer);
    }

    private static String normalize(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean login(String username, String password) {

        String key = normalize(username);

        if (LOCKED_USERS.contains(key)) {
            return false;
        }

        for (Customer customer : CUSTOMERS) {

            if (customer.login(username, password)) {

                if (customer.getAccounts().isEmpty()) {
                    ACCOUNT_DAO.loadAccounts(customer);
                }

                currentCustomer = customer;

                // Check and pay monthly interest after successful login.
                for (Account account : customer.getAccounts()) {
                    INTEREST_SERVICE.payMonthlyInterest(account);
                }

                FAILED_ATTEMPTS.remove(key);

                return true;
            }
        }

        int attempts = FAILED_ATTEMPTS.getOrDefault(key, 0) + 1;
        FAILED_ATTEMPTS.put(key, attempts);

        if (attempts >= 3) {
            LOCKED_USERS.add(key);
        }

        return false;
    }

    public static void openAccount(Account account) {

        if (currentCustomer == null) {
            throw new IllegalArgumentException("Please log in first.");
        }

        boolean exists = currentCustomer.getAccounts().stream()
            .anyMatch(existing ->
                existing.getAccountNumber().equalsIgnoreCase(
                    account.getAccountNumber()
                )
            );

        if (exists) {
            throw new IllegalArgumentException(
                "That account number already exists."
            );
        }

        ACCOUNT_DAO.save(account, currentCustomer);

        Transaction openingTransaction = account.getLatestTransaction();

        if (openingTransaction != null) {
            TRANSACTION_DAO.save(openingTransaction);
        }

        currentCustomer.addAccount(account);
    }

    public static void recordTransaction(Account account) {

        if (currentCustomer == null) {
            throw new IllegalArgumentException("Please log in first.");
        }

        boolean belongsToCustomer = currentCustomer.getAccounts().stream()
            .anyMatch(existing ->
                existing.getAccountNumber().equals(
                    account.getAccountNumber()
                )
            );

        if (!belongsToCustomer) {
            throw new IllegalArgumentException(
                "This account does not belong to the logged-in customer."
            );
        }

        Transaction latestTransaction = account.getLatestTransaction();

        if (latestTransaction == null) {
            throw new IllegalStateException(
                "There is no transaction to save."
            );
        }

        TRANSACTION_DAO.save(latestTransaction);
        ACCOUNT_DAO.updateBalance(account);
    }

    public static boolean isLocked(String username) {
        return LOCKED_USERS.contains(normalize(username));
    }

    public static int getRemainingAttempts(String username) {
        return Math.max(
            0,
            3 - FAILED_ATTEMPTS.getOrDefault(normalize(username), 0)
        );
    }

    public static Customer getCurrentCustomer() {
        return currentCustomer;
    }

    public static void logout() {
        currentCustomer = null;
    }
}
