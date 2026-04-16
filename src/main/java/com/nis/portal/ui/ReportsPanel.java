package com.nis.portal.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import com.nis.portal.db.ExpenditureHeadDAO;
import com.nis.portal.db.ReportDAO;
import com.nis.portal.exporter.ExcelExporter;
import com.nis.portal.model.ExpenditureHead;

import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Window;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.net.URL;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import org.kordamp.ikonli.materialdesign.MaterialDesign;
import org.kordamp.ikonli.swing.FontIcon;

public class ReportsPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    
    private JComboBox<String> cbGroup;
    private JComboBox<String> cbHead;
    private JComboBox<String> cbYear;
    private JComboBox<String> cbQuarter;
    private DatePicker dpStart;
    private DatePicker dpEnd;
    private JCheckBox chkLandscape; 
    
    private boolean isQuarterlyMode = true;
    private JLabel lblTotalRecords;
    private JLabel lblTotalAmount; 
    private List<ExpenditureHead> allHeads;
    private Image appLogo;

    public ReportsPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 246, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        allHeads = ExpenditureHeadDAO.getAllHeads();
        loadLogo();
        initComponents();
        loadReport();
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
            System.err.println("Could not load logo.png: " + e.getMessage());
        }
    }

    private void initComponents() {
        JPanel topWrapper = new JPanel(new BorderLayout(0, 15));
        topWrapper.setOpaque(false);

        JLabel lblTitle = new JLabel("Financial Reports & Exports");
        lblTitle.putClientProperty("FlatLaf.styleClass", "h1");
        topWrapper.add(lblTitle, BorderLayout.NORTH);

        JPanel filterCard = new JPanel(new GridBagLayout());
        filterCard.setBackground(Color.WHITE);
        filterCard.putClientProperty(FlatClientProperties.STYLE, "arc: 15; shadowColor: #d1d5db; shadowInsets: 3,3,3,3;");
        filterCard.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 0; gbc.gridx = 0;
        filterCard.add(new JLabel("Main Group:"), gbc);
        cbGroup = new JComboBox<>();
        gbc.gridx = 1; filterCard.add(cbGroup, gbc);

        gbc.gridx = 2; filterCard.add(new JLabel("Head Title:"), gbc);
        cbHead = new JComboBox<>();
        gbc.gridx = 3; filterCard.add(cbHead, gbc);

        populateGroupDropdown();
        cbGroup.addActionListener(e -> updateHeadDropdown());
        if (cbGroup.getItemCount() > 0) updateHeadDropdown();

        gbc.gridy = 1; gbc.gridx = 0;
        
        JToggleButton toggleMode = new JToggleButton("Switch to Date Range", FontIcon.of(MaterialDesign.MDI_CALENDAR_RANGE, 16, Color.DARK_GRAY));
        toggleMode.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleMode.putClientProperty(FlatClientProperties.STYLE, "buttonType: roundRect; background: #e2e8f0;");
        filterCard.add(toggleMode, gbc);

        JPanel dynamicTimePanel = new JPanel();
        CardLayout cardLayout = new CardLayout();
        dynamicTimePanel.setLayout(cardLayout);
        dynamicTimePanel.setOpaque(false);

        JPanel pnlQuarterly = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlQuarterly.setOpaque(false);
        int currentYear = LocalDate.now().getYear();
        String[] years = new String[6];
        for (int i = 0; i < 6; i++) years[i] = String.valueOf(currentYear - i);
        cbYear = new JComboBox<>(years);
        String[] quarters = {"All Year", "Q1 (Jan - Mar)", "Q2 (Apr - Jun)", "Q3 (Jul - Sep)", "Q4 (Oct - Dec)"};
        cbQuarter = new JComboBox<>(quarters);
        pnlQuarterly.add(new JLabel("Year:")); pnlQuarterly.add(cbYear);
        pnlQuarterly.add(new JLabel("Quarter:")); pnlQuarterly.add(cbQuarter);

        JPanel pnlDateRange = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlDateRange.setOpaque(false);
        DatePickerSettings ds1 = new DatePickerSettings(); ds1.setFormatForDatesCommonEra("yyyy-MM-dd");
        dpStart = new DatePicker(ds1); dpStart.setDateToToday();
        DatePickerSettings ds2 = new DatePickerSettings(); ds2.setFormatForDatesCommonEra("yyyy-MM-dd");
        dpEnd = new DatePicker(ds2); dpEnd.setDateToToday();
        pnlDateRange.add(new JLabel("From:")); pnlDateRange.add(dpStart);
        pnlDateRange.add(new JLabel("To:")); pnlDateRange.add(dpEnd);

        dynamicTimePanel.add(pnlQuarterly, "QUARTERLY");
        dynamicTimePanel.add(pnlDateRange, "DATERANGE");

        gbc.gridx = 1; gbc.gridwidth = 3;
        filterCard.add(dynamicTimePanel, gbc);

        toggleMode.addActionListener(e -> {
            if (toggleMode.isSelected()) {
                toggleMode.setText("Switch to Quarterly");
                cardLayout.show(dynamicTimePanel, "DATERANGE");
                isQuarterlyMode = false;
            } else {
                toggleMode.setText("Switch to Date Range");
                cardLayout.show(dynamicTimePanel, "QUARTERLY");
                isQuarterlyMode = true;
            }
        });

        JButton btnGenerate = new JButton("Generate", FontIcon.of(MaterialDesign.MDI_EYE, 18, Color.WHITE));
        btnGenerate.setForeground(Color.WHITE);
        btnGenerate.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGenerate.putClientProperty(FlatClientProperties.STYLE, "background: #3D5A80; borderWidth: 0; arc: 8; padding: 5, 20, 5, 20;");
        btnGenerate.addActionListener(e -> loadReport());
        
        gbc.gridx = 4; gbc.gridwidth = 1; gbc.insets = new Insets(5, 20, 5, 0);
        filterCard.add(btnGenerate, gbc);

        topWrapper.add(filterCard, BorderLayout.CENTER);
        add(topWrapper, BorderLayout.NORTH);

        String[] columns = {"Date", "Main Group", "Head Title", "Payee", "Ref No", "Amount (NGN)", "Purpose", "Type"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(35); 
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.getTableHeader().setBackground(new Color(41, 50, 65));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Poppins", Font.BOLD, 13));
        table.setShowVerticalLines(false); 
        
        // Center Align Headers
        ((DefaultTableCellRenderer)table.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        
        // Center Align columns EXCEPT Amount
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i != 5) {
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        // Right-align and format Amount column
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                if (value != null && !value.toString().trim().isEmpty()) {
                    try {
                        double amount = Double.parseDouble(value.toString().replace(",", ""));
                        value = String.format("%,.2f", amount);
                    } catch (NumberFormatException e) { }
                }
                JLabel c = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                c.setHorizontalAlignment(SwingConstants.RIGHT);
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel leftStats = new JPanel(new FlowLayout(FlowLayout.LEFT, 25, 0));
        leftStats.setOpaque(false);

        lblTotalRecords = new JLabel("Records found: 0");
        lblTotalRecords.setForeground(Color.GRAY);
        lblTotalRecords.putClientProperty("FlatLaf.styleClass", "h3");

        lblTotalAmount = new JLabel("Total Amount: NGN 0.00");
        lblTotalAmount.setFont(new Font("Poppins", Font.BOLD, 16));
        lblTotalAmount.setForeground(new Color(33, 163, 102)); 

        leftStats.add(lblTotalRecords);
        leftStats.add(lblTotalAmount);
        bottomPanel.add(leftStats, BorderLayout.WEST);

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        actionButtons.setOpaque(false);
        
        chkLandscape = new JCheckBox("Landscape Layout");
        chkLandscape.setSelected(true); 
        chkLandscape.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chkLandscape.setFont(new Font("SansSerif", Font.BOLD, 12));

        JButton btnPrint = new JButton("Preview & Print", FontIcon.of(MaterialDesign.MDI_PRINTER, 18, Color.DARK_GRAY));
        btnPrint.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPrint.putClientProperty(FlatClientProperties.STYLE, "background: #FFFFFF; borderColor: #cccccc; borderWidth: 1; arc: 10; padding: 8, 20, 8, 20;");
        
        JButton btnExport = new JButton("Export to Excel (.xlsx)", FontIcon.of(MaterialDesign.MDI_FILE_EXCEL_BOX, 18, Color.WHITE));
        btnExport.setForeground(Color.WHITE);
        btnExport.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExport.putClientProperty(FlatClientProperties.STYLE, "background: #21A366; borderWidth: 0; arc: 10; padding: 8, 20, 8, 20;");
        
        btnPrint.addActionListener(e -> generatePrintPreview());
        btnExport.addActionListener(e -> executeExport());

        actionButtons.add(chkLandscape);
        actionButtons.add(btnPrint);
        actionButtons.add(btnExport);
        bottomPanel.add(actionButtons, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void populateGroupDropdown() {
        cbGroup.removeAllItems();
        cbGroup.addItem("All Groups");
        Set<String> uniqueGroups = new TreeSet<>();
        for (ExpenditureHead head : allHeads) uniqueGroups.add(head.getGroupName());
        for (String group : uniqueGroups) cbGroup.addItem(group);
    }

    private void updateHeadDropdown() {
        cbHead.removeAllItems();
        cbHead.addItem("All Heads");
        String selectedGroup = (String) cbGroup.getSelectedItem();
        if (selectedGroup != null && !selectedGroup.equals("All Groups")) {
            for (ExpenditureHead head : allHeads) {
                if (head.getGroupName().equals(selectedGroup)) cbHead.addItem(head.getHeadName());
            }
        }
    }

    private void loadReport() {
        tableModel.setRowCount(0); 
        String year = isQuarterlyMode ? (String) cbYear.getSelectedItem() : null;
        String quarter = isQuarterlyMode ? (String) cbQuarter.getSelectedItem() : null;
        LocalDate start = isQuarterlyMode ? null : dpStart.getDate();
        LocalDate end = isQuarterlyMode ? null : dpEnd.getDate();
        String group = (String) cbGroup.getSelectedItem();
        String head = (String) cbHead.getSelectedItem();

        double totalSum = 0;

        List<Object[]> reportData = ReportDAO.getFilteredLedger(isQuarterlyMode, year, quarter, start, end, group, head);
        for (Object[] row : reportData) {
            tableModel.addRow(row);
            try {
                double val = Double.parseDouble(row[5].toString().replace(",", ""));
                totalSum += val;
            } catch (Exception e) {}
        }
        
        lblTotalRecords.setText("Records found: " + tableModel.getRowCount());
        lblTotalAmount.setText(String.format("Total Filtered Amount: NGN %,.2f", totalSum));
    }

    private void generatePrintPreview() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "There is no data to print.", "Empty Report", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String subtitle = isQuarterlyMode ? "Period: " + cbQuarter.getSelectedItem() + " " + cbYear.getSelectedItem() : 
            "Period: " + dpStart.getDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy")) + " to " + dpEnd.getDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));

        String groupFilter = cbGroup.getSelectedItem().toString();
        String headFilter = cbHead.getSelectedItem().toString();
        String filterText = groupFilter.equals("All Groups") ? "Category: All Groups & Heads" : 
            "Group: " + groupFilter + "  |  Head Title: " + (headFilter.equals("All Heads") ? "All" : headFilter);

        // --- THE FIX: We now pass the dynamic Total Amount to the Printable class! ---
        CustomReportPrintable printable = new CustomReportPrintable(table, subtitle, filterText, lblTotalAmount.getText());
        
        PrinterJob job = PrinterJob.getPrinterJob();
        PageFormat pf = job.defaultPage();
        if (chkLandscape.isSelected()) {
            pf.setOrientation(PageFormat.LANDSCAPE);
        }
        
        int width = (int) pf.getWidth();
        int height = (int) pf.getHeight();
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        
        try {
            printable.print(g2d, pf, 0);
        } catch (PrinterException ex) {
            System.err.println("Preview generation failed.");
        }
        g2d.dispose();

        showPreviewDialog(printable, img, pf);
    }

    private void showPreviewDialog(CustomReportPrintable printable, BufferedImage pageImage, PageFormat pf) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog previewDialog = new JDialog(owner, "Print Preview", JDialog.ModalityType.APPLICATION_MODAL);
        
        previewDialog.setSize(800, 650);
        previewDialog.setLocationRelativeTo(owner);
        previewDialog.setLayout(new BorderLayout());

        Image scaledImg = pageImage.getScaledInstance(700, -1, Image.SCALE_SMOOTH);
        JLabel imgLabel = new JLabel(new ImageIcon(scaledImg));
        imgLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));

        JPanel previewWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        previewWrapper.setBackground(new Color(220, 220, 220));
        previewWrapper.add(imgLabel);

        JScrollPane scroll = new JScrollPane(previewWrapper);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        previewDialog.add(scroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        JButton btnCancel = new JButton("Cancel");
        JButton btnConfirm = new JButton("Send to Printer", FontIcon.of(MaterialDesign.MDI_PRINTER, 16, Color.WHITE));
        btnConfirm.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnConfirm.putClientProperty(FlatClientProperties.STYLE, "background: #21A366; foreground: #ffffff; borderWidth: 0; arc: 5; padding: 8, 20, 8, 20;");

        btnCancel.addActionListener(e -> previewDialog.dispose());
        btnConfirm.addActionListener(e -> {
            previewDialog.dispose();
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setPrintable(printable, pf); 
            if (job.printDialog()) {
                try { job.print(); } 
                catch (PrinterException ex) { JOptionPane.showMessageDialog(this, "Failed to print.", "Error", JOptionPane.ERROR_MESSAGE); }
            }
        });

        btnPanel.add(btnCancel);
        btnPanel.add(btnConfirm);
        previewDialog.add(btnPanel, BorderLayout.SOUTH);

        previewDialog.setVisible(true);
    }

    class CustomReportPrintable implements Printable {
        private Printable tablePrintable;
        private String subtitle;
        private String filterText;

        // --- THE FIX: We use a MessageFormat footer to stamp the Total Amount at the bottom of the page ---
        public CustomReportPrintable(JTable table, String subtitle, String filterText, String totalText) {
            MessageFormat footerFormat = new MessageFormat(totalText + "    |    Page {0}");
            this.tablePrintable = table.getPrintable(JTable.PrintMode.FIT_WIDTH, null, footerFormat);
            this.subtitle = subtitle;
            this.filterText = filterText;
        }

        @Override
        public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
            Graphics2D g2d = (Graphics2D) g;
            
            double headerHeight = 130.0; 

            PageFormat tablePf = (PageFormat) pf.clone();
            Paper paper = tablePf.getPaper();
            paper.setImageableArea(paper.getImageableX(), paper.getImageableY(), paper.getImageableWidth(), paper.getImageableHeight() - headerHeight);
            tablePf.setPaper(paper);

            AffineTransform originalTransform = g2d.getTransform();

            g2d.translate(0, headerHeight);

            int result = tablePrintable.print(g2d, tablePf, pageIndex);
            
            g2d.setTransform(originalTransform);

            if (result == NO_SUCH_PAGE) {
                return result;
            }

            int pageX = (int) pf.getImageableX();
            int pageWidth = (int) pf.getImageableWidth();
            int startY = (int) pf.getImageableY() + 30; 

            if (appLogo != null) {
                double scale = Math.min((pageWidth * 0.5) / appLogo.getWidth(null), (pf.getImageableHeight() * 0.5) / appLogo.getHeight(null));
                int w = (int)(appLogo.getWidth(null) * scale);
                int h = (int)(appLogo.getHeight(null) * scale);
                int x = pageX + (pageWidth - w) / 2;
                int y = (int)pf.getImageableY() + ((int)pf.getImageableHeight() - h) / 2;

                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f)); 
                g2d.drawImage(appLogo, x, y, w, h, null);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f)); 
            }

            g2d.setColor(Color.BLACK);
            Font titleFont = new Font("SansSerif", Font.BOLD, 22);
            g2d.setFont(titleFont);
            FontMetrics fmTitle = g2d.getFontMetrics();
            
            String titleText = "NIS OGUN STATE";
            int titleWidth = fmTitle.stringWidth(titleText);
            int titleX = pageX + (pageWidth - titleWidth) / 2;

            if (appLogo != null) {
                g2d.drawImage(appLogo, titleX - 60, startY - 25, 45, 45, null);
            }
            g2d.drawString(titleText, titleX, startY);

            g2d.setColor(new Color(61, 90, 128));
            Font subFont = new Font("SansSerif", Font.BOLD, 14);
            g2d.setFont(subFont);
            FontMetrics fmSub = g2d.getFontMetrics();
            
            int subWidth = fmSub.stringWidth(subtitle);
            int subX = pageX + (pageWidth - subWidth) / 2;
            g2d.drawString(subtitle, subX, startY + 25);

            g2d.setColor(Color.DARK_GRAY);
            Font filterFont = new Font("SansSerif", Font.ITALIC, 12);
            g2d.setFont(filterFont);
            FontMetrics fmFilter = g2d.getFontMetrics();
            
            int filterWidth = fmFilter.stringWidth(filterText);
            int filterX = pageX + (pageWidth - filterWidth) / 2;
            g2d.drawString(filterText, filterX, startY + 45);
            
            g2d.setColor(Color.LIGHT_GRAY);
            g2d.drawLine(pageX, startY + 65, pageX + pageWidth, startY + 65);

            return PAGE_EXISTS;
        }
    }

    private void executeExport() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "There is no data to export.", "Empty Report", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Excel Report");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Excel Workbook (*.xlsx)", "xlsx"));
        
        String periodText = isQuarterlyMode ? cbQuarter.getSelectedItem().toString().split(" ")[0] + "_" + cbYear.getSelectedItem() : "CustomRange";
        fileChooser.setSelectedFile(new File("NIS_Ledger_" + periodText + ".xlsx"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".xlsx")) {
                fileToSave = new File(fileToSave.getParentFile(), fileToSave.getName() + ".xlsx");
            }

            if (ExcelExporter.exportTableToExcel(table, fileToSave, "Ledger Report")) {
                JOptionPane.showMessageDialog(this, "Report exported to:\n" + fileToSave.getAbsolutePath(), "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to export. Ensure it is not open in Excel.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}