/**
 * Custom checked exception thrown when an account has insufficient balance
 * (or exceeds minimum balance / overdraft rules) for a withdrawal or transfer.
 *
 * OOP Concept: Custom Exception Handling (extends Java's Exception class).
 */
public class InsufficientFundsException extends Exception {

    public InsufficientFundsException(String message) {
        super(message);
    }
}
