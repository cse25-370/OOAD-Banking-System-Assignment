
package banking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** A bank customer may hold multiple accounts. */
public class Customer {

    private final String firstName;
    private final String surname;
    private final String address;
    private final String phoneNumber;
    private final String identityCard;
    private final String email;
    private final String username;
    private final String password;
    private final String customerId;

    private boolean registered;
    private final List<Account> accounts = new ArrayList<>();

    public Customer(String firstName, String surname, String address,
                    String phoneNumber, String identityCard, String email,
                    String username, String password) {

        this(firstName, surname, address, phoneNumber, identityCard,
                email, username, password,
                UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                false);
    }

    /** Constructor used when restoring a customer from the database. */
    public Customer(String firstName, String surname, String address,
                    String phoneNumber, String identityCard, String email,
                    String username, String password,
                    String customerId, boolean registered) {

        this.firstName = required(firstName, "First name");
        this.surname = required(surname, "Surname");
        this.address = required(address, "Address");
        this.phoneNumber = required(phoneNumber, "Phone number");
        this.identityCard = required(identityCard, "Identity card");
        this.email = required(email, "Email");
        this.username = required(username, "Username");
        this.password = required(password, "Password");
        this.customerId = required(customerId, "Customer ID");
        this.registered = registered;
    }

    private static String required(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value.trim();
    }

    public void register() {
        registered = true;
    }

    public boolean login(String username, String password) {
        return registered
                && this.username.equals(username)
                && this.password.equals(password);
    }

    public void addAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null.");
        }

        for (Account existing : accounts) {
            if (existing.getAccountNumber().equals(account.getAccountNumber())) {
                throw new IllegalArgumentException(
                        "This customer already has that account number.");
            }
        }

        accounts.add(account);
    }

    public List<Account> getAccounts() {
        return Collections.unmodifiableList(accounts);
    }

    public String getFullName() {
        return firstName + " " + surname;
    }

    public String getFirstName() { return firstName; }
    public String getSurname() { return surname; }
    public String getAddress() { return address; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getIdentityCard() { return identityCard; }
    public String getEmail() { return email; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getCustomerId() { return customerId; }
    public boolean isRegistered() { return registered; }
}
