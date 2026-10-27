package sdams.attendance.ui; // this class belongs to the ui package

import java.awt.BorderLayout; // layout with NORTH, SOUTH, CENTER regions
import java.awt.FlowLayout; // layout that places components in a row
import java.util.List; // List interface

import javax.swing.BorderFactory; // creates borders
import javax.swing.JButton; // clickable button
import javax.swing.JComboBox; // drop-down list
import javax.swing.JLabel; // text label
import javax.swing.JPanel; // container for components
import javax.swing.JScrollPane; // adds scroll bars around a component
import javax.swing.JTable; // table component
import javax.swing.JTextField; // single-line text input
import javax.swing.table.DefaultTableModel; // table data holder

import sdams.attendance.model.SummaryRow; // one report line
import sdams.attendance.service.AttendanceService; // business logic
import sdams.attendance.util.ValidationException; // validation error type

/** Attendance Report: totals of present, late and absent by student or by class. */
public class ReportPanel extends JPanel implements Refreshable { // inheritance (is a JPanel) + interface (can refresh)
    private static final long serialVersionUID = 1L; // version id for serialization

    private final AttendanceService service; // all data comes through the service
    private final JComboBox<String> groupBox = new JComboBox<>(new String[]{"By Student", "By Class"}); // choose grouping
    private final JTextField searchField = new JTextField(16); // keyword filter input
    private final DefaultTableModel model = UiUtil.readOnlyModel("ID", "Name / Class", "Total Recorded",
            "Present", "Late", "Absent", "Attendance Rate"); // read-only table data with these columns
    private final JTable table = new JTable(model); // table that displays the model
    private final JLabel summaryLabel = new JLabel(" "); // overall totals line at the bottom

    public ReportPanel(AttendanceService service) { // constructor builds the screen
        this.service = service; // keep the service
        setLayout(new BorderLayout(8, 8)); // main layout with 8px gaps
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // padding around the panel

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT)); // toolbar row, left aligned
        top.add(new JLabel("Group:")); // label for the drop-down
        top.add(groupBox); // grouping choice
        top.add(new JLabel("Search (ID or name):")); // label for the search box
        top.add(searchField); // keyword input
        JButton generate = new JButton("Generate"); // builds the report
        JButton reset = new JButton("Reset"); // clears the keyword
        top.add(generate); // add the button
        top.add(reset); // add the button
        add(top, BorderLayout.NORTH); // toolbar at the top

        UiUtil.styleTable(table); // apply the shared table look
        table.setAutoCreateRowSorter(true); // click a header to sort
        add(new JScrollPane(table), BorderLayout.CENTER); // scrollable table in the middle
        add(summaryLabel, BorderLayout.SOUTH); // totals line at the bottom

        generate.addActionListener(e -> generate()); // Generate button builds the report
        reset.addActionListener(e -> { // Reset button
            searchField.setText(""); // clear the keyword
            generate(); // rebuild the full report
        }); // end of reset handler
        groupBox.addActionListener(e -> generate()); // changing the grouping rebuilds the report

        generate(); // show the report when the screen opens
    } // end of constructor

    @Override // implements Refreshable
    public void refresh() { // called when the tab is selected
        generate(); // reload the data
    } // end of method

    // Builds the report from the service and fills the table and the totals line
    private void generate() {
        try { // the service may reject invalid search text
            boolean byStudent = groupBox.getSelectedIndex() == 0; // first option means group by student
            List<SummaryRow> rows = service.buildReport(byStudent, searchField.getText()); // get report lines
            model.setRowCount(0); // clear the old rows
            int present = 0; // overall present total
            int late = 0; // overall late total
            int absent = 0; // overall absent total
            for (SummaryRow r : rows) { // add each report line
                model.addRow(new Object[]{r.getKey(), r.getLabel(), r.getTotal(), r.getPresent(), r.getLate(),
                    r.getAbsent(), String.format("%.1f%%", r.getAttendanceRate())}); // one table row, rate with 1 decimal
                present += r.getPresent(); // add to overall totals
                late += r.getLate(); // add to overall totals
                absent += r.getAbsent(); // add to overall totals
            } // end of for loop
            summaryLabel.setText("  Overall: " + (present + late + absent) + " records | Present " + present
                    + " | Late " + late + " | Absent " + absent
                    + "   (attendance rate counts Present and Late as attended)"); // totals and rate definition
        } catch (ValidationException ex) { // invalid search text
            UiUtil.error(this, ex.getMessage()); // show the message in a pop-up
        } // end of try-catch
    } // end of method
} // end of class
