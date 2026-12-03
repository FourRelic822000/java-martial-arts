package assignment.gui;

import assignment.model.FacilityProblem;
import assignment.service.ProblemService;

import javax.swing.*;
import java.awt.*;

public class ProblemUpdateDialog extends JDialog {
    private ProblemService service;
    private FacilityProblem problem;
    private String currentOfficerId;
    private Runnable onSuccessCallback;

    private JComboBox<String> cbNewStatus;
    private JTextArea txtNote;
    private JButton btnSave, btnCancel;

    public ProblemUpdateDialog(Frame owner, ProblemService service, FacilityProblem problem, 
                               String currentOfficerId, Runnable onSuccessCallback) {
        super(owner, "Update Facility Problem", true);
        this.service = service;
        this.problem = problem;
        this.currentOfficerId = currentOfficerId;
        this.onSuccessCallback = onSuccessCallback;
        
        initUI();
    }

    private void initUI() {
        setSize(450, 400);
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout());

        JPanel infoPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        infoPanel.add(new JLabel("Problem ID: " + problem.getProblemId()));
        infoPanel.add(new JLabel("Type: " + problem.getProblemType()));
        infoPanel.add(new JLabel("Reported By: " + problem.getReportedBy()));
        
        JTextArea descArea = new JTextArea(problem.getDescription());
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        infoPanel.add(new JScrollPane(descArea));

        add(infoPanel, BorderLayout.NORTH);

        JPanel actionPanel = new JPanel(new GridBagLayout());
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        actionPanel.add(new JLabel("New Status:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        cbNewStatus = new JComboBox<>();

        if ("Pending".equals(problem.getStatus())) {
            cbNewStatus.addItem("In Progress");
            cbNewStatus.addItem("Resolved");
        } else if ("In Progress".equals(problem.getStatus())) {
            cbNewStatus.addItem("Resolved");
        }
        actionPanel.add(cbNewStatus, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        actionPanel.add(new JLabel("Resolution Note (Required):"), gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.weightx = 1.0; gbc.weighty = 1.0;
        txtNote = new JTextArea(5, 20);
        txtNote.setLineWrap(true);
        txtNote.setWrapStyleWord(true);
        actionPanel.add(new JScrollPane(txtNote), gbc);

        add(actionPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnSave = new JButton("Save Update");
        btnCancel = new JButton("Cancel");
        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);
        add(btnPanel, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> save());
    }

    private void save() {
        String newStatus = (String) cbNewStatus.getSelectedItem();
        String note = txtNote.getText().trim();

        if (newStatus == null) {
            JOptionPane.showMessageDialog(this, "No valid status transition available.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (note.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a resolution note.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean success = service.updateStatus(problem.getProblemId(), newStatus, currentOfficerId, note);

        if (success) {
            JOptionPane.showMessageDialog(this, "Problem status updated successfully!");
            if (onSuccessCallback != null) onSuccessCallback.run(); // Refresh table
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update status. Invalid transition.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}