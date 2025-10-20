package carehome.dao;

import carehome.model.Nurse;
import carehome.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object for Nurses table.
 * Manages nurse records (legacy table, may be unused in current system).
 */
public class NurseDAO {

    // Inserts a new nurse record (ignores if already exists)
    public static void insertNurse(Nurse nurse) {
        String sql = "INSERT OR IGNORE INTO Nurses (id, name) VALUES (?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, nurse.getId());
            pstmt.setString(2, nurse.getName());
            pstmt.executeUpdate();

            System.out.println("Inserted nurse: " + nurse.getName());

        } catch (SQLException e) {
            System.out.println("Error inserting nurse: " + e.getMessage());
        }
    }

    // Displays all nurses in the console (for debugging/testing)
    public static void viewNurses() {
        String sql = "SELECT * FROM Nurses";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            System.out.println("\n--- Current Nurses in DB ---");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | " + rs.getString("name"));
            }

        } catch (SQLException e) {
            System.out.println("Error reading nurses: " + e.getMessage());
        }
    }
}

