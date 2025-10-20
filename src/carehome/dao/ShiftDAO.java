package carehome.dao;

import carehome.util.DatabaseManager;
import carehome.util.DatabaseSetup;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Data Access Object for Shifts table.
 * Manages staff shift assignments and validates shift compliance rules.
 */
public class ShiftDAO {

    // Checks if a new shift complies with daily work hour limits (max 8 hours)
    public static boolean isCompliant(int userId, DayOfWeek day, LocalTime start, LocalTime end) {
        String sql = "SELECT startTime, endTime FROM Shifts WHERE userId = ? AND dayOfWeek = ?";
        long totalHours = java.time.Duration.between(start, end).toHours();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, day.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalTime s = LocalTime.parse(rs.getString("startTime"));
                    LocalTime e = LocalTime.parse(rs.getString("endTime"));
                    totalHours += java.time.Duration.between(s, e).toHours();
                }
            }
        } catch (SQLException ignore) {}
        return totalHours <= 8; // cannot exceed 8 hours/day
    }

    // Inserts a new shift assignment for a staff member
    public static void insertShift(int userId, String role, DayOfWeek day, String shiftType, LocalTime start, LocalTime end) {
        String sql = "INSERT INTO Shifts (userId, role, dayOfWeek, shiftType, startTime, endTime) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, role);
            ps.setString(3, day.name());
            ps.setString(4, shiftType);
            ps.setString(5, start.toString());
            ps.setString(6, end.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error inserting shift: " + e.getMessage());
        }
    }

    // Retrieves all shift assignments with user details (returns open ResultSet)
    public static ResultSet listAssignments() throws SQLException {
        Connection conn = DatabaseManager.getConnection();
        DatabaseSetup.createTables();
        PreparedStatement ps = conn.prepareStatement("SELECT s.userId, s.dayOfWeek, s.shiftType, u.firstName, u.lastName, u.username FROM Shifts s LEFT JOIN Users u ON u.id = s.userId ORDER BY s.dayOfWeek, s.userId");
        return ps.executeQuery();
    }

    // Retrieves all shift assignments as formatted string arrays for display
    public static java.util.List<String[]> listAssignmentRows() {
        java.util.List<String[]> rows = new java.util.ArrayList<>();
        DatabaseSetup.createTables();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT s.userId, s.dayOfWeek, s.shiftType, u.firstName, u.lastName, u.username FROM Shifts s LEFT JOIN Users u ON u.id = s.userId ORDER BY s.dayOfWeek, s.userId");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String name = (rs.getString("firstName") == null ? "" : rs.getString("firstName").trim()) +
                        " " + (rs.getString("lastName") == null ? "" : rs.getString("lastName").trim());
                if (name.trim().isEmpty()) name = rs.getString("username");
                rows.add(new String[]{name, rs.getString("dayOfWeek"), rs.getString("shiftType")});
            }
        } catch (SQLException e) {
            rows.add(new String[]{"ERROR", e.getMessage(), ""});
        }
        return rows;
    }
}

