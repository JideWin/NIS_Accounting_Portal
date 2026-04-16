package com.nis.portal.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import com.nis.portal.db.IncomeDAO;
import com.nis.portal.db.IncomeHeadDAO;
import com.nis.portal.model.IncomeHead;

import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.*;

public class IncomeDialog extends JDialog {

    private DatePicker dpStartDate, dpEndDate;
    private JComboBox<String> cbGroup;
    private JComboBox<IncomeHead> cbHead;
    private JTextField txtAmount;
    
    private String existingPeriod;
    private IncomeHead targetHead; 
    private double currentAmount;
    private boolean isSaved = false;
    private String savedPeriod = "";
    private List<IncomeHead> allHeads;

    public IncomeDialog(Window owner, String existingPeriod, IncomeHead targetHead, double currentAmount) {
        super(owner, targetHead == null ? "Set Revenue Target" : "Update Target", ModalityType.APPLICATION_MODAL);
        this.existingPeriod = existingPeriod; this.targetHead = targetHead; this.currentAmount = currentAmount;
        setSize(550, 500); setLocationRelativeTo(owner); setLayout(new BorderLayout());
        allHeads = IncomeHeadDAO.getAllHeads();
        initComponents();
        if (targetHead != null) populateFieldsForUpdate();
        else if (existingPeriod != null) preselectPeriod(existingPeriod);
    }

    private void initComponents() {
        JPanel form = new JPanel(new GridBagLayout()); form.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints(); gbc.insets = new Insets(10, 5, 5, 5); gbc.fill = GridBagConstraints.HORIZONTAL; gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.0;

        DatePickerSettings ds1 = new DatePickerSettings(); ds1.setFormatForDatesCommonEra("yyyy-MM-dd"); dpStartDate = new DatePicker(ds1);
        DatePickerSettings ds2 = new DatePickerSettings(); ds2.setFormatForDatesCommonEra("yyyy-MM-dd"); dpEndDate = new DatePicker(ds2);

        form.add(new JLabel("Target Start Date:"), gbc); gbc.gridy++; form.add(dpStartDate, gbc);
        gbc.gridy++; form.add(new JLabel("Target End Date:"), gbc); gbc.gridy++; form.add(dpEndDate, gbc);

        gbc.gridy++; gbc.insets = new Insets(15, 5, 5, 5); form.add(new JLabel("Income Source Group:"), gbc);
        cbGroup = new JComboBox<>(); gbc.gridy++; gbc.insets = new Insets(0, 5, 5, 5); form.add(cbGroup, gbc);

        gbc.gridy++; form.add(new JLabel("Specific Income Title:"), gbc);
        cbHead = new JComboBox<>();
        cbHead.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof IncomeHead) setText(((IncomeHead) value).getHeadName()); return this;
            }
        });
        gbc.gridy++; form.add(cbHead, gbc);

        cbGroup.removeAllItems(); Set<String> groups = new TreeSet<>();
        for (IncomeHead h : allHeads) groups.add(h.getGroupName());
        for (String g : groups) cbGroup.addItem(g);
        cbGroup.addActionListener(e -> updateHeadDropdown()); updateHeadDropdown();

        gbc.gridy++; form.add(new JLabel("Target Amount (NGN):"), gbc);
        txtAmount = new JTextField(); txtAmount.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "e.g. 5000000");
        gbc.gridy++; form.add(txtAmount, gbc);

        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10)); buttons.setBorder(BorderFactory.createEmptyBorder(0, 20, 15, 20));
        JButton btnCancel = new JButton("Cancel"); JButton btnSave = new JButton("Save Target");
        btnSave.setForeground(Color.WHITE); btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.putClientProperty(FlatClientProperties.STYLE, "background: #10B981; borderWidth: 0; arc: 10; padding: 8, 20, 8, 20;");
        btnCancel.addActionListener(e -> dispose()); btnSave.addActionListener(e -> saveRecord());
        buttons.add(btnCancel); buttons.add(btnSave); add(buttons, BorderLayout.SOUTH);
    }

    private void updateHeadDropdown() {
        cbHead.removeAllItems(); String g = (String) cbGroup.getSelectedItem();
        if (g != null) for (IncomeHead h : allHeads) if (h.getGroupName().equals(g)) cbHead.addItem(h);
    }

    private void preselectPeriod(String p) {
        try { String[] pts = p.split(" TO "); dpStartDate.setDate(LocalDate.parse(pts[0].trim())); dpEndDate.setDate(LocalDate.parse(pts[1].trim())); } catch (Exception e) { }
    }

    private void populateFieldsForUpdate() {
        preselectPeriod(existingPeriod); cbGroup.setSelectedItem(targetHead.getGroupName()); cbGroup.setEnabled(false); 
        for (int i = 0; i < cbHead.getItemCount(); i++) if (cbHead.getItemAt(i).getId() == targetHead.getId()) { cbHead.setSelectedIndex(i); break; }
        cbHead.setEnabled(false); txtAmount.setText(String.format("%.0f", currentAmount));
    }

    private void saveRecord() {
        try {
            if (dpStartDate.getDate() == null || dpEndDate.getDate() == null) throw new Exception("Please select valid dates.");
            IncomeHead h = (IncomeHead) cbHead.getSelectedItem();
            if (h == null) throw new Exception("Please select a valid Title.");
            double amt = Double.parseDouble(txtAmount.getText().trim().replace(",", ""));
            savedPeriod = dpStartDate.getDate().toString() + " TO " + dpEndDate.getDate().toString();
            IncomeDAO.saveTarget(h.getId(), savedPeriod, amt);
            isSaved = true; dispose();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    }

    public boolean isSaved() { return isSaved; }
    public String getSavedPeriod() { return savedPeriod; }
}