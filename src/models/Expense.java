package models;

import java.time.LocalDate;

/**
 * Represents an expense transaction (food, transport, shopping, bills, etc.).
 * Demonstrates: Inheritance, Polymorphism, Encapsulation
 */
public class Expense extends Transaction {

    public enum ExpenseCategory {
        FOOD, TRANSPORTATION, SHOPPING, BILLS,
        ENTERTAINMENT, HEALTH, EDUCATION, OTHER
    }

    private ExpenseCategory expenseCategory;
    private boolean         isEssential;   // true = needs, false = wants
    private String          paymentMethod; // Cash, Card, Online

    // ─── Constructor ───────────────────────────────────────────────────────────
    public Expense(String transactionId, double amount, LocalDate date,
                   String description, ExpenseCategory expenseCategory,
                   boolean isEssential, String paymentMethod) {
        super(transactionId, amount, date,
              expenseCategory.name(), description);
        this.expenseCategory = expenseCategory;
        this.isEssential     = isEssential;
        this.paymentMethod   = (paymentMethod != null && !paymentMethod.isBlank())
                               ? paymentMethod : "Cash";
    }

    // ─── Overrides ─────────────────────────────────────────────────────────────
    /**
     * Processes the expense — deducts funds from the wallet.
     */
    @Override
    public void processTransaction() {
        String tag = isEssential ? "Essential" : "Non-Essential";
        System.out.printf("  💸 Expense processed: -$%.2f | %s | %s | via %s%n",
                getAmount(), expenseCategory, tag, paymentMethod);
    }

    @Override
    public double getBalanceImpact() {
        return -getAmount();   // expense decreases balance
    }

    // ─── Unique Behavior ───────────────────────────────────────────────────────
    /** Suggests whether this expense could be reduced (non-essential). */
    public String getOptimizationAdvice() {
        if (!isEssential && getAmount() > 100)
            return "⚠️  Consider reducing this non-essential expense of $" +
                   String.format("%.2f", getAmount());
        return "✔  Expense within acceptable range.";
    }

    // ─── Getters & Setters ─────────────────────────────────────────────────────
    public ExpenseCategory getExpenseCategory()        { return expenseCategory; }
    public boolean         isEssential()               { return isEssential; }
    public String          getPaymentMethod()          { return paymentMethod; }
    public void            setExpenseCategory(ExpenseCategory c) { this.expenseCategory = c; }
    public void            setEssential(boolean e)     { this.isEssential = e; }
    public void            setPaymentMethod(String m)  { this.paymentMethod = m; }

    // ─── toString ──────────────────────────────────────────────────────────────
    @Override
    public String toString() {
        return super.toString() +
               String.format(" | %-15s | %s | via %s",
                       expenseCategory,
                       isEssential ? "Essential" : "Non-Essential",
                       paymentMethod);
    }
}
