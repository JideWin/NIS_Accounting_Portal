package com.nis.portal.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.nis.portal.db.SettingsDAO;
import com.nis.portal.db.UserDAO;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import org.kordamp.ikonli.materialdesign.MaterialDesign;
import org.kordamp.ikonli.swing.FontIcon;

public class SettingsPanel extends JPanel {

    private JTextField txtOrgName;
    private JTextField txtCurrency;
    
    private JTextField txtUsername;
    private JPasswordField txtCurrentPass;
    private JPasswordField txtNewPass;
    private JPasswordField txtConfirmPass;

    public SettingsPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 246, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        initComponents();
        loadCurrentSettings();
    }

    private void initComponents() {
        JPanel topWrapper = new JPanel(new BorderLayout(0, 10));
        topWrapper.setOpaque(false);
        JLabel lblTitle = new JLabel("System Settings");
        lblTitle.putClientProperty("FlatLaf.styleClass", "h1");
        topWrapper.add(lblTitle, BorderLayout.NORTH);
        add(topWrapper, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0; gbc.gridx = 0; gbc.insets = new Insets(0, 0, 15, 0);

        gbc.gridy = 0; contentPanel.add(createGeneralSettingsCard(), gbc);
        gbc.gridy = 1; contentPanel.add(createSecurityCard(), gbc);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(contentPanel, BorderLayout.NORTH);

        // --- THE FIX: SEAMLESS SCROLL PANE ---
        JScrollPane scrollPane = new JScrollPane(wrapper);
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); // Hide ugly borders
        scrollPane.getViewport().setBackground(new Color(245, 246, 250)); // Match background
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); // Smooth scrolling speed
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createGeneralSettingsCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 15; shadowColor: #d1d5db; shadowInsets: 3,3,3,3;");
        card.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20)); // Tightened padding

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1.0;
        g.insets = new Insets(8, 10, 5, 10);

        JLabel lblTitle = new JLabel("General Preferences", FontIcon.of(MaterialDesign.MDI_SETTINGS, 20, new Color(61, 90, 128)), JLabel.LEFT);
        lblTitle.setFont(new Font("Poppins", Font.BOLD, 16));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; card.add(lblTitle, g);

        String inputStyle = "arc: 8; margin: 6,10,6,10; focusWidth: 2;";

        g.gridwidth = 1; g.gridy = 1; g.weightx = 0;
        card.add(new JLabel("Organization Name:"), g);
        txtOrgName = new JTextField();
        txtOrgName.putClientProperty(FlatClientProperties.STYLE, inputStyle);
        g.gridx = 1; g.weightx = 1.0; card.add(txtOrgName, g);

        g.gridx = 0; g.gridy = 2; g.weightx = 0;
        card.add(new JLabel("Default Currency:"), g);
        txtCurrency = new JTextField();
        txtCurrency.putClientProperty(FlatClientProperties.STYLE, inputStyle);
        g.gridx = 1; g.weightx = 1.0; card.add(txtCurrency, g);

        JButton btnSaveGeneral = new JButton("Save Preferences", FontIcon.of(MaterialDesign.MDI_CONTENT_SAVE, 16, Color.WHITE));
        btnSaveGeneral.setForeground(Color.WHITE);
        btnSaveGeneral.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSaveGeneral.putClientProperty(FlatClientProperties.STYLE, "background: #3D5A80; borderWidth: 0; arc: 8; padding: 8, 20, 8, 20;");
        btnSaveGeneral.addActionListener(e -> saveGeneralSettings());
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnPanel.setOpaque(false); btnPanel.add(btnSaveGeneral);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; g.insets = new Insets(10, 10, 0, 10);
        card.add(btnPanel, g);

        return card;
    }

    private JPanel createSecurityCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 15; shadowColor: #d1d5db; shadowInsets: 3,3,3,3;");
        card.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20)); // Tightened padding

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1.0;
        g.insets = new Insets(8, 10, 5, 10);

        JLabel lblTitle = new JLabel("Account Security", FontIcon.of(MaterialDesign.MDI_LOCK, 20, new Color(230, 57, 70)), JLabel.LEFT);
        lblTitle.setFont(new Font("Poppins", Font.BOLD, 16));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; card.add(lblTitle, g);

        String inputStyle = "arc: 8; margin: 6,10,6,10; focusWidth: 2;";
        String passStyle = inputStyle + " showRevealButton: true;";

        // Username Field
        g.gridwidth = 1; g.gridy = 1; g.weightx = 0;
        card.add(new JLabel("Login Username:"), g);
        txtUsername = new JTextField();
        txtUsername.putClientProperty(FlatClientProperties.STYLE, inputStyle);
        g.gridx = 1; g.weightx = 1.0; card.add(txtUsername, g);

        // Current Password
        g.gridx = 0; g.gridy = 2; g.weightx = 0;
        card.add(new JLabel("Current Password (Required):"), g);
        txtCurrentPass = new JPasswordField();
        txtCurrentPass.putClientProperty(FlatClientProperties.STYLE, passStyle);
        g.gridx = 1; g.weightx = 1.0; card.add(txtCurrentPass, g);

        // New Password
        g.gridx = 0; g.gridy = 3; g.weightx = 0;
        card.add(new JLabel("New Password (Optional):"), g);
        txtNewPass = new JPasswordField();
        txtNewPass.putClientProperty(FlatClientProperties.STYLE, passStyle);
        g.gridx = 1; g.weightx = 1.0; card.add(txtNewPass, g);

        // Confirm Password
        g.gridx = 0; g.gridy = 4; g.weightx = 0;
        card.add(new JLabel("Confirm New Password:"), g);
        txtConfirmPass = new JPasswordField();
        txtConfirmPass.putClientProperty(FlatClientProperties.STYLE, passStyle);
        g.gridx = 1; g.weightx = 1.0; card.add(txtConfirmPass, g);

        JButton btnSavePass = new JButton("Update Security", FontIcon.of(MaterialDesign.MDI_KEY, 16, Color.WHITE));
        btnSavePass.setForeground(Color.WHITE);
        btnSavePass.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSavePass.putClientProperty(FlatClientProperties.STYLE, "background: #E63946; borderWidth: 0; arc: 8; padding: 8, 20, 8, 20;");
        btnSavePass.addActionListener(e -> updateSecurity());
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnPanel.setOpaque(false); btnPanel.add(btnSavePass);
        g.gridx = 0; g.gridy = 5; g.gridwidth = 2; g.insets = new Insets(10, 10, 0, 10);
        card.add(btnPanel, g);

        return card;
    }

    private void loadCurrentSettings() {
        txtOrgName.setText(SettingsDAO.getSetting("org_name", "NIS OGUN STATE"));
        txtCurrency.setText(SettingsDAO.getSetting("currency", "NGN"));
        txtUsername.setText(UserDAO.getCurrentUsername());
    }

    private void saveGeneralSettings() {
        String org = txtOrgName.getText().trim();
        String curr = txtCurrency.getText().trim();

        if (org.isEmpty() || curr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fields cannot be empty.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SettingsDAO.saveSetting("org_name", org.toUpperCase());
        SettingsDAO.saveSetting("currency", curr.toUpperCase());
        JOptionPane.showMessageDialog(this, "General Preferences saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateSecurity() {
        String currentUname = UserDAO.getCurrentUsername();
        String newUname = txtUsername.getText().trim();
        String currentPass = new String(txtCurrentPass.getPassword());
        String newPass = new String(txtNewPass.getPassword());
        String confirm = new String(txtConfirmPass.getPassword());

        if (newUname.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username cannot be empty.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (currentPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "You must enter your Current Password to make security changes.", "Authentication Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!newPass.isEmpty()) {
            if (!newPass.equals(confirm)) {
                JOptionPane.showMessageDialog(this, "New passwords do not match.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (newPass.length() < 6) {
                JOptionPane.showMessageDialog(this, "New password must be at least 6 characters long.", "Weak Password", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        if (UserDAO.updateCredentials(currentUname, currentPass, newUname, newPass)) {
            JOptionPane.showMessageDialog(this, "Account Security updated successfully!\n\nPlease use these credentials on your next login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            txtCurrentPass.setText("");
            txtNewPass.setText("");
            txtConfirmPass.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Incorrect Current Password. Access Denied.", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}