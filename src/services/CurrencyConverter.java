package services;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for currency conversion using fixed exchange rates.
 * Demonstrates: Encapsulation, utility design, HashMap usage
 */
public class CurrencyConverter {

    // All rates relative to USD (1 USD = X currency)
    private static final Map<String, Double> RATES_FROM_USD = new HashMap<>();

    static {
        RATES_FROM_USD.put("USD", 1.00);
        RATES_FROM_USD.put("EUR", 0.92);
        RATES_FROM_USD.put("GBP", 0.79);
        RATES_FROM_USD.put("TND", 3.10);
        RATES_FROM_USD.put("JPY", 149.50);
        RATES_FROM_USD.put("CAD", 1.36);
    }

    private static final Map<String, String> CURRENCY_SYMBOLS = new HashMap<>();
    static {
        CURRENCY_SYMBOLS.put("USD", "$");
        CURRENCY_SYMBOLS.put("EUR", "€");
        CURRENCY_SYMBOLS.put("GBP", "£");
        CURRENCY_SYMBOLS.put("TND", "DT");
        CURRENCY_SYMBOLS.put("JPY", "¥");
        CURRENCY_SYMBOLS.put("CAD", "C$");
    }

    /**
     * Converts an amount from one currency to another.
     * @param amount the amount to convert
     * @param from   source currency code (e.g. "USD")
     * @param to     target currency code (e.g. "EUR")
     * @return converted amount
     */
    public double convertCurrency(double amount, String from, String to) {
        String fromUpper = from.toUpperCase();
        String toUpper   = to.toUpperCase();

        if (!RATES_FROM_USD.containsKey(fromUpper))
            throw new IllegalArgumentException("Unsupported currency: " + from);
        if (!RATES_FROM_USD.containsKey(toUpper))
            throw new IllegalArgumentException("Unsupported currency: " + to);

        // Convert from source → USD → target
        double inUSD   = amount / RATES_FROM_USD.get(fromUpper);
        return inUSD * RATES_FROM_USD.get(toUpper);
    }

    /** Prints a formatted conversion result. */
    public void printConversion(double amount, String from, String to) {
        double result = convertCurrency(amount, from, to);
        String fromSym = CURRENCY_SYMBOLS.getOrDefault(from.toUpperCase(), from);
        String toSym   = CURRENCY_SYMBOLS.getOrDefault(to.toUpperCase(), to);
        System.out.printf("   %s%.2f %s  →  %s%.2f %s%n",
                fromSym, amount, from.toUpperCase(),
                toSym,   result, to.toUpperCase());
    }

    /** Prints all supported currencies and their rates vs USD. */
    public void printSupportedCurrencies() {
        System.out.println("\n  Supported Currencies (rate vs 1 USD):");
        System.out.println("  " + "─".repeat(35));
        RATES_FROM_USD.forEach((code, rate) -> {
            String sym = CURRENCY_SYMBOLS.getOrDefault(code, "");
            System.out.printf("  %-5s %-4s  1 USD = %s%.4f%n", code, sym, sym, rate);
        });
    }

    public boolean isSupportedCurrency(String code) {
        return RATES_FROM_USD.containsKey(code.toUpperCase());
    }
}
