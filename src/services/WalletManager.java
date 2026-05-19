package services;

import models.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

/**
 * Central wallet management service.
 * Demonstrates: Collections Framework (ArrayList, LinkedList, HashSet),
 *               Encapsulation, Polymorphism via Transaction hierarchy
 */
public class WalletManager {

    // ─── Collections (core OOP requirement) ──────────────────────────────────

    /** ArrayList: stores all transactions dynamically */
    private final ArrayList<Transaction>      transactions    = new ArrayList<>();

    /** LinkedList: maintains an ordered activity/audit log */
    private final LinkedList<String>          activityLog     = new LinkedList<>();

    /** HashSet: stores unique expense categories (no duplicates) */
    private final HashSet<String>             expenseCategories = new HashSet<>();

    /** Savings goals list */
    private final ArrayList<SavingsGoal>      savingsGoals    = new ArrayList<>();

    private final BudgetManager  budgetManager;
    private final FraudDetector  fraudDetector;

    private double currentBalance;
    private int    transactionCounter = 1;
    private int    goalCounter        = 1;

    // ─── Constructor ──────────────────────────────────────────────────────────
    public WalletManager(double initialBalance) {
        this.currentBalance = initialBalance;
        this.budgetManager  = new BudgetManager();
        this.fraudDetector  = new FraudDetector();
        log("Wallet initialized with balance $" + String.format("%.2f", initialBalance));
    }

    // ─── Income Management ────────────────────────────────────────────────────

    public void addIncome(double amount, String description,
                          Income.IncomeType type, String source) {
        String id     = "INC-" + String.format("%03d", transactionCounter++);
        Income income = new Income(id, amount, LocalDate.now(), description, type, source);
        income.processTransaction();

        transactions.add(income);
        currentBalance += income.getBalanceImpact();
        log("Income added: " + id + " | $" + amount + " | " + description);
        System.out.printf("  💳 New Balance: $%.2f%n", currentBalance);
    }

    public boolean deleteTransaction(String transactionId) {
        for (Transaction t : transactions) {
            if (t.getTransactionId().equals(transactionId)) {
                currentBalance -= t.getBalanceImpact(); // reverse impact
                transactions.remove(t);
                log("Transaction deleted: " + transactionId);
                System.out.println("  🗑  Transaction " + transactionId + " deleted.");
                return true;
            }
        }
        System.out.println("   Transaction not found: " + transactionId);
        return false;
    }

    // ─── Expense Management ───────────────────────────────────────────────────

    public void addExpense(double amount, String description,
                           Expense.ExpenseCategory category,
                           boolean isEssential, String paymentMethod) {
        String  id      = "EXP-" + String.format("%03d", transactionCounter++);
        Expense expense = new Expense(id, amount, LocalDate.now(), description,
                                      category, isEssential, paymentMethod);

        // Register category in HashSet (demonstrates no-duplicate enforcement)
        expenseCategories.add(category.name());

        expense.processTransaction();
        System.out.println("  " + expense.getOptimizationAdvice());

        // Budget tracking
        String budgetResult = budgetManager.recordSpending(category.name(), amount);
        if (!budgetResult.equals("OK"))
            log("Budget " + budgetResult + " for category: " + category.name());

        // Fraud check
        boolean fraud = fraudDetector.analyze(expense);
        if (fraud) log("FRAUD ALERT on transaction: " + id);

        transactions.add(expense);
        currentBalance += expense.getBalanceImpact();
        log("Expense added: " + id + " | $" + amount + " | " + category);
        System.out.printf("  💳 New Balance: $%.2f%n", currentBalance);
    }

    // ─── Subscription Management ──────────────────────────────────────────────

    public void addSubscription(double amount, String serviceName, int billingDay) {
        String id = "SUB-" + String.format("%03d", transactionCounter++);
        SubscriptionPayment sub =
                new SubscriptionPayment(id, amount, LocalDate.now(), serviceName, billingDay);

        expenseCategories.add("Subscription");
        sub.processTransaction();

        transactions.add(sub);
        currentBalance += sub.getBalanceImpact();
        log("Subscription added: " + serviceName + " $" + amount + "/month");
        System.out.printf("  💳 New Balance: $%.2f%n", currentBalance);
    }

    public void cancelSubscription(String transactionId) {
        for (Transaction t : transactions) {
            if (t instanceof SubscriptionPayment sub &&
                t.getTransactionId().equals(transactionId)) {
                sub.cancelSubscription();
                log("Subscription cancelled: " + sub.getServiceName());
                System.out.println("  ⏸  Subscription cancelled: " + sub.getServiceName());
                return;
            }
        }
        System.out.println("   Subscription not found: " + transactionId);
    }

    public void listSubscriptions() {
        System.out.println("\n  Active Subscriptions:");
        System.out.println("  " + "─".repeat(70));
        boolean found = false;
        double monthlyTotal = 0;
        for (Transaction t : transactions) {
            if (t instanceof SubscriptionPayment sub) {
                System.out.println("  " + sub);
                if (sub.isActive()) monthlyTotal += sub.getAmount();
                found = true;
            }
        }
        if (!found) System.out.println("  No subscriptions found.");
        else System.out.printf("  Monthly Subscription Total: $%.2f | Annual: $%.2f%n",
                monthlyTotal, monthlyTotal * 12);
    }

    // ─── Savings Goals ────────────────────────────────────────────────────────

    public void addSavingsGoal(String name, double targetAmount) {
        String      id   = "GOAL-" + goalCounter++;
        SavingsGoal goal = new SavingsGoal(id, name, targetAmount);
        savingsGoals.add(goal);
        log("Savings goal created: " + name + " | Target: $" + targetAmount);
        System.out.printf("   Savings goal created: %s | Target: $%.2f%n",
                name, targetAmount);
    }

    public void contributeToGoal(int goalIndex, double amount) {
        if (goalIndex < 0 || goalIndex >= savingsGoals.size()) {
            System.out.println("   Invalid goal index.");
            return;
        }
        if (amount > currentBalance) {
            System.out.println("   Insufficient balance for savings contribution.");
            return;
        }
        SavingsGoal goal = savingsGoals.get(goalIndex);
        goal.addSavings(amount);
        currentBalance -= amount;
        log("Savings contribution: $" + amount + " → " + goal.getName());
        System.out.printf("   Contributed $%.2f to '%s'. Balance: $%.2f%n",
                amount, goal.getName(), currentBalance);
    }

    public void listSavingsGoals() {
        System.out.println("\n  Savings Goals:");
        System.out.println("  " + "─".repeat(70));
        if (savingsGoals.isEmpty()) {
            System.out.println("  No savings goals set.");
            return;
        }
        for (int i = 0; i < savingsGoals.size(); i++) {
            System.out.printf("  [%d] %s%n", i, savingsGoals.get(i));
        }
    }

    // ─── Transaction History ──────────────────────────────────────────────────

    public void listAllTransactions() {
        System.out.println("\n  " + "═".repeat(80));
        System.out.printf("  %-10s %-13s %-16s %-9s %-14s%n",
                "ID", "Type", "Category", "Amount", "Date");
        System.out.println("  " + "─".repeat(80));
        if (transactions.isEmpty()) {
            System.out.println("  No transactions recorded.");
        } else {
            for (Transaction t : transactions) {
                System.out.printf("  %-10s %-13s %-16s $%8.2f  %s%n",
                        t.getTransactionId(),
                        t.getClass().getSimpleName(),
                        t.getCategory(),
                        t.getAmount(),
                        t.getDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
        }
        System.out.println("  " + "═".repeat(80));
        System.out.printf("  Current Wallet Balance: $%.2f%n", currentBalance);
    }

    public void listActivityLog() {
        System.out.println("\n  ─── Activity Log ────────────────────────────────────────");
        if (activityLog.isEmpty()) {
            System.out.println("  Log is empty.");
        } else {
            // Traverse LinkedList — shows meaningful use of LinkedList
            for (String entry : activityLog) {
                System.out.println("  • " + entry);
            }
        }
        System.out.println("  " + "─".repeat(58));
    }

    public void listUniqueCategories() {
        System.out.println("\n  Unique Expense Categories (HashSet — no duplicates):");
        System.out.println("  " + expenseCategories);
    }

    // ─── Utility ─────────────────────────────────────────────────────────────

    private void log(String message) {
        activityLog.add("[" + LocalDate.now() + "] " + message);
    }

    // ─── Getters ─────────────────────────────────────────────────────────────
    public double                  getCurrentBalance()   { return currentBalance; }
    public ArrayList<Transaction>  getTransactions()    { return transactions; }
    public LinkedList<String>      getActivityLog()     { return activityLog; }
    public Set<String>             getExpenseCategories(){ return expenseCategories; }
    public List<SavingsGoal>       getSavingsGoals()    { return savingsGoals; }
    public BudgetManager           getBudgetManager()   { return budgetManager; }
    public FraudDetector           getFraudDetector()   { return fraudDetector; }
}
