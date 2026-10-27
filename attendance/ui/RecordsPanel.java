package sdams.attendance.ui; // this class belongs to the ui package

import java.awt.BorderLayout; // layout with NORTH, SOUTH, CENTER regions
import java.awt.FlowLayout; // layout that places components in a row
import java.awt.GridLayout; // layout that places components in a grid
import java.util.LinkedHashMap; // map that keeps insertion order
import java.util.List; // List interface
import java.util.Map; // Map interface

import javax.swing.BorderFactory; // creates borders
import javax.swing.JButton; // clickable button
import javax.swing.JLabel; // text label
import javax.swing.JOptionPane; // pop-up dialogs
import javax.swing.JPanel; // container for components
import javax.swing.JScrollPane; // adds scroll bars around a component
import javax.swing.JTable; // table component
import javax.swing.JTextField; // single-line text input
import javax.swing.table.DefaultTableModel; // table data holder

import sdams.attendance.model.AttendanceStatus; // PRESENT, ABSENT, LATE enum
import sdams.attendance.model.AttendanceView; // record joined with class and student details
import sdams.attendance.service.AttendanceService; // business logic
import sdams.attendance.util.AppConfig; // date and time formats
import sdams.attendance.util.ValidationException; // validation error type

/** Attendance Records: search by student, class, instructor, discipline and date; correct entries. */
public class RecordsPanel extends JPanel implements Refreshable { // inheritance (is a JPanel) + interface (can refresh)
    private static final long serialVersionUID = 1L; // version id for serialization

    private final AttendanceService service; // all data comes through the service
    private final JTextField studentField = new JTextField(); // student id/name filter
    private final JTextField classField = new JTextField(); // class id filter
    private final JTextField instructorField = new JTextField(); // instructor filter
    private final JTextField disciplineField = new JTextField(); // discipline filter
    private final JTextField dateField = new JTextField(); // date filter (yyyy-MM-dd)
    private final DefaultTableModel model = UiUtil.readOnlyModel("Record ID", "Class ID", "Discipline",
            "Instructor", "Date", "Student ID", "Student", "Status", "Recorded At"); // read-only table columns
    private final JTable table = new JTable(model); // table that displays the model
    private final JLabel countLabel = new JLabel(" "); // shows how many records were found

    public RecordsPanel(AttendanceService service) { // constructor builds the screen
        this.service = service; // keep the service
        setLayout(new BorderLayout(8, 8)); // main layout with 8px gaps
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // padding around the panel

        JPanel filters = new JPanel(new GridLayout(2, 5, 8, 2)); // grid: row of labels above row of inputs
        filters.add(new JLabel("Student (ID/name)")); // label 1
        filters.add(new JLabel("Class ID")); // label 2
        filters.add(new JLabel("Instructor")); // label 3
        filters.add(new JLabel("Discipline")); // label 4
        filters.add(new JLabel("Date (yyyy-MM-dd)")); // label 5
        filters.add(studentField); // input 1
        filters.add(classField); // input 2
        filters.add(instructorField); // input 3
        filters.add(disciplineField); // input 4
        filters.add(dateField); // input 5

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT)); // button row
        JButton search = new JButton("Search"); // runs the search
        JButton reset = new JButton("Reset"); // clears all filters
        buttons.add(search); // add the button
        buttons.add(reset); // add the button
        buttons.add(countLabel); // result count next to the buttons

        JPanel top = new JPanel(new BorderLayout(4, 4)); // holds filters and buttons
        top.add(filters, BorderLayout.CENTER); // filters on top
        top.add(buttons, BorderLayout.SOUTH); // buttons below them
        add(top, BorderLayout.NORTH); // whole filter area at the top

        UiUtil.styleTable(table); // apply the shared table look
        table.setAutoCreateRowSorter(true); // click a header to sort
        add(new JScrollPane(table), BorderLayout.CENTER); // scrollable table in the middle

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT)); // bottom button row
        JButton correct = new JButton("Correct Selected Record"); // updates the selected record
        bottom.add(correct); // add the button
        add(bottom, BorderLayout.SOUTH); // at the bottom

        search.addActionListener(e -> doSearch()); // Search button runs the search
        reset.addActionListener(e -> { // Reset button
            studentField.setText(""); // clear filter
            classField.setText(""); // clear filter
            instructorField.setText(""); // clear filter
            disciplineField.setText(""); // clear filter
            dateField.setText(""); // clear filter
            doSearch(); // show all records again
        }); // end of reset handler
        correct.addActionListener(e -> correctSelected()); // correction button

        doSearch(); // show all records when the screen opens
    } // end of constructor

    @Override // implements Refreshable
    public void refresh() { // called when the tab is selected
        doSearch(); // reload with the current filters
    } // end of method

    // Reads the filter boxes, asks the service for matching records and fills the table
    private void doSearch() {
        try { // the service may reject invalid filters (e.g. wrong date format)
            List<AttendanceView> rows = service.searchRecords(studentField.getText(), classField.getText(),
                    instructorField.getText(), disciplineField.getText(), dateField.getText()); // matching records
            model.setRowCount(0); // clear the old rows
            for (AttendanceView v : rows) { // add each record to the table
                model.addRow(new Object[]{v.getRecordId(), v.getClassId(), v.getDiscipline(), v.getInstructor(),
                    v.getDate() == null ? "-" : v.getDate().format(AppConfig.DATE_FMT), // show "-" if the class is missing
                    v.getStudentId(), v.getStudentName(), v.getStatus().getLabel(),
                    v.getRecordedAt().format(AppConfig.DATETIME_FMT)}); // one table row
            } // end of for loop
            countLabel.setText("   " + rows.size() + " record(s) found"); // show the result count
        } catch (ValidationException ex) { // invalid filter input
            UiUtil.error(this, ex.getMessage()); // show the message in a pop-up
        } // end of try-catch
    } // end of method

    // Lets the officer change the status of the selected record (the "update" operation)
    private void correctSelected() {
        int viewRow = table.getSelectedRow(); // selected row as displayed (may be sorted)
        if (viewRow < 0) { // nothing selected
            UiUtil.error(this, "Select a record in the table first."); // ask the user to select one
            return; // stop here
        } // end of if
        int row = table.convertRowIndexToModel(viewRow); // convert to the real model row (sorting changes order)
        String classId = String.valueOf(model.getValueAt(row, 1)); // class id of the record
        String studentId = String.valueOf(model.getValueAt(row, 5)); // student id of the record
        String student = String.valueOf(model.getValueAt(row, 6)); // student name for the dialog text
        Object current = model.getValueAt(row, 7); // current status shown as the default choice

        Object choice = JOptionPane.showInputDialog(this,
                "New attendance status for " + student + " (class " + classId + "):",
                "Correct attendance", JOptionPane.QUESTION_MESSAGE, null, AttendanceStatus.values(),
                AttendanceStatus.fromText(String.valueOf(current))); // drop-down dialog with the three statuses
        if (choice == null) { // user pressed cancel
            return; // cancelled
        } // end of if
        try { // the service re-checks all rules before saving
            Map<String, AttendanceStatus> entry = new LinkedHashMap<>(); // one-student map
            entry.put(studentId, (AttendanceStatus) choice); // student and new status
            int[] result = service.saveAttendance(classId, entry); // save through the normal rules
            UiUtil.info(this, result[1] > 0 ? "Attendance updated." : "No change - the status is the same."); // feedback
            doSearch(); // refresh the table
        } catch (ValidationException ex) { // a rule was broken
            UiUtil.error(this, ex.getMessage()); // show the message in a pop-up
        } // end of try-catch
    } // end of method
} // end of class
