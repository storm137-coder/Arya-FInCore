import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single banking transaction (Deposit, Withdrawal, or Transfer).
 *
 * OOP Concept: Encapsulation
 * - Fields are private and read-only once created, forming an immutable record.
 */
public class Transaction {

    private String transactionId;
    private String accountNumber;
    private String type; // DEPOSIT, WITHDRAW, TRANSFER_OUT, TRANSFER_IN
    private double amount;
    private String description;
    private String timestamp;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Transaction(String transactionId, String accountNumber, String type,
                       double amount, String description) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.timestamp = LocalDateTime.now().format(FORMATTER);
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public String getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return String.format("%-8s | %-10s | %-12s | Rs. %10.2f | %-19s | %s",
                transactionId, accountNumber, type, amount, timestamp, description);
    }
}
