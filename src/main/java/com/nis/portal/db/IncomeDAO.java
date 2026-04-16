package com.nis.portal.db;

import com.nis.portal.model.IncomeHead;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class IncomeDAO {

    private static void initDatabase() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS income_targets (" +
                     "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                     "head_id INTEGER, " +
                     "target_period TEXT, " + 
                     "amount REAL)";
        try (Connection conn = DatabaseManager.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    public static List<String> getUniquePeriods() {
        List<String> periods = new ArrayList<>();
        try { initDatabase(); } catch (SQLException e) { return periods; }
        String sql = "SELECT DISTINCT target_period FROM income_targets ORDER BY target_period DESC";
        try (Connection conn = DatabaseManager.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) periods.add(rs.getString("target_period"));
        } catch (SQLException e) { }
        return periods;
    }

    public static List<String> getAvailableHeadsForGroup(String period, String groupName) {
        Set<String> headNames = new TreeSet<>();
        // Now pulls strictly from Income categories!
        for (IncomeHead h : IncomeHeadDAO.getAllHeads()) {
            if (h.getGroupName().equalsIgnoreCase(groupName)) headNames.add(h.getHeadName());
        }
        if (period != null && period.contains(" TO ")) {
            try {
                String[] parts = period.split(" TO ");
                LocalDate start = LocalDate.parse(parts[0].trim());
                LocalDate end = LocalDate.parse(parts[1].trim());

                for (Object[] row : TransactionDAO.getTransactionsForTable()) {
                    LocalDate txDate = parseDate((String) row[1]);
                    if (txDate != null && !txDate.isBefore(start) && !txDate.isAfter(end) && "INCOME".equalsIgnoreCase((String) row[8])) {
                        if (((String) row[2]).equalsIgnoreCase(groupName)) headNames.add((String) row[3]);
                    }
                }
            } catch (Exception e) { }
        }
        return new ArrayList<>(headNames);
    }

    public static void saveTarget(int headId, String period, double amount) throws SQLException {
        initDatabase();
        try (Connection conn = DatabaseManager.getConnection()) {
            try (PreparedStatement update = conn.prepareStatement("UPDATE income_targets SET amount = ? WHERE head_id = ? AND target_period = ?")) {
                update.setDouble(1, amount); update.setInt(2, headId); update.setString(3, period);
                if (update.executeUpdate() > 0) return; 
            }
            try (PreparedStatement insert = conn.prepareStatement("INSERT INTO income_targets (amount, head_id, target_period) VALUES (?, ?, ?)")) {
                insert.setDouble(1, amount); insert.setInt(2, headId); insert.setString(3, period);
                insert.executeUpdate();
            }
        }
    }

    public static boolean deleteTarget(int headId, String period) {
        try { initDatabase(); } catch (SQLException e) { return false; }
        String sql = "DELETE FROM income_targets WHERE head_id = ? AND target_period = ?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, headId); pstmt.setString(2, period);
            pstmt.executeUpdate(); return true;
        } catch (SQLException e) { return false; }
    }

    public static List<Object[]> getIncomeSummary(String period, String groupFilter, String headFilter) {
        List<Object[]> results = new ArrayList<>();
        if (period == null || period.trim().isEmpty()) return results;

        List<IncomeHead> officialHeads = IncomeHeadDAO.getAllHeads();
        Map<Integer, Double> targetMap = new HashMap<>();
        
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement("SELECT head_id, amount FROM income_targets WHERE target_period = ?")) {
            pstmt.setString(1, period);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) targetMap.put(rs.getInt("head_id"), rs.getDouble("amount"));
            }
        } catch (SQLException e) { }

        LocalDate pStart = null, pEnd = null;
        try {
            String[] parts = period.split(" TO ");
            pStart = LocalDate.parse(parts[0].trim()); pEnd = LocalDate.parse(parts[1].trim());
        } catch (Exception e) { return results; }

        Map<String, Double> realizedMap = new HashMap<>();
        Set<String> allActiveHeads = new HashSet<>();
        
        for (IncomeHead h : officialHeads) {
            if (targetMap.getOrDefault(h.getId(), 0.0) > 0) allActiveHeads.add(h.getGroupName() + "|" + h.getHeadName());
        }

        for (Object[] row : TransactionDAO.getTransactionsForTable()) {
            if ("INCOME".equalsIgnoreCase((String) row[8])) {
                LocalDate txDate = parseDate((String) row[1]);
                if (txDate != null && !txDate.isBefore(pStart) && !txDate.isAfter(pEnd)) {
                    String group = (String) row[2]; String head = (String) row[3];
                    double amount = Double.parseDouble(((String) row[6]).replace(",", ""));
                    String key = group + "|" + head;
                    realizedMap.put(key, realizedMap.getOrDefault(key, 0.0) + amount);
                    allActiveHeads.add(key); 
                }
            }
        }

        for (String key : allActiveHeads) {
            String[] parts = key.split("\\|");
            String gName = parts[0]; String hName = parts[1];

            if (!"All Groups".equals(groupFilter) && !gName.equals(groupFilter)) continue;
            if (!"All Heads".equals(headFilter) && !hName.equals(headFilter)) continue;

            int id = -1;
            for (IncomeHead h : officialHeads) {
                if (h.getGroupName().equals(gName) && h.getHeadName().equals(hName)) { id = h.getId(); break; }
            }

            double tAmount = (id != -1) ? targetMap.getOrDefault(id, 0.0) : 0.0;
            double rAmount = realizedMap.getOrDefault(key, 0.0);
            double pending = tAmount - rAmount;
            if (pending < 0) pending = 0; 

            int percentage = tAmount > 0 ? (int) ((rAmount / tAmount) * 100) : 100;

            results.add(new Object[]{ id, gName, hName, String.format("%,.2f", tAmount), String.format("%,.2f", rAmount), String.format("%,.2f", pending), percentage });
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