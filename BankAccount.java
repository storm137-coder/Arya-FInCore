/**
 * Abstract base class representing a generic bank account.
 *
 * OOP Concepts Demonstrated:
 * 1. Abstraction: Cannot be instantiated directly; defines common behavior
 *    (deposit, balance check) and abstract methods (withdraw, calculateInterest)
 *    that subclasses must implement.
 * 2. Encapsulation: 'balance' is private with NO public setter. It can only be
 *    modified via deposit() and subclass withdraw() methods.
 * 3. Inheritance: Serves as the parent class for SavingsAccount and CurrentAccount.
 */
public abstract class BankAccount {

    private String accountNumber;
    private Customer customer;
    private double balance;

    public BankAccount(String accountNumber, Customer customer, double initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        this.accountNumber = accountNumber;
        this.customer = customer;
        this.balance = initialBalance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getCustomer() {
        return customer;
    }

    public double getBalance() {
        return balance;
    }

    /**
     * Deposits money into the account.
     * Balance is updated only after validating the deposit amount.
     */
    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }
        this.balance += amount;
    }

    /**
     * Protected helper used only by subclasses within their withdraw() implementation
     * so that 'balance' remains private and cannot be arbitrarily overwritten externally.
     */
    protected void deductBalance(double amount) {
        this.balance -= amount;
    }

    /**
     * Abstract method for withdrawing money.
     * Each account type enforces its own withdrawal rules (minimum balance or overdraft).
     */
    public abstract void withdraw(double amount) throws InsufficientFundsException;

    /**
     * Abstract method for calculating annual interest based on account type.
     */
    public abstract double calculateInterest();

    /**
     * Returns the human-readable account type name.
     */
    public abstract String getAccountType();

    /**
     * Displays account and owner details, including polymorphic interest calculation.
     */
    public void displayAccountDetails() {
        System.out.println("----------------------------------------");
        System.out.println("Account Number : " + accountNumber);
        System.out.println("Account Type   : " + getAccountType());
        customer.displayCustomerDetails();
        System.out.printf("Current Balance: Rs. %.2f%n", balance);
        System.out.printf("Annual Interest: Rs. %.2f%n", calculateInterest());
        System.out.println("----------------------------------------");
    }
}
