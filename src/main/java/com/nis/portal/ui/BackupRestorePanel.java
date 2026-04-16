package com.nis.portal.ui;

import com.formdev.flatlaf.FlatClientProperties;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;

import org.kordamp.ikonli.materialdesign.MaterialDesign;
import org.kordamp.ikonli.swing.FontIcon;

public class BackupRestorePanel extends JPanel {

    // IMPORTANT: Change this if your database file is named differently in DatabaseManager.java!
    private static final String DB_FILE_NAME = "nis_portal.db"; 

    public BackupRestorePanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 246, 250));
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        initComponents();
    }

    private void initComponents() {
        // --- HEADER ---
        JPanel topWrapper = new JPanel(new BorderLayout(0, 10));
        topWrapper.setOpaque(false);
        JLabel lblTitle = new JLabel("Database Backup & Restore");
        lblTitle.putClientProperty("FlatLaf.styleClass", "h1");
        topWrapper.add(lblTitle, BorderLayout.NORTH);
        
        JLabel lblSub = new JLabel("Safely export your data or restore from a previous point in time.");
        lblSub.setFont(new Font("Poppins", Font.PLAIN, 14));
        lblSub.setForeground(Color.GRAY);
        topWrapper.add(lblSub, BorderLayout.CENTER);
        
        add(topWrapper, BorderLayout.NORTH);

        // --- MAIN CONTENT (Grid to hold the two giant cards) ---
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 0.5; gbc.weighty = 1.0; 
        gbc.insets = new Insets(20, 10, 20, 10);

        // Card 1: BACKUP
        gbc.gridx = 0; gbc.gridy = 0;
        contentPanel.add(createBackupCard(), gbc);

        // Card 2: RESTORE
        gbc.gridx = 1; gbc.gridy = 0;
        contentPanel.add(createRestoreCard(), gbc);

        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createBackupCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 15; shadowColor: #d1d5db; shadowInsets: 3,3,3,3;");
        card.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.insets = new Insets(10, 10, 20, 10);

        JLabel icon = new JLabel(FontIcon.of(MaterialDesign.MDI_CLOUD_DOWNLOAD, 80, new Color(33, 163, 102)));
        card.add(icon, g);

        g.gridy++; g.insets = new Insets(0, 10, 10, 10);
        JLabel lblTitle = new JLabel("Create a Backup");
        lblTitle.setFont(new Font("Poppins", Font.BOLD, 20));
        lblTitle.setForeground(new Color(41, 50, 65));
        card.add(lblTitle, g);

        g.gridy++; g.insets = new Insets(0, 10, 30, 10);
        JLabel lblDesc = new JLabel("<html><div style='text-align: center;'>Save a secure snapshot of your current database.<br>Store this file on a USB drive or in the cloud.</div></html>");
        lblDesc.setFont(new Font("Poppins", Font.PLAIN, 13));
        lblDesc.setForeground(Color.GRAY);
        card.add(lblDesc, g);

        g.gridy++; g.insets = new Insets(10, 10, 10, 10);
        JButton btnBackup = new JButton("Export Database", FontIcon.of(MaterialDesign.MDI_CONTENT_SAVE, 18, Color.WHITE));
        btnBackup.setForeground(Color.WHITE);
        btnBackup.setFont(new Font("Poppins", Font.BOLD, 15));
        btnBackup.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBackup.putClientProperty(FlatClientProperties.STYLE, "background: #21A366; borderWidth: 0; arc: 10; padding: 12, 30, 12, 30;");
        btnBackup.addActionListener(e -> executeBackup());
        card.add(btnBackup, g);

        return card;
    }

    private JPanel createRestoreCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 15; shadowColor: #d1d5db; shadowInsets: 3,3,3,3;");
        card.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.insets = new Insets(10, 10, 20, 10);

        JLabel icon = new JLabel(FontIcon.of(MaterialDesign.MDI_HISTORY, 80, new Color(230, 57, 70)));
        card.add(icon, g);

        g.gridy++; g.insets = new Insets(0, 10, 10, 10);
        JLabel lblTitle = new JLabel("Restore System");
        lblTitle.setFont(new Font("Poppins", Font.BOLD, 20));
        lblTitle.setForeground(new Color(41, 50, 65));
        card.add(lblTitle, g);

        g.gridy++; g.insets = new Insets(0, 10, 30, 10);
        JLabel lblDesc = new JLabel("<html><div style='text-align: center;'>Rewind the system using a previous backup file.<br><b>Warning:</b> This will overwrite current data!</div></html>");
        lblDesc.setFont(new Font("Poppins", Font.PLAIN, 13));
        lblDesc.setForeground(Color.GRAY);
        card.add(lblDesc, g);

        g.gridy++; g.insets = new Insets(10, 10, 10, 10);
        JButton btnRestore = new JButton("Restore Database", FontIcon.of(MaterialDesign.MDI_ALERT_CIRCLE, 18, Color.WHITE));
        btnRestore.setForeground(Color.WHITE);
        btnRestore.setFont(new Font("Poppins", Font.BOLD, 15));
        btnRestore.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRestore.putClientProperty(FlatClientProperties.STYLE, "background: #E63946; borderWidth: 0; arc: 10; padding: 12, 30, 12, 30;");
        btnRestore.addActionListener(e -> executeRestore());
        card.add(btnRestore, g);

        return card;
    }

    private void executeBackup() {
        File sourceDB = new File(DB_FILE_NAME);
        if (!sourceDB.exists()) {
            JOptionPane.showMessageDialog(this, "Database file not found! Expected: " + DB_FILE_NAME, "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Folder to Save Backup");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HHmmss"));
                File destFolder = chooser.getSelectedFile();
                File destFile = new File(destFolder, "NIS_Backup_" + timestamp + ".db");

                Files.copy(sourceDB.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                
                JOptionPane.showMessageDialog(this, "Backup successfully saved to:\n" + destFile.getAbsolutePath(), "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Failed to create backup: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void executeRestore() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "WARNING: Restoring a database will completely erase any new data entered since that backup was created.\n\nAre you absolutely sure you want to proceed?", 
            "Critical Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
        if (confirm != JOptionPane.YES_OPTION) return;

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Backup File to Restore");
        chooser.setFileFilter(new FileNameExtensionFilter("Database Files (*.db)", "db"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File backupFile = chooser.getSelectedFile();
                File currentDB = new File(DB_FILE_NAME);

                // Overwrite the current database with the backup
                Files.copy(backupFile.toPath(), currentDB.toPath(), StandardCopyOption.REPLACE_EXISTING);
                
                JOptionPane.showMessageDialog(this, "Database restored successfully!\n\nThe application will now restart to apply the changes.", "Restore Complete", JOptionPane.INFORMATION_MESSAGE);
                
                // Force the application to close so the JVM drops all locked connections and reloads the fresh DB on next launch
                System.exit(0);
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Failed to restore database. Please ensure no other windows are using it.\nError: " + e.getMessage(), "Restore Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}