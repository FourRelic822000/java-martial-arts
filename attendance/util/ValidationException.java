package sdams.attendance.util; // declares the package for utility classes

/** Thrown when user input or a business rule check fails. The message is shown to the user. */
public class ValidationException extends Exception { // inheritance: a custom checked exception type
    private static final long serialVersionUID = 1L; // version id used when the exception is serialized

    public ValidationException(String message) { // constructor taking the error message
        super(message); // inheritance: passes the message up to Exception's constructor
    } // end of constructor
} // end of class
