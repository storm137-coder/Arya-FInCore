/**
 * Represents a Home Loan with a lower annual interest rate of 8.5%.
 *
 * OOP Concept: Inheritance (extends Loan) & Method Overriding.
 */
public class HomeLoan extends Loan {

    public static final double DEFAULT_INTEREST_RATE = 8.5;

    public HomeLoan(String loanId, Customer customer, double principalAmount, int tenureMonths) {
        super(loanId, customer, principalAmount, tenureMonths, DEFAULT_INTEREST_RATE);
    }

    @Override
    public String getLoanType() {
        return "Home Loan";
    }
}
