/**
 * Represents a Personal Loan with a standard annual interest rate of 12.0%.
 *
 * OOP Concept: Inheritance (extends Loan) & Method Overriding.
 */
public class PersonalLoan extends Loan {

    public static final double DEFAULT_INTEREST_RATE = 12.0;

    public PersonalLoan(String loanId, Customer customer, double principalAmount, int tenureMonths) {
        super(loanId, customer, principalAmount, tenureMonths, DEFAULT_INTEREST_RATE);
    }

    @Override
    public String getLoanType() {
        return "Personal Loan";
    }
}
