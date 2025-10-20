package carehome.dao;

import carehome.model.MedicationLog;
import carehome.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Data Access Object for MedicationLogs table.
 * Records when nurses administer medications to residents.
 */
public class MedicationLogDAO {

    // Inserts a new medication administration log
    public static void insertMedicationLog(MedicationLog log) {
        String sql = "INSERT INTO MedicationLogs (id, prescriptionId, nurseId, residentId, notes, administeredTime) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, log.getId());
            ps.setInt(2, log.getPrescriptionId());
            ps.setInt(3, log.getNurseId());
            ps.setInt(4, log.getResidentId());
            ps.setString(5, log.getNotes());
            ps.setString(6, log.getAdministeredTime().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error inserting medication log: " + e.getMessage());
        }
    }
}

