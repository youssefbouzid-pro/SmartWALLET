import models.*;
import services.*;
import utils.InputValidator;

import java.util.Scanner;

/**
 * ╔══════════════════════════════════════════════════════╗
 * ║        SMART WALLET & EXPENSE MANAGEMENT SYSTEM      ║
 * ║              Console Application — Main Entry        ║
 * ╚══════════════════════════════════════════════════════╝
 *
 * Demonstrates: All OOP concepts integrated end-to-end
 */
public class Main {

    static WalletManager    wallet;
    static ReportService    reportService;
    static CurrencyConverter converter;
    static InputValidator   input;

    // ─── Entry Point ──────────────────────────────────────────────────────────
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        input    = new InputValidator(scanner);
        converter = new CurrencyConverter();

        printBanner();

        double initialBalance = input.readPositiveDouble(
                "  Enter your initial wallet balance ($): ");
        wallet = new WalletManager(initialBalance);
        reportService = new ReportService(wallet.getTransactions(),
                                          wallet.getSavingsGoals());

        System.out.printf("%n  ✅ Wallet created with balance: $%.2f%n%n", initialBalance);

        // ── Main Application Loop ────────────────────────────────────────────
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = input.readMenuChoice(0, 10);

            switch (choice) {
                case 1  -> menuAddIncome();
                case 2  -> menuAddExpense();
                case 3  -> menuAddSubscription();
                case 4  -> menuViewBalance();
                case 5  -> menuReports();
                case 6  -> menuBudgetLimits();
                case 7  -> menuSavingsGoals();
                case 8  -> menuCurrencyConverter();
                case 9  -> menuTransactionHistory();
                case 10 -> menuFraudDetection();
                case 0  -> {
                    System.out.println("\n  👋 Thank you for using Smart Wallet. Goodbye!");
                    running = false;
                }
            }
            if (running) pause();
        }
        scanner.close();
    }

    // ─── Menu Handlers ────────────────────────────────────────────────────────

    /** Menu 1: Add Income */
    static void menuAddIncome() {
        printSection("ADD INCOME");
        double amount = input.readPositiveDouble("  Amount ($): ");
        String desc   = input.readString("  Description: ");
        String source = input.readString("  Source (e.g. Company ABC): ");

        System.out.println("  Income Types:");
        System.out.println("  1. SALARY  2. FREELANCE  3. GIFT  4. INVESTMENT  5. OTHER");
        int typeChoice = input.readInt("  Select type (1-5): ", 1, 5);

        Income.IncomeType[] types = Income.IncomeType.values();
        Income.IncomeType   type  = types[typeChoice - 1];

        wallet.addIncome(amount, desc, type, source);
    }

    /** Menu 2: Add Expense */
    static void menuAddExpense() {
        printSection("ADD EXPENSE");
        double amount = input.readPositiveDouble("  Amount ($): ");
        String desc   = input.readString("  Description: ");

        System.out.println("  Categories:");
        System.out.println("  1.FOOD  2.TRANSPORTATION  3.SHOPPING  4.BILLS");
        System.out.println("  5.ENTERTAINMENT  6.HEALTH  7.EDUCATION  8.OTHER");
        int catChoice = input.readInt("  Select category (1-8): ", 1, 8);
        Expense.ExpenseCategory cat = Expense.ExpenseCategory.values()[catChoice - 1];

        boolean isEssential = input.readYesNo("  Is this an essential expense?");

        System.out.println("  Payment: 1.Cash  2.Card  3.Online");
        int pm = input.readInt("  Select (1-3): ", 1, 3);
        String[] pmOptions = {"Cash", "Card", "Online"};

        wallet.addExpense(amount, desc, cat, isEssential, pmOptions[pm - 1]);
    }

    /** Menu 3: Subscription Management */
    static void menuAddSubscription() {
        printSection("SUBSCRIPTION MANAGEMENT");
        System.out.println("  1. Add Subscription");
        System.out.println("  2. Cancel Subscription");
        System.out.println("  3. View All Subscriptions");
        int choice = input.readMenuChoice(1, 3);

        switch (choice) {
            case 1 -> {
                String name   = input.readString("  Service name (e.g. Netflix): ");
                double amount = input.readPositiveDouble("  Monthly cost ($): ");
                int    day    = input.readInt("  Billing day of month (1-28): ", 1, 28);
                wallet.addSubscription(amount, name, day);
            }
            case 2 -> {
                String id = input.readString("  Enter Subscription ID to cancel: ");
                wallet.cancelSubscription(id);
            }
            case 3 -> wallet.listSubscriptions();
        }
    }

    /** Menu 4: View Balance */
    static void menuViewBalance() {
        printSection("WALLET BALANCE");
        System.out.printf("%n  💳 Current Balance: $%.2f%n%n", wallet.getCurrentBalance());
        wallet.listUniqueCategories();
    }

    /** Menu 5: Reports */
    static void menuReports() {
        printSection("FINANCIAL REPORTS");
        System.out.println("  1. Monthly Report");
        System.out.println("  2. Annual Report");
        int choice = input.readMenuChoice(1, 2);
        System.out.println();
        if (choice == 1) reportService.generateMonthlyReport();
        else             reportService.generateAnnualReport();
    }

    /** Menu 6: Budget Limits */
    static void menuBudgetLimits() {
        printSection("BUDGET LIMITS");
        System.out.println("  1. Set Budget Limit");
        System.out.println("  2. View Budget Status");
        int choice = input.readMenuChoice(1, 2);

        if (choice == 1) {
            System.out.println("  Categories: FOOD, TRANSPORTATION, SHOPPING, BILLS,");
            System.out.println("              ENTERTAINMENT, HEALTH, EDUCATION, OTHER");
            String cat   = input.readString("  Enter category: ").toUpperCase();
            double limit = input.readPositiveDouble("  Monthly limit ($): ");
            wallet.getBudgetManager().setBudgetLimit(cat, limit);
        } else {
            wallet.getBudgetManager().displayBudgetStatus();
        }
    }

    /** Menu 7: Savings Goals */
    static void menuSavingsGoals() {
        printSection("SAVINGS GOALS");
        System.out.println("  1. Create New Goal");
        System.out.println("  2. Contribute to Goal");
        System.out.println("  3. View All Goals");
        int choice = input.readMenuChoice(1, 3);

        switch (choice) {
            case 1 -> {
                String name   = input.readString("  Goal name (e.g. Buy Laptop): ");
                double target = input.readPositiveDouble("  Target amount ($): ");
                wallet.addSavingsGoal(name, target);
            }
            case 2 -> {
                wallet.listSavingsGoals();
                if (!wallet.getSavingsGoals().isEmpty()) {
                    int idx    = input.readInt("  Goal index: ", 0,
                                               wallet.getSavingsGoals().size() - 1);
                    double amt = input.readPositiveDouble("  Contribution amount ($): ");
                    wallet.contributeToGoal(idx, amt);
                }
            }
            case 3 -> wallet.listSavingsGoals();
        }
    }

    /** Menu 8: Currency Converter */
    static void menuCurrencyConverter() {
        printSection("CURRENCY CONVERTER");
        converter.printSupportedCurrencies();
        System.out.println();
        double amount = input.readPositiveDouble("  Amount to convert: ");
        String from   = input.readString("  From currency (e.g. USD): ").toUpperCase();
        String to     = input.readString("  To currency   (e.g. EUR): ").toUpperCase();

        try {
            converter.printConversion(amount, from, to);
        } catch (IllegalArgumentException e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    /** Menu 9: Transaction History & Activity Log */
    static void menuTransactionHistory() {
        printSection("TRANSACTION HISTORY");
        System.out.println("  1. All Transactions");
        System.out.println("  2. Activity Log");
        System.out.println("  3. Delete a Transaction");
        int choice = input.readMenuChoice(1, 3);

        switch (choice) {
            case 1 -> wallet.listAllTransactions();
            case 2 -> wallet.listActivityLog();
            case 3 -> {
                wallet.listAllTransactions();
                String id = input.readString("  Enter Transaction ID to delete: ");
                wallet.deleteTransaction(id);
            }
        }
    }

    /** Menu 10: Fraud Detection */
    static void menuFraudDetection() {
        printSection("FRAUD DETECTION");
        System.out.println("  1. Scan All Transactions");
        System.out.println("  2. View Fraud Log");
        int choice = input.readMenuChoice(1, 2);

        if (choice == 1)
            wallet.getFraudDetector().runFullScan(wallet.getTransactions());
        else
            wallet.getFraudDetector().printFraudLog();
    }

    // ─── UI Helpers ───────────────────────────────────────────────────────────

    static void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════════╗");
        System.out.println("  ║                                                          ║");
        System.out.println("  ║         SMART WALLET & EXPENSE MANAGEMENT SYSTEM         ║");
        System.out.println("  ║                  OOP Java Project — v1.0                 ║");
        System.out.println("  ║                                                          ║");
        System.out.println("  ╚══════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    static void printMainMenu() {
        System.out.println();
        System.out.println("  ┌──────────────────────────────────────────┐");
        System.out.println("  │            MAIN MENU                     │");
        System.out.println("  ├──────────────────────────────────────────┤");
        System.out.println("  │  1.  Add Income                        │");
        System.out.println("  │  2.  Add Expense                       │");
        System.out.println("  │  3.  Subscription Management           │");
        System.out.println("  │  4.  View Wallet Balance               │");
        System.out.println("  │  5.  Generate Reports                  │");
        System.out.println("  │  6.  Set Budget Limits                 │");
        System.out.println("  │  7.  Manage Savings Goals              │");
        System.out.println("  │  8.  Currency Converter                │");
        System.out.println("  │  9.  Transaction History               │");
        System.out.println("  │ 10.  Run Fraud Detection               │");
        System.out.println("  │  0.  Exit                              │");
        System.out.println("  └──────────────────────────────────────────┘");
    }

    static void printSection(String title) {
        System.out.println();
        System.out.println("  ══════ " + title + " ══════");
        System.out.println();
    }

    static void pause() {
        System.out.println("\n  [Press ENTER to return to menu...]");
        try { input.getScanner().nextLine(); } catch (Exception ignored) {}
    }
}
