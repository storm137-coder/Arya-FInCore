/**
 * Abstract base class representing a bank loan.
 *
 * OOP Concepts Demonstrated:
 * - Abstraction & Inheritance: Common loan properties and EMI calculation live here,
 *   while specific loan types (PersonalLoan, HomeLoan) supply their own type & interest rules.
 * - Encapsulation: All fields are private with public getters.
 */
public abstract class Loan {

    private String loanId;
    private Customer customer;
    private double principalAmount;
    private int tenureMonths;
    private double annualInterestRate;

    public Loan(String loanId, Customer customer, double principalAmount,
                int tenureMonths, double annualInterestRate) {
        if (principalAmount <= 0) {
            throw new IllegalArgumentException("Loan principal amount must be greater than zero.");
        }
        if (tenureMonths <= 0) {
            throw new IllegalArgumentException("Loan tenure must be at least 1 month.");
        }
        if (annualInterestRate < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative.");
        }
        this.loanId = loanId;
        this.customer = customer;
        this.principalAmount = principalAmount;
        this.tenureMonths = tenureMonths;
        this.annualInterestRate = annualInterestRate;
    }

    public String getLoanId() {
        return loanId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public double getPrincipalAmount() {
        return principalAmount;
    }

    public int getTenureMonths() {
        return tenureMonths;
    }

    public double getAnnualInterestRate() {
        return annualInterestRate;
    }

    public abstract String getLoanType();

    /**
     * Calculates the monthly EMI for this loan using the standard EMI formula:
     * EMI = [P * r * (1 + r)^n] / [(1 + r)^n - 1]
     * where r = monthly interest rate, n = tenure in months.
     */
    public double calculateEMI() {
        return calculateEMI(principalAmount, annualInterestRate, tenureMonths);
    }

    /**
     * Overloaded static EMI calculator (Compile-time Polymorphism).
     * Can be called without creating a Loan object for quick estimates.
     */
    public static double calculateEMI(double principal, double annualRate, int months) {
        if (principal <= 0 || months <= 0 || annualRate < 0) {
            throw new IllegalArgumentException("Invalid inputs for EMI calculation.");
        }
        double monthlyRate = (annualRate / 12.0) / 100.0;
        if (monthlyRate == 0) {
            return principal / months;
        }
        double factor = Math.pow(1 + monthlyRate, months);
        return (principal * monthlyRate * factor) / (factor - 1);
    }

    public double calculateTotalPayable() {
        return calculateEMI() * tenureMonths;
    }

    public void displayLoanDetails() {
        double emi = calculateEMI();
        System.out.println("----------------------------------------");
        System.out.println("Loan ID        : " + loanId);
        System.out.println("Loan Type      : " + getLoanType());
        System.out.println("Customer       : " + customer);
        System.out.printf("Principal      : Rs. %.2f%n", principalAmount);
        System.out.printf("Interest Rate  : %.2f%% p.a.%n", annualInterestRate);
        System.out.println("Tenure         : " + tenureMonths + " months");
        System.out.printf("Monthly EMI    : Rs. %.2f%n", emi);
        System.out.printf("Total Payable  : Rs. %.2f%n", emi * tenureMonths);
        System.out.println("----------------------------------------");
    }
}
