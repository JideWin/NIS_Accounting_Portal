package com.nis.portal.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.nis.portal.importer.ExcelImporter;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

import org.kordamp.ikonli.materialdesign.MaterialDesign;
import org.kordamp.ikonli.swing.FontIcon;

public class ImportPanel extends JPanel {

    private File selectedFile;
    private JLabel lblFileName;
    private JButton btnSelectFile;
    private JButton btnImport;
    private JProgressBar progressBar;
    private JLabel lblStatus;

    public ImportPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 246, 250)); // Match the dashboard background
        initComponents();
    }

    private void initComponents() {
        // 1. Header Section
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 20));
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("Import Excel Data");
        title.putClientProperty("FlatLaf.styleClass", "h1");
        headerPanel.add(title);
        add(headerPanel, BorderLayout.NORTH);

        // 2. The Main Card (Centered)
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(500, 350));
        // FlatLaf styling for a subtle drop shadow and rounded corners
        card.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc: 20;" +
                "shadowColor: #d1d5db;" +
                "shadowInsets: 5,5,5,5;");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Big Excel Icon
        JLabel iconLabel = new JLabel(FontIcon.of(MaterialDesign.MDI_FILE_EXCEL_BOX, 64, new Color(33, 163, 102))); // Excel Green
        iconLabel.setHorizontalAlignment(JLabel.CENTER);
        card.add(iconLabel, gbc);

        // Instructions
        gbc.gridy++;
        JLabel lblInstructions = new JLabel("Upload a .xlsx workbook to synchronize transactions.", JLabel.CENTER);
        lblInstructions.setForeground(Color.GRAY);
        card.add(lblInstructions, gbc);

        // Selected File Label
        gbc.gridy++;
        lblFileName = new JLabel("No file selected", JLabel.CENTER);
        lblFileName.putClientProperty("FlatLaf.styleClass", "h3");
        card.add(lblFileName, gbc);

        // Select File Button
        gbc.gridy++;
       btnSelectFile = new JButton("Browse Files", FontIcon.of(MaterialDesign.MDI_FOLDER, 18, Color.WHITE));
        stylePrimaryButton(btnSelectFile, "#3D5A80", "#293241");
        btnSelectFile.addActionListener(e -> openFileChooser());
        card.add(btnSelectFile, gbc);

        // Import Button (Disabled by default)
        gbc.gridy++;
        btnImport = new JButton("Start Import", FontIcon.of(MaterialDesign.MDI_CLOUD_UPLOAD, 18, Color.WHITE));
        stylePrimaryButton(btnImport, "#21A366", "#1B8553"); // Green button
        btnImport.setEnabled(false);
        btnImport.addActionListener(e -> executeImport());
        card.add(btnImport, gbc);

        // Progress Bar
        gbc.gridy++;
        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false); // Hidden until import starts
        card.add(progressBar, gbc);

        // Status Label
        gbc.gridy++;
        lblStatus = new JLabel("", JLabel.CENTER);
        card.add(lblStatus, gbc);

        centerWrapper.add(card);
        add(centerWrapper, BorderLayout.CENTER);
    }

    private void stylePrimaryButton(JButton button, String bgColor, String hoverColor) {
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setIconTextGap(10);
        button.putClientProperty(FlatClientProperties.STYLE, "" +
                "background: " + bgColor + ";" +
                "hoverBackground: " + hoverColor + ";" +
                "borderWidth: 0;" +
                "arc: 10;" +
                "margin: 10, 20, 10, 20");
    }

    private void openFileChooser() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select NIS Accounting Workbook");
        
        // Restrict to only .xlsx files
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Excel Workbooks (*.xlsx)", "xlsx");
        fileChooser.setFileFilter(filter);
        fileChooser.setAcceptAllFileFilterUsed(false);

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = fileChooser.getSelectedFile();
            lblFileName.setText(selectedFile.getName());
            lblFileName.setForeground(new Color(41, 50, 65));
            btnImport.setEnabled(true); // Unlock the import button
            lblStatus.setText("");
        }
    }

    private void executeImport() {
        if (selectedFile == null) return;

        // Lock the UI
        btnSelectFile.setEnabled(false);
        btnImport.setEnabled(false);
        progressBar.setVisible(true);
        lblStatus.setText("Reading and importing data... Please wait.");
        lblStatus.setForeground(Color.BLUE);

        // Run the import engine in the background
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                // Call the Smart Importer we built earlier
                ExcelImporter.importWorkbook(selectedFile);
                return null;
            }

            @Override
            protected void done() {
                // Unlock the UI when finished
                progressBar.setVisible(false);
                btnSelectFile.setEnabled(true);
                btnImport.setEnabled(false); // Force them to select a new file if they want to import again
                selectedFile = null;
                lblFileName.setText("No file selected");
                
                lblStatus.setText("Import completed successfully!");
                lblStatus.setForeground(new Color(33, 163, 102)); // Success Green
            }
        };
        worker.execute();
    }
}