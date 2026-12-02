/**
 * Represents a Savings Account that earns annual interest and requires a minimum balance.
 *
 * OOP Concepts Demonstrated:
 * - Inheritance: Extends BankAccount.
 * - Polymorphism (Method Overriding): Provides Savings-specific withdraw() and calculateInterest().
 */
public class SavingsAccount extends BankAccount {

    private static final double MINIMUM_BALANCE = 500.0;
    private static final double INTEREST_RATE = 0.04; // 4% annual interest

    public SavingsAccount(String accountNumber, Customer customer, double initialBalance) {
        super(accountNumber, customer, initialBalance);
        if (initialBalance < MINIMUM_BALANCE) {
            throw new IllegalArgumentException(
                    "Savings Account requires an initial deposit of at least Rs. " + MINIMUM_BALANCE);
        }
    }

    public static double getMinimumBalance() {
        return MINIMUM_BALANCE;
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }
        if (getBalance() - amount < MINIMUM_BALANCE) {
            throw new InsufficientFundsException(
                    String.format("Insufficient funds! Savings Account must maintain a minimum balance of Rs. %.2f. "
                            + "Available to withdraw: Rs. %.2f",
                            MINIMUM_BALANCE, Math.max(0, getBalance() - MINIMUM_BALANCE)));
        }
        deductBalance(amount);
    }

    @Override
    public double calculateInterest() {
        return getBalance() * INTEREST_RATE;
    }

    @Override
    public String getAccountType() {
        return "Savings Account";
    }
}
