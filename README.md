# 💳 Smart Wallet & Expense Management System
### A Complete Object-Oriented Java Project

---

## 📁 Project Structure

```
SmartWallet/
│
├── src/
│   ├── Main.java                          ← Entry point, console UI
│   │
│   ├── models/
│   │   ├── Transaction.java               ← Abstract base class
│   │   ├── Income.java                    ← Subclass: income transactions
│   │   ├── Expense.java                   ← Subclass: expense transactions
│   │   ├── SubscriptionPayment.java       ← Subclass: recurring payments
│   │   └── SavingsGoal.java               ← Savings tracker model
│   │
│   ├── interfaces/
│   │   └── Reportable.java                ← Interface for report generation
│   │
│   ├── services/
│   │   ├── WalletManager.java             ← Core orchestration service
│   │   ├── BudgetManager.java             ← Per-category budget tracking
│   │   ├── FraudDetector.java             ← Fraud detection simulation
│   │   ├── ReportService.java             ← Implements Reportable interface
│   │   └── CurrencyConverter.java         ← Currency conversion utility
│   │
│   └── utils/
│       └── InputValidator.java            ← Safe console input reading
│
├── run.sh                                 ← Compile & run script (Linux/Mac)
└── README.md                              ← This file
```

---

## 🔷 UML Class Diagram

```
                    ┌─────────────────────────────────────────┐
                    │          <<abstract>>                   │
                    │           Transaction                   │
                    ├─────────────────────────────────────────┤
                    │ - transactionId: String                 │
                    │ - amount: double                        │
                    │ - date: LocalDate                       │
                    │ - category: String                      │
                    │ - description: String                   │
                    ├─────────────────────────────────────────┤
                    │ + processTransaction(): void  {abstract}│
                    │ + getBalanceImpact(): double  {abstract}│
                    │ + getters/setters                       │
                    │ + toString(): String                    │
                    └──────────────┬──────────────────────────┘
                                   │  extends (Inheritance)
               ┌───────────────────┼───────────────────┐
               ▼                   ▼                   ▼
   ┌───────────────────┐ ┌──────────────────┐ ┌───────────────────────┐
   │      Income       │ │     Expense      │ │  SubscriptionPayment  │
   ├───────────────────┤ ├──────────────────┤ ├───────────────────────┤
   │ - incomeType      │ │ - expenseCategory│ │ - serviceName         │
   │ - source          │ │ - isEssential    │ │ - billingDayOfMonth   │
   ├───────────────────┤ │ - paymentMethod  │ │ - isActive            │
   │ +processTransaction│ ├──────────────────┤ │ - nextPaymentDate     │
   │ +getBalanceImpact │ │+processTransaction│ ├───────────────────────┤
   │ +estimateAnnual.. │ │+getBalanceImpact │ │ +processTransaction() │
   └───────────────────┘ │+getOptimization.│ │ +getBalanceImpact()   │
                          └──────────────────┘ │ +getAnnualCost()      │
                                               │ +cancelSubscription() │
                                               └───────────────────────┘

   ┌──────────────────────────────────┐
   │        <<interface>>             │
   │          Reportable              │
   ├──────────────────────────────────┤
   │ + generateMonthlyReport(): void  │
   │ + generateAnnualReport(): void   │
   │ + printDivider(): void {default} │
   │ + printTitle(): void   {default} │
   └────────────────┬─────────────────┘
                    │ implements
                    ▼
   ┌──────────────────────────────────┐
   │         ReportService            │
   ├──────────────────────────────────┤
   │ - transactions: List<Transaction>│
   │ - savingsGoals: List<SavingsGoal>│
   ├──────────────────────────────────┤
   │ + generateMonthlyReport()        │
   │ + generateAnnualReport()         │
   └──────────────────────────────────┘

   ┌──────────────────────────────────────────────────────────────────┐
   │                         WalletManager                            │
   ├──────────────────────────────────────────────────────────────────┤
   │ - transactions: ArrayList<Transaction>   ← stores all records    │
   │ - activityLog:  LinkedList<String>       ← audit trail           │
   │ - expenseCategories: HashSet<String>     ← unique categories     │
   │ - savingsGoals: ArrayList<SavingsGoal>                           │
   │ - budgetManager: BudgetManager                                   │
   │ - fraudDetector: FraudDetector                                   │
   │ - currentBalance: double                                         │
   ├──────────────────────────────────────────────────────────────────┤
   │ + addIncome()  + addExpense()  + addSubscription()               │
   │ + deleteTransaction()  + contributeToGoal()                      │
   │ + listAllTransactions()  + listActivityLog()                     │
   └──────────────────────────────────────────────────────────────────┘

   ┌──────────────────────┐   ┌──────────────────────┐   ┌──────────────────────┐
   │    BudgetManager     │   │    FraudDetector      │   │  CurrencyConverter   │
   ├──────────────────────┤   ├──────────────────────┤   ├──────────────────────┤
   │ budgetLimits: HashMap│   │ repeatTracker: HashMap│   │ RATES_FROM_USD: Map  │
   │ spentAmounts: HashMap│   │ dailySpending: HashMap│   ├──────────────────────┤
   ├──────────────────────┤   │ fraudLog: LinkedList  │   │ +convertCurrency()   │
   │ +setBudgetLimit()    │   ├──────────────────────┤   │ +printConversion()   │
   │ +recordSpending()    │   │ +analyze()            │   └──────────────────────┘
   │ +displayStatus()     │   │ +runFullScan()        │
   └──────────────────────┘   └──────────────────────┘
```

---

## 🧠 OOP Concepts Demonstrated

### 1. Abstraction
**Where:** `Transaction.java` (abstract class)

`Transaction` is abstract — you can never instantiate it directly. It defines the *blueprint* that all transaction types must follow, while hiding implementation details from the outside world.

```java
abstract class Transaction {
    public abstract void processTransaction();  // must be implemented by subclasses
    public abstract double getBalanceImpact();  // each type calculates differently
}
```

### 2. Inheritance
**Where:** `Income`, `Expense`, `SubscriptionPayment` all `extends Transaction`

Each subclass inherits the shared attributes (`transactionId`, `amount`, `date`, etc.) and adds its own specialization:
- `Income` adds `incomeType`, `source`, `estimateAnnualIncome()`
- `Expense` adds `expenseCategory`, `isEssential`, `getOptimizationAdvice()`
- `SubscriptionPayment` adds `serviceName`, `nextPaymentDate`, `getAnnualCost()`

### 3. Polymorphism
**Where:** `processTransaction()` and `getBalanceImpact()` called via `Transaction` reference

```java
// In WalletManager and ReportService:
for (Transaction t : transactions) {
    t.processTransaction();         // calls Income / Expense / Subscription version
    double impact = t.getBalanceImpact(); // +amount for income, -amount for expense
}
```
The same method call produces different behavior depending on the actual object type — the essence of polymorphism.

### 4. Encapsulation
**Where:** Every class in the project

All fields are `private`. Access is controlled via `public` getters/setters with validation:
```java
public void setAmount(double amount) {
    if (amount < 0)
        throw new IllegalArgumentException("Amount cannot be negative");
    this.amount = amount;
}
```

### 5. Interface Implementation
**Where:** `Reportable.java` → implemented by `ReportService.java`

`Reportable` defines the contract. `ReportService` fulfills it. Any other class could also implement `Reportable` (e.g. a future `TaxService`), demonstrating open/closed design.

### 6. Collections Framework

| Collection | Field | Purpose |
|---|---|---|
| `ArrayList<Transaction>` | `WalletManager.transactions` | Dynamic storage of all transactions |
| `LinkedList<String>` | `WalletManager.activityLog` | Ordered audit log; efficient add/iterate |
| `HashSet<String>` | `WalletManager.expenseCategories` | Unique categories — no duplicates enforced |
| `HashMap<String, Double>` | `BudgetManager.budgetLimits` | Fast category→limit lookup |
| `HashMap<String, Double>` | `CurrencyConverter.RATES_FROM_USD` | Constant-time currency lookup |

### 7. Exception Handling
- `IllegalArgumentException` thrown in setters for invalid values
- `try/catch` blocks in `InputValidator` for `NumberFormatException`
- `try/catch` in `Main.menuCurrencyConverter()` for unsupported currencies

---

## ▶️ How to Compile & Run

### Linux / Mac
```bash
chmod +x run.sh
./run.sh
```

### Manual (any OS with JDK 17+)
```bash
mkdir -p out
javac --release 17 -d out \
  src/interfaces/Reportable.java \
  src/models/Transaction.java \
  src/models/Income.java \
  src/models/Expense.java \
  src/models/SubscriptionPayment.java \
  src/models/SavingsGoal.java \
  src/services/CurrencyConverter.java \
  src/services/BudgetManager.java \
  src/services/FraudDetector.java \
  src/services/ReportService.java \
  src/services/WalletManager.java \
  src/utils/InputValidator.java \
  src/Main.java

java -cp out Main
```

---

## 🖥️ Sample Console Interaction

```
  ╔══════════════════════════════════════════════════════════╗
  ║       💳  SMART WALLET & EXPENSE MANAGEMENT SYSTEM  💳   ║
  ║                  OOP Java Project — v1.0                 ║
  ╚══════════════════════════════════════════════════════════╝

  Enter your initial wallet balance ($): 5000
  ✅ Wallet created with balance: $5000.00

  ┌──────────────────────────────────────────┐
  │            MAIN MENU                     │
  ├──────────────────────────────────────────┤
  │  1. 💰 Add Income                        │
  │  2. 💸 Add Expense                       │
  │  3. 🔄 Subscription Management           │
  │  4. 💳 View Wallet Balance               │
  │  5. 📊 Generate Reports                  │
  │  6. 🎯 Set Budget Limits                 │
  │  7. 🏦 Manage Savings Goals              │
  │  8. 💱 Currency Converter                │
  │  9. 📋 Transaction History               │
  │ 10. 🔍 Run Fraud Detection               │
  │  0. 🚪 Exit                              │
  └──────────────────────────────────────────┘
  → Your choice: 1

  ══════ ADD INCOME ══════

  Amount ($): 3000
  Description: Monthly Salary
  Source: Tech Corp
  Income Types:
  1. SALARY  2. FREELANCE  3. GIFT  4. INVESTMENT  5. OTHER
  Select type (1-5): 1
  ✅ Income processed: +$3000.00 from Tech Corp (SALARY)
  💳 New Balance: $8000.00

  → Your choice: 6

  ══════ SET BUDGET LIMITS ══════
  1. Set Budget Limit
  2. View Budget Status
  → 1
  Enter category: FOOD
  Monthly limit ($): 400
  ✅ Budget set: FOOD → $400.00/month

  → Your choice: 2

  ══════ ADD EXPENSE ══════
  Amount ($): 85
  Description: Weekly groceries
  Category: 1 (FOOD)
  Is this essential? y
  Payment: 2 (Card)
  💸 Expense processed: -$85.00 | FOOD | Essential | via Card
  ✔  Expense within acceptable range.
  ✅ Transaction passed fraud checks.
  💳 New Balance: $7915.00

  → Your choice: 3

  ══════ SUBSCRIPTION MANAGEMENT ══════
  1. Add Subscription
  Service: Netflix  Cost: $15.99/month  Billing day: 15
  🔄 Subscription processed: -$15.99/month for Netflix | Next billing: 15/06/2026
  💳 New Balance: $7899.01

  → Your choice: 5

  ══════ GENERATE REPORTS ══════
  1. Monthly Report
  ════════════════ MONTHLY REPORT — MAY 2026 ════════════
  💰 Total Income:                    $  3000.00
  💸 Total Expenses:                  $    85.00
  🔄 Subscription Costs:              $    15.99
  📊 Net Balance Change:              $  2899.01
  🏆 Highest Spending Category: Subscription ($15.99)
  ════════════════════════════════════════════════════════

  → Your choice: 8

  ══════ CURRENCY CONVERTER ══════
  Supported Currencies:
  USD $    1 USD = $1.0000
  EUR €    1 USD = €0.9200
  GBP £    1 USD = £0.7900
  TND DT   1 USD = DT3.1000

  Amount: 500
  From: USD
  To: TND
  💱 $500.00 USD  →  DT1550.00 TND

  → Your choice: 10

  ══════ FRAUD DETECTION ══════
  🔍 Running full fraud scan on 3 transactions...
  Checking [INC-001] $3000.00 ... ✅ Transaction passed fraud checks.
  Checking [EXP-002] $85.00  ... ✅ Transaction passed fraud checks.
  Checking [SUB-003] $15.99  ... ✅ Transaction passed fraud checks.
  Scan complete. 0 alert(s) generated.
```

---

## 🚀 Future Improvements

| Enhancement | Technology |
|---|---|
| Persistent data storage | SQLite / MySQL via JDBC |
| Graphical User Interface | JavaFX or Swing |
| User authentication | BCrypt password hashing |
| Export reports | Apache POI (Excel), iText (PDF) |
| Charts & analytics | JFreeChart |
| REST API backend | Spring Boot |
| Mobile app | Android (Kotlin/Java) |
| Cloud sync | Firebase / AWS |

---

*Smart Wallet — OOP Java Project | Built with ❤️ for university demonstration*
