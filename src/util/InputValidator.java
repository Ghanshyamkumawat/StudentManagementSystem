package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Centralized input validation utilities.
 * Demonstrates: static utility methods, regex, defensive programming.
 */
public class InputValidator {

    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final String PHONE_REGEX = "^[6-9]\\d{9}$";  // Indian 10-digit mobile
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public static boolean isValidEmail(String email) {
        return email != null && email.matches(EMAIL_REGEX);
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches(PHONE_REGEX);
    }

    public static boolean isValidRollNumber(String roll) {
        return roll != null && !roll.trim().isEmpty() && roll.length() <= 20;
    }

    public static LocalDate parseDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr.trim(), DATE_FMT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Prompts until valid integer is entered in range [min, max]. */
    public static int readInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(sc.nextLine().trim());
                if (val >= min && val <= max) return val;
                System.out.printf("  Enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  Invalid input. Enter a number.");
            }
        }
    }

    /** Prompts until non-empty string is entered. */
    public static String readRequiredString(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String val = sc.nextLine().trim();
            if (!val.isEmpty()) return val;
            System.out.println("  This field is required.");
        }
    }

    /** Reads optional string (can be blank). */
    public static String readOptionalString(Scanner sc, String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    /** Prompts until valid email is entered. */
    public static String readEmail(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String val = sc.nextLine().trim();
            if (isValidEmail(val)) return val;
            System.out.println("  Invalid email format.");
        }
    }

    /** Reads a date in dd-MM-yyyy format. */
    public static LocalDate readDate(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt + " (dd-MM-yyyy): ");
            LocalDate d = parseDate(sc.nextLine().trim());
            if (d != null) return d;
            System.out.println("  Invalid date. Use dd-MM-yyyy.");
        }
    }
}
