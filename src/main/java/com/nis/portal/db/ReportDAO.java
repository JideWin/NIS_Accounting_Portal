package com.nis.portal.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    public static List<Object[]> getFilteredLedger(
            boolean isQuarterly, String year, String quarter, 
            LocalDate startDate, LocalDate endDate, 
            String group, String head) {
        
        List<Object[]> rowData = new ArrayList<>();
        
        // 1. Build Base SQL (Filter by Group/Head immediately to save memory)
        StringBuilder sql = new StringBuilder(
            "SELECT t.transaction_date, eh.group_name, eh.head_name, " +
            "t.payee, t.reference_no, t.amount, t.purpose, t.transaction_type " +
            "FROM transactions t " +
            "JOIN expenditure_heads eh ON t.head_id = eh.id " +
            "WHERE t.is_deleted = 0 "
        );
        
        List<Object> params = new ArrayList<>();
        if (!"All Groups".equals(group)) {
            sql.append("AND eh.group_name = ? ");
            params.add(group);
        }
        if (!"All Heads".equals(head)) {
            sql.append("AND eh.head_name = ? ");
            params.add(head);
        }

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = pstmt.executeQuery();
            DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
            
            // 2. Process Dates in Java to guarantee 100% accuracy
            while (rs.next()) {
                String rawDate = rs.getString("transaction_date");
                LocalDate txDate = parseToLocalDate(rawDate);
                
                if (txDate == null) continue; // Skip corrupted dates

                boolean matchDate = false;

                if (isQuarterly) {
                    // --- QUARTERLY LOGIC ---
                    int txYear = txDate.getYear();
                    int txMonth = txDate.getMonthValue();
                    int selYear = Integer.parseInt(year);
                    
                    if (txYear == selYear) {
                        if (quarter.equals("All Year")) {
                            matchDate = true;
                        } else if (quarter.startsWith("Q1") && txMonth >= 1 && txMonth <= 3) {
                            matchDate = true;
                        } else if (quarter.startsWith("Q2") && txMonth >= 4 && txMonth <= 6) {
                            matchDate = true;
                        } else if (quarter.startsWith("Q3") && txMonth >= 7 && txMonth <= 9) {
                            matchDate = true;
                        } else if (quarter.startsWith("Q4") && txMonth >= 10 && txMonth <= 12) {
                            matchDate = true;
                        }
                    }
                } else {
                    // --- DATE RANGE LOGIC ---
                    if (startDate != null && endDate != null) {
                        if (!txDate.isBefore(startDate) && !txDate.isAfter(endDate)) {
                            matchDate = true;
                        }
                    }
                }

                if (matchDate) {
                    rowData.add(new Object[]{
                        txDate.format(outputFormatter),
                        rs.getString("group_name"),
                        rs.getString("head_name"),
                        rs.getString("payee"),
                        rs.getString("reference_no"),
                        String.format("%.2f", rs.getDouble("amount")), 
                        rs.getString("purpose"),
                        rs.getString("transaction_type"),
                        txDate // Hidden column used for perfect chronological sorting
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching filtered report data: " + e.getMessage());
        }

        // 3. Sort chronologically by the hidden LocalDate object
        rowData.sort((row1, row2) -> ((LocalDate) row1[8]).compareTo((LocalDate) row2[8]));

        // 4. Remove the hidden date object before sending to the UI Table
        List<Object[]> finalData = new ArrayList<>();
        for (Object[] row : rowData) {
            Object[] cleanRow = new Object[8];
            System.arraycopy(row, 0, cleanRow, 0, 8);
            finalData.add(cleanRow);
        }

        return finalData;
    }

    // A bulletproof parser that handles standard dates AND raw Excel timestamps
    private static LocalDate parseToLocalDate(String rawDate) {
        if (rawDate == null || rawDate.isEmpty()) return null;
        try {
            if (rawDate.matches("\\d+")) {
                long millis = Long.parseLong(rawDate);
                return java.time.Instant.ofEpochMilli(millis).atZone(java.time.ZoneId.systemDefault()).toLocalDate();
            } else if (rawDate.contains("-")) {
                return java.time.LocalDate.parse(rawDate.split(" ")[0]);
            } else if (rawDate.contains("/")) {
                DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                return java.time.LocalDate.parse(rawDate, inputFormatter);
            }
        } catch (Exception e) {
            return null; 
        }
        return null;
    }
}