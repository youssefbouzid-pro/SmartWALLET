package models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Abstract base class representing a financial transaction.
 * Demonstrates: Abstraction, Encapsulation
 */
public abstract class Transaction {

    // ─── Encapsulated Fields ───────────────────────────────────────────────────
    private String transactionId;
    private double amount;
    private LocalDate date;
    private String category;
    private String description;

    protected static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ─── Constructor ───────────────────────────────────────────────────────────
    public Transaction(String transactionId, double amount,
                       LocalDate date, String category, String description) {
        setTransactionId(transactionId);
        setAmount(amount);
        this.date        = (date != null) ? date : LocalDate.now();
        setCategory(category);
        setDescription(description);
    }

    // ─── Abstract Method (forces subclasses to implement their own logic) ──────
    /**
     * Each transaction type processes itself differently.
     * Demonstrates: Abstraction + Polymorphism
     */
    public abstract void processTransaction();

    /**
     * Returns the signed monetary impact on the wallet balance.
     * Income → positive, Expense / Subscription → negative.
     */
    public abstract double getBalanceImpact();

    // ─── Validation Helpers ────────────────────────────────────────────────────
    private void validateAmount(double amount) {
        if (amount < 0)
            throw new IllegalArgumentException(
                    "Transaction amount cannot be negative: " + amount);
    }

    private void validateString(String value, String fieldName) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
    }

    // ─── Getters & Setters ─────────────────────────────────────────────────────
    public String getTransactionId()           { return transactionId; }
    public double getAmount()                  { return amount; }
    public LocalDate getDate()                 { return date; }
    public String getCategory()                { return category; }
    public String getDescription()             { return description; }

    public void setTransactionId(String id) {
        validateString(id, "Transaction ID");
        this.transactionId = id;
    }

    public void setAmount(double amount) {
        validateAmount(amount);
        this.amount = amount;
    }

    public void setDate(LocalDate date) {
        this.date = (date != null) ? date : LocalDate.now();
    }

    public void setCategory(String category) {
        validateString(category, "Category");
        this.category = category;
    }

    public void setDescription(String description) {
        validateString(description, "Description");
        this.description = description;
    }

    // ─── toString ──────────────────────────────────────────────────────────────
    @Override
    public String toString() {
        return String.format("[%s] %s | %-15s | $%8.2f | %-12s | %s",
                getClass().getSimpleName(),
                transactionId,
                category,
                amount,
                date.format(DATE_FORMAT),
                description);
    }
}
