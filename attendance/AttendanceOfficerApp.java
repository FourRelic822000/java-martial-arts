package sdams.attendance; // declares the package this class belongs to (namespacing)

import javax.swing.SwingUtilities; // imports the Swing helper used to run code on the UI thread
import javax.swing.UIManager; // imports the class that controls the Swing look and feel

import sdams.attendance.repository.SampleData; // imports the helper that creates sample data files
import sdams.attendance.ui.AttendanceOfficerFrame; // imports the main window class of the module

/** Stand-alone launcher for testing the Attendance Officer module. */
public class AttendanceOfficerApp { // public class: the entry point that starts the application
    public static void main(String[] args) { // main method: the JVM starts the program here
        SampleData.createIfMissing(); // calls a static method (abstraction: hides file creation details)
        SwingUtilities.invokeLater(() -> { // runs this lambda later on the Swing event thread
            try { // start of a block that may throw an exception
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); // use the OS look and feel
            } catch (Exception ignored) { // catches any exception so the app does not crash
                // fall back to the default look and feel
            } // end of catch
            String officer = args.length > 0 ? args[0] : "Attendance Officer"; // ternary: use argument or default name
            new AttendanceOfficerFrame(officer).setVisible(true); // creates the window object and shows it
        }); // end of lambda and invokeLater call
    } // end of method
} // end of class
