// src/main/java/com/example/retroquiz/Backend/DatabaseConnection.java (MODIFIED for SQL Server)

package com.example.retroquiz.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    // --- Configuration (UPDATED - Using Port 1433) ---
    // Using direct port connection to bypass SQL Server Browser
    private static final String DB_URL = "jdbc:sqlserver://localhost:1433;databaseName=RetroDb;integratedSecurity=true;encrypt=true;trustServerCertificate=true;";
    private static final String DB_USER = ""; // EMPTY
    private static final String DB_PASSWORD = ""; // EMPTY
    // ------------------------------------
    // ------------------------------------

    /**
     * Establishes a connection to the SQL Server database.
     * 
     * @return A valid Connection object, or null if connection fails.
     */
    public static Connection getConnection() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");

            // CHANGE THIS LINE: Only pass the URL. IntegratedSecurity handles the login.
            Connection conn = DriverManager.getConnection(DB_URL);
            
            // Initialize database tables if they don't exist
            initializeTables(conn);

            System.out.println("SQL Server Connection successful!");
            return conn;
        }
        // ... rest of the code remains the same
        catch (ClassNotFoundException e) {
            System.err.println("JDBC Driver not found. Ensure Microsoft JDBC Driver is in your classpath.");
            e.printStackTrace();
            return null;
        } catch (SQLException e) {
            System.err.println("SQL Server connection failed. Check your URL, user, and password.");
            System.err.println("Error Detail: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private static void initializeTables(Connection conn) {
        String createUsersTable = "IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'users') " +
                "BEGIN " +
                "CREATE TABLE users (" +
                "id INT PRIMARY KEY IDENTITY(1,1), " +
                "username NVARCHAR(50) UNIQUE NOT NULL, " +
                "password_hash NVARCHAR(255) NOT NULL, " +
                "is_admin BIT DEFAULT 0, " +
                "created_at DATETIME DEFAULT GETDATE()" +
                "); " +
                "INSERT INTO users (username, password_hash, is_admin) VALUES ('admin', 'admin123', 1); " + // Default admin
                "END";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(createUsersTable);
        } catch (SQLException e) {
            System.err.println("Error initializing tables: " + e.getMessage());
        }
    }

    /**
     * Closes the database connection. (No change needed from MySQL version)
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }
}
