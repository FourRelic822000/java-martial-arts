package sdams.attendance.model; // declares the package of this class

import java.time.LocalDate; // imports the date-only class (no time of day)
import java.time.LocalDateTime; // imports the combined date and time class
import java.time.LocalTime; // imports the time-only class (no date)

import sdams.attendance.util.AppConfig; // imports project config holding the date/time formats

/** A class scheduled by an Instructor (read-only from the Attendance Officer's point of view). */
public class ClassSession extends BaseEntity { // extends: ClassSession inherits from BaseEntity (inheritance)
    private final String instructorName; // private final: hidden, set once (encapsulation)
    private final String discipline; // private final field for the subject taught
    private final LocalDate date; // private final field for the class date
    private final LocalTime startTime; // private final field for the start time
    private final LocalTime endTime; // private final field for the end time
    private final String status; // ACTIVE or CANCELLED // private final field for the session state

    public ClassSession(String id, String instructorName, String discipline, LocalDate date, // constructor, parameters start here
                        LocalTime startTime, LocalTime endTime, String status) { // rest of the constructor parameters
        super(id); // calls the parent BaseEntity constructor to store the id (inheritance)
        this.instructorName = instructorName; // copies the parameter into the field
        this.discipline = discipline; // copies the parameter into the field
        this.date = date; // copies the parameter into the field
        this.startTime = startTime; // copies the parameter into the field
        this.endTime = endTime; // copies the parameter into the field
        this.status = status; // copies the parameter into the field
    } // end of constructor

    public String getInstructorName() { // getter: read-only access to the private field (encapsulation)
        return instructorName; // returns the instructor's name
    } // end of method

    public String getDiscipline() { // getter for the discipline
        return discipline; // returns the discipline
    } // end of method

    public LocalDate getDate() { // getter for the class date
        return date; // returns the date
    } // end of method

    public LocalTime getStartTime() { // getter for the start time
        return startTime; // returns the start time
    } // end of method

    public LocalTime getEndTime() { // getter for the end time
        return endTime; // returns the end time
    } // end of method

    public String getStatus() { // getter for the status text
        return status; // returns the status
    } // end of method

    public boolean isCancelled() { // boolean query method hiding how status is checked (encapsulation)
        return "CANCELLED".equalsIgnoreCase(status); // true if status is CANCELLED; literal first avoids null errors
    } // end of method

    /** Attendance may only be taken once the class has finished. */
    public boolean hasEnded() { // reports whether the class is already over
        return !LocalDateTime.of(date, endTime).isAfter(LocalDateTime.now()); // true when end moment is not after now
    } // end of method

    @Override // annotation: overrides the abstract method declared in BaseEntity
    public String toLine() { // concrete implementation of the abstract method (polymorphism)
        return String.join("|", getId(), clean(instructorName), clean(discipline), // joins fields with '|'; inherited getId() and clean()
                date.format(AppConfig.DATE_FMT), startTime.format(AppConfig.TIME_FMT), // formats date and start time as text
                endTime.format(AppConfig.TIME_FMT), clean(status)); // formats end time, cleans status, ends the join call
    } // end of method

    @Override // annotation: overrides toString from Object
    public String toString() { // text shown when the object is printed or put in a list (polymorphism)
        return getId() + " | " + discipline + " | " + date.format(AppConfig.DATE_FMT) + " " // builds a readable summary: id, subject, date
                + startTime.format(AppConfig.TIME_FMT) + "-" + endTime.format(AppConfig.TIME_FMT) // appends the time range
                + " | " + instructorName; // appends the instructor's name
    } // end of method
} // end of class
