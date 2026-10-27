package sdams.attendance.repository; // this class belongs to the repository package

import java.time.LocalDateTime; // date and time together
import java.util.List; // List interface

import sdams.attendance.model.AttendanceRecord; // the entity type stored by this repository
import sdams.attendance.model.AttendanceStatus; // enum of PRESENT, LATE, ABSENT etc.
import sdams.attendance.util.AppConfig; // holds the date-time formatter

/** data/attendance.txt : attendanceId|classId|studentId|status|recordedAt|recordedBy */
public class AttendanceRepository extends TextFileRepository<AttendanceRecord> { // inheritance; generic T fixed to AttendanceRecord
    public AttendanceRepository() { // constructor
        super("attendance.txt", 6); // call parent constructor: file name and 6 fields per line
    } // end of constructor

    @Override // we are overriding the abstract method of the parent
    protected AttendanceRecord parse(String[] p) { // polymorphism: class-specific way to read one line
        return new AttendanceRecord(p[0], p[1], p[2], AttendanceStatus.fromText(p[3]), // id, class, student, status enum
                LocalDateTime.parse(p[4], AppConfig.DATETIME_FMT), p[5]); // parse time, then recorder name
    } // end of method

    /** Next id in the form A0001, A0002 ... */
    public static String nextId(List<AttendanceRecord> existing) { // static: belongs to the class, no object needed
        int max = 0; // highest id number found so far
        for (AttendanceRecord r : existing) { // check every existing record
            try { // the id may not follow the pattern
                max = Math.max(max, Integer.parseInt(r.getId().substring(1))); // drop the letter, keep the larger number
            } catch (RuntimeException ignored) { // bad id format: ignore it
                // ids that do not follow the pattern are ignored
            } // end of try-catch
        } // end of for loop
        return String.format("A%04d", max + 1); // next id, zero-padded to 4 digits
    } // end of method
} // end of class
