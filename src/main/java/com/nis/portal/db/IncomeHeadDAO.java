package com.nis.portal.db;

import com.nis.portal.model.IncomeHead;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IncomeHeadDAO {

    private static void initDatabase() {
        String sql = "CREATE TABLE IF NOT EXISTS income_heads (" +
                     "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                     "group_name TEXT NOT NULL, " +
                     "head_name TEXT NOT NULL)";
        
        try (Connection conn = DatabaseManager.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            seedDefaultData(conn);
        } catch (SQLException e) { 
            e.printStackTrace(); 
        }
    }

    private static void seedDefaultData(Connection conn) {
        try (Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM income_heads")) {
            if (rs.next() && rs.getInt(1) == 0) {
                String[] inserts = {
                    "INSERT INTO income_heads (group_name, head_name) VALUES ('DUES & LEVIES', 'Annual Member Dues')",
                    "INSERT INTO income_heads (group_name, head_name) VALUES ('DONATIONS', 'Corporate Sponsorship')",
                    "INSERT INTO income_heads (group_name, head_name) VALUES ('SALES & SERVICES', 'Event Tickets')"
                };
                for (String s : inserts) stmt.executeUpdate(s);
            }
        } catch (SQLException e) { }
    }

    public static List<IncomeHead> getAllHeads() {
        initDatabase();
        List<IncomeHead> list = new ArrayList<>();
        String sql = "SELECT * FROM income_heads ORDER BY group_name, head_name";
        try (Connection conn = DatabaseManager.getConnection(); 
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new IncomeHead(rs.getInt("id"), rs.getString("group_name"), rs.getString("head_name")));
            }
        } catch (SQLException e) { }
        return list;
    }

    // --- NEW: Add a Category ---
    public static boolean addHead(String groupName, String headName) {
        initDatabase();
        String sql = "INSERT INTO income_heads (group_name, head_name) VALUES (?, ?)";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, groupName.toUpperCase()); // Standardize to uppercase
            pstmt.setString(2, headName);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    // --- NEW: Delete a Category ---
    public static boolean deleteHead(int id) {
        initDatabase();
        String sql = "DELETE FROM income_heads WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
}