package services;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages per-category spending budgets and tracks usage.
 * Demonstrates: Encapsulation, HashMap, business logic separation
 */
public class BudgetManager {

    // category → budget limit
    private final Map<String, Double> budgetLimits   = new HashMap<>();
    // category → amount spent this month
    private final Map<String, Double> spentAmounts   = new HashMap<>();

    private static final double WARNING_THRESHOLD = 0.80; // 80%

    // ─── Budget Setup ──────────────────────────────────────────────────────────
    public void setBudgetLimit(String category, double limit) {
        if (limit <= 0) throw new IllegalArgumentException("Budget limit must be positive.");
        budgetLimits.put(category.toUpperCase(), limit);
        spentAmounts.putIfAbsent(category.toUpperCase(), 0.0);
        System.out.printf("  ✅ Budget set: %s → $%.2f/month%n", category, limit);
    }

    // ─── Spending Tracking ────────────────────────────────────────────────────
    /**
     * Records spending for a category and triggers alerts if needed.
     * @return "OK", "WARNING", or "EXCEEDED"
     */
    public String recordSpending(String category, double amount) {
        String key = category.toUpperCase();
        double current = spentAmounts.getOrDefault(key, 0.0) + amount;
        spentAmounts.put(key, current);

        if (!budgetLimits.containsKey(key)) return "OK"; // no budget set

        double limit      = budgetLimits.get(key);
        double percentage = current / limit;

        if (percentage >= 1.0) {
            System.out.printf("  🚨 BUDGET EXCEEDED! %s: $%.2f / $%.2f (%.0f%%)%n",
                    category, current, limit, percentage * 100);
            return "EXCEEDED";
        } else if (percentage >= WARNING_THRESHOLD) {
            System.out.printf("  ⚠️  Budget WARNING: %s at %.0f%% ($%.2f / $%.2f)%n",
                    category, percentage * 100, current, limit);
            return "WARNING";
        }
        return "OK";
    }

    /** Resets all monthly spending counters (call at start of new month). */
    public void resetMonthlySpending() {
        spentAmounts.replaceAll((k, v) -> 0.0);
        System.out.println("  🔄 Monthly budget counters reset.");
    }

    // ─── Display ──────────────────────────────────────────────────────────────
    public void displayBudgetStatus() {
        if (budgetLimits.isEmpty()) {
            System.out.println("  No budgets configured yet.");
            return;
        }
        System.out.println("\n  ┌─────────────────────────────────────────────────────────┐");
        System.out.println("  │                    BUDGET STATUS                        │");
        System.out.println("  ├──────────────────┬──────────┬──────────┬───────────────┤");
        System.out.println("  │ Category         │  Spent   │  Limit   │    Progress   │");
        System.out.println("  ├──────────────────┼──────────┼──────────┼───────────────┤");

        for (Map.Entry<String, Double> entry : budgetLimits.entrySet()) {
            String cat     = entry.getKey();
            double limit   = entry.getValue();
            double spent   = spentAmounts.getOrDefault(cat, 0.0);
            double pct     = (spent / limit) * 100;
            String status  = pct >= 100 ? "🚨 OVER" : pct >= 80 ? "⚠ WARN" : "✅ OK  ";
            System.out.printf("  │ %-16s │ $%7.2f │ $%7.2f │ %6.1f%% %-6s│%n",
                    cat, spent, limit, Math.min(pct, 100), status);
        }
        System.out.println("  └──────────────────┴──────────┴──────────┴───────────────┘");
    }

    // ─── Getters ──────────────────────────────────────────────────────────────
    public Map<String, Double> getBudgetLimits()  { return budgetLimits; }
    public Map<String, Double> getSpentAmounts()  { return spentAmounts; }
    public double getSpent(String category) {
        return spentAmounts.getOrDefault(category.toUpperCase(), 0.0);
    }
    public double getLimit(String category) {
        return budgetLimits.getOrDefault(category.toUpperCase(), 0.0);
    }
}
