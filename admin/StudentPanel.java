package sdams.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

// Manage Students: add, view, search, update, delete
public class StudentPanel extends JPanel {
    private static final String FILE = "data/students.txt";
    private ArrayList<Student> studentList = new ArrayList<>();

    private JTextField txtId = new JTextField();
    private JTextField txtName = new JTextField();
    private JTextField txtPhone = new JTextField();
    private JTextField txtEmail = new JTextField();
    private JComboBox<String> cboDiscipline =
            new JComboBox<>(new String[]{"Karate", "Judo", "Taekwondo", "MMA", "Other"});
    private JTextField txtSearch = new JTextField(15);

    private DefaultTableModel model;
    private JTable table;

    public StudentPanel() {
        setLayout(new BorderLayout(5, 5));

        // ----- top: search -----
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSearch = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");
        searchPanel.add(new JLabel("Search (ID / Name / Discipline):"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);
        add(searchPanel, BorderLayout.NORTH);

        // ----- centre: table -----
        String[] columns = {"ID", "Name", "Phone", "Email", "Discipline"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ----- bottom: form + buttons -----
        JPanel form = new JPanel(new GridLayout(3, 4, 5, 5));
        form.add(new JLabel("Student ID:"));
        form.add(txtId);
        form.add(new JLabel("Name:"));
        form.add(txtName);
        form.add(new JLabel("Phone:"));
        form.add(txtPhone);
        form.add(new JLabel("Email:"));
        form.add(txtEmail);
        form.add(new JLabel("Discipline:"));
        form.add(cboDiscipline);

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
        btnAdd.addActionListener(e -> addStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnClear.addActionListener(e -> clearFields());
        btnSearch.addActionListener(e -> searchStudent());
        btnShowAll.addActionListener(e -> {
            txtSearch.setText("");
            showTable(studentList);
        });

        // click a row -> fill the form
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtId.setText(model.getValueAt(row, 0).toString());
                txtName.setText(model.getValueAt(row, 1).toString());
                txtPhone.setText(model.getValueAt(row, 2).toString());
                txtEmail.setText(model.getValueAt(row, 3).toString());
                cboDiscipline.setSelectedItem(model.getValueAt(row, 4).toString());
            }
        });

        loadFromFile();
        showTable(studentList);
    }

    // ---------- file ----------
    private void loadFromFile() {
        studentList.clear();
        for (String line : FileHelper.readLines(FILE)) {
            String[] p = line.split("\\|");
            if (p.length == 5) {
                studentList.add(new Student(p[0], p[1], p[2], p[3], p[4]));
            }
        }
    }

    private void saveToFile() {
        ArrayList<String> lines = new ArrayList<>();
        for (Student s : studentList) {
            lines.add(s.toFileString());
        }
        FileHelper.writeLines(FILE, lines);
    }

    // ---------- table ----------
    private void showTable(ArrayList<Student> list) {
        model.setRowCount(0);
        for (Student s : list) {
            model.addRow(new Object[]{s.getId(), s.getName(), s.getPhone(),
                    s.getEmail(), s.getDiscipline()});
        }
    }

    private Student findById(String id) {
        for (Student s : studentList) {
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
    private void addStudent() {
        if (!inputIsValid()) return;
        String id = txtId.getText().trim();
        if (findById(id) != null) {
            JOptionPane.showMessageDialog(this, "Student ID already exists.");
            return;
        }
        studentList.add(new Student(id, txtName.getText().trim(), txtPhone.getText().trim(),
                txtEmail.getText().trim(), cboDiscipline.getSelectedItem().toString()));
        saveToFile();
        showTable(studentList);
        clearFields();
        JOptionPane.showMessageDialog(this, "Student added.");
    }

    private void updateStudent() {
        if (!inputIsValid()) return;
        Student s = findById(txtId.getText().trim());
        if (s == null) {
            JOptionPane.showMessageDialog(this, "Student ID not found. (ID cannot be changed)");
            return;
        }
        s.setName(txtName.getText().trim());
        s.setPhone(txtPhone.getText().trim());
        s.setEmail(txtEmail.getText().trim());
        s.setDiscipline(cboDiscipline.getSelectedItem().toString());
        saveToFile();
        showTable(studentList);
        clearFields();
        JOptionPane.showMessageDialog(this, "Student updated.");
    }

    private void deleteStudent() {
        Student s = findById(txtId.getText().trim());
        if (s == null) {
            JOptionPane.showMessageDialog(this, "Please select a student from the table.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete " + s.getName() + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            studentList.remove(s);
            saveToFile();
            showTable(studentList);
            clearFields();
        }
    }

    private void searchStudent() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        ArrayList<Student> result = new ArrayList<>();
        for (Student s : studentList) {
            if (s.getId().toLowerCase().contains(keyword)
                    || s.getName().toLowerCase().contains(keyword)
                    || s.getDiscipline().toLowerCase().contains(keyword)) {
                result.add(s);
            }
        }
        showTable(result);
        if (result.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No student found.");
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        cboDiscipline.setSelectedIndex(0);
        table.clearSelection();
    }
}
