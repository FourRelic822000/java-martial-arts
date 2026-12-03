package assignment.gui;

import assignment.model.FacilityProblem;
import assignment.service.ProblemService;
import assignment.util.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProblemFrame extends JFrame {
    private String foId, foName;
    private ProblemService service;

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JComboBox<String> cbStatusFilter;

    public ProblemFrame(String foId, String foName) {
        this.foId = foId;
        this.foName = foName;
        this.service = new ProblemService();

        initUI();
        loadData(service.getAll());
    }

    private void initUI() {
        setTitle("Facility Problem Management");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BACKGROUND);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
        topPanel.setBackground(UITheme.BACKGROUND);

        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(UITheme.BODY_FONT);

        txtSearch = new JTextField(15);

        JLabel lblStatus = new JLabel("Status:");
        lblStatus.setFont(UITheme.BODY_FONT);
        cbStatusFilter = new JComboBox<>(new String[]{"All", "Pending", "In Progress", "Resolved"});

        JButton btnSearch = new JButton("Search");
        btnSearch.setBackground(UITheme.PRIMARY);
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFont(UITheme.BTN_FONT);

        JButton btnClear = new JButton("Clear");
        btnClear.setBackground(UITheme.SECONDARY);
        btnClear.setForeground(Color.WHITE);
        btnClear.setFont(UITheme.BTN_FONT);

        topPanel.add(lblSearch);
        topPanel.add(txtSearch);
        topPanel.add(lblStatus);
        topPanel.add(cbStatusFilter);
        topPanel.add(btnSearch);
        topPanel.add(btnClear);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Reported By", "Type", "Description", "Date", "Status", "Handled By", "Note", "Resolved Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFont(UITheme.BODY_FONT);
        table.setRowHeight(25);
        table.getTableHeader().setFont(UITheme.BTN_FONT);
        table.getTableHeader().setBackground(UITheme.PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String status = (String) tableModel.getValueAt(row, 5);
                    if ("Pending".equals(status)) {
                        c.setForeground(UITheme.WARNING);
                    } else if ("In Progress".equals(status)) {
                        c.setForeground(UITheme.ACCENT);
                    } else if ("Resolved".equals(status)) {
                        c.setForeground(UITheme.SUCCESS);
                    } else {
                        c.setForeground(UITheme.TEXT);
                    }
                }
                return c;
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        bottomPanel.setBackground(UITheme.BACKGROUND);

        JButton btnUpdate = new JButton("Update Selected Problem");
        btnUpdate.setBackground(UITheme.ACCENT);
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.setFont(UITheme.BTN_FONT);
        
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setBackground(UITheme.SECONDARY);
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFont(UITheme.BTN_FONT);

        bottomPanel.add(btnUpdate);
        bottomPanel.add(btnRefresh);
        add(bottomPanel, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> {
            String keyword = txtSearch.getText();
            String status = cbStatusFilter.getSelectedItem().toString();
            loadData(service.search(keyword, status));
        });

        btnClear.addActionListener(e -> {
            txtSearch.setText("");
            cbStatusFilter.setSelectedIndex(0);
            loadData(service.getAll());
        });

        btnRefresh.addActionListener(e -> loadData(service.getAll()));

        btnUpdate.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a problem to update.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String status = (String) tableModel.getValueAt(selectedRow, 5);
            if ("Resolved".equals(status)) {
                JOptionPane.showMessageDialog(this, "This problem is already Resolved and cannot be updated.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            String id = (String) tableModel.getValueAt(selectedRow, 0);
            
            FacilityProblem problem = service.getAll().stream()
                    .filter(p -> p.getProblemId().equals(id))
                    .findFirst().orElse(null);

            if (problem != null) {
                ProblemUpdateDialog dialog = new ProblemUpdateDialog(this, service, problem, foId, () -> loadData(service.getAll()));
                dialog.setVisible(true);
            }
        });
    }

    private void loadData(List<FacilityProblem> problemList) {
        tableModel.setRowCount(0);
        for (FacilityProblem p : problemList) {
            Object[] row = {
                    p.getProblemId(),
                    p.getReportedBy(),
                    p.getProblemType(),
                    p.getDescription(),
                    p.getReportDate(),
                    p.getStatus(),
                    p.getHandledBy(),
                    p.getResolutionNote(),
                    p.getResolvedDate()
            };
            tableModel.addRow(row);
        }
    }
}