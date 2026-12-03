package assignment.gui;

import assignment.model.Equipment;
import assignment.service.EquipmentService;
import assignment.util.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class StockReportFrame extends JFrame {
    private EquipmentService service;
    
    private JTable table;
    private DefaultTableModel tableModel;
    
    private JLabel lblTotalTypes;
    private JLabel lblTotalQty;
    private JLabel lblTotalValue;
    
    private JTextField txtSearch;
    private JComboBox<String> cbCategoryFilter;
    private JComboBox<String> cbConditionFilter;

    public StockReportFrame() {
        this.service = new EquipmentService();
        initUI();
        loadDataAndStats(service.getAll());
    }

    private void initUI() {
        setTitle("Equipment Stock Reports");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BACKGROUND);

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setBackground(UITheme.BACKGROUND);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel card1 = createStatCard("Total Equipment Types", "0");
        lblTotalTypes = (JLabel) ((JPanel) card1.getComponent(1)).getComponent(0);

        JPanel card2 = createStatCard("Total Quantity in Stock", "0");
        lblTotalQty = (JLabel) ((JPanel) card2.getComponent(1)).getComponent(0);

        JPanel card3 = createStatCard("Total Inventory Value", "RM 0.00");
        lblTotalValue = (JLabel) ((JPanel) card3.getComponent(1)).getComponent(0);

        statsPanel.add(card1);
        statsPanel.add(card2);
        statsPanel.add(card3);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBackground(UITheme.BACKGROUND);
        filterPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));

        filterPanel.add(new JLabel("Search ID/Name:"));
        txtSearch = new JTextField(12);
        filterPanel.add(txtSearch);

        filterPanel.add(new JLabel("Category:"));
        cbCategoryFilter = new JComboBox<>(new String[]{"All", "Mat", "Bag", "Glove", "Uniform", "Other"});
        filterPanel.add(cbCategoryFilter);

        filterPanel.add(new JLabel("Condition:"));
        cbConditionFilter = new JComboBox<>(new String[]{"All", "Good", "Fair", "Damaged"});
        filterPanel.add(cbConditionFilter);

        JButton btnFilter = new JButton("Generate Report");
        btnFilter.setBackground(UITheme.PRIMARY);
        btnFilter.setForeground(Color.WHITE);
        btnFilter.setFont(UITheme.BTN_FONT);
        filterPanel.add(btnFilter);

        JButton btnReset = new JButton("Reset");
        btnReset.setBackground(UITheme.SECONDARY);
        btnReset.setForeground(Color.WHITE);
        btnReset.setFont(UITheme.BTN_FONT);
        filterPanel.add(btnReset);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.setBackground(UITheme.BACKGROUND);
        northPanel.add(statsPanel, BorderLayout.NORTH);
        northPanel.add(filterPanel, BorderLayout.CENTER);
        
        add(northPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Name", "Category", "Quantity", "Unit Price", "Total Value", "Condition"};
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

        add(new JScrollPane(table), BorderLayout.CENTER);

        btnFilter.addActionListener(e -> filterData());
        
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cbCategoryFilter.setSelectedIndex(0);
            cbConditionFilter.setSelectedIndex(0);
            loadDataAndStats(service.getAll());
        });
    }

    private JPanel createStatCard(String title, String initialValue) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xDDDDDD), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UITheme.BODY_FONT);
        lblTitle.setForeground(Color.GRAY);

        JPanel valuePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        valuePanel.setBackground(Color.WHITE);
        JLabel lblValue = new JLabel(initialValue);
        lblValue.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblValue.setForeground(UITheme.PRIMARY);
        valuePanel.add(lblValue);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valuePanel, BorderLayout.CENTER);

        return card;
    }

    private void filterData() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        String category = cbCategoryFilter.getSelectedItem().toString();
        String condition = cbConditionFilter.getSelectedItem().toString();

        List<Equipment> allData = service.getAll();
        
        List<Equipment> filtered = allData.stream()
                .filter(e -> keyword.isEmpty() 
                        || e.getEquipmentId().toLowerCase().contains(keyword) 
                        || e.getName().toLowerCase().contains(keyword))
                .filter(e -> "All".equals(category) || e.getCategory().equals(category))
                .filter(e -> "All".equals(condition) || e.getCondition().equals(condition))
                .collect(Collectors.toList());

        loadDataAndStats(filtered);
    }

    private void loadDataAndStats(List<Equipment> list) {
        tableModel.setRowCount(0);
        int totalQty = 0;
        double totalValue = 0.0;

        for (Equipment e : list) {
            totalQty += e.getQuantity();
            totalValue += e.getTotalValue();

            Object[] row = {
                    e.getEquipmentId(),
                    e.getName(),
                    e.getCategory(),
                    e.getQuantity(),
                    String.format("%.2f", e.getUnitPrice()),
                    String.format("%.2f", e.getTotalValue()),
                    e.getCondition()
            };
            tableModel.addRow(row);
        }

        lblTotalTypes.setText(String.valueOf(list.size()));
        lblTotalQty.setText(String.valueOf(totalQty));
        lblTotalValue.setText(String.format("RM %.2f", totalValue));
    }
}