package sdams.attendance.repository; // this class belongs to the repository package

import sdams.attendance.model.StudentInfo; // the entity type stored by this repository

/** data/students.txt : studentId|name */
public class StudentRepository extends TextFileRepository<StudentInfo> { // inheritance; generic T fixed to StudentInfo
    public StudentRepository() { // constructor
        super("students.txt", 2); // call parent constructor: file name and 2 fields per line
    } // end of constructor

    @Override // we are overriding the abstract method of the parent
    protected StudentInfo parse(String[] p) { // polymorphism: class-specific way to read one line
        return new StudentInfo(p[0], p[1]); // build a student from id and name
    } // end of method
} // end of class
