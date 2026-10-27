package sdams.attendance.model; // declares the package this class belongs to

import java.time.LocalDate; // imports the date-only class
import java.time.LocalDateTime; // imports the date-and-time class

/** Read-only row combining an attendance record with its class and student details (for tables). */
public class AttendanceView { // class that bundles related objects (composition: "has-a" relationship)
    private final AttendanceRecord record; // encapsulation: private, immutable reference to the record
    private final ClassSession session; // private reference to the class session details
    private final StudentInfo student; // private reference to the student details

    public AttendanceView(AttendanceRecord record, ClassSession session, StudentInfo student) { // constructor
        this.record = record; // stores the record in this object's field
        this.session = session; // stores the session in this object's field
        this.student = student; // stores the student in this object's field
    } // end of constructor

    public String getRecordId() { // getter exposing the record's id
        return record.getId(); // delegates to the record (inherited getId from BaseEntity)
    } // end of method

    public String getClassId() { // getter for the class id
        return record.getClassId(); // delegates to the wrapped record
    } // end of method

    public String getDiscipline() { // getter for the discipline name
        return session == null ? "-" : session.getDiscipline(); // ternary: "-" if no session, else its discipline
    } // end of method

    public String getInstructor() { // getter for the instructor name
        return session == null ? "-" : session.getInstructorName(); // avoids null error; "-" if no session
    } // end of method

    public LocalDate getDate() { // getter for the class date
        return session == null ? null : session.getDate(); // null if no session, else the date
    } // end of method

    public String getStudentId() { // getter for the student id
        return record.getStudentId(); // delegates to the wrapped record
    } // end of method

    public String getStudentName() { // getter for the student name
        return student == null ? "(unknown)" : student.getName(); // placeholder text if student is missing
    } // end of method

    public AttendanceStatus getStatus() { // getter for the attendance status
        return record.getStatus(); // delegates to the wrapped record
    } // end of method

    public LocalDateTime getRecordedAt() { // getter for the recording time
        return record.getRecordedAt(); // delegates to the wrapped record
    } // end of method
} // end of class
