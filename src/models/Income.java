package models;

import java.time.LocalDate;

/**
 * Represents an income transaction (salary, freelance, gift, investment).
 * Demonstrates: Inheritance, Polymorphism, Encapsulation
 */
public class Income extends Transaction {

    public enum IncomeType { SALARY, FREELANCE, GIFT, INVESTMENT, OTHER }

    private IncomeType incomeType;
    private String     source;       // e.g. "Company ABC", "Client XYZ"

    // ─── Constructor ───────────────────────────────────────────────────────────
    public Income(String transactionId, double amount, LocalDate date,
                  String description, IncomeType incomeType, String source) {
        super(transactionId, amount, date, "Income", description);
        this.incomeType = incomeType;
        this.source     = (source != null && !source.isBlank()) ? source : "Unknown";
    }

    // ─── Overrides ─────────────────────────────────────────────────────────────
    /**
     * Processes the income — adds funds to the wallet.
     * Demonstrates: Polymorphism (each subclass behaves differently)
     */
    @Override
    public void processTransaction() {
        System.out.printf("  ✅ Income processed: +$%.2f from %s (%s)%n",
                getAmount(), source, incomeType);
    }

    @Override
    public double getBalanceImpact() {
        return +getAmount();   // income increases balance
    }

    // ─── Unique Behavior ───────────────────────────────────────────────────────
    /** Calculates estimated annual income based on this entry (for SALARY type). */
    public double estimateAnnualIncome() {
        if (incomeType == IncomeType.SALARY)
            return getAmount() * 12;
        return getAmount();  // one-time incomes are returned as-is
    }

    // ─── Getters & Setters ─────────────────────────────────────────────────────
    public IncomeType getIncomeType()          { return incomeType; }
    public String     getSource()              { return source; }
    public void       setIncomeType(IncomeType t) { this.incomeType = t; }
    public void       setSource(String s)      { this.source = s; }

    // ─── toString ──────────────────────────────────────────────────────────────
    @Override
    public String toString() {
        return super.toString() +
               String.format(" | Type: %-12s | Source: %s", incomeType, source);
    }
}
