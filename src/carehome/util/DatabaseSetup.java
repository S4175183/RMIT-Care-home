package carehome.util;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Handles the creation of all database tables using SQL DDL statements.
 * Uses IF NOT EXISTS to safely initialize the schema on first run.
 */
public class DatabaseSetup {

    // Creates all required database tables if they don't already exist
    public static void createTables() {
        // --- SQL to create Residents table ---
        String createResidents = """
                CREATE TABLE IF NOT EXISTS Residents (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL,
                    gender TEXT,
                    condition TEXT,
                    age INTEGER,
                    emergencyContact TEXT,
                    bedNumber INTEGER,
                    admissionDate TEXT,
                    isActive INTEGER,
                    isolation INTEGER
                );
                """;

        // --- SQL to create BedAssignments table ---
        String createBedAssignments = """
                CREATE TABLE IF NOT EXISTS BedAssignments (
                    bedNumber INTEGER PRIMARY KEY,
                    residentId INTEGER
                );
                """;

        // --- SQL to create Doctors table ---
        String createDoctors = """
                CREATE TABLE IF NOT EXISTS Doctors (
                    id TEXT PRIMARY KEY,
                    name TEXT NOT NULL
                );
                """;

        // --- SQL to create Nurses table ---
        String createNurses = """
                CREATE TABLE IF NOT EXISTS Nurses (
                    id TEXT PRIMARY KEY,
                    name TEXT NOT NULL
                );
                """;

        // --- SQL to create Prescriptions table ---
        String createPrescriptions = """
                CREATE TABLE IF NOT EXISTS Prescriptions (
                    id INTEGER PRIMARY KEY,
                    residentId INTEGER NOT NULL,
                    doctorId INTEGER NOT NULL,
                    medicationName TEXT NOT NULL,
                    dosage TEXT,
                    frequency TEXT,
                    instructions TEXT,
                    dateCreated TEXT
                );
                """;

        // --- SQL to create MedicationLogs table ---
        String createMedicationLogs = """
                CREATE TABLE IF NOT EXISTS MedicationLogs (
                    id INTEGER PRIMARY KEY,
                    prescriptionId INTEGER NOT NULL,
                    nurseId INTEGER NOT NULL,
                    residentId INTEGER NOT NULL,
                    notes TEXT,
                    administeredTime TEXT
                );
                """;

        // --- SQL to create Users table ---
        String createUsers = """
                CREATE TABLE IF NOT EXISTS Users (
                    id INTEGER PRIMARY KEY,
                    username TEXT UNIQUE NOT NULL,
                    password TEXT NOT NULL,
                    role TEXT NOT NULL,
                    firstName TEXT,
                    lastName TEXT,
                    gender TEXT
                );
                """;

        // --- SQL to create Shifts table ---
        String createShifts = """
                CREATE TABLE IF NOT EXISTS Shifts (
                    id INTEGER PRIMARY KEY,
                    userId INTEGER NOT NULL,
                    role TEXT NOT NULL,
                    dayOfWeek TEXT NOT NULL,
                    shiftType TEXT NOT NULL,
                    startTime TEXT NOT NULL,
                    endTime TEXT NOT NULL
                );
                """;

        // --- SQL to create SystemLogs table ---
        String createLogs = """
                CREATE TABLE IF NOT EXISTS SystemLogs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    userId INTEGER NOT NULL,
                    action TEXT NOT NULL,
                    timestamp TEXT NOT NULL
                );
                """;

        // --- Execute the SQL statements ---
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createResidents);
            stmt.execute(createDoctors);
            stmt.execute(createNurses);
            stmt.execute(createPrescriptions);
            stmt.execute(createMedicationLogs);
            stmt.execute(createBedAssignments);
            stmt.execute(createUsers);
            stmt.execute(createShifts);
            stmt.execute(createLogs);

            System.out.println("Tables created successfully (Residents, Doctors, Nurses, Prescriptions, MedicationLogs, BedAssignments, Users, Shifts, SystemLogs).");

        } catch (SQLException e) {
            System.out.println("Error creating tables: " + e.getMessage());
        }
    }
}

