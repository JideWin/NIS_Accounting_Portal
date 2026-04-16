package com.nis.portal.ui;

import com.formdev.flatlaf.FlatClientProperties;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.BiConsumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import org.kordamp.ikonli.materialdesign.MaterialDesign;
import org.kordamp.ikonli.swing.FontIcon;

public class MainDashboard extends JFrame {

    private JTabbedPane tabbedPane;
    private JLabel lblTopTitle;

    public MainDashboard() {
        setTitle("NIS Accounting Portal - Dashboard");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setLayout(new BorderLayout());

        initComponents();
        
        // Open the default welcome tab on startup
        openTab(new DashboardPanel(), "Overview Dashboard");
    }

    private void initComponents() {
        // --- 1. THE SIDEBAR ---
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(new Color(41, 50, 65)); 
        sidebar.setPreferredSize(new Dimension(260, 0));

        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 25));
        brandPanel.setOpaque(false);
        JLabel lblBrand = new JLabel("NIS OGUN STATE", FontIcon.of(MaterialDesign.MDI_CHART_PIE, 28, Color.WHITE), SwingConstants.CENTER);
        lblBrand.setFont(new Font("Poppins", Font.BOLD, 22));
        lblBrand.setForeground(Color.WHITE);
        brandPanel.add(lblBrand);
        sidebar.add(brandPanel, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel(new GridBagLayout());
        menuPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(12, 15, 12, 15);

        // Navigation Buttons
        JButton btnDashboard = createMenuButton("Dashboard", MaterialDesign.MDI_VIEW_DASHBOARD);
        JButton btnTransactions = createMenuButton("Transactions", MaterialDesign.MDI_SWAP_HORIZONTAL);
        JButton btnBudgets = createMenuButton("Budgets", MaterialDesign.MDI_BANK);
        JButton btnIncome = createMenuButton("Revenue / Income", MaterialDesign.MDI_CHART_LINE); 
        JButton btnReports = createMenuButton("Reports & Exports", MaterialDesign.MDI_FILE_DOCUMENT);
        JButton btnSettings = createMenuButton("System Settings", MaterialDesign.MDI_SETTINGS);
        JButton btnBackup = createMenuButton("Data Backup", MaterialDesign.MDI_DATABASE); 

        // Wire logic to open tabs
        btnDashboard.addActionListener(e -> openTab(new DashboardPanel(), "Overview Dashboard"));
        btnTransactions.addActionListener(e -> openTab(new TransactionsPanel(), "Transaction Management"));
        btnBudgets.addActionListener(e -> openTab(new BudgetsPanel(), "Budget Allocations"));
        btnIncome.addActionListener(e -> openTab(new IncomePanel(), "Revenue / Income")); 
        btnReports.addActionListener(e -> openTab(new ReportsPanel(), "Financial Reports & Exports"));
        btnSettings.addActionListener(e -> openTab(new SettingsPanel(), "System Settings"));
        btnBackup.addActionListener(e -> openTab(new BackupRestorePanel(), "Data Backup & Restore")); 

        // Add to Menu Panel
        gbc.gridy = 0; menuPanel.add(btnDashboard, gbc);
        gbc.gridy = 1; menuPanel.add(btnTransactions, gbc);
        gbc.gridy = 2; menuPanel.add(btnBudgets, gbc);
        gbc.gridy = 3; menuPanel.add(btnIncome, gbc);
        gbc.gridy = 4; menuPanel.add(btnReports, gbc);
        
        gbc.gridy = 5; gbc.insets = new Insets(20, 15, 5, 15);
        JLabel lblPrefs = new JLabel("PREFERENCES");
        lblPrefs.setForeground(new Color(120, 130, 150));
        lblPrefs.setFont(new Font("Poppins", Font.BOLD, 11));
        menuPanel.add(lblPrefs, gbc);
        
        gbc.gridy = 6; gbc.insets = new Insets(5, 15, 5, 15);
        menuPanel.add(btnSettings, gbc);

        gbc.gridy = 7; 
        menuPanel.add(btnBackup, gbc); 

        JPanel menuWrapper = new JPanel(new BorderLayout());
        menuWrapper.setOpaque(false);
        menuWrapper.add(menuPanel, BorderLayout.NORTH);
        sidebar.add(menuWrapper, BorderLayout.CENTER);

        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        logoutPanel.setOpaque(false);
        JButton btnLogout = new JButton("Secure Logout", FontIcon.of(MaterialDesign.MDI_LOGOUT, 18, Color.WHITE));
        btnLogout.setFont(new Font("Poppins", Font.BOLD, 14));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.putClientProperty(FlatClientProperties.STYLE, "background: #E63946; borderWidth: 0; arc: 10; padding: 10, 30, 10, 30;");
        
        btnLogout.addActionListener(e -> executeLogout());
        
        logoutPanel.add(btnLogout);
        sidebar.add(logoutPanel, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);

        // --- 2. MAIN CONTENT AREA ---
        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setBackground(new Color(245, 246, 250)); 
        
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(Color.WHITE);
        topHeader.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
        topHeader.putClientProperty(FlatClientProperties.STYLE, "borderWidth: 0,0,1,0; borderColor: #E0E0E0;"); 
        
        lblTopTitle = new JLabel("Overview Dashboard");
        lblTopTitle.setFont(new Font("Poppins", Font.BOLD, 18));
        lblTopTitle.setForeground(new Color(41, 50, 65));
        topHeader.add(lblTopTitle, BorderLayout.WEST);
        
        JLabel lblUser = new JLabel("Admin User", FontIcon.of(MaterialDesign.MDI_ACCOUNT_CIRCLE, 24, new Color(33, 163, 102)), SwingConstants.RIGHT);
        lblUser.setFont(new Font("Poppins", Font.BOLD, 14));
        lblUser.setForeground(Color.DARK_GRAY);
        topHeader.add(lblUser, BorderLayout.EAST);
        
        contentWrapper.add(topHeader, BorderLayout.NORTH);

        // --- THE TABBED PANE ---
        tabbedPane = new JTabbedPane();
        tabbedPane.setFocusable(false);
        
        // UPGRADE: Sleeker, thinner browser-style tabs
        tabbedPane.putClientProperty(FlatClientProperties.STYLE, 
            "tabType: card;" + 
            "tabHeight: 32;" + // Thinned out from 40 to 32
            "tabInsets: 0, 15, 0, 15;" + // Removed vertical padding
            "font: 13;" // Slightly smaller text for a crisp look
        );
        
        // Turn on the "X" close buttons
        tabbedPane.putClientProperty(FlatClientProperties.TABBED_PANE_TAB_CLOSABLE, true);
        
        // UPGRADE: The logic to actually destroy the tab when "X" is clicked
        tabbedPane.putClientProperty(FlatClientProperties.TABBED_PANE_TAB_CLOSE_CALLBACK,
            (BiConsumer<JTabbedPane, Integer>) (tabPane, tabIndex) -> {
                tabPane.removeTabAt(tabIndex);
            }
        );

        // Listen for tab changes to update the top header dynamically
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            if (selectedIndex >= 0) {
                String currentTitle = tabbedPane.getTitleAt(selectedIndex);
                lblTopTitle.setText(currentTitle);
                setTitle("NIS Portal - " + currentTitle);
            } else {
                // Fallback if the user closes every single tab
                lblTopTitle.setText("NIS Accounting Portal");
                setTitle("NIS Accounting Portal");
            }
        });

        contentWrapper.add(tabbedPane, BorderLayout.CENTER);

        add(contentWrapper, BorderLayout.CENTER);
    }
    
    private void openTab(JPanel panel, String title) {
        // 1. Check if the tab is already open. If so, switch to it!
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            if (tabbedPane.getTitleAt(i).equals(title)) {
                tabbedPane.setSelectedIndex(i);
                return;
            }
        }
        
        // 2. If it is NOT open, create a new tab and focus it.
        tabbedPane.addTab(title, panel);
        tabbedPane.setSelectedIndex(tabbedPane.getTabCount() - 1);
    }
    
    private JButton createMenuButton(String text, MaterialDesign icon) {
        JButton button = new JButton(text, FontIcon.of(icon, 20, new Color(220, 220, 220)));
        button.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        button.setFont(new java.awt.Font("Poppins", java.awt.Font.PLAIN, 15));
        button.setForeground(new Color(220, 220, 220));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.putClientProperty(FlatClientProperties.STYLE, 
            "background: #293241;" +
            "borderWidth: 0;" +
            "arc: 10;" +
            "padding: 10, 15, 10, 15;" +
            "hoverBackground: #3D5A80;" + 
            "pressedBackground: #1D2430;"
        );
        return button;
    }

    private void executeLogout() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to log out?", 
            "Confirm Logout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose(); 
            
            SwingUtilities.invokeLater(() -> {
                new LoginFrame().setVisible(true);
            });
        }
    }
}