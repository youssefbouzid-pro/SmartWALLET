package utils;

import java.util.Scanner;

/**
 * Utility class for safe, validated console input.
 * Demonstrates: Utility/helper class design, clean separation of concerns
 */
public class InputValidator {

    private final Scanner scanner;

    public InputValidator(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Reads a non-negative double. Reprompts on invalid input. */
    public double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String line = scanner.nextLine().trim();
                double val  = Double.parseDouble(line);
                if (val <= 0) {
                    System.out.println("  ⚠  Please enter a positive number.");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("  ⚠  Invalid number. Please try again.");
            }
        }
    }

    /** Reads an integer in a given range [min, max]. */
    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val < min || val > max) {
                    System.out.printf("  ⚠  Please enter a number between %d and %d.%n", min, max);
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("  ⚠  Invalid number. Please try again.");
            }
        }
    }

    /** Reads a non-blank string. */
    public String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String val = scanner.nextLine().trim();
            if (!val.isBlank()) return val;
            System.out.println("  ⚠  Input cannot be empty.");
        }
    }

    /** Reads a yes/no confirmation. Returns true for 'y'. */
    public boolean readYesNo(String prompt) {
        System.out.print(prompt + " (y/n): ");
        return scanner.nextLine().trim().equalsIgnoreCase("y");
    }

    /** Reads a menu choice integer. Reprompts silently on bad input. */
    public int readMenuChoice(int min, int max) {
        return readInt("  → Your choice: ", min, max);
    }

    public Scanner getScanner() { return scanner; }
}
