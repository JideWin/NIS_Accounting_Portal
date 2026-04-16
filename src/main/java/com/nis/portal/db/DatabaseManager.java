package com.nis.portal.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    // Database URL - This creates a file named nis_portal.db in your project folder
    private static final String DB_URL = "jdbc:sqlite:nis_portal.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        // SQL statement to create the tables we designed
        String createExpenditureHeads = "CREATE TABLE IF NOT EXISTS expenditure_heads (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "group_name TEXT NOT NULL, " +
                "head_name TEXT NOT NULL, " +
                "UNIQUE(group_name, head_name));";

        String createBudgets = "CREATE TABLE IF NOT EXISTS budgets (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "head_id INTEGER NOT NULL, " +
                "financial_year TEXT NOT NULL, " +
                "proposed_amount REAL NOT NULL DEFAULT 0.00, " +
                "FOREIGN KEY (head_id) REFERENCES expenditure_heads(id), " +
                "UNIQUE(head_id, financial_year));";

        String createAccounts = "CREATE TABLE IF NOT EXISTS accounts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "account_name TEXT NOT NULL UNIQUE, " +
                "current_balance REAL NOT NULL DEFAULT 0.00);";

        String createTransactions = "CREATE TABLE IF NOT EXISTS transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "head_id INTEGER NOT NULL, " +
                "account_id INTEGER, " +
                "transaction_date DATE NOT NULL, " +
                "payee TEXT, " +
                "reference_no TEXT, " +
                "amount REAL NOT NULL, " +
                "purpose TEXT, " +
                "transaction_type TEXT DEFAULT 'EXPENSE', " +
                "is_deleted INTEGER DEFAULT 0, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (head_id) REFERENCES expenditure_heads(id), " +
                "FOREIGN KEY (account_id) REFERENCES accounts(id));";

        String createLogs = "CREATE TABLE IF NOT EXISTS activity_logs (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "action TEXT NOT NULL, " +
                "description TEXT NOT NULL, " +
                "log_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP);";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Execute the table creation
            stmt.execute(createExpenditureHeads);
            stmt.execute(createBudgets);
            stmt.execute(createAccounts);
            stmt.execute(createTransactions);
            stmt.execute(createLogs);
            
            System.out.println("Database tables initialized successfully.");

        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }
}