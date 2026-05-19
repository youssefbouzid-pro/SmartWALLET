package models;

import java.time.LocalDate;

/**
 * Represents a recurring subscription payment (Netflix, Spotify, Gym, etc.).
 * Demonstrates: Inheritance, Polymorphism, Encapsulation
 */
public class SubscriptionPayment extends Transaction {

    private String    serviceName;      // e.g. "Netflix", "Spotify"
    private int       billingDayOfMonth;// 1-28: day each month payment is due
    private boolean   isActive;
    private LocalDate nextPaymentDate;

    // ─── Constructor ───────────────────────────────────────────────────────────
    public SubscriptionPayment(String transactionId, double amount, LocalDate date,
                               String serviceName, int billingDayOfMonth) {
        super(transactionId, amount, date, "Subscription",
              "Monthly subscription: " + serviceName);
        this.serviceName       = serviceName;
        this.billingDayOfMonth = Math.max(1, Math.min(28, billingDayOfMonth));
        this.isActive          = true;
        this.nextPaymentDate   = calculateNextPaymentDate(date);
    }

    // ─── Overrides ─────────────────────────────────────────────────────────────
    /**
     * Processes the recurring subscription payment.
     */
    @Override
    public void processTransaction() {
        if (isActive) {
            System.out.printf("  🔄 Subscription processed: -$%.2f/month for %s" +
                              " | Next billing: %s%n",
                    getAmount(), serviceName,
                    nextPaymentDate.format(DATE_FORMAT));
            nextPaymentDate = calculateNextPaymentDate(nextPaymentDate);
        } else {
            System.out.printf("  ⏸  Subscription PAUSED: %s%n", serviceName);
        }
    }

    @Override
    public double getBalanceImpact() {
        return isActive ? -getAmount() : 0.0;
    }

    // ─── Unique Behavior ───────────────────────────────────────────────────────
    /** Calculates the annual cost of this subscription. */
    public double getAnnualCost() {
        return isActive ? getAmount() * 12 : 0;
    }

    /** Calculates the next billing date relative to a given date. */
    private LocalDate calculateNextPaymentDate(LocalDate from) {
        LocalDate next = from.withDayOfMonth(billingDayOfMonth);
        if (!next.isAfter(from)) next = next.plusMonths(1);
        return next;
    }

    public void  cancelSubscription() { this.isActive = false; }
    public void  resumeSubscription() { this.isActive = true;  }

    // ─── Getters & Setters ─────────────────────────────────────────────────────
    public String    getServiceName()        { return serviceName; }
    public int       getBillingDayOfMonth()  { return billingDayOfMonth; }
    public boolean   isActive()              { return isActive; }
    public LocalDate getNextPaymentDate()    { return nextPaymentDate; }
    public void      setServiceName(String n){ this.serviceName = n; }

    // ─── toString ──────────────────────────────────────────────────────────────
    @Override
    public String toString() {
        return super.toString() +
               String.format(" | Service: %-12s | Status: %-8s | Next: %s",
                       serviceName,
                       isActive ? "ACTIVE" : "PAUSED",
                       nextPaymentDate.format(DATE_FORMAT));
    }
}
