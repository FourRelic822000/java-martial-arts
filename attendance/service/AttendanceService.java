package sdams.attendance.service; // this class belongs to the service (business logic) package

import java.time.LocalDate; // date without time
import java.time.LocalDateTime; // date and time together
import java.util.ArrayList; // resizable list implementation
import java.util.Comparator; // used to sort lists
import java.util.LinkedHashMap; // map that keeps insertion order
import java.util.List; // List interface
import java.util.Map; // Map interface

import sdams.attendance.model.AttendanceRecord; // attendance entity
import sdams.attendance.model.AttendanceStatus; // PRESENT, ABSENT, LATE enum
import sdams.attendance.model.AttendanceView; // record joined with class and student details
import sdams.attendance.model.ClassSession; // class entity
import sdams.attendance.model.Registration; // booking entity
import sdams.attendance.model.StudentInfo; // student entity
import sdams.attendance.model.SummaryRow; // one report line
import sdams.attendance.repository.AttendanceRepository; // reads/writes attendance.txt
import sdams.attendance.repository.ClassRepository; // reads classes.txt
import sdams.attendance.repository.RegistrationRepository; // reads registrations.txt
import sdams.attendance.repository.StudentRepository; // reads students.txt
import sdams.attendance.util.Validator; // input validation helpers
import sdams.attendance.util.ValidationException; // error shown to the user

/** All Attendance Officer business rules. The UI never touches the files directly. */
public class AttendanceService { // service layer: sits between the UI and the repositories
    private final ClassRepository classRepo = new ClassRepository(); // access to class data
    private final StudentRepository studentRepo = new StudentRepository(); // access to student data
    private final RegistrationRepository regRepo = new RegistrationRepository(); // access to booking data
    private final AttendanceRepository attRepo = new AttendanceRepository(); // access to attendance data
    private final String officerName; // name stored as "recorded by" on each record

    public AttendanceService(String officerName) { // constructor receives the logged-in officer's name
        this.officerName = officerName; // keep it for later saves
    } // end of constructor

    // ---------- Manage Class Attendance ----------

    /** Classes that are not cancelled and have already finished, newest first. */
    public List<ClassSession> getEligibleClasses() {
        List<ClassSession> result = new ArrayList<>(); // classes that may have attendance taken
        for (ClassSession c : classRepo.findAll()) { // check every class in the file
            if (!c.isCancelled() && c.hasEnded()) { // rule: not cancelled and already finished
                result.add(c); // keep this class
            } // end of if
        } // end of for loop
        result.sort(new Comparator<ClassSession>() { // sort newest class first
            @Override
            public int compare(ClassSession a, ClassSession b) { // compares two classes
                int byDate = b.getDate().compareTo(a.getDate()); // later date comes first
                return byDate != 0 ? byDate : b.getStartTime().compareTo(a.getStartTime()); // same date: later start first
            } // end of compare
        }); // end of sort
        return result; // sorted list for the class drop-down
    } // end of method

    /** Students with an active booking for the class. */
    public List<StudentInfo> getRegisteredStudents(String classId) {
        Map<String, StudentInfo> students = studentMap(); // lookup of student id to student
        List<StudentInfo> result = new ArrayList<>(); // students booked into this class
        for (Registration r : regRepo.findAll()) { // check every booking
            if (r.isBooked() && r.getClassId().equals(classId)) { // active booking for this class only
                StudentInfo s = students.get(r.getStudentId()); // find the student's details
                result.add(s != null ? s : new StudentInfo(r.getStudentId(), "(unknown)")); // fallback if student file lacks them
            } // end of if
        } // end of for loop
        result.sort(Comparator.comparing(StudentInfo::getId)); // order by student id
        return result; // students shown in the attendance table
    } // end of method

    // Finds one student's attendance record for one class, or null if none exists yet
    public AttendanceRecord findRecord(String classId, String studentId) {
        for (AttendanceRecord r : attRepo.findAll()) { // search all records
            if (r.getClassId().equals(classId) && r.getStudentId().equals(studentId)) { // both ids must match
                return r; // found it
            } // end of if
        } // end of for loop
        return null; // not recorded yet
    } // end of method

    // Returns all records of one class, keyed by student id (so the table can show existing statuses)
    public Map<String, AttendanceRecord> recordsForClass(String classId) {
        Map<String, AttendanceRecord> map = new LinkedHashMap<>(); // studentId -> record
        for (AttendanceRecord r : attRepo.findAll()) { // go through all records
            if (r.getClassId().equals(classId)) { // only this class
                map.put(r.getStudentId(), r); // store by student id
            } // end of if
        } // end of for loop
        return map; // lookup for the UI
    } // end of method

    /**
     * Adds new records and updates changed ones in one go.
     *
     * @param entries studentId -> status
     * @return int[]{added, updated}
     */
    public int[] saveAttendance(String classId, Map<String, AttendanceStatus> entries)
            throws ValidationException {
        Validator.requireNotBlank(classId, "Class"); // a class must be given
        if (entries == null || entries.isEmpty()) { // nothing to save
            throw new ValidationException("There is no attendance to save."); // tell the user
        } // end of if
        ClassSession session = findClass(classId); // load the class
        if (session == null) { // unknown class id
            throw new ValidationException("Class " + classId + " does not exist."); // reject
        } // end of if
        if (session.isCancelled()) { // cancelled classes have no attendance
            throw new ValidationException("Class " + classId + " was cancelled; attendance cannot be taken."); // reject
        } // end of if
        if (!session.hasEnded()) { // class still in the future or running
            throw new ValidationException("Class " + classId
                    + " has not finished yet. Attendance can only be recorded after the class takes place."); // reject
        } // end of if

        List<String> registered = new ArrayList<>(); // ids of students booked into the class
        for (StudentInfo s : getRegisteredStudents(classId)) { // collect the booked students
            registered.add(s.getId()); // keep only the id
        } // end of for loop

        List<AttendanceRecord> all = attRepo.findAll(); // load every existing record into memory
        int added = 0; // counts new records
        int updated = 0; // counts corrected records
        for (Map.Entry<String, AttendanceStatus> e : entries.entrySet()) { // process each student's status
            String studentId = e.getKey(); // student id
            AttendanceStatus status = Validator.requireNotNull(e.getValue(), "Attendance status"); // status must be chosen
            if (!registered.contains(studentId)) { // only booked students can be marked
                throw new ValidationException("Student " + studentId + " is not registered for class " + classId + "."); // reject
            } // end of if
            AttendanceRecord existing = null; // existing record for this student and class, if any
            for (AttendanceRecord r : all) { // search the loaded records
                if (r.getClassId().equals(classId) && r.getStudentId().equals(studentId)) { // match both ids
                    existing = r; // remember it
                    break; // stop searching
                } // end of if
            } // end of for loop
            if (existing == null) { // first time attendance is taken: ADD
                all.add(new AttendanceRecord(AttendanceRepository.nextId(all), classId, studentId, status,
                        LocalDateTime.now().withNano(0), officerName)); // new id, current time, officer name
                added++; // count the addition
            } else if (existing.getStatus() != status) { // status changed: UPDATE (correction)
                existing.update(status, officerName); // change status, time and officer
                updated++; // count the update
            } // end of if-else
        } // end of for loop
        if (added > 0 || updated > 0) { // avoid rewriting the file when nothing changed
            attRepo.saveAll(all); // write everything back to attendance.txt
        } // end of if
        return new int[]{added, updated}; // counts for the confirmation message
    } // end of method

    // ---------- Attendance Records ----------

    // Searches records using any combination of filters; blank filters are ignored
    public List<AttendanceView> searchRecords(String student, String classId, String instructor,
                                              String discipline, String dateText) throws ValidationException {
        String studentQ = Validator.cleanFilter(student, "Student").toLowerCase(); // validated, lower-case for matching
        String classQ = Validator.cleanFilter(classId, "Class").toLowerCase(); // class id filter
        String instructorQ = Validator.cleanFilter(instructor, "Instructor").toLowerCase(); // instructor filter
        String disciplineQ = Validator.cleanFilter(discipline, "Discipline").toLowerCase(); // discipline filter
        LocalDate date = Validator.parseOptionalDate(dateText, "Date"); // date filter or null

        List<AttendanceView> result = new ArrayList<>(); // matching rows
        for (AttendanceView v : allViews()) { // test every record
            if (!studentQ.isEmpty() && !(v.getStudentId().toLowerCase().contains(studentQ)
                    || v.getStudentName().toLowerCase().contains(studentQ))) { // student id or name must contain the text
                continue; // does not match, skip
            } // end of if
            if (!classQ.isEmpty() && !v.getClassId().toLowerCase().contains(classQ)) { // class id must contain the text
                continue; // skip
            } // end of if
            if (!instructorQ.isEmpty() && !v.getInstructor().toLowerCase().contains(instructorQ)) { // instructor name check
                continue; // skip
            } // end of if
            if (!disciplineQ.isEmpty() && !v.getDiscipline().toLowerCase().contains(disciplineQ)) { // discipline check
                continue; // skip
            } // end of if
            if (date != null && !date.equals(v.getDate())) { // class date must equal the chosen date
                continue; // skip
            } // end of if
            result.add(v); // passed every filter
        } // end of for loop
        return result; // rows for the records table
    } // end of method

    // ---------- Attendance Report ----------

    /** Summary of recorded attendance grouped by student or by class, filtered by a keyword. */
    public List<SummaryRow> buildReport(boolean byStudent, String keyword) throws ValidationException {
        String q = Validator.cleanFilter(keyword, "Search").toLowerCase(); // validated search text
        Map<String, SummaryRow> rows = new LinkedHashMap<>(); // group key -> summary line
        for (AttendanceView v : allViews()) { // go through every record
            String key = byStudent ? v.getStudentId() : v.getClassId(); // group by student or by class
            SummaryRow row = rows.get(key); // existing line for this group
            if (row == null) { // first record of this group
                String label = byStudent ? v.getStudentName()
                        : v.getDiscipline() + " - " + v.getInstructor() + " (" + v.getDate() + ")"; // readable name
                row = new SummaryRow(key, label); // create the group's line
                rows.put(key, row); // store it
            } // end of if
            row.add(v.getStatus()); // count this record as present, late or absent
        } // end of for loop
        List<SummaryRow> result = new ArrayList<>(); // lines that pass the keyword filter
        for (SummaryRow r : rows.values()) { // check each group
            if (q.isEmpty() || r.getKey().toLowerCase().contains(q) || r.getLabel().toLowerCase().contains(q)) { // keyword match
                result.add(r); // keep the line
            } // end of if
        } // end of for loop
        result.sort(Comparator.comparing(SummaryRow::getKey)); // order by id
        return result; // lines for the report table
    } // end of method

    // ---------- helpers ----------

    // Finds a class by id, or returns null
    private ClassSession findClass(String classId) {
        for (ClassSession c : classRepo.findAll()) { // search all classes
            if (c.getId().equals(classId)) { // id matches
                return c; // found
            } // end of if
        } // end of for loop
        return null; // no such class
    } // end of method

    // Builds a lookup of student id to student
    private Map<String, StudentInfo> studentMap() {
        Map<String, StudentInfo> map = new LinkedHashMap<>(); // result map
        for (StudentInfo s : studentRepo.findAll()) { // every student
            map.put(s.getId(), s); // store by id
        } // end of for loop
        return map; // lookup table
    } // end of method

    // Joins every attendance record with its class and student details for display and searching
    private List<AttendanceView> allViews() {
        Map<String, StudentInfo> students = studentMap(); // student lookup
        Map<String, ClassSession> classes = new LinkedHashMap<>(); // class lookup
        for (ClassSession c : classRepo.findAll()) { // every class
            classes.put(c.getId(), c); // store by id
        } // end of for loop
        List<AttendanceView> views = new ArrayList<>(); // joined rows
        for (AttendanceRecord r : attRepo.findAll()) { // every attendance record
            views.add(new AttendanceView(r, classes.get(r.getClassId()), students.get(r.getStudentId()))); // combine the three
        } // end of for loop
        return views; // all joined rows
    } // end of method
} // end of class
