package sdams.attendance.model; // declares the package of this class

/** Minimal student data needed by the Attendance Officer (id and name). */
public class StudentInfo extends BaseEntity { // extends: StudentInfo inherits id and methods from BaseEntity (inheritance)
    private final String name; // private final field: hidden, set once (encapsulation)

    private final String phone; // kept so saving does not lose the Administrator's data
    private final String email; // student's email
    private final String discipline; // martial arts discipline

    public StudentInfo(String id, String name) { // used when only the id and name are known
        this(id, name, "", "", ""); // constructor chaining
    } // end of constructor

    public StudentInfo(String id, String name, String phone, String email, String discipline) { // full record
        super(id); // pass the id to BaseEntity
        this.name = name; // store the name
        this.phone = phone; // store the phone
        this.email = email; // store the email
        this.discipline = discipline; // store the discipline
    } // end of constructor

    public String getName() { // getter: controlled read access to the private name (encapsulation)
        return name; // returns the student's name
    } // end of method

    @Override // annotation: overrides the abstract method declared in BaseEntity
    public String toLine() { // implements the abstract method for this class (polymorphism)
        return String.join("|", getId(), clean(name), clean(phone), clean(email), clean(discipline)); // joins id and cleaned name with '|' using inherited methods
    } // end of method
} // end of class
