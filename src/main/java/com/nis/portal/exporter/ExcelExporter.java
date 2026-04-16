package com.nis.portal.exporter;

import java.io.File;
import java.io.FileOutputStream;
import javax.swing.JTable;
import javax.swing.table.TableModel;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelExporter {

    // Takes ANY JTable in your app and perfectly exports it to an Excel file
    public static boolean exportTableToExcel(JTable table, File file, String sheetName) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(sheetName);
            TableModel model = table.getModel();

            // Create a bold font style for the Excel headers
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // 1. Write the Headers
            Row headerRow = sheet.createRow(0);
            for (int col = 0; col < model.getColumnCount(); col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(model.getColumnName(col));
                cell.setCellStyle(headerStyle);
            }

            // 2. Write the Data Rows
            for (int row = 0; row < model.getRowCount(); row++) {
                Row excelRow = sheet.createRow(row + 1);
                for (int col = 0; col < model.getColumnCount(); col++) {
                    Cell cell = excelRow.createCell(col);
                    Object value = model.getValueAt(row, col);
                    
                    if (value != null) {
                        // If the column is "Amount", try to save it as an actual number so Excel can sum it
                        if (model.getColumnName(col).contains("Amount")) {
                            try {
                                cell.setCellValue(Double.parseDouble(value.toString().replace(",", "")));
                            } catch (NumberFormatException e) {
                                cell.setCellValue(value.toString()); // Fallback to text
                            }
                        } else {
                            cell.setCellValue(value.toString());
                        }
                    }
                }
            }

            // 3. Auto-size the columns to make the Excel file look neat
            for (int col = 0; col < model.getColumnCount(); col++) {
                sheet.autoSizeColumn(col);
            }

            // 4. Save the file to the user's hard drive
            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }
            
            return true;

        } catch (Exception e) {
            System.err.println("Error exporting to Excel: " + e.getMessage());
            return false;
        }
    }
}