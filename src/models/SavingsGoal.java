package models;

/**
 * Represents a savings goal (e.g. "Buy Laptop", target $2000).
 * Demonstrates: Encapsulation, clean model design
 */
public class SavingsGoal {

    private String goalId;
    private String name;
    private double targetAmount;
    private double savedAmount;
    private boolean achieved;

    // ─── Constructor ───────────────────────────────────────────────────────────
    public SavingsGoal(String goalId, String name, double targetAmount) {
        if (targetAmount <= 0)
            throw new IllegalArgumentException("Target amount must be positive.");
        this.goalId        = goalId;
        this.name          = name;
        this.targetAmount  = targetAmount;
        this.savedAmount   = 0.0;
        this.achieved      = false;
    }

    // ─── Business Logic ────────────────────────────────────────────────────────
    public void addSavings(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Savings amount must be positive.");
        this.savedAmount += amount;
        if (this.savedAmount >= this.targetAmount) {
            this.savedAmount = this.targetAmount;
            this.achieved    = true;
            System.out.println("  🏆 Goal ACHIEVED: " + name + "! Congratulations!");
        }
    }

    public double getRemainingAmount() {
        return Math.max(0, targetAmount - savedAmount);
    }

    public double getProgressPercentage() {
        return (savedAmount / targetAmount) * 100.0;
    }

    public String getProgressBar() {
        int filled = (int) (getProgressPercentage() / 5);  // 20 blocks = 100%
        int empty  = 20 - filled;
        return "[" + "█".repeat(filled) + "░".repeat(empty) + "]";
    }

    // ─── Getters ───────────────────────────────────────────────────────────────
    public String  getGoalId()        { return goalId; }
    public String  getName()          { return name; }
    public double  getTargetAmount()  { return targetAmount; }
    public double  getSavedAmount()   { return savedAmount; }
    public boolean isAchieved()       { return achieved; }

    @Override
    public String toString() {
        return String.format("Goal: %-20s | Target: $%8.2f | Saved: $%8.2f | %s %.1f%%%s",
                name, targetAmount, savedAmount,
                getProgressBar(), getProgressPercentage(),
                achieved ? " ✅ ACHIEVED!" : "");
    }
}
