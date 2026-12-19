package utils;

import java.util.List;

/**
 * Small helpers for ordinary input validation.
 * They return true/false or fill an error list. No exceptions are used here,
 * because bad user input is a normal situation, not an exceptional one.
 */
public final class Validator {

    private Validator() {
    }

    public static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    /** Trims the text. A null value becomes an empty string. */
    public static String clean(String text) {
        return text == null ? "" : text.trim();
    }

    public static boolean inRange(double value, double min, double max) {
        return !Double.isNaN(value) && value >= min && value <= max;
    }

    /** Adds an error message when the text is blank or longer than maxLength. */
    public static void checkText(String text, String fieldName, int maxLength, List<String> errors) {
        if (isBlank(text)) {
            errors.add(fieldName + " is required.");
        } else if (text.trim().length() > maxLength) {
            errors.add(fieldName + " must be at most " + maxLength + " characters.");
        }
    }

    /** Same as checkText but an empty value is allowed. */
    public static void checkOptionalText(String text, String fieldName, int maxLength, List<String> errors) {
        if (!isBlank(text) && text.trim().length() > maxLength) {
            errors.add(fieldName + " must be at most " + maxLength + " characters.");
        }
    }

    public static void checkRange(double value, String fieldName, double min, double max, List<String> errors) {
        if (!inRange(value, min, max)) {
            errors.add(fieldName + " must be between " + trim(min) + " and " + trim(max) + ".");
        }
    }

    private static String trim(double d) {
        return d == Math.floor(d) ? String.valueOf((long) d) : String.valueOf(d);
    }
}
