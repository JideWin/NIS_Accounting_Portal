package com.nis.portal.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.nis.portal.db.UserDAO;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.kordamp.ikonli.materialdesign.MaterialDesign;
import org.kordamp.ikonli.swing.FontIcon;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private Image appLogo;

    public LoginFrame() {
        setTitle("Secure Login - NIS Accounting Portal");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setResizable(false);
        setLayout(new BorderLayout());

        loadLogo();
        initComponents();
    }

    private void loadLogo() {
        try {
            URL imgURL = getClass().getResource("/logo.png");
            if (imgURL != null) {
                appLogo = new ImageIcon(imgURL).getImage();
            } else {
                File localLogo = new File("logo.png");
                if (localLogo.exists()) {
                    appLogo = new ImageIcon(localLogo.getAbsolutePath()).getImage();
                }
            }
        } catch (Exception e) {
            System.err.println("Could not load logo.png for Login.");
        }
    }

    private void initComponents() {
        // --- LEFT PANEL: BRANDING ---
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(new Color(41, 50, 65)); 
        leftPanel.setPreferredSize(new Dimension(400, 500));
        
        GridBagConstraints gbcLeft = new GridBagConstraints();
        gbcLeft.gridx = 0; gbcLeft.gridy = 0; gbcLeft.insets = new Insets(10, 10, 10, 10);
        
        if (appLogo != null) {
            Image scaledLogo = appLogo.getScaledInstance(120, 120, Image.SCALE_SMOOTH);
            leftPanel.add(new JLabel(new ImageIcon(scaledLogo)), gbcLeft);
        } else {
            leftPanel.add(new JLabel(FontIcon.of(MaterialDesign.MDI_LOCK, 100, Color.WHITE)), gbcLeft);
        }
        
        gbcLeft.gridy++;
        JLabel lblBrand = new JLabel("NIS OGUN STATE");
        lblBrand.setFont(new Font("Poppins", Font.BOLD, 28));
        lblBrand.setForeground(Color.WHITE);
        leftPanel.add(lblBrand, gbcLeft);
        
        gbcLeft.gridy++;
        JLabel lblSub = new JLabel("Enterprise Accounting Portal");
        lblSub.setFont(new Font("Poppins", Font.PLAIN, 14));
        lblSub.setForeground(new Color(200, 200, 200));
        leftPanel.add(lblSub, gbcLeft);

        add(leftPanel, BorderLayout.WEST);

        // --- RIGHT PANEL: LOGIN FORM ---
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 40, 10, 40);
        gbc.weightx = 1.0;

        int row = 0;

        // Welcome Text
        gbc.gridx = 0; gbc.gridy = row++;
        JLabel lblWelcome = new JLabel("Welcome Back");
        lblWelcome.setFont(new Font("Poppins", Font.BOLD, 26));
        lblWelcome.setForeground(new Color(41, 50, 65));
        rightPanel.add(lblWelcome, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(0, 40, 30, 40);
        JLabel lblHint = new JLabel("Please enter your credentials to continue.");
        lblHint.setFont(new Font("Poppins", Font.PLAIN, 13));
        lblHint.setForeground(Color.GRAY);
        rightPanel.add(lblHint, gbc);

        // Username
        gbc.gridy = row++; gbc.insets = new Insets(10, 40, 5, 40);
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Poppins", Font.BOLD, 14));
        rightPanel.add(lblUser, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(0, 40, 15, 40);
        txtUsername = new JTextField();
        txtUsername.putClientProperty(FlatClientProperties.STYLE, "arc: 10; margin: 8,12,8,12; focusWidth: 2;");
        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your username");
        txtUsername.setFont(new Font("Poppins", Font.PLAIN, 15));
        rightPanel.add(txtUsername, gbc);

        // Password
        gbc.gridy = row++; gbc.insets = new Insets(5, 40, 5, 40);
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Poppins", Font.BOLD, 14));
        rightPanel.add(lblPass, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(0, 40, 25, 40);
        txtPassword = new JPasswordField();
        
        // ---> MAGIC HAPPENS HERE: showRevealButton: true <---
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "arc: 10; margin: 8,12,8,12; focusWidth: 2; showRevealButton: true;");
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "••••••••");
        txtPassword.setFont(new Font("Poppins", Font.PLAIN, 15));
        
        txtPassword.addActionListener(e -> executeLogin());
        rightPanel.add(txtPassword, gbc);

        // Login Button
        gbc.gridy = row++; gbc.insets = new Insets(10, 40, 10, 40);
        JButton btnLogin = new JButton("Secure Login", FontIcon.of(MaterialDesign.MDI_LOCK_OPEN_OUTLINE, 18, Color.WHITE));
        btnLogin.setFont(new Font("Poppins", Font.BOLD, 15));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.putClientProperty(FlatClientProperties.STYLE, "background: #21A366; borderWidth: 0; arc: 10; padding: 10, 20, 10, 20;");
        btnLogin.addActionListener(e -> executeLogin());
        rightPanel.add(btnLogin, gbc);

        add(rightPanel, BorderLayout.CENTER);
    }

    private void executeLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (UserDAO.authenticate(username, password)) {
            this.dispose(); 
            
            SwingUtilities.invokeLater(() -> {
                new MainDashboard().setVisible(true);
            });
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Username or Password. Please try again.", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText(""); 
        }
    }
}