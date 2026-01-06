// src/main/java/com/example/retroquiz/Backend/UserService.java (Remains compatible)

package com.example.retroquiz.service;

import com.example.retroquiz.repository.*;
import java.sql.*;

public class UserService {

    // ... (isValidTournamentCode remains the same)
    public boolean isValidTournamentCode(String code) {
        // Simple logic: Code must be 6 characters and contain 'Q'
        return code == null || code.trim().length() != 6 || !code.toUpperCase().contains("Q");
    }

    public boolean loginUser(String username, String password) {
        // Query to select the stored password (password_hash in the database)
        // CHANGED: Query 'users' table for credentials
        String sql = "SELECT password_hash FROM users WHERE username = ?";
        Connection conn = CloudDatabaseConnection.getConnection();

        if (conn == null)
            return false;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedPassword = rs.getString("password_hash");
                    // Compare the retrieved hash/password with the input password
                    return storedPassword != null && storedPassword.equals(password);
                }
            }
            return false; // User not found

        } catch (SQLException e) {
            System.err.println("SQL Error during login: " + e.getMessage());
            return false;
        } finally {
            CloudDatabaseConnection.closeConnection(conn);
        }
    }

    public boolean registerUser(String username, String password) {
        Connection conn = CloudDatabaseConnection.getConnection();
        if (conn == null) return false;

        String insertPlayerSql = "INSERT INTO players (username) VALUES (?) ON CONFLICT (username) DO NOTHING";
        String insertUserSql = "INSERT INTO users (username, password_hash) VALUES (?, ?)";

        try {
            conn.setAutoCommit(false); // Start transaction

            // 1. Create Player Entry (for stats)
            try (PreparedStatement stmtPlayer = conn.prepareStatement(insertPlayerSql)) {
                stmtPlayer.setString(1, username);
                stmtPlayer.executeUpdate();
            }

            // 2. Create User Entry (for auth)
            try (PreparedStatement stmtUser = conn.prepareStatement(insertUserSql)) {
                stmtUser.setString(1, username);
                stmtUser.setString(2, password);
                stmtUser.executeUpdate();
            }

            conn.commit(); // Commit transaction
            return true;

        } catch (SQLException e) {
            System.err.println("SQL Error during registration: " + e.getMessage());
            try {
                conn.rollback(); // Rollback on error
            } catch (SQLException rollbackEx) {
                System.err.println("Error during rollback: " + rollbackEx.getMessage());
            }
            return false;
        } finally {
            try {
                conn.setAutoCommit(true); // Reset auto-commit
            } catch (SQLException e) {
                e.printStackTrace();
            }
            CloudDatabaseConnection.closeConnection(conn);
        }
    }
    // ... (The rest of the file, including the optional userExists helper, would be
    // compatible)
}
