package com.nis.portal.db;

import com.nis.portal.model.ExpenditureHead;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class BudgetDAO {

    private static void initDatabase() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS budget_allocations (" +
                     "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                     "head_id INTEGER, " +
                     "budget_year TEXT, " + 
                     "amount REAL)";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    public static List<String> getUniqueBudgetPeriods() {
        List<String> periods = new ArrayList<>();
        try { initDatabase(); } catch (SQLException e) { return periods; }
        String sql = "SELECT DISTINCT budget_year FROM budget_allocations ORDER BY budget_year DESC";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) periods.add(rs.getString("budget_year"));
        } catch (SQLException e) { }
        return periods;
    }

    // --- NEW: Discovers ALL head names (Official + Manually Typed) for a specific group ---
    public static List<String> getAvailableHeadsForGroup(String period, String groupName) {
        Set<String> headNames = new TreeSet<>(); // TreeSet keeps them alphabetical!
        
        // 1. Get Official heads for this group
        List<ExpenditureHead> official = ExpenditureHeadDAO.getAllHeads();
        for (ExpenditureHead h : official) {
            if (h.getGroupName().equalsIgnoreCase(groupName)) headNames.add(h.getHeadName());
        }

        // 2. Get Discovered heads from transactions in this period
        if (period != null && period.contains(" TO ")) {
            try {
                String[] parts = period.split(" TO ");
                LocalDate start = LocalDate.parse(parts[0].trim());
                LocalDate end = LocalDate.parse(parts[1].trim());

                List<Object[]> transactions = TransactionDAO.getTransactionsForTable();
                for (Object[] row : transactions) {
                    LocalDate txDate = parseDate((String) row[1]);
                    if (txDate != null && !txDate.isBefore(start) && !txDate.isAfter(end)) {
                        String g = (String) row[2];
                        String h = (String) row[3];
                        if (g.equalsIgnoreCase(groupName)) headNames.add(h);
                    }
                }
            } catch (Exception e) { }
        }
        return new ArrayList<>(headNames);
    }

    public static void saveBudget(int headId, String period, double amount) throws SQLException {
        initDatabase();
        try (Connection conn = DatabaseManager.getConnection()) {
            try (PreparedStatement updateStmt = conn.prepareStatement(
                    "UPDATE budget_allocations SET amount = ? WHERE head_id = ? AND budget_year = ?")) {
                updateStmt.setDouble(1, amount);
                updateStmt.setInt(2, headId);
                updateStmt.setString(3, period);
                if (updateStmt.executeUpdate() > 0) return; 
            }
            try (PreparedStatement insertStmt = conn.prepareStatement(
                    "INSERT INTO budget_allocations (amount, head_id, budget_year) VALUES (?, ?, ?)")) {
                insertStmt.setDouble(1, amount);
                insertStmt.setInt(2, headId);
                insertStmt.setString(3, period);
                insertStmt.executeUpdate();
            }
        }
    }

    public static boolean deleteBudget(int headId, String period) {
        try { initDatabase(); } catch (SQLException e) { return false; }
        String sql = "DELETE FROM budget_allocations WHERE head_id = ? AND budget_year = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, headId);
            pstmt.setString(2, period);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) { return false; }
    }

    public static List<Object[]> getBudgetSummary(String period, String groupFilter, String headFilter) {
        List<Object[]> results = new ArrayList<>();
        if (period == null || period.trim().isEmpty()) return results;

        List<ExpenditureHead> officialHeads = ExpenditureHeadDAO.getAllHeads();
        Map<Integer, Double> budgetMap = new HashMap<>();
        
        String sqlBudget = "SELECT head_id, amount FROM budget_allocations WHERE budget_year = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlBudget)) {
            pstmt.setString(1, period);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) budgetMap.put(rs.getInt("head_id"), rs.getDouble("amount"));
            }
        } catch (SQLException e) { }

        LocalDate periodStart, periodEnd;
        try {
            String[] parts = period.split(" TO ");
            periodStart = LocalDate.parse(parts[0].trim());
            periodEnd = LocalDate.parse(parts[1].trim());
        } catch (Exception e) { return results; }

        Map<String, Double> spentMap = new HashMap<>();
        Set<String> allActiveHeads = new HashSet<>();
        
        for (ExpenditureHead h : officialHeads) {
            if (budgetMap.getOrDefault(h.getId(), 0.0) > 0) {
                allActiveHeads.add(h.getGroupName() + "|" + h.getHeadName());
            }
        }

        List<Object[]> transactions = TransactionDAO.getTransactionsForTable();
        for (Object[] row : transactions) {
            if ("EXPENSE".equalsIgnoreCase((String) row[8])) {
                LocalDate txDate = parseDate((String) row[1]);
                if (txDate != null && !txDate.isBefore(periodStart) && !txDate.isAfter(periodEnd)) {
                    String group = (String) row[2];
                    String head = (String) row[3];
                    double amount = Double.parseDouble(((String) row[6]).replace(",", ""));
                    
                    String key = group + "|" + head;
                    spentMap.put(key, spentMap.getOrDefault(key, 0.0) + amount);
                    allActiveHeads.add(key); 
                }
            }
        }

        for (String key : allActiveHeads) {
            String[] parts = key.split("\\|");
            String gName = parts[0];
            String hName = parts[1];

            if (!"All Groups".equals(groupFilter) && !gName.equals(groupFilter)) continue;
            if (!"All Heads".equals(headFilter) && !hName.equals(headFilter)) continue;

            int id = -1;
            for (ExpenditureHead h : officialHeads) {
                if (h.getGroupName().equals(gName) && h.getHeadName().equals(hName)) {
                    id = h.getId(); break;
                }
            }

            double bAmount = (id != -1) ? budgetMap.getOrDefault(id, 0.0) : 0.0;
            double sAmount = spentMap.getOrDefault(key, 0.0);
            double remaining = bAmount - sAmount;
            int percentage = bAmount > 0 ? (int) ((sAmount / bAmount) * 100) : 100;

            results.add(new Object[]{ id, gName, hName, String.format("%,.2f", bAmount), 
                                     String.format("%,.2f", sAmount), String.format("%,.2f", remaining), percentage });
        }
        return results;
    }

    private static LocalDate parseDate(String dateStr) {
        try { return LocalDate.parse(dateStr); } 
        catch (DateTimeParseException e1) {
            try { return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)); } 
            catch (DateTimeParseException e2) { return null; }
        }
    }
}