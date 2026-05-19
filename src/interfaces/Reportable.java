package interfaces;

/**
 * Interface defining reporting capabilities for any financial service.
 * Demonstrates: Interface, Abstraction, Polymorphism (via implementation)
 */
public interface Reportable {

    /** Generates a formatted report for the current or specified month. */
    void generateMonthlyReport();

    /** Generates a formatted annual summary report. */
    void generateAnnualReport();

    /** Utility method: prints a decorative section divider. */
    default void printDivider(char symbol, int length) {
        System.out.println(String.valueOf(symbol).repeat(length));
    }

    /** Utility method: prints a centered title within a divider. */
    default void printTitle(String title, int width) {
        int padding = Math.max(0, (width - title.length() - 2) / 2);
        System.out.println("═".repeat(padding) + " " + title + " " + "═".repeat(padding));
    }
}
