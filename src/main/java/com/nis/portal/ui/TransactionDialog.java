package com.nis.portal.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import com.nis.portal.db.ExpenditureHeadDAO;
import com.nis.portal.db.IncomeHeadDAO;
import com.nis.portal.db.TransactionDAO;
import com.nis.portal.model.ExpenditureHead;
import com.nis.portal.model.IncomeHead;
import com.nis.portal.model.Transaction;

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
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import org.kordamp.ikonli.materialdesign.MaterialDesign;
import org.kordamp.ikonli.swing.FontIcon;

public class TransactionDialog extends JDialog {

    private DatePicker dpDate;
    private JComboBox<String> cbType;
    private JComboBox<String> cbGroup;
    private JComboBox<Object> cbHead; 
    private JTextField txtPayee;
    private JTextField txtRefNo;
    private JTextField txtAmount;
    private JTextField txtPurpose;

    // Dynamic Labels
    private JLabel lblDate;
    private JLabel lblPayee;

    private Transaction currentTransaction;
    private boolean isSaved = false;
    
    private List<ExpenditureHead> allExpenseHeads;
    private List<IncomeHead> allIncomeHeads;

    public TransactionDialog(Window owner, Transaction transaction) {
        super(owner, transaction == null ? "Add New Transaction" : "Edit Transaction", ModalityType.APPLICATION_MODAL);
        this.currentTransaction = transaction;
        
        this.allExpenseHeads = ExpenditureHeadDAO.getAllHeads();
        this.allIncomeHeads = IncomeHeadDAO.getAllHeads();
        
        setSize(800, 700); 
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        initComponents();
        
        if (transaction != null) {
            populateFieldsForUpdate();
        } else {
            switchCategoryLists();
        }
    }

    private void initComponents() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(41, 50, 65)); 
        headerPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        
        JLabel lblHeader = new JLabel(currentTransaction == null ? "Create New Transaction" : "Update Transaction Details");
        lblHeader.setFont(new Font("Poppins", Font.BOLD, 24));
        lblHeader.setForeground(Color.WHITE);
        headerPanel.add(lblHeader, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5; 

        String inputStyle = "arc: 10; margin: 8,12,8,12; focusWidth: 2;";
        Font inputFont = new Font("Poppins", Font.PLAIN, 15);

        // Instantiating Dynamic Labels
        lblDate = createStyledLabel("Date Incurred:");
        lblPayee = createStyledLabel("Payee:");

        // ROW 1
        gbc.gridy = 0; gbc.gridx = 0; formPanel.add(createStyledLabel("Transaction Type:"), gbc);
        gbc.gridx = 1; formPanel.add(lblDate, gbc);

        // ROW 2
        gbc.gridy = 1; gbc.gridx = 0;
        cbType = new JComboBox<>(new String[]{"EXPENSE", "INCOME"});
        cbType.setFont(inputFont);
        cbType.putClientProperty(FlatClientProperties.STYLE, inputStyle);
        cbType.addActionListener(e -> switchCategoryLists());
        formPanel.add(cbType, gbc);

        gbc.gridx = 1;
        DatePickerSettings dateSettings = new DatePickerSettings();
        dateSettings.setFormatForDatesCommonEra("yyyy-MM-dd");
        dateSettings.setFontValidDate(inputFont);
        dpDate = new DatePicker(dateSettings);
        dpDate.setDateToToday();
        formPanel.add(dpDate, gbc);

        // ROW 3
        gbc.gridy = 2; gbc.gridx = 0; formPanel.add(createStyledLabel("Main Group:"), gbc);
        gbc.gridx = 1; formPanel.add(createStyledLabel("Head Title:"), gbc);

        // ROW 4
        gbc.gridy = 3; gbc.gridx = 0;
        cbGroup = new JComboBox<>();
        cbGroup.setFont(inputFont);
        cbGroup.putClientProperty(FlatClientProperties.STYLE, inputStyle);
        cbGroup.addActionListener(e -> updateHeadDropdown());
        formPanel.add(cbGroup, gbc);

        gbc.gridx = 1;
        cbHead = new JComboBox<>();
        cbHead.setFont(inputFont);
        cbHead.putClientProperty(FlatClientProperties.STYLE, inputStyle);
        cbHead.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ExpenditureHead) {
                    setText(((ExpenditureHead) value).getHeadName());
                } else if (value instanceof IncomeHead) {
                    setText(((IncomeHead) value).getHeadName());
                }
                return this;
            }
        });
        formPanel.add(cbHead, gbc);

        // ROW 5
        gbc.gridy = 4; gbc.gridx = 0; formPanel.add(lblPayee, gbc);
        gbc.gridx = 1; formPanel.add(createStyledLabel("Reference No (Optional):"), gbc);

        // ROW 6
        gbc.gridy = 5; gbc.gridx = 0;
        txtPayee = new JTextField();
        txtPayee.setFont(inputFont);
        txtPayee.putClientProperty(FlatClientProperties.STYLE, inputStyle);
        formPanel.add(txtPayee, gbc);

        gbc.gridx = 1;
        txtRefNo = new JTextField();
        txtRefNo.setFont(inputFont);
        txtRefNo.putClientProperty(FlatClientProperties.STYLE, inputStyle);
        formPanel.add(txtRefNo, gbc);

        // ROW 7
        gbc.gridy = 6; gbc.gridx = 0; formPanel.add(createStyledLabel("Amount (NGN):"), gbc);
        gbc.gridx = 1; formPanel.add(createStyledLabel("Purpose / Description:"), gbc);

        // ROW 8
        gbc.gridy = 7; gbc.gridx = 0;
        txtAmount = new JTextField();
        txtAmount.setFont(inputFont);
        txtAmount.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "e.g. 50000");
        txtAmount.putClientProperty(FlatClientProperties.STYLE, inputStyle);
        formPanel.add(txtAmount, gbc);

        gbc.gridx = 1;
        txtPurpose = new JTextField();
        txtPurpose.setFont(inputFont);
        txtPurpose.putClientProperty(FlatClientProperties.STYLE, inputStyle);
        formPanel.add(txtPurpose, gbc);

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); 
        add(scrollPane, BorderLayout.CENTER);

        // --- 3. BOTTOM ACTIONS ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        buttonPanel.setBackground(new Color(245, 246, 250));
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));
        
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setFont(new Font("Poppins", Font.PLAIN, 15));
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JButton btnSave = new JButton("Save Transaction", FontIcon.of(MaterialDesign.MDI_CONTENT_SAVE, 18, Color.WHITE));
        btnSave.setFont(new Font("Poppins", Font.BOLD, 15));
        btnSave.setForeground(Color.WHITE);
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.putClientProperty(FlatClientProperties.STYLE, "background: #21A366; borderWidth: 0; arc: 10; padding: 10, 25, 10, 25;");

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> saveRecord());

        buttonPanel.add(btnCancel);
        buttonPanel.add(btnSave);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JLabel createStyledLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Poppins", Font.BOLD, 14));
        lbl.setForeground(new Color(80, 80, 80)); 
        return lbl;
    }

    // --- DYNAMIC DROPDOWN SWITCHER ---
    
    private void switchCategoryLists() {
        cbGroup.removeAllItems();
        Set<String> uniqueGroups = new TreeSet<>();
        
        String type = (String) cbType.getSelectedItem();
        
        if ("EXPENSE".equals(type)) {
            lblDate.setText("Date Incurred:");
            lblPayee.setText("Payee (Paid To):");
            for (ExpenditureHead head : allExpenseHeads) {
                uniqueGroups.add(head.getGroupName());
            }
        } else {
            lblDate.setText("Date Received / Logged:");
            lblPayee.setText("Received From:");
            for (IncomeHead head : allIncomeHeads) {
                uniqueGroups.add(head.getGroupName());
            }
        }
        
        for (String group : uniqueGroups) {
            cbGroup.addItem(group);
        }
        
        updateHeadDropdown();
    }

    private void updateHeadDropdown() {
        cbHead.removeAllItems();
        String selectedGroup = (String) cbGroup.getSelectedItem();
        String type = (String) cbType.getSelectedItem();
        
        if (selectedGroup != null) {
            if ("EXPENSE".equals(type)) {
                for (ExpenditureHead head : allExpenseHeads) {
                    if (head.getGroupName().equals(selectedGroup)) {
                        cbHead.addItem(head);
                    }
                }
            } else {
                for (IncomeHead head : allIncomeHeads) {
                    if (head.getGroupName().equals(selectedGroup)) {
                        cbHead.addItem(head);
                    }
                }
            }
        }
    }

    private void populateFieldsForUpdate() {
        cbType.setSelectedItem(currentTransaction.getTransactionType());
        dpDate.setDate(currentTransaction.getTransactionDate()); 
        
        switchCategoryLists(); 
        
        String type = (String) cbType.getSelectedItem();
        
        if ("EXPENSE".equals(type)) {
            for (ExpenditureHead head : allExpenseHeads) {
                if (head.getId() == currentTransaction.getHeadId()) {
                    cbGroup.setSelectedItem(head.getGroupName());
                    cbHead.setSelectedItem(head);
                    break;
                }
            }
        } else {
            for (IncomeHead head : allIncomeHeads) {
                if (head.getId() == currentTransaction.getHeadId()) {
                    cbGroup.setSelectedItem(head.getGroupName());
                    cbHead.setSelectedItem(head);
                    break;
                }
            }
        }

        txtPayee.setText(currentTransaction.getPayee());
        txtRefNo.setText(currentTransaction.getReferenceNo());
        txtAmount.setText(String.format("%.2f", currentTransaction.getAmount()).replace(".00", ""));
        txtPurpose.setText(currentTransaction.getPurpose());
    }

    private void saveRecord() {
        try {
            if (dpDate.getDate() == null) throw new Exception("Please select a valid date.");
            if (txtPayee.getText().trim().isEmpty()) throw new Exception("Payee/Received From cannot be empty.");
            if (txtAmount.getText().trim().isEmpty()) throw new Exception("Amount cannot be empty.");
            
            Object selectedObj = cbHead.getSelectedItem();
            if (selectedObj == null) throw new Exception("Please select a valid Main Group and Head Title.");
            
            int finalHeadId = -1;
            if (selectedObj instanceof ExpenditureHead) {
                finalHeadId = ((ExpenditureHead) selectedObj).getId();
            } else if (selectedObj instanceof IncomeHead) {
                finalHeadId = ((IncomeHead) selectedObj).getId();
            }

            double amount = Double.parseDouble(txtAmount.getText().trim().replace(",", ""));
            int transactionId = (currentTransaction != null) ? currentTransaction.getId() : 0;

            Transaction t = new Transaction(
                transactionId,
                finalHeadId,
                null, 
                dpDate.getDate(),
                txtPayee.getText().trim(),
                txtRefNo.getText().trim(),
                amount,
                txtPurpose.getText().trim(),
                (String) cbType.getSelectedItem(),
                false 
            );

            boolean success = (currentTransaction == null) ? TransactionDAO.insertTransaction(t) : TransactionDAO.updateTransaction(t);

            if (success) {
                isSaved = true;
                dispose();
            } else {
                throw new Exception("Database failed to save the transaction.");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Amount. Please enter numbers only.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return isSaved;
    }
}