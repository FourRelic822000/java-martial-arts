package sdams.admin;

import sdams.attendance.repository.SampleData;

import javax.swing.*;

// Start the program here
public class Main {
    public static void main(String[] args) {
        SampleData.createIfMissing();   // demo class/student/attendance files
        SwingUtilities.invokeLater(() -> {
            try {
                // Nimbus keeps the button colours used by the Facilities Officer screens
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {
                // fall back to the default look and feel
            }
            new LoginFrame().setVisible(true);
        });
    }
}
