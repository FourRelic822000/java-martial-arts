package sdams.attendance.ui; // declares the package (folder) this file belongs to

import java.awt.Component; // base class of all visible AWT/Swing parts
import java.awt.Dimension; // holds a width and height pair

import javax.swing.JOptionPane; // ready-made pop-up message dialogs
import javax.swing.JTable; // Swing component that displays rows and columns
import javax.swing.table.DefaultTableModel; // standard table data holder (the "model" in MVC)

/** Small helpers shared by all panels. */
final class UiUtil { // final: this class cannot be extended (no subclasses allowed)
    private UiUtil() { // private constructor (encapsulation): nobody can create a UiUtil object
    } // end of constructor

    static void error(Component parent, String message) { // static helper: call as UiUtil.error(...)
        JOptionPane.showMessageDialog(parent, message, "Invalid input", JOptionPane.ERROR_MESSAGE); // show error pop-up
    } // end of method

    static void info(Component parent, String message) { // static helper to show an information pop-up
        JOptionPane.showMessageDialog(parent, message, "Attendance", JOptionPane.INFORMATION_MESSAGE); // show info pop-up
    } // end of method

    static DefaultTableModel readOnlyModel(String... columns) { // varargs: accepts any number of column names
        return new DefaultTableModel(columns, 0) { // anonymous subclass of DefaultTableModel (inheritance), 0 rows
            private static final long serialVersionUID = 1L; // version id used when serializing the object

            @Override // tells the compiler we are overriding a parent method
            public boolean isCellEditable(int row, int column) { // overridden method (polymorphism)
                return false; // no cell can be edited, so the table is read-only
            } // end of method
        }; // end of anonymous class and return statement
    } // end of method

    static void styleTable(JTable table) { // applies the same look to every table in the app
        table.setRowHeight(24); // make each row 24 pixels tall
        table.setFillsViewportHeight(true); // table fills the scroll area even with few rows
        table.getTableHeader().setReorderingAllowed(false); // stop users dragging columns around
        table.setPreferredScrollableViewportSize(new Dimension(800, 300)); // suggested visible size of the table
    } // end of method
} // end of class
