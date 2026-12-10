package sdams.attendance.repository; // this class belongs to the repository package

import sdams.attendance.model.StudentInfo; // the entity type stored by this repository

/** data/students.txt : studentId|name|phone|email|discipline (same file as the Administrator module) */
public class StudentRepository extends TextFileRepository<StudentInfo> { // inheritance; generic T fixed to StudentInfo
    public StudentRepository() { // constructor
        super("students.txt", 5); // call parent constructor: file name and 5 fields per line
    } // end of constructor

    @Override // we are overriding the abstract method of the parent
    protected StudentInfo parse(String[] p) { // polymorphism: class-specific way to read one line
        return new StudentInfo(p[0], p[1], p[2], p[3], p[4]); // build a student from all five fields
    } // end of method
} // end of class
