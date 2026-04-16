package com.nis.portal.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.security.MessageDigest;
import java.util.Base64;

public class UserDAO {

    public static void initDatabase() {
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
                     "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                     "username TEXT UNIQUE, " +
                     "password_hash TEXT, " +
                     "role TEXT)";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            
            // Automatically inject a default admin user if the table is completely empty
            createDefaultUserIfNotExists();
            
        } catch (SQLException e) {
            System.err.println("Error creating users table: " + e.getMessage());
        }
    }

    private static void createDefaultUserIfNotExists() {
        String checkSql = "SELECT count(*) FROM users";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkSql)) {
            
            if (rs.next() && rs.getInt(1) == 0) {
                String insertSql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                    pstmt.setString(1, "admin");
                    // Hash the default password "admin123"
                    pstmt.setString(2, hashPassword("admin123")); 
                    pstmt.setString(3, "ADMIN");
                    pstmt.executeUpdate();
                    System.out.println("Default Admin account created successfully.");
                }
            }
        } catch (Exception e) {
            System.err.println("Error creating default user: " + e.getMessage());
        }
    }

    // SHA-256 One-Way Cryptographic Hashing
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception ex) {
            throw new RuntimeException("Critical Error: Hashing algorithm not found.", ex);
        }
    }

    
    // Safely updates a password ONLY if the current password is correct
    // Gets the current active username from the database
    public static String getCurrentUsername() {
        String sql = "SELECT username FROM users LIMIT 1";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getString("username");
            }
        } catch (SQLException e) {
            System.err.println("Error fetching username: " + e.getMessage());
        }
        return "admin"; // Fallback default
    }

    // Safely updates the username and (optionally) the password
    public static boolean updateCredentials(String currentUsername, String currentPassword, String newUsername, String newPassword) {
        // 1. Verify the current password first
        if (!authenticate(currentUsername, currentPassword)) {
            return false; 
        }
        
        // 2. Check if we are updating the password too
        boolean changingPassword = newPassword != null && !newPassword.isEmpty();
        String sql = changingPassword 
            ? "UPDATE users SET username = ?, password_hash = ? WHERE username = ?"
            : "UPDATE users SET username = ? WHERE username = ?";
            
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            pstmt.setString(1, newUsername);
            if (changingPassword) {
                pstmt.setString(2, hashPassword(newPassword));
                pstmt.setString(3, currentUsername);
            } else {
                pstmt.setString(2, currentUsername);
            }
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating credentials: " + e.getMessage());
            return false;
        }
    }
    // Authenticates the user by hashing their input and comparing it to the database
    public static boolean authenticate(String username, String password) {
        initDatabase();
        String sql = "SELECT password_hash FROM users WHERE username = ?";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    String inputHash = hashPassword(password);
                    return storedHash.equals(inputHash);
                }
            }
        } catch (SQLException e) {
            System.err.println("Authentication error: " + e.getMessage());
        }
        return false;
    }
}