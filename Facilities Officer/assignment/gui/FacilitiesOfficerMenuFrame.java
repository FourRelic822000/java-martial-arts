package assignment.gui;

import assignment.util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class FacilitiesOfficerMenuFrame extends JFrame {
    
    private String currentOfficerId = "FO001";
    private String currentOfficerName = "John Smith";

    public FacilitiesOfficerMenuFrame() {
        this(() -> System.exit(0));   // stand-alone use: logout closes the program
    }

    public FacilitiesOfficerMenuFrame(Runnable onLogout) {
        setTitle("SDAMS - Facilities Officer Menu");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(UITheme.PRIMARY);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        
        JLabel titleLabel = new JLabel("Facilities Officer Portal");
        titleLabel.setFont(UITheme.TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel nameLabel = new JLabel("Welcome, " + currentOfficerName + " (" + currentOfficerId + ")");
        nameLabel.setFont(UITheme.BODY_FONT);
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(Box.createVerticalStrut(15));
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(nameLabel);
        headerPanel.add(Box.createVerticalStrut(15));
        
        add(headerPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(UITheme.BACKGROUND);
        buttonPanel.setLayout(new GridLayout(4, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        JButton btnEquipment = createMenuButton("1. Equipment Inventory Management");
        JButton btnProblems = createMenuButton("2. Facility Problem Management");
        JButton btnReports = createMenuButton("3. Equipment Stock Reports");
        JButton btnLogout = createMenuButton("4. Logout");

        buttonPanel.add(btnEquipment);
        buttonPanel.add(btnProblems);
        buttonPanel.add(btnReports);
        buttonPanel.add(btnLogout);

        add(buttonPanel, BorderLayout.CENTER);

        btnEquipment.addActionListener((ActionEvent e) -> {
            new EquipmentFrame(currentOfficerId, currentOfficerName).setVisible(true);
        });

        btnProblems.addActionListener((ActionEvent e) -> {
            new ProblemFrame(currentOfficerId, currentOfficerName).setVisible(true);
        });

        btnReports.addActionListener((ActionEvent e) -> {
            new StockReportFrame().setVisible(true);
        });

        btnLogout.addActionListener((ActionEvent e) -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                // close this menu and any Equipment / Problem / Report windows
                for (Window w : Window.getWindows()) {
                    w.dispose();
                }
                onLogout.run();
            }
        });
    }

    private JButton createMenuButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.BTN_FONT);
        btn.setBackground(Color.WHITE);
        btn.setForeground(UITheme.PRIMARY);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void main(String[] args) {

        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new FacilitiesOfficerMenuFrame().setVisible(true);
        });
    }
}