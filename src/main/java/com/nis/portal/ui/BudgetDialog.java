package com.nis.portal.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import com.nis.portal.db.BudgetDAO;
import com.nis.portal.db.ExpenditureHeadDAO;
import com.nis.portal.model.ExpenditureHead;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class BudgetDialog extends JDialog {

    private DatePicker dpStartDate;
    private DatePicker dpEndDate;
    
    private JComboBox<String> cbGroup;
    private JComboBox<ExpenditureHead> cbHead;
    private JTextField txtAmount;
    
    private String existingPeriod;
    private ExpenditureHead targetHead; 
    private double currentAmount;
    private boolean isSaved = false;
    private String savedPeriod = "";
    private List<ExpenditureHead> allHeads;

    public BudgetDialog(Window owner, String existingPeriod, ExpenditureHead targetHead, double currentAmount) {
        super(owner, targetHead == null ? "Set Custom Budget Allocation" : "Update Custom Budget", ModalityType.APPLICATION_MODAL);
        this.existingPeriod = existingPeriod;
        this.targetHead = targetHead;
        this.currentAmount = currentAmount;
        
        setSize(550, 500); 
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        
        allHeads = ExpenditureHeadDAO.getAllHeads();
        initComponents();
        
        if (targetHead != null) populateFieldsForUpdate();
        else if (existingPeriod != null) preselectPeriod(existingPeriod);
    }

    private void initComponents() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.0;

        // --- DATE PICKERS ---
        DatePickerSettings startSettings = new DatePickerSettings();
        startSettings.setFormatForDatesCommonEra("yyyy-MM-dd");
        dpStartDate = new DatePicker(startSettings);
        
        DatePickerSettings endSettings = new DatePickerSettings();
        endSettings.setFormatForDatesCommonEra("yyyy-MM-dd");
        dpEndDate = new DatePicker(endSettings);

        formPanel.add(new JLabel("Budget Start Date:"), gbc);
        gbc.gridy++; formPanel.add(dpStartDate, gbc);

        gbc.gridy++; formPanel.add(new JLabel("Budget End Date:"), gbc);
        gbc.gridy++; formPanel.add(dpEndDate, gbc);

        // --- GROUP AND HEAD SELECTION ---
        gbc.gridy++; gbc.insets = new Insets(15, 5, 5, 5);
        formPanel.add(new JLabel("Main Group:"), gbc);
        cbGroup = new JComboBox<>();
        gbc.gridy++; gbc.insets = new Insets(0, 5, 5, 5);
        formPanel.add(cbGroup, gbc);

        gbc.gridy++; formPanel.add(new JLabel("Head Title:"), gbc);
        cbHead = new JComboBox<>();
        cbHead.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ExpenditureHead) setText(((ExpenditureHead) value).getHeadName());
                return this;
            }
        });
        gbc.gridy++; formPanel.add(cbHead, gbc);

        populateGroupDropdown();
        cbGroup.addActionListener(e -> updateHeadDropdown());
        if (cbGroup.getItemCount() > 0) updateHeadDropdown();

        // --- AMOUNT ---
        gbc.gridy++; formPanel.add(new JLabel("Allocated Amount (NGN):"), gbc);
        txtAmount = new JTextField();
        txtAmount.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "e.g. 500000");
        gbc.gridy++; formPanel.add(txtAmount, gbc);

        add(formPanel, BorderLayout.CENTER);

        // --- BUTTONS ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 15, 20));
        
        JButton btnCancel = new JButton("Cancel");
        JButton btnSave = new JButton("Save Budget");
        
        btnSave.setForeground(Color.WHITE);
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.putClientProperty(FlatClientProperties.STYLE, "background: #21A366; borderWidth: 0; arc: 10; padding: 8, 20, 8, 20;");

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> saveRecord());

        buttonPanel.add(btnCancel);
        buttonPanel.add(btnSave);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void populateGroupDropdown() {
        cbGroup.removeAllItems();
        Set<String> uniqueGroups = new TreeSet<>();
        for (ExpenditureHead head : allHeads) uniqueGroups.add(head.getGroupName());
        for (String group : uniqueGroups) cbGroup.addItem(group);
    }

    private void updateHeadDropdown() {
        cbHead.removeAllItems();
        String selectedGroup = (String) cbGroup.getSelectedItem();
        if (selectedGroup != null) {
            for (ExpenditureHead head : allHeads) {
                if (head.getGroupName().equals(selectedGroup)) cbHead.addItem(head);
            }
        }
    }

    private void preselectPeriod(String periodStr) {
        try {
            String[] parts = periodStr.split(" TO ");
            dpStartDate.setDate(LocalDate.parse(parts[0].trim()));
            dpEndDate.setDate(LocalDate.parse(parts[1].trim()));
        } catch (Exception e) { }
    }

    private void populateFieldsForUpdate() {
        preselectPeriod(existingPeriod);
        cbGroup.setSelectedItem(targetHead.getGroupName());
        cbGroup.setEnabled(false); 
        
        for (int i = 0; i < cbHead.getItemCount(); i++) {
            if (cbHead.getItemAt(i).getId() == targetHead.getId()) {
                cbHead.setSelectedIndex(i);
                break;
            }
        }
        cbHead.setEnabled(false);
        txtAmount.setText(String.format("%.0f", currentAmount));
    }

    private void saveRecord() {
        try {
            if (dpStartDate.getDate() == null || dpEndDate.getDate() == null) {
                throw new Exception("Please select both a Start Date and an End Date.");
            }
            if (dpEndDate.getDate().isBefore(dpStartDate.getDate())) {
                throw new Exception("End Date cannot be before Start Date.");
            }

            ExpenditureHead selectedHead = (ExpenditureHead) cbHead.getSelectedItem();
            if (selectedHead == null) throw new Exception("Please select a valid Head Title.");
            
            double amount = Double.parseDouble(txtAmount.getText().trim().replace(",", ""));
            
            // Output format: "YYYY-MM-DD TO YYYY-MM-DD"
            savedPeriod = dpStartDate.getDate().toString() + " TO " + dpEndDate.getDate().toString();

            BudgetDAO.saveBudget(selectedHead.getId(), savedPeriod, amount);
            isSaved = true;
            dispose();
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Amount. Please enter numbers only.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() { return isSaved; }
    public String getSavedPeriod() { return savedPeriod; }
}