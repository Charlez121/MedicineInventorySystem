package medsys.ui;

import medsys.util.TextUtil;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * All keyboard input and common screen output.
 * Every read method keeps asking until the user types a valid value,
 * so the program never crashes because of a typo.
 */
public final class ConsoleIO {

    public static final int WIDTH = 100;

    private static final Scanner INPUT = new Scanner(System.in);

    private ConsoleIO() {
    }

    // ==================================================================
    // Input
    // ==================================================================

    public static String readLine(String prompt) {
        System.out.print(prompt);
        if (!INPUT.hasNextLine()) {          // input was closed (e.g. Ctrl+D / end of a test script)
            System.out.println();
            System.out.println("No more input. Goodbye!");
            System.exit(0);
        }
        return INPUT.nextLine().trim();
    }

    public static String readRequired(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            error("This field is required.");
        }
    }

    /** Shows the current value; pressing ENTER keeps it. */
    public static String readOrKeep(String label, String current) {
        String value = readLine(label + " [" + current + "]: ");
        return value.isEmpty() ? current : value;
    }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            String value = readLine(prompt);
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) {
                    return number;
                }
                error("Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                error("'" + value + "' is not a valid whole number.");
            }
        }
    }

    public static int readIntOrKeep(String label, int min, int max, int current) {
        while (true) {
            String value = readLine(label + " [" + current + "]: ");
            if (value.isEmpty()) {
                return current;
            }
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) {
                    return number;
                }
                error("Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                error("'" + value + "' is not a valid whole number.");
            }
        }
    }

    public static double readDouble(String prompt, double min) {
        while (true) {
            String value = readLine(prompt);
            try {
                double number = Double.parseDouble(value);
                if (number >= min) {
                    return number;
                }
                error("The value must be at least " + min + ".");
            } catch (NumberFormatException e) {
                error("'" + value + "' is not a valid number.");
            }
        }
    }

    public static double readDoubleOrKeep(String label, double min, double current) {
        while (true) {
            String value = readLine(label + " [" + TextUtil.number(current) + "]: ");
            if (value.isEmpty()) {
                return current;
            }
            try {
                double number = Double.parseDouble(value);
                if (number >= min) {
                    return number;
                }
                error("The value must be at least " + min + ".");
            } catch (NumberFormatException e) {
                error("'" + value + "' is not a valid number.");
            }
        }
    }

    /** Reads a date written as YYYY-MM-DD. */
    public static LocalDate readDate(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException e) {
                error("Invalid date. Use the format YYYY-MM-DD, for example 2027-06-30.");
            }
        }
    }

    /** Like readDate(), but pressing ENTER returns the given default date. */
    public static LocalDate readDateOrDefault(String prompt, LocalDate defaultDate) {
        while (true) {
            String value = readLine(prompt);
            if (value.isEmpty()) {
                return defaultDate;
            }
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException e) {
                error("Invalid date. Use the format YYYY-MM-DD, for example 2027-06-30.");
            }
        }
    }

    public static boolean confirm(String question) {
        while (true) {
            String value = readLine(question + " (Y/N): ").toUpperCase();
            if (value.equals("Y") || value.equals("YES")) {
                return true;
            }
            if (value.equals("N") || value.equals("NO")) {
                return false;
            }
            error("Please answer Y or N.");
        }
    }

    public static boolean confirmOrKeep(String question, boolean current) {
        while (true) {
            String value = readLine(question + " (Y/N) [" + (current ? "Y" : "N") + "]: ").toUpperCase();
            if (value.isEmpty()) {
                return current;
            }
            if (value.equals("Y") || value.equals("YES")) {
                return true;
            }
            if (value.equals("N") || value.equals("NO")) {
                return false;
            }
            error("Please answer Y or N.");
        }
    }

    /**
     * GENERIC METHOD: shows a numbered list of ANY type of option and returns
     * the one picked. Works for enums (Category.values()) and String arrays alike.
     */
    public static <T> T choose(String prompt, T[] options) {
        for (int i = 0; i < options.length; i++) {
            System.out.printf("   [%d] %s%n", i + 1, options[i]);
        }
        int pick = readInt(prompt, 1, options.length);
        return options[pick - 1];
    }

    public static void pause() {
        readLine(System.lineSeparator() + "Press ENTER to continue...");
    }

    // ==================================================================
    // Output
    // ==================================================================

    public static void title(String text) {
        System.out.println();
        line('=');
        System.out.println(TextUtil.center(text, WIDTH));
        line('=');
    }

    public static void subtitle(String text) {
        System.out.println();
        System.out.println("--- " + text + " ---");
    }

    public static void line(char c) {
        System.out.println(TextUtil.repeat(c, WIDTH));
    }

    /** Prints a "Label : value" line, used on detail screens. */
    public static void field(String label, Object value) {
        System.out.printf("  %-18s: %s%n", label, value);
    }

    public static void info(String message) {
        System.out.println("  " + message);
    }

    public static void success(String message) {
        System.out.println("[SUCCESS] " + message);
    }

    public static void warning(String message) {
        System.out.println("[WARNING] " + message);
    }

    public static void error(String message) {
        System.out.println("[ERROR] " + message);
    }
}
