package com.nis.portal.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.nis.portal.db.ExpenditureHeadDAO;
import com.nis.portal.db.IncomeHeadDAO;
import com.nis.portal.db.TransactionDAO;
import com.nis.portal.model.ExpenditureHead;
import com.nis.portal.model.IncomeHead;
import com.nis.portal.model.Transaction;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import org.kordamp.ikonli.materialdesign.MaterialDesign;
import org.kordamp.ikonli.swing.FontIcon;

public class TransactionsPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    
    private JTextField txtSearch;
    private JComboBox<String> cbYear;
    private JComboBox<String> cbGroup;
    private JComboBox<String> cbHead;
    private JComboBox<String> cbType;

    public TransactionsPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 246, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        initComponents();
        loadData();
    }

    private void initComponents() {
        // --- 1. Top Header & Filters ---
        JPanel topWrapper = new JPanel(new BorderLayout(0, 15));
        topWrapper.setOpaque(false);

        JLabel lblTitle = new JLabel("Transaction Management");
        lblTitle.putClientProperty("FlatLaf.styleClass", "h1");
        topWrapper.add(lblTitle, BorderLayout.NORTH);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        filterPanel.setOpaque(false);
        
        txtSearch = new JTextField(15);
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search...");
        txtSearch.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, FontIcon.of(MaterialDesign.MDI_MAGNIFY, 16, Color.GRAY));
        
        cbYear = new JComboBox<>(new String[]{"All Years"});
        cbGroup = new JComboBox<>(new String[]{"All Groups"});
        cbHead = new JComboBox<>(new String[]{"All Heads"});
        cbType = new JComboBox<>(new String[]{"All Types", "EXPENSE", "INCOME"});

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });
        cbYear.addActionListener(e -> applyFilters());
        cbGroup.addActionListener(e -> applyFilters());
        cbHead.addActionListener(e -> applyFilters());
        cbType.addActionListener(e -> applyFilters());

        JButton btnRefresh = new JButton(FontIcon.of(MaterialDesign.MDI_REFRESH, 18, Color.DARK_GRAY));
        btnRefresh.setToolTipText("Refresh Data");
        btnRefresh.addActionListener(e -> loadData());

        filterPanel.add(txtSearch);
        filterPanel.add(new JLabel("Year:")); filterPanel.add(cbYear);
        filterPanel.add(new JLabel("Group:")); filterPanel.add(cbGroup);
        filterPanel.add(new JLabel("Head:")); filterPanel.add(cbHead);
        filterPanel.add(new JLabel("Type:")); filterPanel.add(cbType);
        filterPanel.add(btnRefresh);
        
        topWrapper.add(filterPanel, BorderLayout.CENTER);
        add(topWrapper, BorderLayout.NORTH);

        // --- 2. The Data Table ---
        String[] columns = {"ID", "Date", "Group", "Head", "Payee", "Ref No", "Amount (NGN)", "Purpose", "Type"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(35); 
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.getTableHeader().setBackground(new Color(41, 50, 65));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setShowVerticalLines(false); 
        
        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        add(scrollPane, BorderLayout.CENTER);

        // --- 3. Bottom Action Buttons ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        bottomPanel.setOpaque(false);

        // --- NEW: Manage Categories Button ---
        JButton btnManage = new JButton("Manage Categories", FontIcon.of(MaterialDesign.MDI_SETTINGS, 18, new Color(71, 85, 105)));
        btnManage.setForeground(new Color(71, 85, 105));
        btnManage.setFocusPainted(false);
        btnManage.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnManage.putClientProperty(FlatClientProperties.STYLE, "background: #F1F5F9; borderWidth: 0; arc: 10; padding: 8, 15, 8, 15;");
        btnManage.addActionListener(e -> {
            CategoryManagerDialog dialog = new CategoryManagerDialog(SwingUtilities.getWindowAncestor(this));
            dialog.setVisible(true);
            if (dialog.madeChanges()) {
                // If they changed categories, we refresh the view just in case
                loadData();
            }
        });

        JButton btnAdd = createActionButton("Add Manual Record", "#21A366", MaterialDesign.MDI_PLUS_CIRCLE_OUTLINE);
        JButton btnEdit = createActionButton("Edit Selected", "#3D5A80", MaterialDesign.MDI_PENCIL);
        JButton btnDelete = createActionButton("Delete Selected", "#E63946", MaterialDesign.MDI_DELETE); 

        btnAdd.addActionListener(e -> executeAdd());
        btnEdit.addActionListener(e -> executeEdit());
        btnDelete.addActionListener(e -> executeDelete());

        bottomPanel.add(btnManage); // Added to the panel!
        bottomPanel.add(btnAdd);
        bottomPanel.add(btnEdit);
        bottomPanel.add(btnDelete);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JButton createActionButton(String text, String colorHex, MaterialDesign icon) {
        JButton button = new JButton(text, FontIcon.of(icon, 18, Color.WHITE));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.putClientProperty(FlatClientProperties.STYLE, "background: " + colorHex + "; borderWidth: 0; arc: 10; padding: 8, 15, 8, 15;");
        return button;
    }

    private void loadData() {
        tableModel.setRowCount(0); 
        List<Object[]> transactions = TransactionDAO.getTransactionsForTable();
        
        for (Object[] row : transactions) {
            tableModel.addRow(row);
        }

        // Hide ID column
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        populateFilterDropdowns();
        applyFilters(); 
    }

    private void populateFilterDropdowns() {
        Set<String> years = new TreeSet<>(Collections.reverseOrder()); 
        Set<String> groups = new TreeSet<>();
        Set<String> heads = new TreeSet<>();

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String dateStr = (String) tableModel.getValueAt(i, 1);
            if (dateStr != null && dateStr.length() >= 4) {
                years.add(dateStr.substring(dateStr.length() - 4)); 
            }
            groups.add((String) tableModel.getValueAt(i, 2));
            heads.add((String) tableModel.getValueAt(i, 3));
        }

        String selectedYear = (String) cbYear.getSelectedItem();
        String selectedGroup = (String) cbGroup.getSelectedItem();
        String selectedHead = (String) cbHead.getSelectedItem();

        cbYear.setModel(new DefaultComboBoxModel<>(new String[]{"All Years"}));
        years.forEach(y -> cbYear.addItem(y));
        if (selectedYear != null && years.contains(selectedYear)) cbYear.setSelectedItem(selectedYear);

        cbGroup.setModel(new DefaultComboBoxModel<>(new String[]{"All Groups"}));
        groups.forEach(g -> cbGroup.addItem(g));
        if (selectedGroup != null && groups.contains(selectedGroup)) cbGroup.setSelectedItem(selectedGroup);

        cbHead.setModel(new DefaultComboBoxModel<>(new String[]{"All Heads"}));
        heads.forEach(h -> cbHead.addItem(h));
        if (selectedHead != null && heads.contains(selectedHead)) cbHead.setSelectedItem(selectedHead);
    }

    private void applyFilters() {
        if (rowSorter == null) return;
        List<RowFilter<Object, Object>> filters = new ArrayList<>();

        String searchText = txtSearch.getText().trim();
        if (!searchText.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + searchText));
        }

        String year = (String) cbYear.getSelectedItem();
        if (year != null && !year.equals("All Years")) {
            filters.add(RowFilter.regexFilter(year, 1)); 
        }

        String group = (String) cbGroup.getSelectedItem();
        if (group != null && !group.equals("All Groups")) {
            filters.add(RowFilter.regexFilter("(?i)^" + java.util.regex.Pattern.quote(group) + "$", 2)); 
        }

        String head = (String) cbHead.getSelectedItem();
        if (head != null && !head.equals("All Heads")) {
            filters.add(RowFilter.regexFilter("(?i)^" + java.util.regex.Pattern.quote(head) + "$", 3)); 
        }

        String type = (String) cbType.getSelectedItem();
        if (type != null && !type.equals("All Types")) {
            filters.add(RowFilter.regexFilter("(?i)^" + type + "$", 8)); 
        }

        rowSorter.setRowFilter(RowFilter.andFilter(filters));
    }

    // --- CRUD Actions ---

    private void executeAdd() {
        TransactionDialog dialog = new TransactionDialog(SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadData(); 
        }
    }

    private void executeEdit() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a transaction to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        
        int transactionId = (int) tableModel.getValueAt(modelRow, 0); 
        String dateStr = (String) tableModel.getValueAt(modelRow, 1);
        String groupStr = (String) tableModel.getValueAt(modelRow, 2);
        String headStr = (String) tableModel.getValueAt(modelRow, 3);
        String payee = (String) tableModel.getValueAt(modelRow, 4);
        String refNo = (String) tableModel.getValueAt(modelRow, 5);
        double amount = Double.parseDouble(((String) tableModel.getValueAt(modelRow, 6)).replace(",", ""));
        String purpose = (String) tableModel.getValueAt(modelRow, 7);
        String type = (String) tableModel.getValueAt(modelRow, 8);
        
        // --- FIX: Safely find the Head ID whether it's Income or Expense ---
        int headId = -1;
        if ("EXPENSE".equalsIgnoreCase(type)) {
            for (ExpenditureHead headObj : ExpenditureHeadDAO.getAllHeads()) {
                if (headObj.getGroupName().equals(groupStr) && headObj.getHeadName().equals(headStr)) {
                    headId = headObj.getId();
                    break;
                }
            }
        } else {
            for (IncomeHead headObj : IncomeHeadDAO.getAllHeads()) {
                if (headObj.getGroupName().equals(groupStr) && headObj.getHeadName().equals(headStr)) {
                    headId = headObj.getId();
                    break;
                }
            }
        }

        LocalDate date = LocalDate.now();
        try {
            DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
            date = LocalDate.parse(dateStr, inputFormatter);
        } catch (Exception ex) {}

        Transaction tToEdit = new Transaction(transactionId, headId, null, date, payee, refNo, amount, purpose, type, false);
        
        TransactionDialog dialog = new TransactionDialog(SwingUtilities.getWindowAncestor(this), tToEdit);
        dialog.setVisible(true);
        
        if (dialog.isSaved()) {
            loadData(); 
        }
    }

    private void executeDelete() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a transaction to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        int transactionId = (int) tableModel.getValueAt(modelRow, 0); 
        String payee = (String) tableModel.getValueAt(modelRow, 4);
        String amount = (String) tableModel.getValueAt(modelRow, 6);

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this transaction?\n\nPayee: " + payee + "\nAmount: NGN " + amount, 
            "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (TransactionDAO.deleteTransaction(transactionId)) {
                loadData(); 
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete the transaction.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}