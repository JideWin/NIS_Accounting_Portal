package com.nis.portal.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.nis.portal.db.IncomeHeadDAO;
import com.nis.portal.model.IncomeHead;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import org.kordamp.ikonli.materialdesign.MaterialDesign;
import org.kordamp.ikonli.swing.FontIcon;

public class ManageIncomeHeadsDialog extends JDialog {

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtGroup;
    private JTextField txtHead;
    private boolean madeChanges = false;

    public ManageIncomeHeadsDialog(Window owner) {
        super(owner, "Manage Revenue Categories", ModalityType.APPLICATION_MODAL);
        setSize(600, 550);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(0, 10));
        getContentPane().setBackground(new Color(248, 250, 252));
        
        initComponents();
        loadCategories();
    }

    private void initComponents() {
        // --- TOP: ADD NEW FORM ---
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(15, 20, 15, 20),
            BorderFactory.createTitledBorder("Create New Category")
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.5;
        topPanel.add(new JLabel("Main Group (e.g., DONATIONS):"), gbc);
        gbc.gridx = 1; topPanel.add(new JLabel("Head Title (e.g., Alumni Grant):"), gbc);

        txtGroup = new JTextField();
        txtGroup.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter Group Name");
        
        txtHead = new JTextField();
        txtHead.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter Head Title");

        gbc.gridx = 0; gbc.gridy = 1; topPanel.add(txtGroup, gbc);
        gbc.gridx = 1; topPanel.add(txtHead, gbc);

        JButton btnAdd = new JButton("Add Category", FontIcon.of(MaterialDesign.MDI_PLUS, 16, Color.WHITE));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.putClientProperty(FlatClientProperties.STYLE, "background: #10B981; arc: 8; borderWidth: 0; padding: 6,15,6,15;");
        btnAdd.addActionListener(e -> addCategory());
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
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
        btnDelete.putClientProperty(FlatClientProperties.STYLE, "background: #FEF2F2; foreground: #DC2626; arc: 8; borderWidth: 0;");
        btnDelete.addActionListener(e -> deleteCategory());

        JButton btnClose = new JButton("Close");
        btnClose.addActionListener(e -> dispose());

        bottomPanel.add(btnDelete);
        bottomPanel.add(btnClose);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadCategories() {
        model.setRowCount(0);
        List<IncomeHead> heads = IncomeHeadDAO.getAllHeads();
        for (IncomeHead h : heads) {
            model.addRow(new Object[]{h.getId(), h.getGroupName(), h.getHeadName()});
        }
    }

    private void addCategory() {
        String group = txtGroup.getText().trim();
        String head = txtHead.getText().trim();

        if (group.isEmpty() || head.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Both fields are required.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (IncomeHeadDAO.addHead(group, head)) {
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
            if (IncomeHeadDAO.deleteHead(id)) {
                madeChanges = true;
                loadCategories();
            }
        }
    }

    public boolean madeChanges() {
        return madeChanges;
    }
}