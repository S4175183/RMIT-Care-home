package carehome.dao;

import carehome.model.Doctor;
import carehome.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object for Doctors table.
 * Manages doctor records (legacy table, may be unused in current system).
 */
public class DoctorDAO {

    // Inserts a new doctor record (ignores if already exists)
    public static void insertDoctor(Doctor doctor) {
        String sql = "INSERT OR IGNORE INTO Doctors (id, name) VALUES (?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, doctor.getId());
            pstmt.setString(2, doctor.getName());
            pstmt.executeUpdate();

            System.out.println("Inserted doctor: " + doctor.getName());

        } catch (SQLException e) {
            System.out.println("Error inserting doctor: " + e.getMessage());
        }
    }

    // Displays all doctors in the console (for debugging/testing)
    public static void viewDoctors() {
        String sql = "SELECT * FROM Doctors";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            System.out.println("\n--- Current Doctors in DB ---");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | " + rs.getString("name"));
            }

        } catch (SQLException e) {
            System.out.println("Error reading doctors: " + e.getMessage());
        }
    }
}

