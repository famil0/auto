package hu.famil.auto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Utility methods for formatting and parsing {@link LocalDateTime} values using the pattern {@code yyyy-MM-dd HH:mm}. */
class DateTimeUtil {
    static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Formats a {@link LocalDateTime} as a string.
     *
     * @param dt the value to format, or {@code null}
     * @return the formatted string, or an empty string if {@code dt} is {@code null}
     */
    static String format(LocalDateTime dt) {
        return dt == null ? "" : dt.format(FMT);
    }

    /**
     * Parses a date/time string in {@code yyyy-MM-dd HH:mm} format.
     *
     * @param s the string to parse
     * @return the parsed {@link LocalDateTime}, or {@code null} if the input is blank or malformed
     */
    static LocalDateTime parse(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDateTime.parse(s.trim(), FMT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Validates that a string can be parsed as a date/time.
     *
     * @param s         the string to validate
     * @param fieldName the display name used in the error message
     * @return an error message describing the problem, or an empty string if the input is valid
     */
    static String validate(String s, String fieldName) {
        if (s == null || s.isBlank()) return fieldName + " is required (yyyy-MM-dd HH:mm).";
        if (parse(s) == null) return fieldName + ": invalid format, use yyyy-MM-dd HH:mm.";
        return "";
    }
}
