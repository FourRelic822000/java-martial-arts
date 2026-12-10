package sdams.attendance.ui; // declares the package (folder) this file belongs to

import java.awt.BorderLayout; // layout with NORTH, SOUTH, EAST, WEST, CENTER regions
import java.awt.Color; // represents an RGB colour
import java.awt.Font; // represents a text font

import javax.swing.BorderFactory; // factory for creating component borders
import javax.swing.JButton; // clickable button component
import javax.swing.JFrame; // top-level window
import javax.swing.JLabel; // component that shows text
import javax.swing.JPanel; // container used to group components
import javax.swing.JTabbedPane; // container that shows one tab at a time
import javax.swing.WindowConstants; // constants for window close behaviour

import sdams.attendance.service.AttendanceService; // business-logic class used by the screens

/**
 * Main window of the Attendance Officer role. It only shows this role's menu (three tabs).
 * The group's login screen opens it with: new AttendanceOfficerFrame(officerName, onLogout).setVisible(true)
 */
public class AttendanceOfficerFrame extends JFrame { // inheritance: our window IS-A JFrame
    private static final long serialVersionUID = 1L; // version id used when serializing the object

    public AttendanceOfficerFrame(String officerName) { // stand-alone use: logout just closes the window
        this(officerName, () -> { }); // constructor chaining with an empty logout action
    } // end of constructor

    public AttendanceOfficerFrame(String officerName, Runnable onLogout) { // used by the group login screen
        super("SDAMS - Attendance Officer"); // call the parent JFrame constructor to set the title
        AttendanceService service = new AttendanceService(officerName); // create the shared service object

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE); // closing the window ends the program
        setSize(980, 560); // window width and height in pixels
        setLocationRelativeTo(null); // centre the window on the screen
        setLayout(new BorderLayout()); // arrange child components by region

        JPanel header = new JPanel(new BorderLayout()); // top bar panel with its own BorderLayout
        header.setBackground(new Color(30, 41, 59)); // dark blue background (red, green, blue)
        header.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14)); // padding: top, left, bottom, right
        JLabel title = new JLabel("Self Defence Academy  |  Attendance Officer: " + officerName); // heading text
        title.setForeground(Color.WHITE); // white text colour
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f)); // bold copy of the font at size 15
        JButton logout = new JButton("Logout"); // button that closes this window
        header.add(title, BorderLayout.WEST); // put the title on the left of the header
        header.add(logout, BorderLayout.EAST); // put the logout button on the right
        add(header, BorderLayout.NORTH); // put the header at the top of the window

        final Refreshable[] screens = { // array typed by the interface (polymorphism: any Refreshable fits)
            new ManageAttendancePanel(service), new RecordsPanel(service), new ReportPanel(service)}; // three screens
        JTabbedPane tabs = new JTabbedPane(); // tab container for the three screens
        tabs.addTab("Manage Class Attendance", (JPanel) screens[0]); // cast back to JPanel to add as a tab
        tabs.addTab("Attendance Records", (JPanel) screens[1]); // second tab
        tabs.addTab("Attendance Report", (JPanel) screens[2]); // third tab
        tabs.addChangeListener(e -> screens[tabs.getSelectedIndex()].refresh()); // lambda: reload the chosen tab's data
        add(tabs, BorderLayout.CENTER); // tabs fill the main area of the window

        // In the full system this would return to the shared login screen.
        logout.addActionListener(e -> { // runs when Logout is clicked
            dispose(); // close this window
            onLogout.run(); // e.g. show the login screen again
        }); // end of listener
    } // end of constructor
} // end of class
