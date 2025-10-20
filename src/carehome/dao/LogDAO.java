package carehome.dao;

import carehome.util.DatabaseManager;
import carehome.util.DatabaseSetup;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for SystemLogs table.
 * Handles logging of all system actions with user ID and timestamp.
 */
public class LogDAO {

    // Inserts a new system log entry for a user action
    public static void insertLog(int userId, String action) {
        String sql = "INSERT INTO SystemLogs (userId, action, timestamp) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, action);
            ps.setString(3, LocalDateTime.now().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error inserting log: " + e.getMessage());
        }
    }

    // Retrieves all system logs ordered by timestamp (most recent first)
    public static List<String> getAllLogs() {
        List<String> logs = new ArrayList<>();
        DatabaseSetup.createTables();
        String sql = "SELECT timestamp, userId, action FROM SystemLogs ORDER BY timestamp DESC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                logs.add(rs.getString("timestamp") + " | User ID: " + rs.getInt("userId") + " | " + rs.getString("action"));
            }
        } catch (SQLException e) {
            logs.add("Error reading logs: " + e.getMessage());
        }
        return logs;
    }
}

