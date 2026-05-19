package services;

import models.Transaction;
import java.util.LinkedList;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDate;

/**
 * Simulates fraud detection on transactions.
 * Demonstrates: Service layer design, algorithm logic, LinkedList usage
 */
public class FraudDetector {

    private static final double LARGE_TRANSACTION_THRESHOLD = 2000.0; // $2000
    private static final int    REPEAT_COUNT_THRESHOLD      = 3;       // same amount 3× in a day
    private static final double DAILY_SPENDING_LIMIT        = 5000.0;  // $5000/day

    // tracks (date + amount) occurrences to spot repeats
    private final Map<String, Integer> repeatTracker = new HashMap<>();
    // daily spending per date
    private final Map<LocalDate, Double> dailySpending = new HashMap<>();

    private final LinkedList<String> fraudLog = new LinkedList<>();

    /**
     * Analyzes a transaction for suspicious activity.
     * @return true if fraud was detected
     */
    public boolean analyze(Transaction t) {
        boolean fraudDetected = false;

        // ── Check 1: Unusually large transaction ─────────────────────────────
        if (t.getAmount() >= LARGE_TRANSACTION_THRESHOLD) {
            String alert = String.format(
                    "🚨 FRAUD ALERT: Large transaction detected! ID=%s, Amount=$%.2f",
                    t.getTransactionId(), t.getAmount());
            System.out.println("  " + alert);
            fraudLog.add("[" + LocalDate.now() + "] " + alert);
            fraudDetected = true;
        }

        // ── Check 2: Repeated identical amounts on same day ──────────────────
        String repeatKey = t.getDate() + "_" + t.getAmount();
        int count = repeatTracker.getOrDefault(repeatKey, 0) + 1;
        repeatTracker.put(repeatKey, count);

        if (count >= REPEAT_COUNT_THRESHOLD) {
            String alert = String.format(
                    "🚨 FRAUD ALERT: Repeated transaction! Amount=$%.2f appeared %d times on %s",
                    t.getAmount(), count, t.getDate());
            System.out.println("  " + alert);
            fraudLog.add("[" + LocalDate.now() + "] " + alert);
            fraudDetected = true;
        }

        // ── Check 3: Excessive daily spending ───────────────────────────────
        if (t.getBalanceImpact() < 0) { // only for outgoing
            double total = dailySpending.getOrDefault(t.getDate(), 0.0)
                           + t.getAmount();
            dailySpending.put(t.getDate(), total);

            if (total >= DAILY_SPENDING_LIMIT) {
                String alert = String.format(
                        "🚨 FRAUD ALERT: Excessive daily spending! Date=%s, Total=$%.2f",
                        t.getDate(), total);
                System.out.println("  " + alert);
                fraudLog.add("[" + LocalDate.now() + "] " + alert);
                fraudDetected = true;
            }
        }

        if (!fraudDetected) {
            System.out.println("  ✅ Transaction passed fraud checks.");
        }

        return fraudDetected;
    }

    /** Runs fraud detection across all provided transactions. */
    public void runFullScan(java.util.List<Transaction> transactions) {
        System.out.println("\n  🔍 Running full fraud scan on " +
                           transactions.size() + " transactions...");
        System.out.println("  " + "─".repeat(55));
        int alerts = 0;
        for (Transaction t : transactions) {
            System.out.printf("  Checking [%s] $%.2f ... ",
                    t.getTransactionId(), t.getAmount());
            if (analyze(t)) alerts++;
        }
        System.out.println("  " + "─".repeat(55));
        System.out.printf("  Scan complete. %d alert(s) generated.%n", alerts);
    }

    public void printFraudLog() {
        System.out.println("\n  ─── Fraud Event Log ─────────────────────────────────");
        if (fraudLog.isEmpty()) {
            System.out.println("  No fraud events recorded.");
        } else {
            fraudLog.forEach(entry -> System.out.println("  " + entry));
        }
    }

    public LinkedList<String> getFraudLog() { return fraudLog; }
}
