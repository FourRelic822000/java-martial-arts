package sdams.attendance.repository; // this class belongs to the repository package

import sdams.attendance.model.Registration; // the entity type stored by this repository

/** data/registrations.txt : registrationId|studentId|classId|status */
public class RegistrationRepository extends TextFileRepository<Registration> { // inheritance; generic T fixed to Registration
    public RegistrationRepository() { // constructor
        super("registrations.txt", 4); // call parent constructor: file name and 4 fields per line
    } // end of constructor

    @Override // we are overriding the abstract method of the parent
    protected Registration parse(String[] p) { // polymorphism: class-specific way to read one line
        return new Registration(p[0], p[1], p[2], p[3]); // build from id, student, class, status
    } // end of method
} // end of class
