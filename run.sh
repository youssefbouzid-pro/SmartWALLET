#!/bin/bash
echo "Compiling Smart Wallet..."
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
echo "Compilation successful! Running..."
java -cp out Main
