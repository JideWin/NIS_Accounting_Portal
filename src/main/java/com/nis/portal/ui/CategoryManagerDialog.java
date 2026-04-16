package com.nis.portal.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.nis.portal.db.ExpenditureHeadDAO;
import com.nis.portal.db.IncomeHeadDAO;
import com.nis.portal.model.ExpenditureHead;
import com.nis.portal.model.IncomeHead;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import org.kordamp.ikonli.materialdesign.MaterialDesign;
import org.kordamp.ikonli.swing.FontIcon;

public class CategoryManagerDialog extends JDialog {

    private JComboBox<String> cbType;
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtGroup;
    private JTextField txtHead;
    private boolean madeChanges = false;

    public CategoryManagerDialog(Window owner) {
        super(owner, "Global Category Management", ModalityType.APPLICATION_MODAL);
        setSize(650, 600);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(0, 10));
        getContentPane().setBackground(new Color(248, 250, 252));
        
        initComponents();
        loadCategories();
    }

    private void initComponents() {
        // --- TOP: TYPE SWITCHER & ADD FORM ---
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(15, 20, 15, 20),
            BorderFactory.createTitledBorder("Create New Category")
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Type Switcher
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        typePanel.setOpaque(false);
        typePanel.add(new JLabel("Select Category Type to Manage:"));
        cbType = new JComboBox<>(new String[]{"EXPENSE CATEGORIES", "INCOME CATEGORIES"});
        cbType.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 1; font: bold;");
        cbType.addActionListener(e -> loadCategories());
        typePanel.add(cbType);
        topPanel.add(typePanel, gbc);

        // Labels
        gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.5;
        topPanel.add(new JLabel("Main Group (e.g., COMMITTEES or DONATIONS):"), gbc);
        gbc.gridx = 1; topPanel.add(new JLabel("Head Title (e.g., Building Maintenance):"), gbc);

        // Inputs
        txtGroup = new JTextField();
        txtGroup.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter Group Name");
        txtHead = new JTextField();
        txtHead.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter Head Title");

        gbc.gridx = 0; gbc.gridy = 2; topPanel.add(txtGroup, gbc);
        gbc.gridx = 1; topPanel.add(txtHead, gbc);

        // Add Button
        JButton btnAdd = new JButton("Add Category", FontIcon.of(MaterialDesign.MDI_PLUS, 16, Color.WHITE));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.putClientProperty(FlatClientProperties.STYLE, "background: #10B981; arc: 8; borderWidth: 0; padding: 6,15,6,15;");
        btnAdd.addActionListener(e -> addCategory());
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        topPanel.add(btnAdd, gbc);
        
        add(topPanel, BorderLayout.NORTH);

        // --- CENTER: EXISTING CATEGORIES TABLE ---
        model = new DefaultTableModel(new String[]{"ID", "Main Group", "Head Title"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(30);
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        
        // Hide the ID column visually, but keep it for logic
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        add(scroll, BorderLayout.CENTER);

        // --- BOTTOM: ACTIONS ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        bottomPanel.setOpaque(false);
        
        JButton btnDelete = new JButton("Delete Selected", FontIcon.of(MaterialDesign.MDI_DELETE, 16, new Color(220, 38, 38)));
        btnDelete.putClientProperty(FlatClientProperties.STYLE, "background: #FEF2F2; foreground: #DC2626; arc: 8; borderWidth: 0; padding: 6,15,6,15;");
        btnDelete.addActionListener(e -> deleteCategory());

        JButton btnClose = new JButton("Done");
        btnClose.putClientProperty(FlatClientProperties.STYLE, "arc: 8; padding: 6,20,6,20;");
        btnClose.addActionListener(e -> dispose());

        bottomPanel.add(btnDelete);
        bottomPanel.add(btnClose);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadCategories() {
        model.setRowCount(0);
        if (cbType.getSelectedIndex() == 0) {
            // Load Expenses
            List<ExpenditureHead> heads = ExpenditureHeadDAO.getAllHeads();
            for (ExpenditureHead h : heads) model.addRow(new Object[]{h.getId(), h.getGroupName(), h.getHeadName()});
        } else {
            // Load Income
            List<IncomeHead> heads = IncomeHeadDAO.getAllHeads();
            for (IncomeHead h : heads) model.addRow(new Object[]{h.getId(), h.getGroupName(), h.getHeadName()});
        }
    }

    private void addCategory() {
        String group = txtGroup.getText().trim();
        String head = txtHead.getText().trim();

        if (group.isEmpty() || head.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Both fields are required.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean success;
        if (cbType.getSelectedIndex() == 0) {
            success = ExpenditureHeadDAO.addHead(group, head);
        } else {
            success = IncomeHeadDAO.addHead(group, head);
        }

        if (success) {
            txtGroup.setText("");
            txtHead.setText("");
            madeChanges = true;
            loadCategories();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add category.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCategory() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a category to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Delete this category? This will not delete existing transactions, but it will remove it from the dropdown lists.", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) model.getValueAt(row, 0);
            boolean success = (cbType.getSelectedIndex() == 0) ? ExpenditureHeadDAO.deleteHead(id) : IncomeHeadDAO.deleteHead(id);
            
            if (success) {
                madeChanges = true;
                loadCategories();
            }
        }
    }

    public boolean madeChanges() { return madeChanges; }
}