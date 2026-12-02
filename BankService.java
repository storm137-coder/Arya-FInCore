import java.util.ArrayList;
import java.util.HashMap;

/**
 * Service class that manages all FinCore banking operations:
 * customers, accounts, transactions, fund transfers, and loans.
 *
 * Uses ArrayList to store collections and HashMap for fast account lookup.
 */
public class BankService {

    private ArrayList<Customer> customers;
    private ArrayList<BankAccount> accounts;
    private ArrayList<Transaction> transactions;
    private ArrayList<Loan> loans;

    // HashMap for quick O(1) lookup of accounts by account number
    private HashMap<String, BankAccount> accountMap;

    private int customerCounter = 101;
    private int accountCounter = 1001;
    private int transactionCounter = 1;
    private int loanCounter = 501;

    public BankService() {
        this.customers = new ArrayList<>();
        this.accounts = new ArrayList<>();
        this.transactions = new ArrayList<>();
        this.loans = new ArrayList<>();
        this.accountMap = new HashMap<>();
    }

    // ==================== CUSTOMER MANAGEMENT ====================

    public Customer addCustomer(String name, String phoneNumber) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        String customerId = "CUST" + customerCounter++;
        Customer customer = new Customer(customerId, name.trim(), phoneNumber);
        customers.add(customer);
        return customer;
    }

    public Customer findCustomerById(String customerId) {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer ID cannot be empty.");
        }
        String normalizedId = customerId.trim().toUpperCase();
        for (Customer customer : customers) {
            if (customer.getCustomerId().equalsIgnoreCase(normalizedId)) {
                return customer;
            }
        }
        throw new IllegalArgumentException("Customer not found with ID: " + customerId);
    }

    public ArrayList<Customer> getAllCustomers() {
        return new ArrayList<>(customers);
    }

    // ==================== ACCOUNT MANAGEMENT ====================

    public BankAccount createAccount(String customerId, int accountTypeChoice, double initialDeposit) {
        Customer customer = findCustomerById(customerId);
        String accountNumber = "ACC" + accountCounter++;

        // Runtime Polymorphism: BankAccount reference holds SavingsAccount or CurrentAccount
        BankAccount account;
        if (accountTypeChoice == 1) {
            account = new SavingsAccount(accountNumber, customer, initialDeposit);
        } else if (accountTypeChoice == 2) {
            account = new CurrentAccount(accountNumber, customer, initialDeposit);
        } else {
            throw new IllegalArgumentException("Invalid account type! Choose 1 for Savings or 2 for Current.");
        }

        accounts.add(account);
        accountMap.put(accountNumber, account);

        if (initialDeposit > 0) {
            recordTransaction(accountNumber, "DEPOSIT", initialDeposit, "Initial opening deposit");
        }
        return account;
    }

    public BankAccount findAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be empty.");
        }
        BankAccount account = accountMap.get(accountNumber.trim().toUpperCase());
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }
        return account;
    }

    public ArrayList<BankAccount> getAllAccounts() {
        return new ArrayList<>(accounts);
    }

    // ==================== BANKING OPERATIONS ====================

    public void deposit(String accountNumber, double amount) {
        BankAccount account = findAccount(accountNumber);
        account.deposit(amount);
        recordTransaction(account.getAccountNumber(), "DEPOSIT", amount, "Cash deposit");
    }

    public void withdraw(String accountNumber, double amount) throws InsufficientFundsException {
        BankAccount account = findAccount(accountNumber);

        // Runtime Polymorphism: Calls SavingsAccount.withdraw() or CurrentAccount.withdraw()
        account.withdraw(amount);

        recordTransaction(account.getAccountNumber(), "WITHDRAW", amount, "Cash withdrawal");
    }

    /**
     * Transfers money between two accounts (Method Overloading - version 1).
     */
    public void transferMoney(String fromAccountNo, String toAccountNo, double amount)
            throws InsufficientFundsException {
        transferMoney(fromAccountNo, toAccountNo, amount, "Fund transfer");
    }

    /**
     * Transfers money between two accounts with a custom remark (Method Overloading - version 2).
     */
    public void transferMoney(String fromAccountNo, String toAccountNo, double amount, String remark)
            throws InsufficientFundsException {
        if (fromAccountNo.trim().equalsIgnoreCase(toAccountNo.trim())) {
            throw new IllegalArgumentException("Source and destination accounts cannot be the same.");
        }

        BankAccount fromAccount = findAccount(fromAccountNo);
        BankAccount toAccount = findAccount(toAccountNo);

        // Withdraw first; if it throws InsufficientFundsException, deposit is skipped
        fromAccount.withdraw(amount);
        toAccount.deposit(amount);

        String note = (remark == null || remark.trim().isEmpty()) ? "Fund transfer" : remark.trim();
        recordTransaction(fromAccount.getAccountNumber(), "TRANSFER_OUT", amount,
                "To " + toAccount.getAccountNumber() + " (" + note + ")");
        recordTransaction(toAccount.getAccountNumber(), "TRANSFER_IN", amount,
                "From " + fromAccount.getAccountNumber() + " (" + note + ")");
    }

    private void recordTransaction(String accountNumber, String type, double amount, String description) {
        String txnId = "TXN" + transactionCounter++;
        transactions.add(new Transaction(txnId, accountNumber, type, amount, description));
    }

    public ArrayList<Transaction> getTransactionsForAccount(String accountNumber) {
        BankAccount account = findAccount(accountNumber); // validates account exists
        ArrayList<Transaction> result = new ArrayList<>();
        for (Transaction txn : transactions) {
            if (txn.getAccountNumber().equalsIgnoreCase(account.getAccountNumber())) {
                result.add(txn);
            }
        }
        return result;
    }

    public ArrayList<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);
    }

    // ==================== LOAN MANAGEMENT ====================

    public Loan applyForLoan(String customerId, int loanTypeChoice, double principalAmount, int tenureMonths) {
        Customer customer = findCustomerById(customerId);
        String loanId = "LOAN" + loanCounter++;

        // Runtime Polymorphism: Loan reference holds PersonalLoan or HomeLoan
        Loan loan;
        if (loanTypeChoice == 1) {
            loan = new PersonalLoan(loanId, customer, principalAmount, tenureMonths);
        } else if (loanTypeChoice == 2) {
            loan = new HomeLoan(loanId, customer, principalAmount, tenureMonths);
        } else {
            throw new IllegalArgumentException("Invalid loan type! Choose 1 for Personal Loan or 2 for Home Loan.");
        }

        loans.add(loan);
        return loan;
    }

    public Loan findLoanById(String loanId) {
        if (loanId == null || loanId.trim().isEmpty()) {
            throw new IllegalArgumentException("Loan ID cannot be empty.");
        }
        for (Loan loan : loans) {
            if (loan.getLoanId().equalsIgnoreCase(loanId.trim())) {
                return loan;
            }
        }
        throw new IllegalArgumentException("Loan not found with ID: " + loanId);
    }

    public ArrayList<Loan> getLoansByCustomer(String customerId) {
        ArrayList<Loan> customerLoans = new ArrayList<>();
        for (Loan loan : loans) {
            if (loan.getCustomer().getCustomerId().equalsIgnoreCase(customerId.trim())) {
                customerLoans.add(loan);
            }
        }
        return customerLoans;
    }

    public ArrayList<Loan> getAllLoans() {
        return new ArrayList<>(loans);
    }
}
