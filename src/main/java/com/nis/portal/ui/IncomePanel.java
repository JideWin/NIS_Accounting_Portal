package com.nis.portal.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.nis.portal.db.IncomeDAO;
import com.nis.portal.db.IncomeHeadDAO;
import com.nis.portal.exporter.ExcelExporter;
import com.nis.portal.model.IncomeHead;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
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
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import org.kordamp.ikonli.materialdesign.MaterialDesign;
import org.kordamp.ikonli.swing.FontIcon;

public class IncomePanel extends JPanel {

    private JComboBox<String> cbYear, cbGroup, cbHead;
    private JLabel lblTarget, lblRealized, lblPending;
    private JTable tableIncome;
    private DefaultTableModel tableModel;
    private ModernIncomeChart chartPanel;
    private boolean isPopulating = false;
    private Image appLogo;

    public IncomePanel() {
        setLayout(new BorderLayout(0, 24));
        setBackground(new Color(248, 250, 252)); 
        setBorder(new EmptyBorder(25, 32, 25, 32));
        
        loadLogo();
        initComponents(); 
        populateFilters(); 
        loadData();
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
        JPanel headerArea = new JPanel(new BorderLayout()); 
        headerArea.setOpaque(false);
        JLabel lblTitle = new JLabel("Revenue Targets"); 
        lblTitle.setFont(new Font("Poppins", Font.BOLD, 28)); 
        lblTitle.setForeground(new Color(15, 23, 42)); 
        headerArea.add(lblTitle, BorderLayout.WEST);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0)); 
        filterBar.setOpaque(false);
        cbYear = createStyledCombo(); 
        cbGroup = createStyledCombo(); 
        cbHead = createStyledCombo();
        filterBar.add(new JLabel("Period:")); filterBar.add(cbYear); 
        filterBar.add(new JLabel("Source:")); filterBar.add(cbGroup); 
        filterBar.add(new JLabel("Category:")); filterBar.add(cbHead);
        headerArea.add(filterBar, BorderLayout.EAST); 
        add(headerArea, BorderLayout.NORTH);

        JPanel bentoGrid = new JPanel(new GridBagLayout()); 
        bentoGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints(); 
        gbc.fill = GridBagConstraints.BOTH;

        JPanel metricsCol = new JPanel(new GridLayout(3, 1, 0, 16)); 
        metricsCol.setOpaque(false);
        lblTarget = new JLabel("NGN 0.00"); 
        lblRealized = new JLabel("NGN 0.00"); 
        lblPending = new JLabel("NGN 0.00");
        
        metricsCol.add(createMetricCard("Revenue Target", lblTarget, new Color(59, 130, 246), MaterialDesign.MDI_FLAG_CHECKERED));
        metricsCol.add(createMetricCard("Income Realized", lblRealized, new Color(16, 185, 129), MaterialDesign.MDI_CASH));
        metricsCol.add(createMetricCard("Pending To Goal", lblPending, new Color(245, 158, 11), MaterialDesign.MDI_TIMER_SAND));

        gbc.gridx = 0; gbc.weightx = 0.65; gbc.weighty = 1.0; 
        bentoGrid.add(metricsCol, gbc);

        JPanel visualCard = new JPanel(new BorderLayout()); 
        visualCard.setBackground(Color.WHITE);
        visualCard.putClientProperty(FlatClientProperties.STYLE, "arc: 24; outlineColor: #E2E8F0; borderWidth: 1;");
        visualCard.setBorder(new EmptyBorder(24, 24, 24, 24));
        chartPanel = new ModernIncomeChart(); 
        visualCard.add(chartPanel, BorderLayout.CENTER);
        
        gbc.gridx = 1; gbc.weightx = 0.35; gbc.insets = new Insets(0, 20, 0, 0); 
        bentoGrid.add(visualCard, gbc);

        JPanel tableContainer = new JPanel(new BorderLayout(0, 12)); 
        tableContainer.setOpaque(false);
        JLabel lblTable = new JLabel("Income Breakdown"); 
        lblTable.setFont(new Font("Poppins", Font.BOLD, 16)); 
        tableContainer.add(lblTable, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Source", "Head Title", "Target", "Realized", "Pending", "Achievement"}, 0);
        tableIncome = new JTable(tableModel); 
        tableIncome.setRowHeight(35); // Adjusted to 35px for better data density
        tableIncome.setShowVerticalLines(false);
        tableIncome.getTableHeader().setBackground(new Color(248, 250, 252)); 
        tableIncome.getTableHeader().setFont(new Font("Poppins", Font.BOLD, 12));
        
        ((DefaultTableCellRenderer)tableIncome.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer(); 
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < 5; i++) {
            tableIncome.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        tableIncome.getColumnModel().getColumn(5).setCellRenderer(new IncomeStatusRenderer());

        JScrollPane scroll = new JScrollPane(tableIncome); 
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1)); 
        scroll.getViewport().setBackground(Color.WHITE);
        tableContainer.add(scroll, BorderLayout.CENTER);

        // --- FOOTER BUTTONS ---
        JPanel footer = new JPanel(new BorderLayout()); 
        footer.setOpaque(false);
        
        JPanel leftFooter = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftFooter.setOpaque(false);
        JButton btnPrint = createSecondaryBtn("Print Report", MaterialDesign.MDI_PRINTER);
        JButton btnExport = new JButton("Export Excel", FontIcon.of(MaterialDesign.MDI_FILE_EXCEL, 16, Color.WHITE));
        btnExport.putClientProperty(FlatClientProperties.STYLE, "background: #21A366; foreground: #FFFFFF; arc: 12; borderWidth: 0; padding: 10,20,10,20;");
        
        btnPrint.addActionListener(e -> generatePrintPreview());
        btnExport.addActionListener(e -> executeExport());
        leftFooter.add(btnPrint);
        leftFooter.add(btnExport);

        JPanel rightFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightFooter.setOpaque(false);
        
        JButton btnManage = new JButton("Manage Categories", FontIcon.of(MaterialDesign.MDI_SETTINGS, 16, new Color(71, 85, 105)));
        btnManage.putClientProperty(FlatClientProperties.STYLE, "background: #F1F5F9; foreground: #475569; arc: 12; borderWidth: 0; padding: 10,20,10,20;");
        JButton btnSet = createPrimaryBtn("Set Target", MaterialDesign.MDI_TARGET);
        JButton btnUpdate = createSecondaryBtn("Edit Selected", MaterialDesign.MDI_PENCIL);
        JButton btnRemove = createDangerBtn("Remove", MaterialDesign.MDI_DELETE);
        
        btnManage.addActionListener(e -> {
            ManageIncomeHeadsDialog dialog = new ManageIncomeHeadsDialog(SwingUtilities.getWindowAncestor(this));
            dialog.setVisible(true);
            if (dialog.madeChanges()) populateFilters(); 
        });
        btnSet.addActionListener(e -> {
            IncomeDialog dialog = new IncomeDialog(SwingUtilities.getWindowAncestor(this), (String) cbYear.getSelectedItem(), null, 0); 
            dialog.setVisible(true);
            if (dialog.isSaved()) { populateFilters(); cbYear.setSelectedItem(dialog.getSavedPeriod()); loadData(); }
        });
        btnUpdate.addActionListener(e -> {
            int row = tableIncome.getSelectedRow(); 
            if (row < 0) return;
            String g = (String) tableModel.getValueAt(row, 0); 
            String hName = (String) tableModel.getValueAt(row, 1);
            double amt = Double.parseDouble(((String) tableModel.getValueAt(row, 2)).replace(",", ""));
            IncomeHead h = null; 
            for (IncomeHead ex : IncomeHeadDAO.getAllHeads()) {
                if (ex.getGroupName().equals(g) && ex.getHeadName().equals(hName)) { h = ex; break; }
            }
            if (h != null) { 
                IncomeDialog dialog = new IncomeDialog(SwingUtilities.getWindowAncestor(this), (String) cbYear.getSelectedItem(), h, amt); 
                dialog.setVisible(true); 
                if (dialog.isSaved()) loadData(); 
            }
        });
        btnRemove.addActionListener(e -> {
            int row = tableIncome.getSelectedRow(); 
            if (row < 0) return;
            String g = (String) tableModel.getValueAt(row, 0); 
            String hName = (String) tableModel.getValueAt(row, 1);
            int id = -1; 
            for (IncomeHead h : IncomeHeadDAO.getAllHeads()) {
                if (h.getGroupName().equals(g) && h.getHeadName().equals(hName)) { id = h.getId(); break; }
            }
            if (id != -1 && IncomeDAO.deleteTarget(id, (String) cbYear.getSelectedItem())) loadData();
        });
        
        rightFooter.add(btnManage); rightFooter.add(btnSet); rightFooter.add(btnUpdate); rightFooter.add(btnRemove); 
        footer.add(leftFooter, BorderLayout.WEST);
        footer.add(rightFooter, BorderLayout.EAST);
        tableContainer.add(footer, BorderLayout.SOUTH);

        JPanel centerWrapper = new JPanel(new BorderLayout(0, 24)); 
        centerWrapper.setOpaque(false);
        centerWrapper.add(bentoGrid, BorderLayout.NORTH); 
        centerWrapper.add(tableContainer, BorderLayout.CENTER); 
        add(centerWrapper, BorderLayout.CENTER);

        cbYear.addActionListener(e -> { if(!isPopulating) loadData(); });
        cbGroup.addActionListener(e -> { if(!isPopulating) { updateHeadDropdown(); loadData(); }});
        cbHead.addActionListener(e -> { if(!isPopulating) loadData(); });
    }

    private JComboBox<String> createStyledCombo() { 
        JComboBox<String> c = new JComboBox<>(); 
        c.putClientProperty(FlatClientProperties.STYLE, "arc: 12; background: #FFFFFF; focusWidth: 1;"); 
        c.setPreferredSize(new Dimension(180, 36)); 
        return c; 
    }
    
    private JPanel createMetricCard(String t, JLabel v, Color c, MaterialDesign i) {
        JPanel card = new JPanel(new BorderLayout(20, 0)); 
        card.setBackground(Color.WHITE); 
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 20; outlineColor: #E2E8F0; borderWidth: 1;"); 
        card.setBorder(new EmptyBorder(12, 20, 12, 20)); // Adjusted padding for sleeker look
        card.add(new JLabel(FontIcon.of(i, 32, c)), BorderLayout.WEST);
        
        JPanel txt = new JPanel(new GridLayout(2, 1, 0, 4)); 
        txt.setOpaque(false); 
        JLabel lbl = new JLabel(t.toUpperCase()); 
        lbl.setFont(new Font("Poppins", Font.BOLD, 11)); 
        lbl.setForeground(new Color(100, 116, 139)); 
        v.setFont(new Font("Poppins", Font.BOLD, 22)); 
        v.setForeground(new Color(15, 23, 42)); 
        
        txt.add(lbl); txt.add(v); 
        card.add(txt, BorderLayout.CENTER); 
        return card;
    }
    
    private JButton createPrimaryBtn(String t, MaterialDesign i) { 
        JButton b = new JButton(t, FontIcon.of(i, 16, Color.WHITE)); 
        b.putClientProperty(FlatClientProperties.STYLE, "background: #10B981; foreground: #FFFFFF; arc: 12; borderWidth: 0; padding: 10,20,10,20;"); 
        return b; 
    }
    
    private JButton createSecondaryBtn(String t, MaterialDesign i) { 
        JButton b = new JButton(t, FontIcon.of(i, 16, new Color(16, 185, 129))); 
        b.putClientProperty(FlatClientProperties.STYLE, "background: #ECFDF5; foreground: #10B981; arc: 12; borderWidth: 0; padding: 10,20,10,20;"); 
        return b; 
    }
    
    private JButton createDangerBtn(String t, MaterialDesign i) { 
        JButton b = new JButton(t, FontIcon.of(i, 16, new Color(220, 38, 38))); 
        b.putClientProperty(FlatClientProperties.STYLE, "background: #FEF2F2; foreground: #DC2626; arc: 12; borderWidth: 0; padding: 10,20,10,20;"); 
        return b; 
    }

    private void populateFilters() {
        isPopulating = true; 
        cbGroup.removeAllItems(); 
        cbGroup.addItem("All Groups");
        Set<String> groups = new TreeSet<>(); 
        for(IncomeHead h : IncomeHeadDAO.getAllHeads()) groups.add(h.getGroupName());
        for(String g : groups) cbGroup.addItem(g);
        
        cbYear.removeAllItems(); 
        List<String> p = IncomeDAO.getUniquePeriods();
        if (p.isEmpty()) {
            cbYear.addItem(LocalDate.now().getYear() + "-04-01 TO " + (LocalDate.now().getYear()+1) + "-03-31"); 
        } else {
            for(String pr : p) cbYear.addItem(pr);
        }
        updateHeadDropdown(); 
        isPopulating = false;
    }

    private void updateHeadDropdown() {
        cbHead.removeAllItems(); 
        cbHead.addItem("All Heads"); 
        String g = (String)cbGroup.getSelectedItem(); 
        String p = (String)cbYear.getSelectedItem();
        if(g != null && !"All Groups".equals(g)) {
            for(String h : IncomeDAO.getAvailableHeadsForGroup(p, g)) cbHead.addItem(h);
        }
    }

    private void loadData() {
        if(cbYear.getSelectedItem() == null) return;
        tableModel.setRowCount(0); 
        double tSum = 0, rSum = 0;
        List<Object[]> data = IncomeDAO.getIncomeSummary((String)cbYear.getSelectedItem(), (String)cbGroup.getSelectedItem(), (String)cbHead.getSelectedItem());
        for(Object[] row : data) {
            tSum += Double.parseDouble(row[3].toString().replace(",","")); 
            rSum += Double.parseDouble(row[4].toString().replace(",",""));
            tableModel.addRow(new Object[]{row[1], row[2], row[3], row[4], row[5], row[6]});
        }
        lblTarget.setText(String.format("NGN %,.2f", tSum)); 
        lblRealized.setText(String.format("NGN %,.2f", rSum));
        double pending = tSum - rSum; 
        if (pending < 0) pending = 0;
        lblPending.setText(String.format("NGN %,.2f", pending));
        chartPanel.updateChart(tSum, rSum);
    }

    // --- NEW: EXPORT LOGIC ---
    private void executeExport() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "There is no data to export.", "Empty Report", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Excel Report");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Excel Workbook (*.xlsx)", "xlsx"));
        
        String periodText = cbYear.getSelectedItem().toString().replace(" ", "");
        fileChooser.setSelectedFile(new File("NIS_Revenue_" + periodText + ".xlsx"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".xlsx")) {
                fileToSave = new File(fileToSave.getParentFile(), fileToSave.getName() + ".xlsx");
            }

            if (ExcelExporter.exportTableToExcel(tableIncome, fileToSave, "Revenue Report")) {
                JOptionPane.showMessageDialog(this, "Report exported to:\n" + fileToSave.getAbsolutePath(), "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to export. Ensure it is not open in Excel.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // --- NEW: PRINT PREVIEW ENGINE ---
    private void generatePrintPreview() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "There is no data to print.", "Empty Report", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String subtitle = "Period: " + cbYear.getSelectedItem().toString();
        String filterText = "Source: " + cbGroup.getSelectedItem().toString() + "  |  Category: " + cbHead.getSelectedItem().toString();
        String totalsStr = "Total Target: " + lblTarget.getText() + "    |    Total Realized: " + lblRealized.getText();

        CustomReportPrintable printable = new CustomReportPrintable(tableIncome, subtitle, filterText, totalsStr);
        
        PrinterJob job = PrinterJob.getPrinterJob();
        PageFormat pf = job.defaultPage();
        pf.setOrientation(PageFormat.LANDSCAPE); // Force landscape for wide tables
        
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

        btnPanel.add(btnCancel); btnPanel.add(btnConfirm);
        previewDialog.add(btnPanel, BorderLayout.SOUTH);
        previewDialog.setVisible(true);
    }

    class CustomReportPrintable implements Printable {
        private Printable tablePrintable;
        private String subtitle;
        private String filterText;

        public CustomReportPrintable(JTable table, String subtitle, String filterText, String totalsStr) {
            MessageFormat footerFormat = new MessageFormat(totalsStr + "    |    Page {0}");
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

            java.awt.geom.AffineTransform originalTransform = g2d.getTransform();
            g2d.translate(0, headerHeight);

            int result = tablePrintable.print(g2d, tablePf, pageIndex);
            g2d.setTransform(originalTransform);

            if (result == NO_SUCH_PAGE) return result;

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
            
            String titleText = "NIS OGUN STATE - REVENUE REPORT";
            int titleWidth = fmTitle.stringWidth(titleText);
            int titleX = pageX + (pageWidth - titleWidth) / 2;

            if (appLogo != null) g2d.drawImage(appLogo, titleX - 60, startY - 25, 45, 45, null);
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

    class IncomeStatusRenderer extends DefaultTableCellRenderer {
        @Override 
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            int p = Integer.parseInt(v.toString()); 
            JPanel pnl = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8)); 
            pnl.setOpaque(false);
            JLabel lbl = new JLabel(p + "%"); 
            lbl.setFont(new Font("Poppins", Font.BOLD, 11)); 
            lbl.setOpaque(true); 
            lbl.setBorder(new EmptyBorder(4, 12, 4, 12));
            if (p >= 100) { lbl.setBackground(new Color(209, 250, 229)); lbl.setForeground(new Color(6, 95, 70)); } 
            else if (p >= 50) { lbl.setBackground(new Color(254, 243, 199)); lbl.setForeground(new Color(146, 64, 14)); } 
            else { lbl.setBackground(new Color(254, 226, 226)); lbl.setForeground(new Color(153, 27, 27)); } 
            pnl.add(lbl); return pnl;
        }
    }

    class ModernIncomeChart extends JPanel {
        private double t, r;
        public void updateChart(double t, double r) { this.t = t; this.r = r; repaint(); }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g); 
            Graphics2D g2 = (Graphics2D) g; 
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int sz = Math.min(getWidth(), getHeight()) - 40; 
            int x = (getWidth()-sz)/2, y = (getHeight()-sz)/2;
            g2.setColor(new Color(241, 245, 249)); 
            g2.setStroke(new BasicStroke(24, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); 
            g2.draw(new Ellipse2D.Double(x+12, y+12, sz-24, sz-24));
            
            double p = t > 0 ? Math.min(r/t, 1.0) : 0;
            g2.setColor(p >= 1.0 ? new Color(16, 185, 129) : new Color(59, 130, 246)); 
            g2.draw(new Arc2D.Double(x+12, y+12, sz-24, sz-24, 90, -p*360, 0));
            
            String txt = (int)((t > 0 ? (r/t) : 0)*100) + "%"; 
            g2.setFont(new Font("Poppins", Font.BOLD, 32));
            g2.setColor(new Color(15, 23, 42)); 
            g2.drawString(txt, (getWidth()-g2.getFontMetrics().stringWidth(txt))/2, (getHeight()/2) + 12);
        }
    }
}