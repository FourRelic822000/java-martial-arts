package sdams.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

// Payment Records: view and search/filter only (admin cannot edit payments)
public class PaymentPanel extends JPanel {
    private static final String FILE = "data/payments.txt";
    private ArrayList<Payment> paymentList = new ArrayList<>();

    private JTextField txtSearch = new JTextField(15);
    private DefaultTableModel model;

    public PaymentPanel() {
        setLayout(new BorderLayout(5, 5));

        // ----- top: search -----
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSearch = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");
        searchPanel.add(new JLabel("Filter (Student ID / Name / Class):"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);
        add(searchPanel, BorderLayout.NORTH);

        // ----- centre: table -----
        String[] columns = {"Payment ID", "Student ID", "Student Name", "Class", "Amount (RM)", "Date"};
        model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSearch.addActionListener(e -> searchPayment());
        btnShowAll.addActionListener(e -> {
            txtSearch.setText("");
            showTable(paymentList);
        });

        createSampleDataIfNeeded();
        loadFromFile();
        showTable(paymentList);
    }

    // The student module will normally write payments.txt.
    // If the file does not exist yet, create a few samples for testing.
    private void createSampleDataIfNeeded() {
        if (!new java.io.File(FILE).exists()) {
            ArrayList<String> sample = new ArrayList<>();
            sample.add("P001|S001|Aisha Rahman|Karate Basic|50.00|2026-11-01");
            sample.add("P002|S002|Daniel Lim|Judo Beginner|60.00|2026-11-03");
            sample.add("P003|S001|Aisha Rahman|MMA Intro|80.00|2026-11-10");
            sample.add("P004|S003|Priya Nair|Taekwondo Basic|55.00|2026-11-15");
            FileHelper.writeLines(FILE, sample);
        }
    }

    private void loadFromFile() {
        paymentList.clear();
        for (String line : FileHelper.readLines(FILE)) {
            String[] p = line.split("\\|");
            if (p.length == 6) {
                try {
                    paymentList.add(new Payment(p[0], p[1], p[2], p[3],
                            Double.parseDouble(p[4]), p[5]));
                } catch (NumberFormatException e) {
                    System.out.println("Bad amount in line: " + line);
                }
            }
        }
    }

    private void showTable(ArrayList<Payment> list) {
        model.setRowCount(0);
        for (Payment p : list) {
            model.addRow(new Object[]{p.getPaymentId(), p.getStudentId(), p.getStudentName(),
                    p.getClassName(), String.format("%.2f", p.getAmount()), p.getDate()});
        }
    }

    private void searchPayment() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        ArrayList<Payment> result = new ArrayList<>();
        for (Payment p : paymentList) {
            if (p.getStudentId().toLowerCase().contains(keyword)
                    || p.getStudentName().toLowerCase().contains(keyword)
                    || p.getClassName().toLowerCase().contains(keyword)) {
                result.add(p);
            }
        }
        showTable(result);
        if (result.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No payment record found.");
        }
    }
}
