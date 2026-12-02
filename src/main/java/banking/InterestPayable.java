package banking;

/** Contract for accounts that earn interest. */
public interface InterestPayable {
    double calculateInterest();
    void payInterest();
}
