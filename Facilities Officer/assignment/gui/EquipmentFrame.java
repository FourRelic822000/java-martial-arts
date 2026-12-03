package assignment.gui;

import assignment.model.Equipment;
import assignment.service.EquipmentService;
import assignment.util.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EquipmentFrame extends JFrame {
    private String foId, foName;
    private EquipmentService service;
    
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JComboBox<String> cbSearchField;

    public EquipmentFrame(String foId, String foName) {
        this.foId = foId;
        this.foName = foName;
        this.service = new EquipmentService();

        initUI();
        loadData(service.getAll());
    }

    private void initUI() {
        setTitle("Equipment Inventory Management");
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
        
        cbSearchField = new JComboBox<>(new String[]{"Name", "ID"});
        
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
        topPanel.add(cbSearchField);
        topPanel.add(btnSearch);
        topPanel.add(btnClear);
        
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Name", "Category", "Quantity", "Price (RM)", "Condition", "Supplier", "Last Updated"};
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
                    int qty = (int) tableModel.getValueAt(row, 3);
                    String condition = (String) tableModel.getValueAt(row, 5);
                    
                    if (qty < 5) {
                        c.setForeground(UITheme.WARNING);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else if ("Damaged".equalsIgnoreCase(condition)) {
                        c.setForeground(Color.ORANGE);
                    } else {
                        c.setForeground(UITheme.TEXT);
                        c.setFont(c.getFont().deriveFont(Font.PLAIN));
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        bottomPanel.setBackground(UITheme.BACKGROUND);

        JButton btnAdd = createStyledButton("Add Equipment", UITheme.SUCCESS);
        JButton btnUpdate = createStyledButton("Update Selected", UITheme.ACCENT);
        JButton btnDelete = createStyledButton("Delete Selected", UITheme.WARNING);
        JButton btnRefresh = createStyledButton("Refresh", UITheme.SECONDARY);

        bottomPanel.add(btnAdd);
        bottomPanel.add(btnUpdate);
        bottomPanel.add(btnDelete);
        bottomPanel.add(btnRefresh);

        add(bottomPanel, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> {
            String keyword = txtSearch.getText();
            String field = cbSearchField.getSelectedItem().toString();
            loadData(service.search(keyword, field));
        });

        btnClear.addActionListener(e -> {
            txtSearch.setText("");
            loadData(service.getAll());
        });

        btnRefresh.addActionListener(e -> loadData(service.getAll()));

        btnAdd.addActionListener(e -> {
            EquipmentFormDialog dialog = new EquipmentFormDialog(this, service, () -> loadData(service.getAll()));
            dialog.setVisible(true);
        });

        btnUpdate.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an equipment to update.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String id = (String) tableModel.getValueAt(selectedRow, 0);
            Equipment eq = service.findById(id);
            if (eq != null) {
                EquipmentFormDialog dialog = new EquipmentFormDialog(this, service, eq, () -> loadData(service.getAll()));
                dialog.setVisible(true);
            }
        });

        btnDelete.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an equipment to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String id = (String) tableModel.getValueAt(selectedRow, 0);
            String name = (String) tableModel.getValueAt(selectedRow, 1);
            
            int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to delete " + name + " (" + id + ")?", 
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
                    
            if (confirm == JOptionPane.YES_OPTION) {
                if (service.delete(id)) {
                    JOptionPane.showMessageDialog(this, "Deleted successfully!");
                    loadData(service.getAll());
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(UITheme.BTN_FONT);
        btn.setFocusPainted(false);
        return btn;
    }

    private void loadData(List<Equipment> equipmentList) {
        tableModel.setRowCount(0);
        for (Equipment e : equipmentList) {
            Object[] row = {
                    e.getEquipmentId(),
                    e.getName(),
                    e.getCategory(),
                    e.getQuantity(),
                    String.format("%.2f", e.getUnitPrice()),
                    e.getCondition(),
                    e.getSupplier(),
                    e.getLastUpdated()
            };
            tableModel.addRow(row);
        }
    }
}