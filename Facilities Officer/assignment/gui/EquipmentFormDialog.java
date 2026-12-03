package assignment.gui;

import assignment.model.Equipment;
import assignment.service.EquipmentService;
import assignment.util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class EquipmentFormDialog extends JDialog {
    private EquipmentService service;
    private Equipment existingEquipment;
    private Runnable onSuccessCallback;

    private JTextField txtId, txtName, txtQty, txtPrice, txtSupplier;
    private JComboBox<String> cbCategory, cbCondition;
    private JButton btnSave, btnCancel;

    public EquipmentFormDialog(Frame owner, EquipmentService service, Runnable onSuccessCallback) {
        super(owner, "Add New Equipment", true);
        this.service = service;
        this.onSuccessCallback = onSuccessCallback;
        this.existingEquipment = null;
        initUI();
        txtId.setText(service.generateNextId());
        txtId.setEditable(false);
    }

    public EquipmentFormDialog(Frame owner, EquipmentService service, Equipment equipment, Runnable onSuccessCallback) {
        super(owner, "Update Equipment", true);
        this.service = service;
        this.existingEquipment = equipment;
        this.onSuccessCallback = onSuccessCallback;
        initUI();
        fillForm(equipment);
        txtId.setEditable(false);
    }

    private void initUI() {
        setSize(400, 450);
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BACKGROUND);

        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        formPanel.setBackground(UITheme.BACKGROUND);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        formPanel.add(createLabel("Equipment ID:"));
        txtId = new JTextField();
        txtId.setEditable(false);
        formPanel.add(txtId);

        formPanel.add(createLabel("Name:"));
        txtName = new JTextField();
        formPanel.add(txtName);

        formPanel.add(createLabel("Category:"));
        cbCategory = new JComboBox<>(new String[]{"Mat", "Bag", "Glove", "Uniform", "Other"});
        formPanel.add(cbCategory);

        formPanel.add(createLabel("Quantity:"));
        txtQty = new JTextField();
        formPanel.add(txtQty);

        formPanel.add(createLabel("Unit Price (RM):"));
        txtPrice = new JTextField();
        formPanel.add(txtPrice);

        formPanel.add(createLabel("Condition:"));
        cbCondition = new JComboBox<>(new String[]{"Good", "Fair", "Damaged"});
        formPanel.add(cbCondition);

        formPanel.add(createLabel("Supplier:"));
        txtSupplier = new JTextField();
        formPanel.add(txtSupplier);

        add(formPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnPanel.setBackground(UITheme.BACKGROUND);

        btnSave = new JButton("Save");
        btnSave.setBackground(UITheme.SUCCESS);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(UITheme.BTN_FONT);

        btnCancel = new JButton("Cancel");
        btnCancel.setBackground(UITheme.WARNING);
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setFont(UITheme.BTN_FONT);

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);
        add(btnPanel, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> save());
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.BODY_FONT);
        lbl.setForeground(UITheme.TEXT);
        return lbl;
    }

    private void fillForm(Equipment e) {
        txtId.setText(e.getEquipmentId());
        txtName.setText(e.getName());
        cbCategory.setSelectedItem(e.getCategory());
        txtQty.setText(String.valueOf(e.getQuantity()));
        txtPrice.setText(String.valueOf(e.getUnitPrice()));
        cbCondition.setSelectedItem(e.getCondition());
        txtSupplier.setText(e.getSupplier());
    }

    private void save() {
        String name = txtName.getText().trim();
        String supplier = txtSupplier.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name cannot be empty!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int qty;
        double price;
        try {
            qty = Integer.parseInt(txtQty.getText().trim());
            price = Double.parseDouble(txtPrice.getText().trim());
            if (qty < 0 || price < 0) {
                JOptionPane.showMessageDialog(this, "Quantity and Price cannot be negative!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be an integer, Price must be a number!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String category = cbCategory.getSelectedItem().toString();
        String condition = cbCondition.getSelectedItem().toString();
        String date = LocalDate.now().toString();

        Equipment newEq = new Equipment(txtId.getText(), name, category, qty, price, condition, supplier, date);

        boolean success;
        if (existingEquipment == null) {
            success = service.add(newEq);
        } else {
            success = service.update(newEq);
        }

        if (success) {
            JOptionPane.showMessageDialog(this, "Saved successfully!");
            if (onSuccessCallback != null) onSuccessCallback.run();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save. ID might already exist.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}