package com.nis.portal.db;

import com.nis.portal.model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    // --- 1. SINGLE RECORD INSERTION (For Add/Edit UI) ---
    public static boolean insertTransaction(Transaction t) {
        String sql = "INSERT INTO transactions (head_id, transaction_date, payee, reference_no, amount, purpose, transaction_type, is_deleted) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, 0)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, t.getHeadId());
            pstmt.setDate(2, java.sql.Date.valueOf(t.getTransactionDate()));
            pstmt.setString(3, t.getPayee());
            pstmt.setString(4, t.getReferenceNo());
            pstmt.setDouble(5, t.getAmount());
            pstmt.setString(6, t.getPurpose());
            pstmt.setString(7, t.getTransactionType());
            
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error inserting transaction: " + e.getMessage());
            return false;
        }
    }

    // --- 2. BATCH INSERTION (For Excel Importer) ---
    public static boolean insertTransactionsBatch(List<Transaction> transactions) {
        String sql = "INSERT INTO transactions (head_id, transaction_date, payee, reference_no, amount, purpose, transaction_type, is_deleted) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, 0)";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            // Turn off auto-commit to speed up the massive Excel batch insert
            conn.setAutoCommit(false); 
            
            for (Transaction t : transactions) {
                pstmt.setInt(1, t.getHeadId());
                pstmt.setDate(2, java.sql.Date.valueOf(t.getTransactionDate()));
                pstmt.setString(3, t.getPayee());
                pstmt.setString(4, t.getReferenceNo());
                pstmt.setDouble(5, t.getAmount());
                pstmt.setString(6, t.getPurpose());
                pstmt.setString(7, t.getTransactionType());
                pstmt.addBatch();
            }
            
            pstmt.executeBatch();
            conn.commit(); // Commit all rows at once
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error in batch insertion: " + e.getMessage());
            return false;
        }
    }

    // --- 3. UPDATES AND DELETES ---
    public static boolean updateTransaction(Transaction t) {
        String sql = "UPDATE transactions SET head_id = ?, transaction_date = ?, payee = ?, reference_no = ?, " +
                     "amount = ?, purpose = ?, transaction_type = ? WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, t.getHeadId());
            pstmt.setDate(2, java.sql.Date.valueOf(t.getTransactionDate()));
            pstmt.setString(3, t.getPayee());
            pstmt.setString(4, t.getReferenceNo());
            pstmt.setDouble(5, t.getAmount());
            pstmt.setString(6, t.getPurpose());
            pstmt.setString(7, t.getTransactionType());
            pstmt.setInt(8, t.getId());

            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error updating transaction: " + e.getMessage());
            return false;
        }
    }

    public static boolean deleteTransaction(int id) {
        String sql = "UPDATE transactions SET is_deleted = 1 WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error deleting transaction: " + e.getMessage());
            return false;
        }
    }

    // --- 4. TABLE DISPLAY & FORMATTING ---
    public static List<Object[]> getTransactionsForTable() {
        List<Object[]> rowData = new ArrayList<>();
        
        // --- THE FIX: SMART DYNAMIC JOIN ---
        // This SQL query now checks the transaction_type. 
        // If it's an expense, it pulls names from expenditure_heads.
        // If it's an income, it pulls names from income_heads.
        String sql = "SELECT t.id, t.transaction_date, " +
                     "CASE WHEN t.transaction_type = 'EXPENSE' THEN eh.group_name ELSE ih.group_name END as group_name, " +
                     "CASE WHEN t.transaction_type = 'EXPENSE' THEN eh.head_name ELSE ih.head_name END as head_name, " +
                     "t.payee, t.reference_no, t.amount, t.purpose, t.transaction_type " +
                     "FROM transactions t " +
                     "LEFT JOIN expenditure_heads eh ON t.head_id = eh.id AND t.transaction_type = 'EXPENSE' " +
                     "LEFT JOIN income_heads ih ON t.head_id = ih.id AND t.transaction_type = 'INCOME' " +
                     "WHERE t.is_deleted = 0 " +
                     "ORDER BY t.transaction_date DESC";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                String rawDate = rs.getString("transaction_date");
                
                rowData.add(new Object[]{
                    rs.getInt("id"),
                    formatDisplayDate(rawDate),
                    rs.getString("group_name") != null ? rs.getString("group_name") : "UNKNOWN",
                    rs.getString("head_name") != null ? rs.getString("head_name") : "UNKNOWN",
                    rs.getString("payee"),
                    rs.getString("reference_no"),
                    String.format("%,.2f", rs.getDouble("amount")), 
                    rs.getString("purpose"),
                    rs.getString("transaction_type")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error fetching transactions for table: " + e.getMessage());
        }
        return rowData;
    }

    private static String formatDisplayDate(String rawDate) {
        if (rawDate == null || rawDate.isEmpty()) return "";
        try {
            DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
            
            if (rawDate.matches("\\d+")) {
                long millis = Long.parseLong(rawDate);
                return java.time.Instant.ofEpochMilli(millis)
                           .atZone(java.time.ZoneId.systemDefault())
                           .toLocalDate()
                           .format(outputFormatter);
            }
            else if (rawDate.contains("-")) {
                String datePart = rawDate.split(" ")[0]; 
                return java.time.LocalDate.parse(datePart).format(outputFormatter);
            } 
            else if (rawDate.contains("/")) {
                DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                return java.time.LocalDate.parse(rawDate, inputFormatter).format(outputFormatter);
            }
        } catch (Exception e) {
            return rawDate; 
        }
        return rawDate;
    }

    // --- 5. DASHBOARD ANALYTICS ENGINE ---
    public static double getTotalAmountByType(String type) {
        String sql = "SELECT SUM(amount) FROM transactions WHERE transaction_type = ? AND is_deleted = 0";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, type);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Error calculating total " + type + ": " + e.getMessage());
        }
        return 0.0;
    }

    public static List<Object[]> getTopExpenseGroups() {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT eh.group_name, SUM(t.amount) as total_spent " +
                     "FROM transactions t " +
                     "JOIN expenditure_heads eh ON t.head_id = eh.id " +
                     "WHERE t.transaction_type = 'EXPENSE' AND t.is_deleted = 0 " +
                     "GROUP BY eh.group_name " +
                     "ORDER BY total_spent DESC LIMIT 5";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                results.add(new Object[]{rs.getString("group_name"), rs.getDouble("total_spent")});
            }
        } catch (SQLException e) {
            System.err.println("Error fetching top expenses: " + e.getMessage());
        }
        return results;
    }

    public static List<Object[]> getRecentActivity() {
        List<Object[]> rowData = new ArrayList<>();
        String sql = "SELECT transaction_date, payee, amount, transaction_type " +
                     "FROM transactions WHERE is_deleted = 0 " +
                     "ORDER BY id DESC LIMIT 10"; 

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                rowData.add(new Object[]{
                    formatDisplayDate(rs.getString("transaction_date")),
                    rs.getString("payee"),
                    String.format("%,.2f", rs.getDouble("amount")), 
                    rs.getString("transaction_type")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error fetching recent activity: " + e.getMessage());
        }
        return rowData;
    }

}