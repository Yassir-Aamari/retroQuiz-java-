package com.example.retroquiz.service;

import com.example.retroquiz.model.Question;
import com.example.retroquiz.repository.CloudDatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for managing quiz questions and game logic.
 * 
 * This service handles:
 * - Loading questions from database
 * - Randomizing question order
 * - Validating answers
 * - Recording player answers
 */
public class QuizService {

    /**
     * Load a specified number of random questions from the database.
     * Questions will not repeat within the same quiz session.
     * 
     * FALLBACK: If database is unavailable, uses hardcoded questions.
     * 
     * @param count Number of questions to load
     * @return List of random questions
     */
    public List<Question> loadRandomQuestions(int count) {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM questions ORDER BY RANDOM() LIMIT " + count;

        Connection conn = CloudDatabaseConnection.getConnection();
        if (conn == null) {
            System.out.println("⚠️ Database unavailable. Using hardcoded questions (OFFLINE MODE).");
            return QuestionBank.getHardcodedQuestions(count);
        }

        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Question question = new Question(
                        rs.getInt("id"),
                        rs.getString("question"),
                        rs.getString("optionA"),
                        rs.getString("optionB"),
                        rs.getString("optionC"),
                        rs.getString("optionD"),
                        rs.getString("correct_option").charAt(0),
                        rs.getString("category"),
                        rs.getString("difficulty"));
                questions.add(question);
            }

            System.out.println("✅ Loaded " + questions.size() + " questions from database.");

        } catch (SQLException e) {
            System.out.println("⚠️ Database error. Using hardcoded questions (OFFLINE MODE).");
            System.err.println("Error details: " + e.getMessage());
            return QuestionBank.getHardcodedQuestions(count);
        } finally {
            CloudDatabaseConnection.closeConnection(conn);
        }

        // If no questions loaded from database, use hardcoded
        if (questions.isEmpty()) {
            System.out.println("⚠️ No questions in database. Using hardcoded questions (OFFLINE MODE).");
            return QuestionBank.getHardcodedQuestions(count);
        }

        return questions;
    }

    /**
     * Load all questions from a specific category.
     * 
     * @param category The category name
     * @param count    Maximum number of questions to load
     * @return List of questions from the category
     */
    public List<Question> loadQuestionsByCategory(String category, int count) {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT TOP " + count + " * FROM questions WHERE category = ? ORDER BY NEWID()";

        Connection conn = CloudDatabaseConnection.getConnection();
        if (conn == null)
            return questions;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, category);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Question question = new Question(
                            rs.getInt("id"),
                            rs.getString("question"),
                            rs.getString("optionA"),
                            rs.getString("optionB"),
                            rs.getString("optionC"),
                            rs.getString("optionD"),
                            rs.getString("correct_option").charAt(0),
                            rs.getString("category"),
                            rs.getString("difficulty"));
                    questions.add(question);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error loading questions by category: " + e.getMessage());
        } finally {
            CloudDatabaseConnection.closeConnection(conn);
        }

        return questions;
    }

    /**
     * Calculate points based on answer correctness.
     * 
     * SCORING RULES:
     * - Correct answer: +10 points
     * - Wrong answer: -5 points
     * - No answer: -15 points
     * 
     * @param isCorrect   Whether the answer was correct
     * @param wasAnswered Whether the question was answered (false = timeout)
     * @return Points earned/lost
     */
    public int calculatePoints(boolean isCorrect, boolean wasAnswered) {
        if (!wasAnswered) {
            return -15; // No answer penalty
        }
        return isCorrect ? 10 : -5;
    }

    /**
     * Record a player's answer to a question in the database.
     * This is used for analytics and game history.
     * 
     * @param sessionId      Current game session ID
     * @param playerId       Player ID
     * @param questionId     Question ID
     * @param selectedOption Selected option ('A', 'B', 'C', 'D', or null)
     * @param isCorrect      Whether the answer was correct
     * @param timeTaken      Time taken to answer (seconds)
     * @param pointsEarned   Points earned for this answer
     */
    public void recordAnswer(int sessionId, int playerId, int questionId,
            Character selectedOption, boolean isCorrect,
            int timeTaken, int pointsEarned) {
        String sql = "INSERT INTO player_answers (session_id, player_id, question_id, " +
                "selected_option, is_correct, time_taken, points_earned) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conn = CloudDatabaseConnection.getConnection();
        if (conn == null)
            return;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sessionId);
            stmt.setInt(2, playerId);
            stmt.setInt(3, questionId);

            if (selectedOption != null) {
                stmt.setString(4, String.valueOf(selectedOption));
            } else {
                stmt.setNull(4, Types.CHAR);
            }

            stmt.setBoolean(5, isCorrect);
            stmt.setInt(6, timeTaken);
            stmt.setInt(7, pointsEarned);

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error recording answer: " + e.getMessage());
        } finally {
            CloudDatabaseConnection.closeConnection(conn);
        }
    }

    /**
     * Get total number of questions in the database.
     * Useful for determining quiz length.
     * 
     * @return Total question count
     */
    public int getTotalQuestionCount() {
        String sql = "SELECT COUNT(*) as total FROM questions";
        Connection conn = CloudDatabaseConnection.getConnection();
        if (conn == null)
            return 0;

        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            System.err.println("Error counting questions: " + e.getMessage());
        } finally {
            CloudDatabaseConnection.closeConnection(conn);
        }

        return 0;
    }

    /**
     * Get available categories from the database.
     * 
     * @return List of unique category names
     */
    public List<String> getCategories() {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM questions WHERE category IS NOT NULL ORDER BY category";

        Connection conn = CloudDatabaseConnection.getConnection();
        if (conn == null)
            return categories;

        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                categories.add(rs.getString("category"));
            }

        } catch (SQLException e) {
            System.err.println("Error loading categories: " + e.getMessage());
        } finally {
            CloudDatabaseConnection.closeConnection(conn);
        }

        return categories;
    }
    /**
     * Add a new question to the database.
     * 
     * @param question      The question text
     * @param optionA       Option A text
     * @param optionB       Option B text
     * @param optionC       Option C text
     * @param optionD       Option D text
     * @param correctOption The correct option character ('A', 'B', 'C', 'D')
     * @param category      Question category
     * @param difficulty    Question difficulty ("EASY", "MEDIUM", "HARD")
     * @return true if successful, false otherwise
     */
    public boolean addQuestion(String question, String optionA, String optionB,
            String optionC, String optionD, char correctOption,
            String category, String difficulty) {
        String sql = "INSERT INTO questions (question, optionA, optionB, optionC, optionD, correct_option, category, difficulty) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = CloudDatabaseConnection.getConnection();
        if (conn == null) {
            System.err.println("❌ Database unavailable. Cannot add question.");
            return false;
        }

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, question);
            stmt.setString(2, optionA);
            stmt.setString(3, optionB);
            stmt.setString(4, optionC);
            stmt.setString(5, optionD);
            stmt.setString(6, String.valueOf(Character.toUpperCase(correctOption)));
            stmt.setString(7, category);
            stmt.setString(8, difficulty);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error adding question: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            CloudDatabaseConnection.closeConnection(conn);
        }
    }
}
