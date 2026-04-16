package com.nis.portal.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.nis.portal.db.BudgetDAO;
import com.nis.portal.db.ExpenditureHeadDAO;
import com.nis.portal.exporter.ExcelExporter;
import com.nis.portal.model.ExpenditureHead;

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

public class BudgetsPanel extends JPanel {

    private JComboBox<String> cbYear, cbGroup, cbHead;
    private JLabel lblAllocated, lblSpent, lblRemaining;
    private JTable tableBudgets;
    private DefaultTableModel tableModel;
    private ModernDonutChart chartPanel;
    private boolean isPopulating = false;
    private Image appLogo;

    public BudgetsPanel() {
        setLayout(new BorderLayout(0, 24));
        setBackground(new Color(248, 250, 252)); 
        setBorder(new EmptyBorder(25, 32, 25, 32));

        loadLogo();
        initComponents();
        populateFilters();
        loadBudgetData();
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
        // --- HEADER SECTION ---
        JPanel headerArea = new JPanel(new BorderLayout());
        headerArea.setOpaque(false);
        
        JLabel lblTitle = new JLabel("Budget Intelligence");
        lblTitle.setFont(new Font("Poppins", Font.BOLD, 28));
        lblTitle.setForeground(new Color(15, 23, 42)); 
        headerArea.add(lblTitle, BorderLayout.WEST);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        filterBar.setOpaque(false);
        
        cbYear = createStyledCombo();
        cbGroup = createStyledCombo();
        cbHead = createStyledCombo();
        
        filterBar.add(new JLabel("Period:")); filterBar.add(cbYear);
        filterBar.add(new JLabel("Group:")); filterBar.add(cbGroup);
        filterBar.add(new JLabel("Category:")); filterBar.add(cbHead);
        
        headerArea.add(filterBar, BorderLayout.EAST);
        add(headerArea, BorderLayout.NORTH);

        // --- BENTO BOX GRID ---
        JPanel bentoGrid = new JPanel(new GridBagLayout());
        bentoGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;

        JPanel metricsCol = new JPanel(new GridLayout(3, 1, 0, 16));
        metricsCol.setOpaque(false);
        
        lblAllocated = new JLabel("NGN 0.00");
        lblSpent = new JLabel("NGN 0.00");
        lblRemaining = new JLabel("NGN 0.00");

        metricsCol.add(createMetricCard("Authorized Budget", lblAllocated, new Color(79, 70, 229), MaterialDesign.MDI_CHECK_CIRCLE));
        metricsCol.add(createMetricCard("Actual Utilization", lblSpent, new Color(245, 158, 11), MaterialDesign.MDI_POLL));
        metricsCol.add(createMetricCard("Available Liquidity", lblRemaining, new Color(16, 185, 129), MaterialDesign.MDI_CASH_MULTIPLE));

        gbc.gridx = 0; gbc.weightx = 0.65; gbc.weighty = 1.0;
        bentoGrid.add(metricsCol, gbc);

        JPanel visualCard = new JPanel(new BorderLayout());
        visualCard.setBackground(Color.WHITE);
        visualCard.putClientProperty(FlatClientProperties.STYLE, "arc: 24; outlineColor: #E2E8F0; borderWidth: 1;");
        visualCard.setBorder(new EmptyBorder(24, 24, 24, 24));
        
        chartPanel = new ModernDonutChart();
        visualCard.add(chartPanel, BorderLayout.CENTER);

        gbc.gridx = 1; gbc.weightx = 0.35; gbc.insets = new Insets(0, 20, 0, 0);
        bentoGrid.add(visualCard, gbc);

        // --- TABLE SECTION ---
        JPanel tableContainer = new JPanel(new BorderLayout(0, 12));
        tableContainer.setOpaque(false);
        
        JLabel lblTable = new JLabel("Expense Breakdown");
        lblTable.setFont(new Font("Poppins", Font.BOLD, 16));
        tableContainer.add(lblTable, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Group", "Head Title", "Allocated", "Spent", "Balance", "Utilization"}, 0);
        tableBudgets = new JTable(tableModel);
        tableBudgets.setRowHeight(35);
        tableBudgets.setShowVerticalLines(false);
        tableBudgets.setIntercellSpacing(new Dimension(0, 0));
        tableBudgets.getTableHeader().setBackground(new Color(248, 250, 252));
        tableBudgets.getTableHeader().setFont(new Font("Poppins", Font.BOLD, 12));
        
        ((DefaultTableCellRenderer)tableBudgets.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < 5; i++) {
            tableBudgets.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        tableBudgets.getColumnModel().getColumn(5).setCellRenderer(new ModernStatusRenderer());

        JScrollPane scroll = new JScrollPane(tableBudgets);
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
        
        JButton btnSet = createPrimaryBtn("Set Custom Budget", MaterialDesign.MDI_PLUS);
        JButton btnUpdate = createSecondaryBtn("Edit Selected", MaterialDesign.MDI_PENCIL);
        JButton btnRemove = createDangerBtn("Remove Selected", MaterialDesign.MDI_DELETE);
        
        btnSet.addActionListener(e -> executeSetBudget());
        btnUpdate.addActionListener(e -> executeUpdateBudget());
        btnRemove.addActionListener(e -> executeRemoveBudget());

        rightFooter.add(btnSet);
        rightFooter.add(btnUpdate);
        rightFooter.add(btnRemove);
        
        footer.add(leftFooter, BorderLayout.WEST);
        footer.add(rightFooter, BorderLayout.EAST);
        tableContainer.add(footer, BorderLayout.SOUTH);

        // Main Wrapper
        JPanel centerWrapper = new JPanel(new BorderLayout(0, 24));
        centerWrapper.setOpaque(false);
        centerWrapper.add(bentoGrid, BorderLayout.NORTH);
        centerWrapper.add(tableContainer, BorderLayout.CENTER);
        
        add(centerWrapper, BorderLayout.CENTER);

        // Listeners
        cbYear.addActionListener(e -> { if(!isPopulating) loadBudgetData(); });
        cbGroup.addActionListener(e -> { if(!isPopulating) { updateHeadDropdown(); loadBudgetData(); }});
        cbHead.addActionListener(e -> { if(!isPopulating) loadBudgetData(); });
    }

    private JComboBox<String> createStyledCombo() {
        JComboBox<String> combo = new JComboBox<>();
        combo.putClientProperty(FlatClientProperties.STYLE, "arc: 12; background: #FFFFFF; focusWidth: 1;");
        combo.setPreferredSize(new Dimension(180, 36));
        return combo;
    }

    private JPanel createMetricCard(String title, JLabel value, Color color, MaterialDesign icon) {
        JPanel card = new JPanel(new BorderLayout(20, 0));
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 20; outlineColor: #E2E8F0; borderWidth: 1;");
        card.setBorder(new EmptyBorder(12, 20, 12, 20));
        JLabel iconLabel = new JLabel(FontIcon.of(icon, 32, color));
        card.add(iconLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        textPanel.setOpaque(false);
        JLabel lblT = new JLabel(title.toUpperCase());
        lblT.setFont(new Font("Poppins", Font.BOLD, 11));
        lblT.setForeground(new Color(100, 116, 139)); 
        
        value.setFont(new Font("Poppins", Font.BOLD, 22));
        value.setForeground(new Color(15, 23, 42));

        textPanel.add(lblT);
        textPanel.add(value);
        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    private JButton createPrimaryBtn(String text, MaterialDesign icon) {
        JButton btn = new JButton(text, FontIcon.of(icon, 16, Color.WHITE));
        btn.putClientProperty(FlatClientProperties.STYLE, "background: #4F46E5; foreground: #FFFFFF; arc: 12; borderWidth: 0; padding: 10,20,10,20;");
        return btn;
    }

    private JButton createSecondaryBtn(String text, MaterialDesign icon) {
        JButton btn = new JButton(text, FontIcon.of(icon, 16, new Color(79, 70, 229)));
        btn.putClientProperty(FlatClientProperties.STYLE, "background: #EEF2FF; foreground: #4F46E5; arc: 12; borderWidth: 0; padding: 10,20,10,20;");
        return btn;
    }

    private JButton createDangerBtn(String text, MaterialDesign icon) {
        JButton btn = new JButton(text, FontIcon.of(icon, 16, new Color(220, 38, 38)));
        btn.putClientProperty(FlatClientProperties.STYLE, "background: #FEF2F2; foreground: #DC2626; arc: 12; borderWidth: 0; padding: 10,20,10,20;");
        return btn;
    }

    // --- LOGIC METHODS ---
    
    private void executeSetBudget() {
        String period = (String) cbYear.getSelectedItem();
        BudgetDialog dialog = new BudgetDialog(SwingUtilities.getWindowAncestor(this), period, null, 0);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            populateFilters();
            cbYear.setSelectedItem(dialog.getSavedPeriod());
            loadBudgetData();
        }
    }

    private void executeUpdateBudget() {
        int row = tableBudgets.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a budget allocation to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String year = (String) cbYear.getSelectedItem();
        String group = (String) tableModel.getValueAt(row, 0);
        String headName = (String) tableModel.getValueAt(row, 1);
        double currentAmount = Double.parseDouble(((String) tableModel.getValueAt(row, 2)).replace(",", ""));

        List<ExpenditureHead> heads = ExpenditureHeadDAO.getAllHeads();
        ExpenditureHead targetHead = null;
        for (ExpenditureHead h : heads) {
            if (h.getGroupName().equals(group) && h.getHeadName().equals(headName)) {
                targetHead = h; break;
            }
        }

        if (targetHead != null) {
            BudgetDialog dialog = new BudgetDialog(SwingUtilities.getWindowAncestor(this), year, targetHead, currentAmount);
            dialog.setVisible(true);
            if (dialog.isSaved()) loadBudgetData();
        } else {
            JOptionPane.showMessageDialog(this, "Cannot edit. This head exists only in expenses. Please create an official budget head first.", "Notice", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void executeRemoveBudget() {
        int row = tableBudgets.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an allocation to remove.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to completely remove this budget allocation?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String year = (String) cbYear.getSelectedItem();
            String group = (String) tableModel.getValueAt(row, 0);
            String headName = (String) tableModel.getValueAt(row, 1);

            int headId = -1;
            for (ExpenditureHead h : ExpenditureHeadDAO.getAllHeads()) {
                if (h.getGroupName().equals(group) && h.getHeadName().equals(headName)) {
                    headId = h.getId(); break;
                }
            }

            if (headId != -1 && BudgetDAO.deleteBudget(headId, year)) {
                loadBudgetData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete allocation. It might only exist as an expense record.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void populateFilters() {
        isPopulating = true;
        cbGroup.removeAllItems(); cbGroup.addItem("All Groups");
        Set<String> groups = new TreeSet<>();
        for(ExpenditureHead h : ExpenditureHeadDAO.getAllHeads()) groups.add(h.getGroupName());
        for(String g : groups) cbGroup.addItem(g);
        
        cbYear.removeAllItems();
        List<String> periods = BudgetDAO.getUniqueBudgetPeriods();
        if (periods.isEmpty()) {
            cbYear.addItem(LocalDate.now().getYear() + "-04-01 TO " + (LocalDate.now().getYear()+1) + "-03-31");
        } else {
            for(String p : periods) cbYear.addItem(p);
        }
        updateHeadDropdown();
        isPopulating = false;
    }

    private void updateHeadDropdown() {
        cbHead.removeAllItems(); cbHead.addItem("All Heads");
        String g = (String)cbGroup.getSelectedItem();
        String p = (String)cbYear.getSelectedItem();
        if(g != null && !"All Groups".equals(g)) {
            for(String h : BudgetDAO.getAvailableHeadsForGroup(p, g)) cbHead.addItem(h);
        }
    }

    private void loadBudgetData() {
        if(cbYear.getSelectedItem() == null) return;
        tableModel.setRowCount(0);
        double aSum = 0, sSum = 0;
        List<Object[]> data = BudgetDAO.getBudgetSummary((String)cbYear.getSelectedItem(), (String)cbGroup.getSelectedItem(), (String)cbHead.getSelectedItem());
        for(Object[] row : data) {
            aSum += Double.parseDouble(row[3].toString().replace(",",""));
            sSum += Double.parseDouble(row[4].toString().replace(",",""));
            tableModel.addRow(new Object[]{row[1], row[2], row[3], row[4], row[5], row[6]});
        }
        lblAllocated.setText(String.format("NGN %,.2f", aSum));
        lblSpent.setText(String.format("NGN %,.2f", sSum));
        double balance = aSum - sSum;
        lblRemaining.setText(String.format("NGN %,.2f", balance));
        lblRemaining.setForeground(balance < 0 ? new Color(220, 38, 38) : new Color(5, 150, 105));
        chartPanel.updateChart(aSum, sSum);
    }

    // --- EXPORT LOGIC ---
    private void executeExport() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "There is no data to export.", "Empty Report", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Excel Report");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Excel Workbook (*.xlsx)", "xlsx"));
        
        String periodText = cbYear.getSelectedItem().toString().replace(" ", "");
        fileChooser.setSelectedFile(new File("NIS_Budget_" + periodText + ".xlsx"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".xlsx")) {
                fileToSave = new File(fileToSave.getParentFile(), fileToSave.getName() + ".xlsx");
            }

            if (ExcelExporter.exportTableToExcel(tableBudgets, fileToSave, "Budget Report")) {
                JOptionPane.showMessageDialog(this, "Report exported to:\n" + fileToSave.getAbsolutePath(), "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to export. Ensure it is not open in Excel.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // --- PRINT PREVIEW ENGINE ---
    private void generatePrintPreview() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "There is no data to print.", "Empty Report", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String subtitle = "Period: " + cbYear.getSelectedItem().toString();
        String filterText = "Source: " + cbGroup.getSelectedItem().toString() + "  |  Category: " + cbHead.getSelectedItem().toString();
        String totalsStr = "Total Allocated: " + lblAllocated.getText() + "    |    Total Spent: " + lblSpent.getText();

        CustomReportPrintable printable = new CustomReportPrintable(tableBudgets, subtitle, filterText, totalsStr);
        
        PrinterJob job = PrinterJob.getPrinterJob();
        PageFormat pf = job.defaultPage();
        pf.setOrientation(PageFormat.LANDSCAPE); 
        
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
            
            String titleText = "NIS OGUN STATE - BUDGET REPORT";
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

    // --- MODERN COMPONENTS ---

    class ModernStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            int p = Integer.parseInt(v.toString());
            JPanel pnl = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
            pnl.setOpaque(false);
            
            JLabel lbl = new JLabel(p + "%");
            lbl.setFont(new Font("Poppins", Font.BOLD, 11));
            lbl.setOpaque(true);
            lbl.setBorder(new EmptyBorder(4, 12, 4, 12));
            
            if (p >= 100) {
                lbl.setBackground(new Color(254, 226, 226)); 
                lbl.setForeground(new Color(153, 27, 27)); 
            } else if (p >= 80) {
                lbl.setBackground(new Color(255, 247, 237)); 
                lbl.setForeground(new Color(154, 52, 18));
            } else {
                lbl.setBackground(new Color(240, 253, 244)); 
                lbl.setForeground(new Color(22, 101, 52));
            }
            
            pnl.add(lbl);
            return pnl;
        }
    }

    class ModernDonutChart extends JPanel {
        private double a, s;
        public void updateChart(double a, double s) { this.a = a; this.s = s; repaint(); }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int sz = Math.min(getWidth(), getHeight()) - 40;
            int x = (getWidth()-sz)/2, y = (getHeight()-sz)/2;

            g2.setColor(new Color(241, 245, 249));
            g2.setStroke(new BasicStroke(24, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new java.awt.geom.Ellipse2D.Double(x+12, y+12, sz-24, sz-24));

            double p = a > 0 ? Math.min(s/a, 1.0) : 0;
            g2.setColor(p >= 1.0 ? new Color(239, 68, 68) : new Color(79, 70, 229));
            g2.draw(new java.awt.geom.Arc2D.Double(x+12, y+12, sz-24, sz-24, 90, -p*360, 0)); // Using 0 for Arc2D.OPEN to avoid compilation issues

            String txt = (int)(p*100) + "%";
            g2.setFont(new Font("Poppins", Font.BOLD, 32));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(new Color(15, 23, 42));
            g2.drawString(txt, (getWidth()-fm.stringWidth(txt))/2, (getHeight()/2) + 12);
        }
    }
}