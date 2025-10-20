package carehome.dao;

import carehome.model.Prescription;
import carehome.util.DatabaseManager;
import carehome.util.DatabaseSetup;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Prescriptions table.
 * Manages prescription records created by doctors for residents.
 */
public class PrescriptionDAO {

    // Inserts or replaces a prescription record in the database
    public static void insertPrescription(Prescription p) {
        String sql = "INSERT OR REPLACE INTO Prescriptions (id, residentId, doctorId, medicationName, dosage, frequency, instructions, dateCreated) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ps.setInt(2, p.getResidentId());
            ps.setInt(3, p.getDoctorId());
            ps.setString(4, p.getMedicationName());
            ps.setString(5, p.getDosage());
            ps.setString(6, p.getFrequency());
            ps.setString(7, p.getInstructions());
            ps.setString(8, p.getDateCreated().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error inserting prescription: " + e.getMessage());
        }
    }

    // Retrieves all prescriptions for a specific resident
    public static List<Prescription> listByResident(int residentId) {
        List<Prescription> prescriptions = new ArrayList<>();
        DatabaseSetup.createTables();
        String sql = "SELECT * FROM Prescriptions WHERE residentId = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, residentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Prescription p = new Prescription(
                            rs.getInt("id"),
                            rs.getInt("residentId"),
                            rs.getInt("doctorId"),
                            rs.getString("medicationName"),
                            rs.getString("dosage"),
                            rs.getString("frequency"),
                            rs.getString("instructions")
                    );
                    prescriptions.add(p);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error reading prescriptions: " + e.getMessage());
        }
        return prescriptions;
    }
}

