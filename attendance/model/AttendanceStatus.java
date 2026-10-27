package sdams.attendance.model; // declares the package this enum belongs to

/** The three attendance outcomes an Attendance Officer can record. */
public enum AttendanceStatus { // enum: a fixed set of constants, each is an object of this type
    PRESENT("Present"), // enum constant created by calling the constructor with a label
    ABSENT("Absent"), // enum constant for a student who did not attend
    LATE("Late"); // last constant; the semicolon ends the constant list

    private final String label; // private final field holds display text (encapsulation)

    AttendanceStatus(String label) { // enum constructor (implicitly private), runs once per constant
        this.label = label; // stores the label in this constant's field
    } // end of constructor

    public String getLabel() { // public getter exposing the private label (encapsulation)
        return label; // returns the display text
    } // end of method

    public static AttendanceStatus fromText(String text) { // static factory: converts text to an enum constant
        for (AttendanceStatus s : values()) { // loops over every constant; values() is built into enums
            if (s.label.equalsIgnoreCase(text) || s.name().equalsIgnoreCase(text)) { // match label or constant name, ignoring case
                return s; // found a match, so return that constant
            } // end of if
        } // end of for loop
        throw new IllegalArgumentException("Unknown attendance status: " + text); // no match: signal invalid input with an exception
    } // end of method

    @Override // annotation: this method overrides one from a parent class (Object)
    public String toString() { // redefines toString (polymorphism: enum's own version is used)
        return label; // shows the friendly label instead of the constant name
    } // end of method
} // end of enum
