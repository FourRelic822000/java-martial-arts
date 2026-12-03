package sdams.admin;

import javax.swing.*;
import java.awt.*;

// Main window for the Administrator: 3 tabs
public class AdminFrame extends JFrame {

    public AdminFrame() {
        setTitle("SDAMS - Administrator");
        setSize(800, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Manage Staff", new StaffPanel());
        tabs.addTab("Manage Students", new StudentPanel());
        tabs.addTab("Payment Records", new PaymentPanel());

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnLogout);

        add(tabs, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }
}
