package com.nis.portal.importer;

import com.nis.portal.db.ExpenditureHeadDAO;
import com.nis.portal.db.TransactionDAO;
import com.nis.portal.model.Transaction;
import java.io.File;
import java.io.FileInputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelImporter {

    public static void importWorkbook(File file) {
        // Extract Group Name from the file name (e.g., "COMMITTEES.xlsx" -> "COMMITTEES")
        String groupName = file.getName().replace(".xlsx", "").toUpperCase().trim();
        
        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {

            System.out.println("Starting import for: " + groupName);

            // Loop through every sheet in the workbook
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                String headName = sheet.getSheetName().trim();
                
                // Skip empty or hidden sheets
                if (workbook.isSheetHidden(i) || sheet.getPhysicalNumberOfRows() == 0) continue;

                // 1. Get or Create the Category in the Database
                int headId = ExpenditureHeadDAO.getOrCreateHeadId(groupName, headName);
                if (headId == -1) continue;

                // 2. Process the sheet and get all transactions
                List<Transaction> transactions = processSheet(sheet, headId);

                // 3. Batch insert the transactions into SQLite
                if (!transactions.isEmpty()) {
                    TransactionDAO.insertTransactionsBatch(transactions);
                    System.out.println("Imported " + transactions.size() + " records into " + headName);
                }
            }
            System.out.println("Workbook import complete!");

        } catch (Exception e) {
            System.err.println("Failed to read Excel file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static List<Transaction> processSheet(Sheet sheet, int headId) {
        List<Transaction> transactions = new ArrayList<>();
        
        int dateCol = -1, payeeCol = -1, refCol = -1, amountCol = -1, purposeCol = -1;
        boolean headerFound = false;

        for (Row row : sheet) {
            // Step A: Find the Header Row dynamically
            if (!headerFound) {
                for (Cell cell : row) {
                    if (cell.getCellType() == CellType.STRING) {
                        String headerStr = cell.getStringCellValue().toUpperCase().trim();
                        if (headerStr.contains("DATE")) dateCol = cell.getColumnIndex();
                        else if (headerStr.contains("PAYEE") || headerStr.contains("PARTICULAR")) payeeCol = cell.getColumnIndex();
                        else if (headerStr.contains("CHEQUE") || headerStr.contains("REF")) refCol = cell.getColumnIndex();
                        else if (headerStr.contains("AMOUNT")) amountCol = cell.getColumnIndex();
                        else if (headerStr.contains("PURPOSE") || headerStr.contains("REMARK")) purposeCol = cell.getColumnIndex();
                    }
                }
                // If we found at least DATE and AMOUNT, we assume this is the header row
                if (dateCol != -1 && amountCol != -1) {
                    headerFound = true;
                }
                continue; // Skip the header row itself
            }

            // Step B: Parse Data Rows
            try {
                Cell dateCell = (dateCol != -1) ? row.getCell(dateCol) : null;
                Cell amountCell = (amountCol != -1) ? row.getCell(amountCol) : null;

                // Skip rows that don't have a valid date or amount
                if (dateCell == null || amountCell == null || isCellEmpty(dateCell) || isCellEmpty(amountCell)) {
                    continue;
                }

                LocalDate date = parseDate(dateCell);
                if (date == null) continue; // Not a valid date row

                double amount = parseAmount(amountCell);
                if (amount == 0.0) continue; 

                String payee = getCellString(row, payeeCol);
                String refNo = getCellString(row, refCol);
                String purpose = getCellString(row, purposeCol);

                // Create the transaction and add to our batch list
                // By default, the Transaction constructor sets the type to "EXPENSE", 
                // which perfectly matches the project top-up logic!
                Transaction t = new Transaction(headId, date, payee, refNo, amount, purpose);
                transactions.add(t);

            } catch (Exception e) {
                System.err.println("Skipping malformed row " + row.getRowNum() + " in sheet " + sheet.getSheetName());
            }
        }
        return transactions;
    }

    // --- Helper Parsing Methods ---

    private static LocalDate parseDate(Cell cell) {
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getDateCellValue().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        } else if (cell.getCellType() == CellType.STRING) {
            String dateStr = cell.getStringCellValue().trim();
            try {
                if (dateStr.contains("/")) {
                    return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                } else if (dateStr.contains("-")) {
                    return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                }
            } catch (DateTimeParseException e) {
                return null;
            }
        }
        return null;
    }

    private static double parseAmount(Cell cell) {
        if (cell.getCellType() == CellType.NUMERIC) {
            return cell.getNumericCellValue();
        } else if (cell.getCellType() == CellType.STRING) {
            try {
                String amtStr = cell.getStringCellValue().replace(",", "").replace("N", "").trim();
                return Double.parseDouble(amtStr);
            } catch (NumberFormatException e) {
                return 0.0;
            }
        }
        return 0.0;
    }

    private static String getCellString(Row row, int colIndex) {
        if (colIndex == -1) return "";
        Cell cell = row.getCell(colIndex);
        if (cell == null) return "";
        
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue().trim();
        } else if (cell.getCellType() == CellType.NUMERIC) {
            // Handles cases where Cheque Numbers are typed as raw numbers
            return String.valueOf((long) cell.getNumericCellValue());
        }
        return "";
    }

    private static boolean isCellEmpty(Cell cell) {
        return cell.getCellType() == CellType.BLANK || 
              (cell.getCellType() == CellType.STRING && cell.getStringCellValue().trim().isEmpty());
    }
}