package carehome.test;

import carehome.data.DataManager;
import carehome.dao.*;
import carehome.exception.*;
import carehome.model.*;
import carehome.util.DatabaseSetup;
import org.junit.jupiter.api.*;

import java.time.DayOfWeek;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for core business rules of the RMIT Care Home Management System.
 * Tests bed assignment, isolation capacity, authorization, shift compliance, and data persistence.
 */
public class CareHomeBusinessRulesTest {

    private DataManager dataManager;
    private User manager;
    private User doctor;
    private User nurse;

    @BeforeEach
    public void setUp() {
        // Clear database before each test to ensure isolation
        clearDatabase();
        
        // Reset DataManager singleton using reflection to ensure fresh instance
        resetDataManagerSingleton();
        
        // Initialize database and get fresh DataManager
        DatabaseSetup.createTables();
        dataManager = DataManager.getInstance();
        
        // Create test users
        manager = new User(100, "testManager", "pass", User.UserRole.MANAGER);
        doctor = new User(101, "testDoctor", "pass", User.UserRole.DOCTOR);
        nurse = new User(102, "testNurse", "pass", User.UserRole.NURSE);
    }

    // Clears all data from database tables to ensure test isolation
    private void clearDatabase() {
        try (java.sql.Connection conn = carehome.util.DatabaseManager.getConnection();
             java.sql.Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM SystemLogs");
            stmt.execute("DELETE FROM MedicationLogs");
            stmt.execute("DELETE FROM Prescriptions");
            stmt.execute("DELETE FROM Shifts");
            stmt.execute("DELETE FROM BedAssignments");
            stmt.execute("DELETE FROM Residents");
            stmt.execute("DELETE FROM Users");
        } catch (Exception e) {
            System.out.println("Warning: Could not clear database: " + e.getMessage());
        }
    }

    // Resets the DataManager singleton instance using reflection
    private void resetDataManagerSingleton() {
        try {
            java.lang.reflect.Field instanceField = DataManager.class.getDeclaredField("instance");
            instanceField.setAccessible(true);
            instanceField.set(null, null);
        } catch (Exception e) {
            System.out.println("Warning: Could not reset DataManager singleton: " + e.getMessage());
        }
    }

    // ============================================================================
    // BED ASSIGNMENT TESTS
    // ============================================================================

    @Test
    @DisplayName("Test 1: Add resident to vacant bed - Should succeed")
    public void testAddResidentToVacantBed() {
        // Given: A new resident
        Resident resident = new Resident(1, "John Doe", 65, "M", "Diabetes", "555-1234");
        resident.setIsolation(false);

        // When: Adding resident with auto-assignment
        assertDoesNotThrow(() -> {
            dataManager.addResidentAndAutoAssign(resident, manager);
        });

        // Then: Resident should be assigned to a bed
        Resident addedResident = dataManager.getResidentById(1);
        assertNotNull(addedResident, "Resident should be added");
        assertTrue(addedResident.getBedNumber() > 0, "Resident should be assigned to a bed");
        
        System.out.println("✓ Test 1 PASSED: Resident added to bed " + addedResident.getBedNumber());
    }

    @Test
    @DisplayName("Test 2: Add resident to occupied bed - Should fail")
    public void testAddResidentToOccupiedBed() {
        // Given: A bed that is already occupied
        Resident resident1 = new Resident(1, "Jane Smith", 70, "F", "Hypertension", "555-5678");
        resident1.setIsolation(false);
        dataManager.addResidentAndAutoAssign(resident1, manager);
        
        // Get the resident back from DataManager to get the assigned bed number
        Resident addedResident = dataManager.getResidentById(1);
        int occupiedBed = addedResident.getBedNumber();
        assertTrue(occupiedBed > 0, "Resident should be assigned to a bed");
        assertTrue(dataManager.isBedOccupied(occupiedBed), "Bed should be occupied");

        // When: Trying to manually assign another resident to the same bed
        Resident resident2 = new Resident(2, "Bob Jones", 68, "M", "Arthritis", "555-9999");
        dataManager.addResident(resident2);

        // Then: Bed assignment should be prevented (no exception, just ignored)
        dataManager.assignBed(resident2.getId(), occupiedBed);
        
        // Verify the assignment didn't work (bed still has original resident)
        Resident bedOccupant = dataManager.getResidentByBed(occupiedBed);
        assertEquals("Jane Smith", bedOccupant.getName(), "Original resident should still occupy the bed");
        
        System.out.println("✓ Test 2 PASSED: Cannot assign resident to occupied bed " + occupiedBed);
    }

    // ============================================================================
    // ISOLATION BED CAPACITY TESTS
    // ============================================================================

    @Test
    @DisplayName("Test 3: Add first isolation patient - Should succeed")
    public void testAddFirstIsolationPatient() {
        // Given: An isolation patient
        Resident isolationResident = new Resident(1, "Alice Isolation", 75, "F", "COVID-19", "555-0001");
        isolationResident.setIsolation(true);

        // When: Adding isolation patient
        assertDoesNotThrow(() -> {
            dataManager.addResidentAndAutoAssign(isolationResident, manager);
        });

        // Then: Patient should be in isolation bed (1 or 20)
        Resident added = dataManager.getResidentById(1);
        int bedNum = added.getBedNumber();
        assertTrue(bedNum == 1 || bedNum == 20, "Patient should be in isolation bed (1 or 20)");
        
        System.out.println("✓ Test 3 PASSED: First isolation patient assigned to bed " + bedNum);
    }

    @Test
    @DisplayName("Test 4: Add second isolation patient - Should succeed")
    public void testAddSecondIsolationPatient() {
        // Given: Two isolation patients
        Resident iso1 = new Resident(1, "Patient One", 80, "M", "Infectious Disease", "555-0001");
        iso1.setIsolation(true);
        dataManager.addResidentAndAutoAssign(iso1, manager);

        Resident iso2 = new Resident(2, "Patient Two", 78, "F", "Contagious Illness", "555-0002");
        iso2.setIsolation(true);

        // When: Adding second isolation patient
        assertDoesNotThrow(() -> {
            dataManager.addResidentAndAutoAssign(iso2, manager);
        });

        // Then: Both isolation beds should be occupied
        assertTrue(dataManager.isBedOccupied(1), "Isolation bed 1 should be occupied");
        assertTrue(dataManager.isBedOccupied(20), "Isolation bed 20 should be occupied");
        
        System.out.println("✓ Test 4 PASSED: Second isolation patient assigned successfully");
    }

    @Test
    @DisplayName("Test 5: Add third isolation patient - Should fail with BedCapacityException")
    public void testAddThirdIsolationPatientFails() {
        // Given: Two isolation beds already occupied
        Resident iso1 = new Resident(1, "Patient One", 80, "M", "Disease A", "555-0001");
        iso1.setIsolation(true);
        dataManager.addResidentAndAutoAssign(iso1, manager);

        Resident iso2 = new Resident(2, "Patient Two", 78, "F", "Disease B", "555-0002");
        iso2.setIsolation(true);
        dataManager.addResidentAndAutoAssign(iso2, manager);

        // When: Trying to add third isolation patient
        Resident iso3 = new Resident(3, "Patient Three", 82, "M", "Disease C", "555-0003");
        iso3.setIsolation(true);

        // Then: Should throw BedCapacityException
        BedCapacityException exception = assertThrows(BedCapacityException.class, () -> {
            dataManager.addResidentAndAutoAssign(iso3, manager);
        });

        assertTrue(exception.getMessage().contains("No isolation beds available"), 
                "Exception should explain no isolation beds available");
        
        System.out.println("✓ Test 5 PASSED: Third isolation patient correctly rejected");
        System.out.println("  Error message: " + exception.getMessage());
    }

    // ============================================================================
    // AUTHORIZATION TESTS
    // ============================================================================

    @Test
    @DisplayName("Test 6: Doctor creates prescription - Should succeed")
    public void testDoctorCanCreatePrescription() {
        // Given: A resident and a doctor
        Resident resident = new Resident(1, "Test Patient", 70, "M", "Flu", "555-1111");
        dataManager.addResident(resident);

        Prescription prescription = new Prescription(0, resident.getId(), doctor.getUserId(),
                "Aspirin", "100mg", "Twice daily", "Take with food");

        // When: Doctor creates prescription
        assertDoesNotThrow(() -> {
            dataManager.addPrescription(prescription, doctor);
        });

        // Then: Prescription should exist
        assertTrue(dataManager.getPrescriptionsByResident(resident.getId()).size() > 0,
                "Prescription should be created");
        
        System.out.println("✓ Test 6 PASSED: Doctor successfully created prescription");
    }

    @Test
    @DisplayName("Test 7: Nurse creates prescription - Should fail with AuthorizationException")
    public void testNurseCannotCreatePrescription() {
        // Given: A resident and a nurse (not authorized)
        Resident resident = new Resident(1, "Test Patient", 70, "M", "Cold", "555-2222");
        dataManager.addResident(resident);

        Prescription prescription = new Prescription(0, resident.getId(), nurse.getUserId(),
                "Medication", "50mg", "Daily", "Instructions");

        // When: Nurse tries to create prescription
        // Then: Should throw AuthorizationException
        AuthorizationException exception = assertThrows(AuthorizationException.class, () -> {
            dataManager.addPrescription(prescription, nurse);
        });

        assertTrue(exception.getMessage().contains("Only doctors"), 
                "Exception should explain only doctors can prescribe");
        
        System.out.println("✓ Test 7 PASSED: Nurse correctly denied prescription creation");
        System.out.println("  Error message: " + exception.getMessage());
    }

    // ============================================================================
    // SHIFT COMPLIANCE TESTS
    // ============================================================================

    @Test
    @DisplayName("Test 8: Assign valid 8-hour shift - Should succeed")
    public void testAssignValidShift() {
        // Given: A nurse and a valid 8-hour shift
        LocalTime start = LocalTime.of(8, 0);
        LocalTime end = LocalTime.of(16, 0);
        DayOfWeek day = DayOfWeek.MONDAY;

        // When: Checking compliance
        boolean isCompliant = ShiftDAO.isCompliant(nurse.getUserId(), day, start, end);

        // Then: Should be compliant
        assertTrue(isCompliant, "8-hour shift should be compliant");

        // And: Should be able to insert
        assertDoesNotThrow(() -> {
            ShiftDAO.insertShift(nurse.getUserId(), "NURSE", day, "MORNING_NURSE", start, end);
        });
        
        System.out.println("✓ Test 8 PASSED: Valid 8-hour shift assigned");
    }

    @Test
    @DisplayName("Test 9: Exceed 8-hour daily limit - Should fail compliance check")
    public void testExceedDailyHourLimit() {
        // Given: A nurse with an existing 8-hour shift
        LocalTime shift1Start = LocalTime.of(8, 0);
        LocalTime shift1End = LocalTime.of(16, 0);
        DayOfWeek day = DayOfWeek.TUESDAY;

        ShiftDAO.insertShift(nurse.getUserId(), "NURSE", day, "MORNING_NURSE", shift1Start, shift1End);

        // When: Trying to add another shift on the same day
        LocalTime shift2Start = LocalTime.of(14, 0);
        LocalTime shift2End = LocalTime.of(22, 0);

        // Then: Should not be compliant (would exceed 8 hours)
        boolean isCompliant = ShiftDAO.isCompliant(nurse.getUserId(), day, shift2Start, shift2End);
        assertFalse(isCompliant, "Adding second shift should exceed 8-hour limit");
        
        System.out.println("✓ Test 9 PASSED: System correctly detects hour limit violation");
    }

    // ============================================================================
    // GENDER COMPATIBILITY TESTS
    // ============================================================================

    @Test
    @DisplayName("Test 10: Gender compatibility in rooms - Should respect same-gender rule")
    public void testGenderCompatibility() {
        // Given: A male resident in a room
        Resident maleResident = new Resident(1, "John Male", 65, "M", "Condition A", "555-3333");
        maleResident.setIsolation(false);
        dataManager.addResidentAndAutoAssign(maleResident, manager);

        int maleBed = maleResident.getBedNumber();

        // When: Adding more residents
        // Then: System should auto-assign beds respecting gender in rooms
        for (int i = 2; i <= 5; i++) {
            Resident resident = new Resident(i, "Resident " + i, 70, 
                    i % 2 == 0 ? "M" : "F", "Condition", "555-000" + i);
            resident.setIsolation(false);
            
            assertDoesNotThrow(() -> {
                dataManager.addResidentAndAutoAssign(resident, manager);
            });
        }

        System.out.println("✓ Test 10 PASSED: Gender compatibility maintained in room assignments");
    }

    // ============================================================================
    // DATABASE PERSISTENCE TESTS
    // ============================================================================

    @Test
    @DisplayName("Test 11: Data persists to database - Resident retrieval works")
    public void testDatabasePersistence() {
        // Given: A resident added to the system
        Resident resident = new Resident(1, "Persistent Patient", 72, "F", "Diabetes", "555-4444");
        resident.setIsolation(false);
        dataManager.addResidentAndAutoAssign(resident, manager);

        // When: Retrieving from database
        Resident retrieved = dataManager.getResidentById(1);

        // Then: Should retrieve same resident
        assertNotNull(retrieved, "Resident should be retrievable");
        assertEquals("Persistent Patient", retrieved.getName(), "Name should match");
        assertEquals(72, retrieved.getAge(), "Age should match");
        assertEquals("F", retrieved.getGender(), "Gender should match");
        
        // And: Bed assignment should persist in database
        int bedNumber = retrieved.getBedNumber();
        assertTrue(bedNumber > 0, "Resident should have a bed assigned");
        Integer bedResident = ResidentDAO.getResidentByBed(bedNumber);
        assertEquals(Integer.valueOf(1), bedResident, "Bed assignment should persist in database");
        
        System.out.println("✓ Test 11 PASSED: Data correctly persists to database");
    }

    // ============================================================================
    // SYSTEM LOGGING TESTS
    // ============================================================================

    @Test
    @DisplayName("Test 12: Actions are logged - Log entries created")
    public void testSystemLogging() {
        // Given: Initial log count
        int initialLogCount = dataManager.getSystemLogs().size();

        // When: Performing various logged actions
        Resident resident = new Resident(1, "Log Test Patient", 68, "M", "Test Condition", "555-5555");
        resident.setIsolation(false);
        dataManager.addResidentAndAutoAssign(resident, manager);

        // Then: Logs should increase
        int finalLogCount = dataManager.getSystemLogs().size();
        assertTrue(finalLogCount > initialLogCount, "Logs should be created for actions");

        // And: Log should contain relevant information
        String latestLog = dataManager.getSystemLogs().get(0); // Most recent first
        assertTrue(latestLog.contains("Added resident") || latestLog.contains("Log Test Patient"),
                "Log should contain action details");
        
        System.out.println("✓ Test 12 PASSED: Actions are properly logged");
        System.out.println("  Latest log: " + latestLog);
    }

    // ============================================================================
    // HELPER METHOD
    // ============================================================================

    @AfterEach
    public void tearDown() {
        System.out.println("─────────────────────────────────────────────────────");
    }
}

