package sdams.attendance.model; // declares the package (folder-like namespace) of this class

/**
 * Abstraction: every entity stored in a text file has an id and can
 * serialise itself to one pipe-delimited line.
 */
public abstract class BaseEntity { // abstract class: cannot be instantiated, only inherited (abstraction)
    private final String id; // private final field: hidden and unchangeable (encapsulation)

    protected BaseEntity(String id) { // protected constructor: only subclasses can call it (inheritance)
        this.id = id; // stores the constructor argument in this object's field
    } // end of constructor

    public String getId() { // public getter: controlled read access to the private id (encapsulation)
        return id; // returns the id value to the caller
    } // end of method

    /** Converts the entity to one line of the text file. */
    public abstract String toLine(); // abstract method: no body, subclasses must implement (polymorphism)

    /** Makes a value safe for the pipe-delimited file format. */
    protected static String clean(String s) { // static helper shared by subclasses, not tied to an object
        return s == null ? "" : s.replace("|", "/").replace("\r", " ").replace("\n", " ").trim(); // null-safe; strips delimiter/newlines
    } // end of method
} // end of class
