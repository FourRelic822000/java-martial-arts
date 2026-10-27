package sdams.attendance.ui; // this class belongs to the ui package

import java.awt.BorderLayout; // layout with NORTH, SOUTH, CENTER regions
import java.awt.FlowLayout; // layout that places components in a row
import java.util.LinkedHashMap; // map that keeps insertion order
import java.util.List; // List interface
import java.util.Map; // Map interface
import java.util.regex.Pattern; // used to escape the search text

import javax.swing.BorderFactory; // creates borders
import javax.swing.DefaultCellEditor; // lets a table cell be edited with a component
import javax.swing.JButton; // clickable button
import javax.swing.JComboBox; // drop-down list
import javax.swing.JLabel; // text label
import javax.swing.JPanel; // container for components
import javax.swing.JScrollPane; // adds scroll bars around a component
import javax.swing.JTable; // table component
import javax.swing.JTextField; // single-line text input
import javax.swing.RowFilter; // hides table rows that do not match
import javax.swing.event.DocumentEvent; // text change event
import javax.swing.event.DocumentListener; // listens for text changes
import javax.swing.table.DefaultTableModel; // table data holder
import javax.swing.table.TableRowSorter; // sorting and filtering for a table

import sdams.attendance.model.AttendanceRecord; // attendance entity
import sdams.attendance.model.AttendanceStatus; // PRESENT, ABSENT, LATE enum
import sdams.attendance.model.ClassSession; // class entity
import sdams.attendance.model.StudentInfo; // student entity
import sdams.attendance.service.AttendanceService; // business logic
import sdams.attendance.util.AppConfig; // date and time formats
import sdams.attendance.util.ValidationException; // validation error type
import sdams.attendance.util.Validator; // input validation helpers

/** Manage Class Attendance: view registered students, record and update their attendance. */
public class ManageAttendancePanel extends JPanel implements Refreshable { // inheritance (is a JPanel) + interface (can refresh)
    private static final long serialVersionUID = 1L; // version id for serialization
    private static final String NOT_RECORDED = "Not recorded"; // text shown before attendance is taken
    private static final int STATUS_COL = 2; // index of the editable Attendance column

    private final AttendanceService service; // all data comes through the service
    private final JComboBox<ClassSession> classBox = new JComboBox<>(); // drop-down of completed classes
    private final JLabel infoLabel = new JLabel(" "); // shows details of the selected class
    private final JTextField searchField = new JTextField(14); // student search input
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Student ID", "Student Name", "Attendance", "Last Recorded"}, 0) { // table data with 4 columns
        private static final long serialVersionUID = 1L; // version id for serialization

        @Override // overrides the parent method (polymorphism)
        public boolean isCellEditable(int row, int column) { // decides which cells can be edited
            return column == STATUS_COL; // only the Attendance column is editable
        } // end of method
    }; // end of anonymous subclass
    private final JTable table = new JTable(model); // table that displays the model
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model); // supports sorting and search filter
    private boolean loading; // true while the class list is refilled, so events are ignored

    public ManageAttendancePanel(AttendanceService service) { // constructor builds the screen
        this.service = service; // keep the service
        setLayout(new BorderLayout(8, 8)); // main layout with 8px gaps
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // padding around the panel

        // top: class selection
        JPanel top = new JPanel(new BorderLayout(6, 6)); // holds the class picker, info and search
        JPanel pick = new JPanel(new FlowLayout(FlowLayout.LEFT)); // row for the class picker
        pick.add(new JLabel("Completed class:")); // label for the drop-down
        classBox.setPrototypeDisplayValue(null); // no fixed width for the drop-down
        pick.add(classBox); // class drop-down
        JButton reload = new JButton("Reload"); // reloads data from the files
        pick.add(reload); // add the button
        top.add(pick, BorderLayout.NORTH); // picker row on top
        top.add(infoLabel, BorderLayout.CENTER); // class details under it

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT)); // row for the student search
        searchRow.add(new JLabel("Search student (ID or name):")); // label
        searchRow.add(searchField); // search input
        top.add(searchRow, BorderLayout.SOUTH); // search row at the bottom of the top area
        add(top, BorderLayout.NORTH); // whole top area at the top

        // centre: student table
        UiUtil.styleTable(table); // apply the shared table look
        table.setRowSorter(sorter); // enable sorting and filtering
        table.getColumnModel().getColumn(STATUS_COL).setCellEditor(new DefaultCellEditor(
                new JComboBox<>(new String[]{NOT_RECORDED, "Present", "Absent", "Late"}))); // drop-down inside the cell
        add(new JScrollPane(table), BorderLayout.CENTER); // scrollable table in the middle

        // bottom: actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT)); // button row
        JButton allPresent = new JButton("Mark All Present"); // quick fill
        JButton discard = new JButton("Discard Changes"); // reload from file
        JButton save = new JButton("Save Attendance"); // write to file
        actions.add(allPresent); // add the button
        actions.add(discard); // add the button
        actions.add(save); // add the button
        add(actions, BorderLayout.SOUTH); // at the bottom

        // events
        reload.addActionListener(e -> refresh()); // Reload button refreshes everything
        classBox.addActionListener(e -> { // runs when another class is chosen
            if (!loading) { // ignore changes caused by refilling the list
                loadStudents(); // show the new class's students
            } // end of if
        }); // end of class selection handler
        searchField.getDocument().addDocumentListener(new DocumentListener() { // reacts to every keystroke
            @Override
            public void insertUpdate(DocumentEvent e) { // text added
                applyFilter(); // update visible rows
            } // end of method

            @Override
            public void removeUpdate(DocumentEvent e) { // text removed
                applyFilter(); // update visible rows
            } // end of method

            @Override
            public void changedUpdate(DocumentEvent e) { // attribute change (required by the interface)
                applyFilter(); // update visible rows
            } // end of method
        }); // end of search listener
        allPresent.addActionListener(e -> markAllPresent()); // Mark All Present button
        discard.addActionListener(e -> loadStudents()); // Discard reloads the saved data
        save.addActionListener(e -> save()); // Save button

        refresh(); // fill the screen when it opens
    } // end of constructor

    @Override // implements Refreshable
    public void refresh() { // reloads classes and students from the files
        loading = true; // pause the selection event
        Object previous = classBox.getSelectedItem(); // remember the chosen class
        classBox.removeAllItems(); // clear the drop-down
        List<ClassSession> classes = service.getEligibleClasses(); // completed, non-cancelled classes
        for (ClassSession c : classes) { // add each class
            classBox.addItem(c); // drop-down item
        } // end of for loop
        if (previous instanceof ClassSession) { // try to keep the previous selection
            for (ClassSession c : classes) { // search the new list
                if (c.getId().equals(((ClassSession) previous).getId())) { // same class id
                    classBox.setSelectedItem(c); // select it again
                } // end of if
            } // end of for loop
        } // end of if
        loading = false; // resume the selection event
        loadStudents(); // fill the table for the selected class
    } // end of method

    // Fills the table with the registered students of the selected class and their current status
    private void loadStudents() {
        if (table.isEditing()) { // a cell is being edited
            table.getCellEditor().cancelCellEditing(); // discard the unfinished edit
        } // end of if
        model.setRowCount(0); // clear the table
        ClassSession session = (ClassSession) classBox.getSelectedItem(); // chosen class
        if (session == null) { // no completed class exists
            infoLabel.setText("No completed classes are available for attendance yet."); // explain the empty screen
            return; // nothing to load
        } // end of if
        List<StudentInfo> students = service.getRegisteredStudents(session.getId()); // booked students
        Map<String, AttendanceRecord> records = service.recordsForClass(session.getId()); // existing attendance
        for (StudentInfo s : students) { // one table row per student
            AttendanceRecord r = records.get(s.getId()); // existing record or null
            model.addRow(new Object[]{
                s.getId(), s.getName(),
                r == null ? NOT_RECORDED : r.getStatus().getLabel(), // status or "Not recorded"
                r == null ? "-" : r.getRecordedAt().format(AppConfig.DATETIME_FMT)}); // time or "-"
        } // end of for loop
        int recorded = 0; // number of students that already have attendance
        for (StudentInfo s : students) { // count them
            if (records.containsKey(s.getId())) { // has a record
                recorded++; // count it
            } // end of if
        } // end of for loop
        infoLabel.setText("<html>" + session.getDiscipline() + " by " + session.getInstructorName() + " on "
                + session.getDate() + " | Registered students: " + students.size()
                + " | Attendance recorded: " + recorded + "</html>"); // summary of the class
    } // end of method

    // Hides rows whose student id or name does not contain the typed text
    private void applyFilter() {
        String text = searchField.getText().trim(); // typed search text
        if (text.isEmpty()) { // nothing typed
            sorter.setRowFilter(null); // show all rows
        } else { // something typed
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text), 0, 1)); // case-insensitive match in columns 0 and 1
        } // end of if-else
    } // end of method

    // Sets every student's status to Present (the officer can still change individual rows)
    private void markAllPresent() {
        if (table.isEditing()) { // a cell is being edited
            table.getCellEditor().stopCellEditing(); // finish the edit first
        } // end of if
        for (int i = 0; i < model.getRowCount(); i++) { // every row
            model.setValueAt("Present", i, STATUS_COL); // set the status cell
        } // end of for loop
    } // end of method

    // Collects the chosen statuses and saves them (adds new records, updates changed ones)
    private void save() {
        if (table.isEditing()) { // a cell is being edited
            table.getCellEditor().stopCellEditing(); // commit the edit before reading values
        } // end of if
        try { // validation errors are reported to the user
            ClassSession session = Validator.requireNotNull((ClassSession) classBox.getSelectedItem(), "Class"); // class must be chosen
            Map<String, AttendanceStatus> entries = new LinkedHashMap<>(); // studentId -> status to save
            int pending = 0; // students still without attendance
            for (int i = 0; i < model.getRowCount(); i++) { // read every row
                String value = String.valueOf(model.getValueAt(i, STATUS_COL)); // status text in the table
                if (NOT_RECORDED.equals(value)) { // not chosen yet
                    pending++; // count it
                } else { // a status was chosen
                    entries.put(String.valueOf(model.getValueAt(i, 0)), AttendanceStatus.fromText(value)); // student id and enum
                } // end of if-else
            } // end of for loop
            if (entries.isEmpty()) { // nothing chosen at all
                throw new ValidationException("Choose Present, Absent or Late for at least one student."); // reject
            } // end of if
            int[] result = service.saveAttendance(session.getId(), entries); // service validates and writes the file
            String msg = "Saved: " + result[0] + " new, " + result[1] + " updated."; // confirmation text
            if (pending > 0) { // some students were left out
                msg += "\n" + pending + " student(s) still have no attendance recorded."; // remind the officer
            } // end of if
            UiUtil.info(this, msg); // show the confirmation pop-up
            loadStudents(); // reload so the table shows the saved data
        } catch (ValidationException ex) { // a rule was broken
            UiUtil.error(this, ex.getMessage()); // show the message in a pop-up
        } // end of try-catch
    } // end of method
} // end of class
