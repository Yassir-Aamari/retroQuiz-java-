package com.example.retroquiz.service;

import com.example.retroquiz.model.*;
import com.example.retroquiz.repository.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for managing player data and statistics.
 * 
 * LOBBY INTEGRATION POINT:
 * The lobby module should use this service to:
 * 1. Create/load Player objects before starting a quiz
 * 2. Update player statistics after quiz completion
 */
public class PlayerService {

    /**
     * Load a player from the database by ID.
     * 
     * LOBBY INTEGRATION: Call this when a user joins from the lobby.
     * 
     * @param playerId Player ID
     * @return Player object, or null if not found
     */
    public Player getPlayerById(int playerId) {
        String sql = "SELECT * FROM players WHERE id = ?";
        Connection conn = CloudDatabaseConnection.getConnection();
        if (conn == null)
            return null;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, playerId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Player(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getInt("total_points"),
                            rs.getInt("games_played"),
                            rs.getInt("correct_answers"),
                            rs.getInt("wrong_answers"),
                            rs.getInt("no_answers"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error loading player: " + e.getMessage());
        } finally {
            CloudDatabaseConnection.closeConnection(conn);
        }

        return null;
    }

    /**
     * Load a player from the database by username.
     * 
     * @param username Player username
     * @return Player object, or null if not found
     */
    public Player getPlayerByUsername(String username) {
        String sql = "SELECT * FROM players WHERE username = ?";
        Connection conn = CloudDatabaseConnection.getConnection();
        if (conn == null)
            return null;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Player(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getInt("total_points"),
                            rs.getInt("games_played"),
                            rs.getInt("correct_answers"),
                            rs.getInt("wrong_answers"),
                            rs.getInt("no_answers"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error loading player by username: " + e.getMessage());
        } finally {
            CloudDatabaseConnection.closeConnection(conn);
        }

        return null;
    }

    /**
     * Create a new player in the database.
     * 
     * @param username Player username
     * @param isGuest  Whether the player is a guest
     * @return The created Player object with database ID, or null if failed
     */
    public Player createPlayer(String username, boolean isGuest) {
        // Ensure schema
        ensureSchema();

        String sql = "INSERT INTO players (username, total_points, games_played, is_guest) VALUES (?, 0, 0, ?)";
        Connection conn = CloudDatabaseConnection.getConnection();
        if (conn == null)
            return null;

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, username);
            stmt.setBoolean(2, isGuest);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int playerId = generatedKeys.getInt(1);
                        System.out.println(
                                "Created new player: " + username + " (ID: " + playerId + ", Guest: " + isGuest + ")");
                        return new Player(playerId, username);
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Error creating player: " + e.getMessage());
        } finally {
            CloudDatabaseConnection.closeConnection(conn);
        }

        return null;
    }

    public Player createPlayer(String username) {
        return createPlayer(username, false);
    }

    /**
     * Update player statistics after a game.
     * 
     * LOBBY INTEGRATION: Call this after quiz completion to persist results.
     * 
     * @param player Player object with updated stats
     */
    public void updatePlayerStats(Player player) {
        String sql = "UPDATE players SET " +
                "total_points = ?, " +
                "games_played = ?, " +
                "correct_answers = ?, " +
                "wrong_answers = ?, " +
                "no_answers = ?, " +
                "last_played = CURRENT_TIMESTAMP " +
                "WHERE id = ?";

        Connection conn = CloudDatabaseConnection.getConnection();
        if (conn == null)
            return;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, player.getTotalPoints());
            stmt.setInt(2, player.getGamesPlayed());
            stmt.setInt(3, player.getCorrectAnswers());
            stmt.setInt(4, player.getWrongAnswers());
            stmt.setInt(5, player.getNoAnswers());
            stmt.setInt(6, player.getId());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Updated stats for player: " + player.getUsername());
            }

        } catch (SQLException e) {
            System.err.println("Error updating player stats: " + e.getMessage());
        } finally {
            CloudDatabaseConnection.closeConnection(conn);
        }
    }

    /**
     * Add points to a player's total score.
     * 
     * @param playerId Player ID
     * @param points   Points to add (can be negative)
     */
    public void addPoints(int playerId, int points) {
        String sql = "UPDATE players SET total_points = total_points + ? WHERE id = ?";
        Connection conn = CloudDatabaseConnection.getConnection();
        if (conn == null)
            return;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, points);
            stmt.setInt(2, playerId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error adding points: " + e.getMessage());
        } finally {
            CloudDatabaseConnection.closeConnection(conn);
        }
    }

    /**
     * Get top players for leaderboard.
     * 
     * @param limit Number of top players to retrieve
     * @return List of top players ordered by total points
     */
    public List<Player> getTopPlayers(int limit) {
        List<Player> players = new ArrayList<>();
        // Fixed: Use LIMIT instead of TOP (PostgreSQL syntax)
        // Added: Filter out guests
        String sql = "SELECT * FROM players WHERE is_guest = FALSE ORDER BY total_points DESC LIMIT " + limit;

        Connection conn = CloudDatabaseConnection.getConnection();
        if (conn == null)
            return players;

        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Player player = new Player(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getInt("total_points"),
                        rs.getInt("games_played"),
                        rs.getInt("correct_answers"),
                        rs.getInt("wrong_answers"),
                        rs.getInt("no_answers"));
                players.add(player);
            }

            System.out.println("Loaded " + players.size() + " top players for leaderboard.");

        } catch (SQLException e) {
            System.err.println("Error loading top players: " + e.getMessage());
        } finally {
            CloudDatabaseConnection.closeConnection(conn);
        }

        return players;
    }

    /**
     * Ensure the database schema has the necessary columns.
     */
    public void ensureSchema() {
        Connection conn = CloudDatabaseConnection.getConnection();
        if (conn == null)
            return;

        try (Statement stmt = conn.createStatement()) {
            // Attempt to add column, ignore if exists
            String sql = "ALTER TABLE players ADD COLUMN IF NOT EXISTS is_guest BOOLEAN DEFAULT FALSE";
            stmt.execute(sql);

            // Update existing players to have is_guest = FALSE if NULL
            String updateSql = "UPDATE players SET is_guest = FALSE WHERE is_guest IS NULL";
            int updated = stmt.executeUpdate(updateSql);
            if (updated > 0) {
                System.out.println("Updated " + updated + " existing players to set is_guest = FALSE");
            }
        } catch (SQLException e) {
            System.err.println("Error ensuring schema: " + e.getMessage());
        } finally {
            CloudDatabaseConnection.closeConnection(conn);
        }
    }

    /**
     * Check if a username already exists.
     * 
     * @param username Username to check
     * @return true if exists, false otherwise
     */
    public boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) as count FROM players WHERE username = ?";
        Connection conn = CloudDatabaseConnection.getConnection();
        if (conn == null)
            return false;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error checking username: " + e.getMessage());
        } finally {
            CloudDatabaseConnection.closeConnection(conn);
        }

        return false;
    }

    /**
     * Get player rank based on total points.
     * 
     * @param playerId Player ID
     * @return Player's rank (1 = highest), or -1 if not found
     */
    public int getPlayerRank(int playerId) {
        String sql = "SELECT COUNT(*) + 1 as rank FROM players " +
                "WHERE total_points > (SELECT total_points FROM players WHERE id = ?)";

        Connection conn = CloudDatabaseConnection.getConnection();
        if (conn == null)
            return -1;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, playerId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("rank");
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting player rank: " + e.getMessage());
        } finally {
            CloudDatabaseConnection.closeConnection(conn);
        }

        return -1;
    }
}
