import java.util.ArrayList;
import java.util.Scanner;

/**
 * Entry point for the FinCore Banking Management System.
 * Provides a console-based menu for Customer, Account, Transaction, and Loan operations.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final BankService bankService = new BankService();

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            printMenu();
            try {
                int choice = readInt("");

                switch (choice) {
                    case 1:
                        handleAddCustomer();
                        break;
                    case 2:
                        handleCreateAccount();
                        break;
                    case 3:
                        handleViewAccount();
                        break;
                    case 4:
                        handleDeposit();
                        break;
                    case 5:
                        handleWithdraw();
                        break;
                    case 6:
                        handleTransfer();
                        break;
                    case 7:
                        handleViewTransactions();
                        break;
                    case 8:
                        handleApplyForLoan();
                        break;
                    case 9:
                        handleCalculateLoanEMI();
                        break;
                    case 10:
                        System.out.println("\nThank you for using FinCore Banking System. Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice! Please select an option between 1 and 10.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            } catch (InsufficientFundsException e) {
                System.out.println("Transaction Declined: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error occurred: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("================================");
        System.out.println("       FINCORE BANKING SYSTEM");
        System.out.println("================================");
        System.out.println();
        System.out.println("1. Add Customer");
        System.out.println("2. Create Account");
        System.out.println("3. View Account");
        System.out.println("4. Deposit Money");
        System.out.println("5. Withdraw Money");
        System.out.println("6. Transfer Money");
        System.out.println("7. View Transactions");
        System.out.println("8. Apply for Loan");
        System.out.println("9. Calculate Loan EMI");
        System.out.println("10. Exit");
        System.out.println();
        System.out.print("Enter your choice: ");
    }

    private static void handleAddCustomer() {
        System.out.println("\n--- Add New Customer ---");
        String name = readString("Enter Customer Name: ");
        String phone = readString("Enter Phone Number: ");

        Customer customer = bankService.addCustomer(name, phone);
        System.out.println("\nCustomer added successfully!");
        customer.displayCustomerDetails();
    }

    private static void handleCreateAccount() {
        System.out.println("\n--- Create Bank Account ---");
        String customerId = readString("Enter Customer ID (e.g., CUST101): ");
        System.out.println("Select Account Type:");
        System.out.println("  1. Savings Account (Min Balance: Rs. " + SavingsAccount.getMinimumBalance() + ", 4% Interest)");
        System.out.println("  2. Current Account (Overdraft Limit: Rs. 5000.0, 0% Interest)");
        int typeChoice = readInt("Enter account type (1 or 2): ");
        double initialDeposit = readDouble("Enter Initial Deposit Amount (Rs.): ");

        BankAccount account = bankService.createAccount(customerId, typeChoice, initialDeposit);
        System.out.println("\nAccount created successfully!");
        account.displayAccountDetails();
    }

    private static void handleViewAccount() {
        System.out.println("\n--- View Account & Customer Details ---");
        String input = readString("Enter Account Number (or type ALL to list all accounts & customers): ");

        if (input.equalsIgnoreCase("ALL")) {
            ArrayList<Customer> allCustomers = bankService.getAllCustomers();
            ArrayList<BankAccount> allAccounts = bankService.getAllAccounts();

            if (allCustomers.isEmpty()) {
                System.out.println("No customers registered yet.");
                return;
            }
            System.out.println("\n=== Registered Customers (" + allCustomers.size() + ") ===");
            for (Customer c : allCustomers) {
                System.out.println(" - " + c);
            }

            if (allAccounts.isEmpty()) {
                System.out.println("\nNo bank accounts created yet.");
                return;
            }
            System.out.println("\n=== Bank Accounts (" + allAccounts.size() + ") ===");
            for (BankAccount acc : allAccounts) {
                // Runtime Polymorphism: displays type-specific details & interest via BankAccount reference
                acc.displayAccountDetails();
            }
            return;
        }

        BankAccount account = bankService.findAccount(input);
        account.displayAccountDetails();

        ArrayList<Loan> customerLoans = bankService.getLoansByCustomer(account.getCustomer().getCustomerId());
        if (!customerLoans.isEmpty()) {
            System.out.println("Active Loans for Customer " + account.getCustomer().getCustomerId() + ":");
            for (Loan loan : customerLoans) {
                loan.displayLoanDetails();
            }
        }
    }

    private static void handleDeposit() {
        System.out.println("\n--- Deposit Money ---");
        String accountNumber = readString("Enter Account Number: ");
        double amount = readDouble("Enter Deposit Amount (Rs.): ");

        bankService.deposit(accountNumber, amount);
        BankAccount account = bankService.findAccount(accountNumber);
        System.out.printf("Deposit successful! Updated Balance: Rs. %.2f%n", account.getBalance());
    }

    private static void handleWithdraw() throws InsufficientFundsException {
        System.out.println("\n--- Withdraw Money ---");
        String accountNumber = readString("Enter Account Number: ");
        double amount = readDouble("Enter Withdrawal Amount (Rs.): ");

        bankService.withdraw(accountNumber, amount);
        BankAccount account = bankService.findAccount(accountNumber);
        System.out.printf("Withdrawal successful! Remaining Balance: Rs. %.2f%n", account.getBalance());
    }

    private static void handleTransfer() throws InsufficientFundsException {
        System.out.println("\n--- Transfer Money ---");
        String fromAcc = readString("Enter Source Account Number: ");
        String toAcc = readString("Enter Destination Account Number: ");
        double amount = readDouble("Enter Transfer Amount (Rs.): ");
        String remark = readString("Enter Remark (optional, press Enter to skip): ");

        // Demonstrates Method Overloading (Compile-time Polymorphism)
        if (remark.isEmpty()) {
            bankService.transferMoney(fromAcc, toAcc, amount);
        } else {
            bankService.transferMoney(fromAcc, toAcc, amount, remark);
        }

        BankAccount updatedFrom = bankService.findAccount(fromAcc);
        System.out.printf("Transfer successful! Remaining Balance in %s: Rs. %.2f%n",
                updatedFrom.getAccountNumber(), updatedFrom.getBalance());
    }

    private static void handleViewTransactions() {
        System.out.println("\n--- Transaction History ---");
        String input = readString("Enter Account Number (or type ALL for all transactions): ");

        ArrayList<Transaction> list = input.equalsIgnoreCase("ALL")
                ? bankService.getAllTransactions()
                : bankService.getTransactionsForAccount(input);

        if (list.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        System.out.println("-------------------------------------------------------------------------------------------");
        System.out.printf("%-8s | %-10s | %-12s | %-14s | %-19s | %s%n",
                "TXN ID", "ACCOUNT", "TYPE", "AMOUNT", "TIMESTAMP", "DESCRIPTION");
        System.out.println("-------------------------------------------------------------------------------------------");
        for (Transaction txn : list) {
            System.out.println(txn);
        }
        System.out.println("-------------------------------------------------------------------------------------------");
    }

    private static void handleApplyForLoan() {
        System.out.println("\n--- Apply for Loan ---");
        String customerId = readString("Enter Customer ID (e.g., CUST101): ");
        System.out.println("Select Loan Type:");
        System.out.println("  1. Personal Loan (" + PersonalLoan.DEFAULT_INTEREST_RATE + "% p.a.)");
        System.out.println("  2. Home Loan (" + HomeLoan.DEFAULT_INTEREST_RATE + "% p.a.)");
        int loanType = readInt("Enter loan type (1 or 2): ");
        double principal = readDouble("Enter Loan Principal Amount (Rs.): ");
        int tenureMonths = readInt("Enter Loan Tenure (in months): ");

        Loan loan = bankService.applyForLoan(customerId, loanType, principal, tenureMonths);
        System.out.println("\nLoan approved and created successfully!");
        loan.displayLoanDetails();
    }

    private static void handleCalculateLoanEMI() {
        System.out.println("\n--- Loan EMI Calculator & Details ---");
        System.out.println("1. Calculate EMI (Quick Estimate)");
        System.out.println("2. View Existing Loan Details & EMI");
        int subChoice = readInt("Enter choice (1 or 2): ");

        if (subChoice == 1) {
            System.out.println("Select Loan Type:");
            System.out.println("  1. Personal Loan (" + PersonalLoan.DEFAULT_INTEREST_RATE + "% p.a.)");
            System.out.println("  2. Home Loan (" + HomeLoan.DEFAULT_INTEREST_RATE + "% p.a.)");
            int type = readInt("Enter loan type (1 or 2): ");

            double rate;
            if (type == 1) {
                rate = PersonalLoan.DEFAULT_INTEREST_RATE;
            } else if (type == 2) {
                rate = HomeLoan.DEFAULT_INTEREST_RATE;
            } else {
                throw new IllegalArgumentException("Invalid loan type! Choose 1 or 2.");
            }

            double principal = readDouble("Enter Loan Principal Amount (Rs.): ");
            int months = readInt("Enter Tenure (in months): ");

            double emi = Loan.calculateEMI(principal, rate, months);
            double totalPayable = emi * months;
            double totalInterest = totalPayable - principal;

            System.out.println("----------------------------------------");
            System.out.printf("Interest Rate  : %.2f%% p.a.%n", rate);
            System.out.printf("Principal      : Rs. %.2f%n", principal);
            System.out.println("Tenure         : " + months + " months");
            System.out.printf("Monthly EMI    : Rs. %.2f%n", emi);
            System.out.printf("Total Interest : Rs. %.2f%n", totalInterest);
            System.out.printf("Total Payable  : Rs. %.2f%n", totalPayable);
            System.out.println("----------------------------------------");
        } else if (subChoice == 2) {
            String loanId = readString("Enter Loan ID (or type ALL to view all loans): ");
            if (loanId.equalsIgnoreCase("ALL")) {
                ArrayList<Loan> allLoans = bankService.getAllLoans();
                if (allLoans.isEmpty()) {
                    System.out.println("No loans found.");
                    return;
                }
                for (Loan loan : allLoans) {
                    loan.displayLoanDetails();
                }
            } else {
                Loan loan = bankService.findLoanById(loanId);
                loan.displayLoanDetails();
            }
        } else {
            System.out.println("Invalid choice! Please enter 1 or 2.");
        }
    }

    // ==================== INPUT HELPERS ====================

    private static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        if (!prompt.isEmpty()) {
            System.out.print(prompt);
        }
        String input = scanner.nextLine().trim();
        return Integer.parseInt(input);
    }

    private static double readDouble(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        return Double.parseDouble(input);
    }
}
