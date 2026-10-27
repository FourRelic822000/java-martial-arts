package sdams.attendance.model; // declares the package of this class

/** Minimal student data needed by the Attendance Officer (id and name). */
public class StudentInfo extends BaseEntity { // extends: StudentInfo inherits id and methods from BaseEntity (inheritance)
    private final String name; // private final field: hidden, set once (encapsulation)

    public StudentInfo(String id, String name) { // constructor taking the id and name
        super(id); // calls the parent constructor to store the id (inheritance)
        this.name = name; // copies the parameter into this object's field
    } // end of constructor

    public String getName() { // getter: controlled read access to the private name (encapsulation)
        return name; // returns the student's name
    } // end of method

    @Override // annotation: overrides the abstract method declared in BaseEntity
    public String toLine() { // implements the abstract method for this class (polymorphism)
        return String.join("|", getId(), clean(name)); // joins id and cleaned name with '|' using inherited methods
    } // end of method
} // end of class
