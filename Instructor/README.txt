SDAMS - Instructor part (Manage Class Schedule, Issue Facility Problem, View Instructor Rating)

HOW TO RUN ON ITS OWN
1. In NetBeans make a Java with Ant project (or use the group's SDAMS project).
2. Copy the folder  src/sdams/instructor  into the project's  src/sdams/  folder.
3. Copy the  data  folder into the project's main folder (next to src).
4. Right-click InstructorMenu.java -> Run File. It logs in as "Sensei Tanaka" for testing.

HOW TO CONNECT IT TO THE GROUP'S LOGIN
The login screen opens the Instructor menu with:
    new sdams.instructor.InstructorMenu(new sdams.instructor.Instructor(staffId, staffName)).setVisible(true);
The name must match the instructor name stored in classes.txt.
In InstructorMenu.java (logout button) swap System.exit(0) for:
    new sdams.admin.LoginFrame().setVisible(true);

FILES THE INSTRUCTOR PART USES (all in the data folder, fields separated by | )
Writes:
  classes.txt           classId|instructorName|discipline|date|startTime|endTime|status   (status = ACTIVE or CANCELLED, same as Attendance)
  class_details.txt     classId|room|capacity|fee
  facility_problems.txt problemId|reportedBy|problemType|description|reportDate|status|handledBy|resolutionNote|resolvedDate
                        (same layout as the Facilities Officer part; status = Pending / In Progress / Resolved;
                         the location is at the start of the description, e.g. "[Dojo A] Two mats are torn")
Reads (written by other parts):
  registrations.txt     registrationId|studentId|classId|status        (Student part; status = BOOKED or CANCELLED)
  ratings.txt           ratingId|studentId|instructorName|classId|score|comment|ratedDate   (Student part; score 1-5)
  students.txt          studentId|name|...                             (Admin part; only the first two fields are used)

NOTE FOR STUDENT PART: please write registrations.txt and ratings.txt in exactly the layouts above,
so booked counts and ratings show up on the Instructor screens.
