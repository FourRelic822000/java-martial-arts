package sdams.admin;

import assignment.gui.FacilitiesOfficerMenuFrame;
import sdams.attendance.ui.AttendanceOfficerFrame;

import javax.swing.*;
import java.awt.*;

// Login screen for all roles (username / password):
//   Administrator      : admin      / admin123
//   Attendance Officer : attendance / attend123
//   Facilities Officer : facility   / facility123
public class LoginFrame extends JFrame {
    private JTextField txtUser = new JTextField();
    private JPasswordField txtPass = new JPasswordField();

    public LoginFrame() {
        setTitle("SDAMS - Login");
        setSize(350, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        form.add(new JLabel("Username:"));
        form.add(txtUser);
        form.add(new JLabel("Password:"));
        form.add(txtPass);

        JButton btnLogin = new JButton("Login");
        form.add(new JLabel(""));
        form.add(btnLogin);
        add(form);

        btnLogin.addActionListener(e -> login());
        txtPass.addActionListener(e -> login());   // press Enter to login
    }

    // Used by the other modules to come back here after logout
    private static void open() {
        new LoginFrame().setVisible(true);
    }

    private void login() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());

        if (user.equals("admin") && pass.equals("admin123")) {
            dispose();
            new AdminFrame().setVisible(true);
        } else if (user.equals("attendance") && pass.equals("attend123")) {
            dispose();
            new AttendanceOfficerFrame("Attendance Officer", LoginFrame::open).setVisible(true);
        } else if (user.equals("facility") && pass.equals("facility123")) {
            dispose();
            new FacilitiesOfficerMenuFrame(LoginFrame::open).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Wrong username or password.");
        }
    }
}
