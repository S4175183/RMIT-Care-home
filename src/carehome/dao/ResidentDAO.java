package carehome.dao;

import carehome.model.Resident;
import carehome.util.DatabaseManager;
import carehome.util.DatabaseSetup;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object for Residents and BedAssignments tables.
 * Manages resident data, bed assignments, and patient records.
 */
public class ResidentDAO {

    // Inserts or updates a bed assignment for a given bed number
    public static void upsertBedAssignment(int bedNumber, int residentId) {
        String sql = "INSERT INTO BedAssignments (bedNumber, residentId) VALUES (?, ?) ON CONFLICT(bedNumber) DO UPDATE SET residentId=excluded.residentId";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bedNumber);
            ps.setInt(2, residentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error upserting bed assignment: " + e.getMessage());
        }
    }

    // Retrieves the resident ID assigned to a specific bed number
    public static Integer getResidentByBed(int bedNumber) {
        String sql = "SELECT residentId FROM BedAssignments WHERE bedNumber = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bedNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("residentId");
            }
        } catch (SQLException e) {
            System.out.println("Error reading bed assignment: " + e.getMessage());
        }
        return null;
    }

    // Inserts a new resident record into the database
    public static void insertResident(Resident res) {
        String sql = "INSERT INTO Residents (id, name, gender, condition, age, emergencyContact, bedNumber, admissionDate, isActive, isolation) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, res.getId());
            pstmt.setString(2, res.getName());
            pstmt.setString(3, res.getGender());
            pstmt.setString(4, res.getMedicalInfo());
            pstmt.setInt(5, res.getAge());
            pstmt.setString(6, res.getEmergencyContact());
            pstmt.setInt(7, res.getBedNumber());
            pstmt.setString(8, res.getAdmissionDate().toString());
            pstmt.setInt(9, res.isActive() ? 1 : 0);
            pstmt.setInt(10, res.isIsolation() ? 1 : 0);
            pstmt.executeUpdate();

            System.out.println("Inserted resident: " + res.getName());

        } catch (SQLException e) {
            System.out.println("Error inserting resident: " + e.getMessage());
        }
    }

    // Displays all residents in the console (for debugging/testing)
    public static void viewResidents() {
        String sql = "SELECT * FROM Residents";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            System.out.println("\n--- Current Residents in DB ---");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | " +
                        rs.getString("name") + " | " +
                        rs.getString("gender") + " | " +
                        rs.getString("condition") + " | bed=" + rs.getInt("bedNumber"));
            }

        } catch (SQLException e) {
            System.out.println("Error reading residents: " + e.getMessage());
        }
    }

    // Loads all active residents from the database
    public static java.util.List<Resident> loadAllActiveResidents() {
        java.util.List<Resident> residents = new java.util.ArrayList<>();
        DatabaseSetup.createTables();
        String sql = "SELECT * FROM Residents WHERE isActive = 1";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Resident r = new Resident(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("condition"),
                        rs.getString("emergencyContact")
                );
                r.setBedNumber(rs.getInt("bedNumber"));
                r.setActive(rs.getInt("isActive") == 1);
                r.setIsolation(rs.getInt("isolation") == 1);
                residents.add(r);
            }
        } catch (SQLException e) {
            System.out.println("Error loading residents: " + e.getMessage());
        }
        return residents;
    }

    // Loads all bed assignments as a map (bedNumber -> residentId)
    public static java.util.Map<Integer, Integer> loadBedAssignments() {
        java.util.Map<Integer, Integer> map = new java.util.HashMap<>();
        DatabaseSetup.createTables();
        String sql = "SELECT * FROM BedAssignments WHERE residentId > 0";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getInt("bedNumber"), rs.getInt("residentId"));
            }
        } catch (SQLException e) {
            System.out.println("Error loading bed assignments: " + e.getMessage());
        }
        return map;
    }
}

