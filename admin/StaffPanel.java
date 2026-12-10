package sdams.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

// Manage Staff: add, view, search, update, delete (Instructor / Facilities Officer)
public class StaffPanel extends JPanel {
    private static final String FILE = "data/staff.txt";
    private ArrayList<Staff> staffList = new ArrayList<>();

    private JTextField txtId = new JTextField();
    private JTextField txtName = new JTextField();
    private JTextField txtPhone = new JTextField();
    private JTextField txtEmail = new JTextField();
    private JComboBox<String> cboRole =
            new JComboBox<>(new String[]{"Instructor", "Facilities Officer"});
    private JTextField txtSearch = new JTextField(15);

    private DefaultTableModel model;
    private JTable table;

    public StaffPanel() {
        setLayout(new BorderLayout(5, 5));

        // ----- top: search -----
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSearch = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");
        searchPanel.add(new JLabel("Search (ID / Name / Role):"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);
        add(searchPanel, BorderLayout.NORTH);

        // ----- centre: table -----
        String[] columns = {"ID", "Name", "Phone", "Email", "Role"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ----- bottom: form + buttons -----
        JPanel form = new JPanel(new GridLayout(3, 4, 5, 5));
        form.add(new JLabel("Staff ID:"));
        form.add(txtId);
        form.add(new JLabel("Name:"));
        form.add(txtName);
        form.add(new JLabel("Phone:"));
        form.add(txtPhone);
        form.add(new JLabel("Email:"));
        form.add(txtEmail);
        form.add(new JLabel("Role:"));
        form.add(cboRole);

        JPanel buttons = new JPanel(new FlowLayout());
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.add(form, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        // ----- button actions -----
        btnAdd.addActionListener(e -> addStaff());
        btnUpdate.addActionListener(e -> updateStaff());
        btnDelete.addActionListener(e -> deleteStaff());
        btnClear.addActionListener(e -> clearFields());
        btnSearch.addActionListener(e -> searchStaff());
        btnShowAll.addActionListener(e -> {
            txtSearch.setText("");
            showTable(staffList);
        });

        // click a row -> fill the form
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtId.setText(model.getValueAt(row, 0).toString());
                txtName.setText(model.getValueAt(row, 1).toString());
                txtPhone.setText(model.getValueAt(row, 2).toString());
                txtEmail.setText(model.getValueAt(row, 3).toString());
                cboRole.setSelectedItem(model.getValueAt(row, 4).toString());
            }
        });

        loadFromFile();
        showTable(staffList);
    }

    // ---------- file ----------
    private void loadFromFile() {
        staffList.clear();
        for (String line : FileHelper.readLines(FILE)) {
            String[] p = line.split("\\|");
            if (p.length == 5) {
                staffList.add(new Staff(p[0], p[1], p[2], p[3], p[4]));
            }
        }
    }

    private void saveToFile() {
        ArrayList<String> lines = new ArrayList<>();
        for (Staff s : staffList) {
            lines.add(s.toFileString());
        }
        FileHelper.writeLines(FILE, lines);
    }

    // ---------- table ----------
    private void showTable(ArrayList<Staff> list) {
        model.setRowCount(0);
        for (Staff s : list) {
            model.addRow(new Object[]{s.getId(), s.getName(), s.getPhone(),
                    s.getEmail(), s.getRole()});
        }
    }

    private Staff findById(String id) {
        for (Staff s : staffList) {
            if (s.getId().equalsIgnoreCase(id)) {
                return s;
            }
        }
        return null;
    }

    private boolean inputIsValid() {
        if (txtId.getText().trim().isEmpty() || txtName.getText().trim().isEmpty()
                || txtPhone.getText().trim().isEmpty() || txtEmail.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return false;
        }
        if (!txtEmail.getText().contains("@")) {
            JOptionPane.showMessageDialog(this, "Email must contain @.");
            return false;
        }
        if (txtId.getText().contains("|") || txtName.getText().contains("|")
                || txtPhone.getText().contains("|") || txtEmail.getText().contains("|")) {
            JOptionPane.showMessageDialog(this, "The character | is not allowed.");
            return false;
        }
        return true;
    }

    // ---------- operations ----------
    private void addStaff() {
        if (!inputIsValid()) return;
        String id = txtId.getText().trim();
        if (findById(id) != null) {
            JOptionPane.showMessageDialog(this, "Staff ID already exists.");
            return;
        }
        staffList.add(new Staff(id, txtName.getText().trim(), txtPhone.getText().trim(),
                txtEmail.getText().trim(), cboRole.getSelectedItem().toString()));
        saveToFile();
        showTable(staffList);
        clearFields();
        JOptionPane.showMessageDialog(this, "Staff added.");
    }

    private void updateStaff() {
        if (!inputIsValid()) return;
        Staff s = findById(txtId.getText().trim());
        if (s == null) {
            JOptionPane.showMessageDialog(this, "Staff ID not found. (ID cannot be changed)");
            return;
        }
        s.setName(txtName.getText().trim());
        s.setPhone(txtPhone.getText().trim());
        s.setEmail(txtEmail.getText().trim());
        s.setRole(cboRole.getSelectedItem().toString());
        saveToFile();
        showTable(staffList);
        clearFields();
        JOptionPane.showMessageDialog(this, "Staff updated.");
    }

    private void deleteStaff() {
        Staff s = findById(txtId.getText().trim());
        if (s == null) {
            JOptionPane.showMessageDialog(this, "Please select a staff from the table.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete " + s.getName() + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            staffList.remove(s);
            saveToFile();
            showTable(staffList);
            clearFields();
        }
    }

    private void searchStaff() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        ArrayList<Staff> result = new ArrayList<>();
        for (Staff s : staffList) {
            if (s.getId().toLowerCase().contains(keyword)
                    || s.getName().toLowerCase().contains(keyword)
                    || s.getRole().toLowerCase().contains(keyword)) {
                result.add(s);
            }
        }
        showTable(result);
        if (result.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No staff found.");
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        cboRole.setSelectedIndex(0);
        table.clearSelection();
    }
}
