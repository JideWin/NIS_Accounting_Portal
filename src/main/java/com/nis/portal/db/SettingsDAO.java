package com.nis.portal.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class SettingsDAO {

    public static void initDatabase() {
        String sql = "CREATE TABLE IF NOT EXISTS settings (" +
                     "setting_key TEXT PRIMARY KEY, " +
                     "setting_value TEXT)";
        
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            
            // Inject default settings if they don't exist yet
            insertDefaultIfNotExists("org_name", "NIS OGUN STATE");
            insertDefaultIfNotExists("currency", "NGN");
            
        } catch (SQLException e) {
            System.err.println("Error creating settings table: " + e.getMessage());
        }
    }

    private static void insertDefaultIfNotExists(String key, String defaultValue) {
        String sql = "INSERT OR IGNORE INTO settings (setting_key, setting_value) VALUES (?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, key);
            pstmt.setString(2, defaultValue);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error setting default: " + e.getMessage());
        }
    }

    public static String getSetting(String key, String fallback) {
        initDatabase();
        String sql = "SELECT setting_value FROM settings WHERE setting_key = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, key);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("setting_value");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching setting: " + e.getMessage());
        }
        return fallback;
    }

    public static boolean saveSetting(String key, String value) {
        initDatabase();
        String sql = "UPDATE settings SET setting_value = ? WHERE setting_key = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, value);
            pstmt.setString(2, key);
            
            // If update fails (0 rows affected), it means the key doesn't exist, so we insert it
            if (pstmt.executeUpdate() == 0) {
                try (PreparedStatement insertStmt = conn.prepareStatement(
                        "INSERT INTO settings (setting_key, setting_value) VALUES (?, ?)")) {
                    insertStmt.setString(1, key);
                    insertStmt.setString(2, value);
                    insertStmt.executeUpdate();
                }
            }
            return true;
        } catch (SQLException e) {
            System.err.println("Error saving setting: " + e.getMessage());
            return false;
        }
    }
}