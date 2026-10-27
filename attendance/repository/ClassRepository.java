package sdams.attendance.repository; // this class belongs to the repository package

import java.time.LocalDate; // date without time
import java.time.LocalTime; // time without date

import sdams.attendance.model.ClassSession; // the entity type stored by this repository
import sdams.attendance.util.AppConfig; // holds the date and time formatters

/** data/classes.txt : classId|instructorName|discipline|date|startTime|endTime|status */
public class ClassRepository extends TextFileRepository<ClassSession> { // inheritance; generic T fixed to ClassSession
    public ClassRepository() { // constructor
        super("classes.txt", 7); // call parent constructor: file name and 7 fields per line
    } // end of constructor

    @Override // we are overriding the abstract method of the parent
    protected ClassSession parse(String[] p) { // polymorphism: class-specific way to read one line
        return new ClassSession(p[0], p[1], p[2], // create entity from id, instructor, discipline
                LocalDate.parse(p[3], AppConfig.DATE_FMT), // convert text to a date
                LocalTime.parse(p[4], AppConfig.TIME_FMT), // convert text to the start time
                LocalTime.parse(p[5], AppConfig.TIME_FMT), p[6]); // end time, then the status text
    } // end of method
} // end of class
