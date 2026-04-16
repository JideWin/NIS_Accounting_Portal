package com.nis.portal.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.nis.portal.db.TransactionDAO;
import com.nis.portal.db.UserDAO;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import org.kordamp.ikonli.materialdesign.MaterialDesign;
import org.kordamp.ikonli.swing.FontIcon;

public class DashboardPanel extends JPanel {

    private CardLayout cardLayout;
    private JPanel cardsPanel;
    
    // Unlocked View Components
    private JTable tableRecent;
    private DefaultTableModel tableModel;
    private JLabel lblBalance;
    private JLabel lblIncome;
    private JLabel lblExpense;

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 246, 250)); // Soft application background
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        initComponents();
    }

    private void initComponents() {
        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);
        cardsPanel.setOpaque(false);

        // Add the two distinct design states
        cardsPanel.add(createLockedView(), "LOCKED");
        cardsPanel.add(createUnlockedView(), "UNLOCKED");

        add(cardsPanel, BorderLayout.CENTER);
        
        // Start secured
        cardLayout.show(cardsPanel, "LOCKED");
    }

    // --- STATE 1: PREMIUM CENTERED LOCK SCREEN ---
    private JPanel createLockedView() {
        // Outer wrapper to force dead-center alignment
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);

        // The floating lock card
        JPanel lockedCard = new JPanel(new GridBagLayout());
        lockedCard.setBackground(Color.WHITE);
        lockedCard.putClientProperty(FlatClientProperties.STYLE, "arc: 25; shadowColor: #c0c5ce; shadowInsets: 5,5,5,5;");
        lockedCard.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(10, 10, 20, 10);

        // Minimalist Icon
        JLabel icon = new JLabel(FontIcon.of(MaterialDesign.MDI_FINGERPRINT, 70, new Color(41, 50, 65)));
        lockedCard.add(icon, gbc);

        gbc.gridy++; gbc.insets = new Insets(0, 10, 5, 10);
        JLabel lblTitle = new JLabel("Privacy Lock Enabled");
        lblTitle.setFont(new Font("Poppins", Font.BOLD, 24));
        lblTitle.setForeground(new Color(41, 50, 65));
        lockedCard.add(lblTitle, gbc);

        gbc.gridy++; gbc.insets = new Insets(0, 10, 35, 10);
        JLabel lblSub = new JLabel("Financial summaries are hidden. Verify identity to unlock.");
        lblSub.setFont(new Font("Poppins", Font.PLAIN, 14));
        lblSub.setForeground(new Color(130, 140, 150));
        lockedCard.add(lblSub, gbc);

        gbc.gridy++;
        JButton btnUnlock = new JButton("Authenticate", FontIcon.of(MaterialDesign.MDI_LOCK_OPEN, 18, Color.WHITE));
        btnUnlock.setForeground(Color.WHITE);
        btnUnlock.setFont(new Font("Poppins", Font.BOLD, 15));
        btnUnlock.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Pill-shaped button (high arc)
        btnUnlock.putClientProperty(FlatClientProperties.STYLE, "background: #21A366; borderWidth: 0; arc: 999; padding: 12, 40, 12, 40;");
        
        btnUnlock.addActionListener(e -> executeUnlock());
        lockedCard.add(btnUnlock, gbc);

        wrapper.add(lockedCard);
        return wrapper;
    }

    // --- STATE 2: FINTECH BENTO BOX DASHBOARD ---
    private JPanel createUnlockedView() {
        JPanel unlockedPanel = new JPanel(new BorderLayout(0, 25));
        unlockedPanel.setOpaque(false);

        // 1. TOP SECTION: Title and Security Toggle
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel lblOverview = new JLabel("Financial Overview");
        lblOverview.setFont(new Font("Poppins", Font.BOLD, 20));
        lblOverview.setForeground(new Color(41, 50, 65));
        headerPanel.add(lblOverview, BorderLayout.WEST);

        // Sleek top-right lock button
        JButton btnLock = new JButton("Lock View", FontIcon.of(MaterialDesign.MDI_LOCK, 16, new Color(100, 110, 120)));
        btnLock.setFont(new Font("Poppins", Font.BOLD, 13));
        btnLock.setForeground(new Color(100, 110, 120));
        btnLock.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLock.putClientProperty(FlatClientProperties.STYLE, "background: #E2E8F0; borderWidth: 0; arc: 999; padding: 6, 15, 6, 15;");
        btnLock.addActionListener(e -> cardLayout.show(cardsPanel, "LOCKED"));
        headerPanel.add(btnLock, BorderLayout.EAST);
        
        unlockedPanel.add(headerPanel, BorderLayout.NORTH);

        // 2. MIDDLE SECTION: The 3 "Bento" Cards
        JPanel summaryPanel = new JPanel(new GridBagLayout());
        summaryPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.insets = new Insets(0, 0, 0, 20);

        lblBalance = new JLabel("NGN 0.00"); lblBalance.putClientProperty("FlatLaf.styleClass", "h1");
        lblIncome = new JLabel("NGN 0.00"); lblIncome.putClientProperty("FlatLaf.styleClass", "h2");
        lblExpense = new JLabel("NGN 0.00"); lblExpense.putClientProperty("FlatLaf.styleClass", "h2");

        // The "Hero" Card (Dark Blue background, White text)
        gbc.gridx = 0; summaryPanel.add(createHeroCard("Net Balance", lblBalance, MaterialDesign.MDI_WALLET), gbc);
        
        // Secondary Cards (White background, colored icons)
        gbc.gridx = 1; summaryPanel.add(createStandardCard("Total Income", lblIncome, new Color(33, 163, 102), MaterialDesign.MDI_ARROW_UP_BOLD_CIRCLE), gbc);
        
        gbc.gridx = 2; gbc.insets = new Insets(0, 0, 0, 0); // Remove right margin on last card
        summaryPanel.add(createStandardCard("Total Expenses", lblExpense, new Color(230, 57, 70), MaterialDesign.MDI_ARROW_DOWN_BOLD_CIRCLE), gbc);

        // 3. BOTTOM SECTION: The Clean Data Table
        JPanel tableContainer = new JPanel(new BorderLayout(0, 15));
        tableContainer.setBackground(Color.WHITE);
        tableContainer.putClientProperty(FlatClientProperties.STYLE, "arc: 20; shadowColor: #d1d5db; shadowInsets: 3,3,3,3;");
        tableContainer.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel lblTableTitle = new JLabel("Recent Activity");
        lblTableTitle.setFont(new Font("Poppins", Font.BOLD, 16));
        lblTableTitle.setForeground(new Color(41, 50, 65));
        tableContainer.add(lblTableTitle, BorderLayout.NORTH);

        String[] columns = {"Date", "Main Group", "Head Title", "Payee", "Amount (NGN)", "Type"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        tableRecent = new JTable(tableModel);
        tableRecent.setRowHeight(45); // Taller rows for elegance
        tableRecent.setFont(new Font("Poppins", Font.PLAIN, 13));
        tableRecent.getTableHeader().setPreferredSize(new Dimension(0, 45));
        tableRecent.getTableHeader().setFont(new Font("Poppins", Font.BOLD, 13));
        tableRecent.getTableHeader().setBackground(Color.WHITE);
        tableRecent.getTableHeader().setForeground(Color.GRAY);
        tableRecent.setShowVerticalLines(false);
        tableRecent.setShowHorizontalLines(true);
        tableRecent.setGridColor(new Color(240, 240, 245)); // Ultra subtle grid lines

        JScrollPane scrollPane = new JScrollPane(tableRecent);
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); // Remove ugly scroll border
        scrollPane.getViewport().setBackground(Color.WHITE);
        tableContainer.add(scrollPane, BorderLayout.CENTER);

        // Combine Middle and Bottom
        JPanel contentWrapper = new JPanel(new BorderLayout(0, 25));
        contentWrapper.setOpaque(false);
        contentWrapper.add(summaryPanel, BorderLayout.NORTH);
        contentWrapper.add(tableContainer, BorderLayout.CENTER);

        unlockedPanel.add(contentWrapper, BorderLayout.CENTER);

        return unlockedPanel;
    }

    // The dark-themed Hero Card
    private JPanel createHeroCard(String title, JLabel valueLabel, MaterialDesign iconName) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(new Color(41, 50, 65)); // Dark Slate
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 20; shadowColor: #a0a5b0; shadowInsets: 3,3,3,3;");
        card.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Poppins", Font.PLAIN, 15));
        lblTitle.setForeground(new Color(200, 210, 220));
        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(0, 0, 5, 0);
        card.add(lblTitle, gbc);

        valueLabel.setForeground(Color.WHITE);
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 0, 0);
        card.add(valueLabel, gbc);

        JLabel lblIcon = new JLabel(FontIcon.of(iconName, 45, new Color(255, 255, 255, 100))); // Semi-transparent white
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridheight = 2; gbc.weightx = 0; gbc.anchor = GridBagConstraints.EAST;
        card.add(lblIcon, gbc);

        return card;
    }

    // The crisp white Standard Card
    private JPanel createStandardCard(String title, JLabel valueLabel, Color iconColor, MaterialDesign iconName) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 20; shadowColor: #d1d5db; shadowInsets: 3,3,3,3;");
        card.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Poppins", Font.PLAIN, 14));
        lblTitle.setForeground(Color.GRAY);
        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(0, 0, 5, 0);
        card.add(lblTitle, gbc);

        valueLabel.setForeground(new Color(41, 50, 65));
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 0, 0);
        card.add(valueLabel, gbc);

        JLabel lblIcon = new JLabel(FontIcon.of(iconName, 45, iconColor));
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridheight = 2; gbc.weightx = 0; gbc.anchor = GridBagConstraints.EAST;
        card.add(lblIcon, gbc);

        return card;
    }

    // --- LOGIC ---
    
    private void executeUnlock() {
        JPasswordField pf = new JPasswordField();
        pf.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true; arc: 10; margin: 5,10,5,10;");
        pf.setFont(new Font("Poppins", Font.PLAIN, 15));
        
        Object[] message = {
            "Enter administrator password:", pf
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Identity Verification", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            String password = new String(pf.getPassword());
            
            if (UserDAO.authenticate("admin", password)) {
                loadDashboardData();
                cardLayout.show(cardsPanel, "UNLOCKED");
            } else {
                JOptionPane.showMessageDialog(this, "Incorrect Password. Access Denied.", "Security Alert", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadDashboardData() {
        tableModel.setRowCount(0);
        double totalIncome = 0;
        double totalExpense = 0;

        List<Object[]> allTransactions = TransactionDAO.getTransactionsForTable();
        
        int count = 0;
        for (int i = allTransactions.size() - 1; i >= 0; i--) {
            Object[] row = allTransactions.get(i);
            
            double amount = Double.parseDouble(((String) row[6]).replace(",", ""));
            String type = (String) row[8];
            
            if ("INCOME".equalsIgnoreCase(type)) {
                totalIncome += amount;
            } else {
                totalExpense += amount;
            }

            if (count < 10) {
                tableModel.addRow(new Object[]{
                    row[1], // Date
                    row[2], // Group
                    row[3], // Head
                    row[4], // Payee
                    row[6], // Amount
                    row[8]  // Type
                });
                count++;
            }
        }

        double balance = totalIncome - totalExpense;

        lblBalance.setText(String.format("NGN %,.2f", balance));
        lblIncome.setText(String.format("NGN %,.2f", totalIncome));
        lblExpense.setText(String.format("NGN %,.2f", totalExpense));
    }
}