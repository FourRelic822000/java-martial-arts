package sdams.attendance.model; // declares the package this class belongs to (organises code)

import java.time.LocalDateTime; // imports the date-and-time class used for the timestamp

import sdams.attendance.util.AppConfig; // imports shared config (formatters) from the util package

/** One attendance entry: a student's status for one class. */
public class AttendanceRecord extends BaseEntity { // inheritance: reuses BaseEntity's id and members
    private final String classId; // encapsulation: private, set once, cannot change later
    private final String studentId; // encapsulation: hidden field, read only via its getter
    private AttendanceStatus status; // private state, changed only through update()
    private LocalDateTime recordedAt; // private field storing when the entry was recorded
    private String recordedBy; // private field storing which officer recorded it

    public AttendanceRecord(String id, String classId, String studentId, AttendanceStatus status, // constructor start
                            LocalDateTime recordedAt, String recordedBy) { // rest of the constructor parameters
        super(id); // inheritance: calls the parent constructor to store the id
        this.classId = classId; // 'this' refers to the new object's field; copies the parameter
        this.studentId = studentId; // stores the student id in the object
        this.status = status; // stores the attendance status
        this.recordedAt = recordedAt; // stores the recording time
        this.recordedBy = recordedBy; // stores the officer's name
    } // end of constructor

    public String getClassId() { // getter: controlled read access (encapsulation)
        return classId; // returns the private class id
    } // end of method

    public String getStudentId() { // getter for the student id
        return studentId; // returns the private student id
    } // end of method

    public AttendanceStatus getStatus() { // getter for the status
        return status; // returns the current status
    } // end of method

    public LocalDateTime getRecordedAt() { // getter for the recording time
        return recordedAt; // returns the timestamp
    } // end of method

    public String getRecordedBy() { // getter for the officer name
        return recordedBy; // returns who recorded the entry
    } // end of method

    /** Used when the officer corrects an earlier entry. */
    public void update(AttendanceStatus newStatus, String officer) { // public method that safely modifies state
        this.status = newStatus; // replaces the old status with the corrected one
        this.recordedBy = officer; // records which officer made the correction
        this.recordedAt = LocalDateTime.now().withNano(0); // sets time to now, dropping nanoseconds
    } // end of method

    @Override // annotation: this method overrides one declared in the parent class
    public String toLine() { // polymorphism: subclass-specific version of toLine()
        return String.join("|", getId(), clean(classId), clean(studentId), status.name(), // joins fields with '|' (line 1)
                recordedAt.format(AppConfig.DATETIME_FMT), clean(recordedBy)); // formats time, cleans text (line 2)
    } // end of method
} // end of class
