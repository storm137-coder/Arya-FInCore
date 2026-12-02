/**
 * Represents a Current Account designed for frequent/business transactions
 * with an overdraft facility and zero interest.
 *
 * OOP Concepts Demonstrated:
 * - Inheritance: Extends BankAccount.
 * - Polymorphism (Method Overriding): Overrides withdraw() to allow overdrafts
 *   and calculateInterest() to return 0.
 */
public class CurrentAccount extends BankAccount {

    private double overdraftLimit;
    private static final double DEFAULT_OVERDRAFT_LIMIT = 5000.0;

    public CurrentAccount(String accountNumber, Customer customer, double initialBalance) {
        this(accountNumber, customer, initialBalance, DEFAULT_OVERDRAFT_LIMIT);
    }

    // Overloaded constructor allowing a custom overdraft limit
    public CurrentAccount(String accountNumber, Customer customer, double initialBalance, double overdraftLimit) {
        super(accountNumber, customer, initialBalance);
        if (overdraftLimit < 0) {
            throw new IllegalArgumentException("Overdraft limit cannot be negative.");
        }
        this.overdraftLimit = overdraftLimit;
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }
        if (amount > getBalance() + overdraftLimit) {
            throw new InsufficientFundsException(
                    String.format("Withdrawal failed! Exceeds balance + overdraft limit (Rs. %.2f). "
                            + "Max withdrawable: Rs. %.2f",
                            overdraftLimit, getBalance() + overdraftLimit));
        }
        deductBalance(amount);
    }

    @Override
    public double calculateInterest() {
        return 0.0; // Current accounts typically do not earn interest
    }

    @Override
    public String getAccountType() {
        return "Current Account";
    }

    @Override
    public void displayAccountDetails() {
        super.displayAccountDetails();
        System.out.printf("Overdraft Limit: Rs. %.2f%n", overdraftLimit);
        System.out.println("----------------------------------------");
    }
}
