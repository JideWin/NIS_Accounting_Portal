package com.nis.portal.db;

import com.nis.portal.model.ExpenditureHead;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ExpenditureHeadDAO {

    // --- NEW / UNIFIED CATEGORY MANAGER METHOD ---
    public static boolean addHead(String groupName, String headName) {
        String sql = "INSERT INTO expenditure_heads (group_name, head_name) VALUES (?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, groupName.toUpperCase()); // Standardize to uppercase
            pstmt.setString(2, headName);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false; 
        }
    }

    // Legacy insert method 
    public static boolean insertHead(String groupName, String headName) {
        String sql = "INSERT INTO expenditure_heads (group_name, head_name) VALUES (?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, groupName);
            pstmt.setString(2, headName);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error inserting expenditure head: " + e.getMessage());
            return false; 
        }
    }

    public static int getOrCreateHeadId(String groupName, String headName) {
        String selectSql = "SELECT id FROM expenditure_heads WHERE group_name = ? AND head_name = ?";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
            
            selectStmt.setString(1, groupName);
            selectStmt.setString(2, headName);
            ResultSet rs = selectStmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("id"); 
            } else {
                insertHead(groupName, headName);
                ResultSet rsNew = selectStmt.executeQuery();
                if (rsNew.next()) {
                    return rsNew.getInt("id");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting/creating head ID: " + e.getMessage());
        }
        return -1; 
    }
    
    // --- CATEGORY MANAGEMENT METHODS ---

    public static boolean updateGroupName(String oldName, String newName) {
        String sql = "UPDATE expenditure_heads SET group_name = ? WHERE group_name = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newName.trim());
            pstmt.setString(2, oldName);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) { return false; }
    }

    public static boolean deleteGroup(String groupName) {
        String sql = "DELETE FROM expenditure_heads WHERE group_name = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, groupName);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) { return false; }
    }

    public static boolean updateHeadName(int id, String newName) {
        String sql = "UPDATE expenditure_heads SET head_name = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newName.trim());
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) { return false; }
    }

    public static boolean deleteHead(int id) {
        String sql = "DELETE FROM expenditure_heads WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
    
    // Fetch all categories for UI dropdowns
    public static List<ExpenditureHead> getAllHeads() {
        List<ExpenditureHead> heads = new ArrayList<>();
        String sql = "SELECT * FROM expenditure_heads ORDER BY group_name, head_name";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                heads.add(new ExpenditureHead(
                        rs.getInt("id"),
                        rs.getString("group_name"),
                        rs.getString("head_name")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching heads: " + e.getMessage());
        }
        return heads;
    }
}