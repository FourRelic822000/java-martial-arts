package sdams.attendance.model; // declares the package of this class

/** A student's booking of a class (created by the Student role). */
public class Registration extends BaseEntity { // extends: Registration inherits from BaseEntity (inheritance)
    private final String studentId; // private final: id of the student who booked (encapsulation)
    private final String classId; // private final: id of the class that was booked
    private final String status; // BOOKED or CANCELLED // private final field for the booking state

    public Registration(String id, String studentId, String classId, String status) { // constructor taking all booking details
        super(id); // calls the parent BaseEntity constructor to store the id (inheritance)
        this.studentId = studentId; // copies the parameter into the field
        this.classId = classId; // copies the parameter into the field
        this.status = status; // copies the parameter into the field
    } // end of constructor

    public String getStudentId() { // getter: read-only access to the private field (encapsulation)
        return studentId; // returns the student's id
    } // end of method

    public String getClassId() { // getter for the booked class id
        return classId; // returns the class id
    } // end of method

    public String getStatus() { // getter for the booking status
        return status; // returns the status text
    } // end of method

    public boolean isBooked() { // boolean query hiding how status is checked (encapsulation)
        return "BOOKED".equalsIgnoreCase(status); // true if status is BOOKED, ignoring case; null-safe
    } // end of method

    @Override // annotation: overrides the abstract method declared in BaseEntity
    public String toLine() { // implements the abstract method for this class (polymorphism)
        return String.join("|", getId(), clean(studentId), clean(classId), clean(status)); // joins id and cleaned fields with '|'
    } // end of method
} // end of class
