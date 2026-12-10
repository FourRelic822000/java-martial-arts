package sdams.attendance.repository; // this class belongs to the repository package

import java.time.LocalDate; // date without time
import java.time.LocalDateTime; // date and time together
import java.time.LocalTime; // time without date
import java.util.ArrayList; // resizable list implementation
import java.util.List; // List interface

import sdams.attendance.model.AttendanceRecord; // attendance entity
import sdams.attendance.model.AttendanceStatus; // PRESENT, ABSENT, LATE enum
import sdams.attendance.model.ClassSession; // class entity
import sdams.attendance.model.Registration; // booking entity
import sdams.attendance.model.StudentInfo; // student entity

/**
 * Creates demo files the first time the program runs, so the module can be tested on its own.
 * In the full system these files are produced by the Instructor, Student and Administrator modules.
 */
public final class SampleData { // final utility class with only static methods
    private SampleData() { // private constructor: no objects needed
    } // end of constructor

    public static void createIfMissing() { // creates each demo file only if it does not exist yet
        ClassRepository classRepo = new ClassRepository(); // repository for classes.txt
        if (!classRepo.fileExists()) { // only seed when the file is missing (never overwrite real data)
            LocalDate today = LocalDate.now(); // dates are relative to today so classes are always "completed"
            List<ClassSession> classes = new ArrayList<>(); // list of demo classes
            classes.add(new ClassSession("C001", "Sensei Tanaka", "Karate", today.minusDays(7), // completed class, 7 days ago
                    LocalTime.of(18, 0), LocalTime.of(19, 30), "ACTIVE")); // 18:00 to 19:30
            classes.add(new ClassSession("C002", "Sensei Mori", "Judo", today.minusDays(5), // completed class, 5 days ago
                    LocalTime.of(19, 0), LocalTime.of(20, 30), "ACTIVE")); // 19:00 to 20:30
            classes.add(new ClassSession("C003", "Master Kim", "Taekwondo", today.minusDays(3), // completed class, 3 days ago
                    LocalTime.of(17, 0), LocalTime.of(18, 30), "ACTIVE")); // 17:00 to 18:30
            classes.add(new ClassSession("C004", "Coach Rivera", "MMA", today.minusDays(1), // completed class, yesterday
                    LocalTime.of(20, 0), LocalTime.of(21, 30), "ACTIVE")); // 20:00 to 21:30
            classes.add(new ClassSession("C005", "Sensei Tanaka", "Karate", today.plusDays(3), // future class: attendance must be blocked
                    LocalTime.of(18, 0), LocalTime.of(19, 30), "ACTIVE")); // 18:00 to 19:30
            classes.add(new ClassSession("C006", "Sensei Mori", "Judo", today.minusDays(2), // cancelled class: must not appear
                    LocalTime.of(19, 0), LocalTime.of(20, 30), "CANCELLED")); // status CANCELLED
            classRepo.saveAll(classes); // write the classes to classes.txt
        } // end of if

        StudentRepository studentRepo = new StudentRepository(); // repository for students.txt
        if (!studentRepo.fileExists()) { // seed only when missing
            List<StudentInfo> students = new ArrayList<>(); // list of demo students
            students.add(new StudentInfo("S001", "Aisha Rahman", "012-000001", "s001@example.com", "Karate")); // demo student 1
            students.add(new StudentInfo("S002", "Daniel Lim", "012-000002", "s002@example.com", "Karate")); // demo student 2
            students.add(new StudentInfo("S003", "Priya Nair", "012-000003", "s003@example.com", "Judo")); // demo student 3
            students.add(new StudentInfo("S004", "Haziq Ismail", "012-000004", "s004@example.com", "Taekwondo")); // demo student 4
            students.add(new StudentInfo("S005", "Mei Ling Tan", "012-000005", "s005@example.com", "Judo")); // demo student 5
            students.add(new StudentInfo("S006", "Jonathan Lee", "012-000006", "s006@example.com", "MMA")); // demo student 6
            studentRepo.saveAll(students); // write the students to students.txt
        } // end of if

        RegistrationRepository regRepo = new RegistrationRepository(); // repository for registrations.txt
        if (!regRepo.fileExists()) { // seed only when missing
            String[][] rows = { // each row: registration id, student id, class id
                {"R001", "S001", "C001"}, {"R002", "S002", "C001"}, {"R003", "S003", "C001"}, // bookings for C001
                {"R004", "S004", "C001"}, {"R005", "S001", "C002"}, {"R006", "S003", "C002"}, // C001 and C002
                {"R007", "S005", "C002"}, {"R008", "S002", "C003"}, {"R009", "S004", "C003"}, // C002 and C003
                {"R010", "S005", "C003"}, {"R011", "S006", "C003"}, {"R012", "S001", "C004"}, // C003 and C004
                {"R013", "S002", "C004"}, {"R014", "S006", "C004"}, {"R015", "S001", "C005"} // C004 and C005
            }; // end of bookings table
            List<Registration> regs = new ArrayList<>(); // list of demo registrations
            for (String[] r : rows) { // loop over every booking row
                regs.add(new Registration(r[0], r[1], r[2], "BOOKED")); // create an active booking
            } // end of for loop
            regs.add(new Registration("R016", "S006", "C001", "CANCELLED")); // cancelled booking: student must not be listed
            regRepo.saveAll(regs); // write the registrations to registrations.txt
        } // end of if

        AttendanceRepository attRepo = new AttendanceRepository(); // repository for attendance.txt
        if (!attRepo.fileExists()) { // seed only when missing
            LocalDateTime when = LocalDate.now().minusDays(7).atTime(19, 45); // recorded just after class C001 ended
            List<AttendanceRecord> records = new ArrayList<>(); // list of demo attendance records
            records.add(new AttendanceRecord("A0001", "C001", "S001", AttendanceStatus.PRESENT, when, "Attendance Officer")); // present
            records.add(new AttendanceRecord("A0002", "C001", "S002", AttendanceStatus.LATE, when, "Attendance Officer")); // late
            records.add(new AttendanceRecord("A0003", "C001", "S003", AttendanceStatus.ABSENT, when, "Attendance Officer")); // absent
            attRepo.saveAll(records); // write the records to attendance.txt
        } // end of if
    } // end of method
} // end of class
