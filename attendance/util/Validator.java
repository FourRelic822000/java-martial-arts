package sdams.attendance.util; // this class belongs to the util package

import java.time.LocalDate; // date without time
import java.time.format.DateTimeParseException; // thrown when text is not a valid date

/** Reusable input validation (all user entries go through here). */
public final class Validator { // final: cannot be extended; only holds static helper methods
    private Validator() { // private constructor (encapsulation): no objects can be created
    } // end of constructor

    // Makes sure a text value is not null or empty, and returns it trimmed
    public static String requireNotBlank(String value, String field) throws ValidationException {
        if (value == null || value.trim().isEmpty()) { // null or only spaces counts as empty
            throw new ValidationException(field + " must not be empty."); // tell the user which field is wrong
        } // end of if
        return value.trim(); // return the cleaned value
    } // end of method

    // Makes sure something was selected (the value is not null); generic so it works for any type
    public static <T> T requireNotNull(T value, String field) throws ValidationException {
        if (value == null) { // nothing selected
            throw new ValidationException(field + " must be selected."); // stop with a clear message
        } // end of if
        return value; // return the same value for convenient chaining
    } // end of method

    /** Returns null when the text is blank (meaning "no date filter"). */
    public static LocalDate parseOptionalDate(String text, String field) throws ValidationException {
        if (text == null || text.trim().isEmpty()) { // blank means the user wants no date filter
            return null; // null signals "no date"
        } // end of if
        try { // converting text to a date can fail
            return LocalDate.parse(text.trim(), AppConfig.DATE_FMT); // strict yyyy-MM-dd parse
        } catch (DateTimeParseException ex) { // text was not a real date
            throw new ValidationException(field + " must be a valid date in yyyy-MM-dd format (e.g. 2026-10-27)."); // friendly message
        } // end of try-catch
    } // end of method

    /** Filters are free text, but they must not contain the file delimiter or be absurdly long. */
    public static String cleanFilter(String text, String field) throws ValidationException {
        if (text == null) { // no text given
            return ""; // treat as an empty filter
        } // end of if
        String t = text.trim(); // remove leading and trailing spaces
        if (t.length() > 60) { // limit the length of search text
            throw new ValidationException(field + " is too long (maximum 60 characters)."); // reject long input
        } // end of if
        if (t.contains("|")) { // the pipe is the text-file separator, so it is not allowed
            throw new ValidationException(field + " must not contain the '|' character."); // reject the character
        } // end of if
        return t; // valid filter text
    } // end of method
} // end of class
