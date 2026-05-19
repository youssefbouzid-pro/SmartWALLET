package services;

import interfaces.Reportable;
import models.*;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates monthly and annual financial reports.
 * Demonstrates: Interface implementation, Polymorphism, Collections
 */
public class ReportService implements Reportable {

    private final List<Transaction> transactions;
    private final List<SavingsGoal> savingsGoals;

    public ReportService(List<Transaction> transactions, List<SavingsGoal> savingsGoals) {
        this.transactions = transactions;
        this.savingsGoals = savingsGoals;
    }

    // ─── Interface Implementation ─────────────────────────────────────────────

    @Override
    public void generateMonthlyReport() {
        LocalDate now   = LocalDate.now();
        Month month     = now.getMonth();
        int   year      = now.getYear();

        List<Transaction> monthly = filterByMonth(month, year);

        printTitle("MONTHLY REPORT — " + month + " " + year, 60);

        double totalIncome       = sumImpact(monthly, Income.class);
        double totalExpenses     = sumImpact(monthly, Expense.class);
        double totalSubs         = sumImpact(monthly, SubscriptionPayment.class);
        double net               = totalIncome + totalExpenses + totalSubs; // expenses are negative

        System.out.printf("  %-30s  $%10.2f%n", " Total Income:",        totalIncome);
        System.out.printf("  %-30s  $%10.2f%n", " Total Expenses:",      Math.abs(totalExpenses));
        System.out.printf("  %-30s  $%10.2f%n", " Subscription Costs:",  Math.abs(totalSubs));
        System.out.printf("  %-30s  $%10.2f%n", " Net Balance Change:",  net);
        System.out.println();

        printHighestSpendingCategory(monthly);
        printDivider('═', 60);
    }

    @Override
    public void generateAnnualReport() {
        int year = LocalDate.now().getYear();

        printTitle("ANNUAL REPORT — " + year, 60);

        double totalIncome   = 0, totalExpenses = 0, totalSubs = 0;
        Map<Month, Double> monthlyNet = new HashMap<>();

        for (Month m : Month.values()) {
            List<Transaction> mt = filterByMonth(m, year);
            double inc  = sumImpact(mt, Income.class);
            double exp  = sumImpact(mt, Expense.class);
            double sub  = sumImpact(mt, SubscriptionPayment.class);
            totalIncome   += inc;
            totalExpenses += exp;
            totalSubs     += sub;
            monthlyNet.put(m, inc + exp + sub);
        }

        System.out.printf("  %-35s  $%10.2f%n", " Annual Income:",       totalIncome);
        System.out.printf("  %-35s  $%10.2f%n", " Annual Expenses:",     Math.abs(totalExpenses));
        System.out.printf("  %-35s  $%10.2f%n", " Annual Subscriptions:",Math.abs(totalSubs));
        System.out.printf("  %-35s  $%10.2f%n", " Annual Net:",
                totalIncome + totalExpenses + totalSubs);

        System.out.println("\n  Monthly Breakdown:");
        System.out.println("  " + "─".repeat(40));
        monthlyNet.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(e -> System.out.printf("  %-12s  %s$%8.2f%n",
                    e.getKey(),
                    e.getValue() >= 0 ? "+" : "-",
                    Math.abs(e.getValue())));

        System.out.println();
        printSavingsGoalsSummary();
        printDivider('═', 60);
    }

    // ─── Helper Methods ───────────────────────────────────────────────────────

    private List<Transaction> filterByMonth(Month month, int year) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction t : transactions) {
            if (t.getDate().getMonth() == month && t.getDate().getYear() == year)
                result.add(t);
        }
        return result;
    }

    /**
     * Sums balance impacts for a specific transaction type.
     * Demonstrates: Polymorphism — getBalanceImpact() behaves differently per type
     */
    private double sumImpact(List<Transaction> list, Class<?> type) {
        double sum = 0;
        for (Transaction t : list) {
            if (type.isInstance(t)) sum += t.getBalanceImpact();
        }
        return sum;
    }

    private void printHighestSpendingCategory(List<Transaction> monthly) {
        Map<String, Double> byCategory = new HashMap<>();
        for (Transaction t : monthly) {
            if (t instanceof Expense || t instanceof SubscriptionPayment) {
                byCategory.merge(t.getCategory(), t.getAmount(), Double::sum);
            }
        }
        if (!byCategory.isEmpty()) {
            String topCat = byCategory.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey).orElse("N/A");
            System.out.printf("  🏆 Highest Spending Category: %s ($%.2f)%n",
                    topCat, byCategory.getOrDefault(topCat, 0.0));
        }
    }

    private void printSavingsGoalsSummary() {
        if (savingsGoals.isEmpty()) return;
        System.out.println("  Savings Goals:");
        System.out.println("  " + "─".repeat(58));
        for (SavingsGoal g : savingsGoals) {
            System.out.println("  " + g);
        }
    }
}
