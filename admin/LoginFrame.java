package sdams.admin;

import javax.swing.*;
import java.awt.*;

// Simple login screen (username: admin, password: admin123)
public class LoginFrame extends JFrame {
    private JTextField txtUser = new JTextField();
    private JPasswordField txtPass = new JPasswordField();

    public LoginFrame() {
        setTitle("SDAMS - Administrator Login");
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

    private void login() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());

        if (user.equals("admin") && pass.equals("admin123")) {
            dispose();
            new AdminFrame().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Wrong username or password.");
        }
    }
}
