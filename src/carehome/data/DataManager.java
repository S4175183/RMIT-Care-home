package carehome.data;

import carehome.model.User;
import carehome.model.Resident;
import carehome.model.Staff;
import carehome.model.Prescription;
import carehome.model.MedicationLog;
import carehome.model.Shift;
import carehome.exception.AuthorizationException;
import carehome.exception.RosterException;
import carehome.exception.BedCapacityException;
import carehome.dao.*;
import carehome.util.DatabaseSetup;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DataManager implements java.io.Serializable {

    // Singleton instance
    private static transient DataManager instance;

    // Data storage
    private final List<User> users;
    private final List<Resident> residents;
    private final List<Staff> staffList;
    private final List<Prescription> prescriptions;
    private final List<MedicationLog> medicationLogs;
    private final List<Shift> shifts;
    private final List<String> systemLogs;
    private final int[] bedAssignments; // bedNumber → residentId

    // ID counters
    private int nextResidentId = 1;
    private int nextStaffId = 1;
    private int nextPrescriptionId = 1;
    private int nextLogId = 1;
    private int nextShiftId = 1;

    // -------------------------------------------------------------------------
    // Singleton setup
    // -------------------------------------------------------------------------
    private DataManager() {
        users = new ArrayList<>();
        residents = new ArrayList<>();
        staffList = new ArrayList<>();
        prescriptions = new ArrayList<>();
        medicationLogs = new ArrayList<>();
        shifts = new ArrayList<>();
        systemLogs = new ArrayList<>();
        bedAssignments = new int[39]; // using beds 1–38 (two wards layout)

        initializeDefaultUsers();
        loadResidentsFromDB();
    }

    private void loadResidentsFromDB() {
        residents.clear();
        residents.addAll(ResidentDAO.loadAllActiveResidents());
        var bedMap = ResidentDAO.loadBedAssignments();
        for (var entry : bedMap.entrySet()) {
            int bed = entry.getKey();
            int resId = entry.getValue();
            if (bed >= 0 && bed < bedAssignments.length) {
                bedAssignments[bed] = resId;
            }
        }
        if (!residents.isEmpty()) {
            nextResidentId = residents.stream().mapToInt(Resident::getId).max().orElse(0) + 1;
        }
    }

    // Returns the singleton DataManager instance (always creates fresh from database)
    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    // -------------------------------------------------------------------------
    // Default test users
    // -------------------------------------------------------------------------
    private void initializeDefaultUsers() {
        DatabaseSetup.createTables();
        // Seed defaults only if Users table is empty
        try (java.sql.Connection conn = carehome.util.DatabaseManager.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) c FROM Users");
             java.sql.ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt(1) == 0) {
                UserDAO.insertUser(1, "manager", "pass123", "MANAGER", "System", "Manager", "");
                UserDAO.insertUser(2, "doctor", "pass123", "DOCTOR", "System", "Doctor", "");
                UserDAO.insertUser(3, "nurse", "pass123", "NURSE", "System", "Nurse", "");
            }
        } catch (Exception ignore) {}
    }

    // -------------------------------------------------------------------------
    // Authentication
    // -------------------------------------------------------------------------
    public User authenticateUser(String username, String password) {
        User dbUser = UserDAO.selectByCredentials(username, password);
        if (dbUser == null) {
            // Attempt to (re)seed defaults and try again (handles deleted DB scenarios)
            initializeDefaultUsers();
            dbUser = UserDAO.selectByCredentials(username, password);
        }
        if (dbUser != null) logAction(dbUser.getUserId(), "User logged in: " + username);
        return dbUser;
    }

    // -------------------------------------------------------------------------
    // Resident management
    // -------------------------------------------------------------------------
    public void addResident(Resident resident) {
        Resident newResident = new Resident(
                nextResidentId++,
                resident.getName(),
                resident.getAge(),
                resident.getGender(),
                resident.getMedicalInfo(),
                resident.getEmergencyContact()
        );
        residents.add(newResident);
        // Don't log - will be logged at higher level if needed
    }

    // Adds a new resident and automatically assigns them to an appropriate bed
    public void addResidentAndAutoAssign(Resident resident, User actingUser) {
        // Check if resident requires isolation bed
        if (resident.isIsolation()) {
            // Validate isolation bed availability (only beds 1 and 20 are isolation)
            if (isBedOccupied(1) && isBedOccupied(20)) {
                throw new BedCapacityException("No isolation beds available. Only 2 isolation beds exist (Bed 1 and Bed 20).");
            }
        }
        
        addResident(resident);
        // find the newly added resident (by max id)
        Resident r = getResidentById(nextResidentId - 1);
        r.setIsolation(resident.isIsolation()); // Ensure isolation flag is set
        
        int bed = resident.isIsolation() ? findIsolationBed() : findAutoBedForResident(r.getGender());
        if (bed > 0) {
            assignBed(r.getId(), bed);
            logAction(actingUser != null ? actingUser.getUserId() : 0, 
                    "Added resident: " + r.getName() + " to bed " + bed + 
                    (resident.isIsolation() ? " (Isolation)" : ""));
        } else {
            throw new BedCapacityException("No available beds for the resident with gender: " + r.getGender());
        }
    }

    public List<Resident> getActiveResidents() {
        List<Resident> active = new ArrayList<>();
        for (Resident r : residents) {
            if (r.isActive()) active.add(r);
        }
        return active;
    }

    public Resident getResidentById(int id) {
        for (Resident r : residents) {
            if (r.getId() == id) return r;
        }
        return null;
    }

    public void dischargeResident(int residentId, int userId) {
        Resident r = getResidentById(residentId);
        if (r != null) {
            r.setActive(false);
            if (r.getBedNumber() > 0) {
                bedAssignments[r.getBedNumber()] = 0;
                ResidentDAO.upsertBedAssignment(r.getBedNumber(), 0);
            }
            logAction(userId, "Discharged resident: " + r.getName());
            // Archive to DB
            try {
                DatabaseSetup.createTables();
                ResidentDAO.insertResident(r);
                for (Prescription p : getPrescriptionsByResident(residentId)) {
                    PrescriptionDAO.insertPrescription(p);
                }
                for (MedicationLog log : getMedicationLogsByResident(residentId)) {
                    MedicationLogDAO.insertMedicationLog(log);
                }
            } catch (Exception ex) {
                System.out.println("Archiving failed: " + ex.getMessage());
            }
        }
    }

    // -------------------------------------------------------------------------
    // Bed management
    // -------------------------------------------------------------------------
    public void assignBed(int residentId, int bedNumber) {
        if (bedNumber < 1 || bedNumber >= bedAssignments.length || bedAssignments[bedNumber] != 0) return;
        Resident r = getResidentById(residentId);
        if (r != null) {
            // free old bed if any
            if (r.getBedNumber() > 0 && r.getBedNumber() < bedAssignments.length) {
                bedAssignments[r.getBedNumber()] = 0;
                ResidentDAO.upsertBedAssignment(r.getBedNumber(), 0);
            }
            bedAssignments[bedNumber] = residentId;
            r.setBedNumber(bedNumber);
            // Don't log bed assignment here - logged at caller level if needed
            ResidentDAO.upsertBedAssignment(bedNumber, residentId);
            ResidentDAO.insertResident(r); // upsert-like for resident snapshot
        }
    }

    public boolean isBedOccupied(int bedNumber) {
        return bedNumber >= 1 && bedNumber < bedAssignments.length && bedAssignments[bedNumber] != 0;
    }

    public Resident getResidentByBed(int bedNumber) {
        if (isBedOccupied(bedNumber)) {
            Integer resId = ResidentDAO.getResidentByBed(bedNumber);
            if (resId != null && resId > 0) return getResidentById(resId);
            return getResidentById(bedAssignments[bedNumber]);
        }
        return null;
    }

    public int getMaxBedNumber() {
        return bedAssignments.length - 1;
    }

    // -------------------------------------------------------------------------
    // Auto bed assignment (ward -> room -> bed), skip isolation beds
    // Rooms per ward: [1,2,4,4,4,4], Ward1 beds 1..19, Ward2 beds 20..38
    // Isolation beds: 1 and 20
    // Rule: different genders cannot share a room
    // -------------------------------------------------------------------------
    private int[][] roomRanges() {
        return new int[][]{
                {1,1}, {2,3}, {4,7}, {8,11}, {12,15}, {16,19}, // Ward 1 rooms 1..6
                {20,20}, {21,22}, {23,26}, {27,30}, {31,34}, {35,38} // Ward 2 rooms 1..6
        };
    }

    private boolean isIsolationBed(int bedNumber) {
        return bedNumber == 1 || bedNumber == 20;
    }

    // Finds an available isolation bed (bed 1 or bed 20)
    private int findIsolationBed() {
        if (!isBedOccupied(1)) return 1;
        if (!isBedOccupied(20)) return 20;
        return 0; // No isolation bed available
    }

    private String roomGender(int start, int end) {
        String g = null;
        for (int b = start; b <= end; b++) {
            Resident r = getResidentByBed(b);
            if (r != null) {
                if (g == null) g = r.getGender();
                if (g != null && r.getGender() != null && !g.equals(r.getGender())) {
                    // mixed already
                    return "MIXED";
                }
            }
        }
        return g; // null if empty
    }

    private int findAutoBedForResident(String gender) {
        int[][] ranges = roomRanges();
        for (int i = 0; i < ranges.length; i++) {
            int start = ranges[i][0];
            int end = ranges[i][1];
            // skip isolation rooms (which are size 1 with isolation bed)
            if (isIsolationBed(start)) continue;
            String rg = roomGender(start, end);
            if (rg != null && !rg.equals(gender)) continue; // different gender present
            // pick first free bed in the room
            for (int b = start; b <= end; b++) {
                if (!isBedOccupied(b)) {
                    return b;
                }
            }
        }
        return 0;
    }

    // -------------------------------------------------------------------------
    // Persistence (serialize DataManager across runs)
    // -------------------------------------------------------------------------
    public void saveToDisk() {
        saveToDisk(defaultStorePath());
    }

    public void saveToDisk(String path) {
        try (java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(new java.io.FileOutputStream(path))) {
            oos.writeObject(this);
        } catch (Exception e) {
            System.out.println("Failed saving DataManager: " + e.getMessage());
        }
    }

    public static DataManager loadFromDisk(String path) {
        try (java.io.ObjectInputStream ois = new java.io.ObjectInputStream(new java.io.FileInputStream(path))) {
            return (DataManager) ois.readObject();
        } catch (Exception e) {
            return null;
        }
    }

    private static String defaultStorePath() {
        return "data_manager.ser";
    }

    // -------------------------------------------------------------------------
    // Staff management
    // -------------------------------------------------------------------------
    public void addStaff(Staff staff) {
        Staff newStaff = new Staff(nextStaffId++, staff.getName(), staff.getContact(), staff.getRole());
        staffList.add(newStaff);
        logAction(0, "Added staff: " + newStaff.getName() + " (" + newStaff.getRole() + ")");
    }

    public List<Staff> getAllStaff() {
        return new ArrayList<>(staffList);
    }

    public Staff getStaffById(int id) {
        for (Staff s : staffList) {
            if (s.getId() == id) return s;
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Prescription management (Doctor only)
    // -------------------------------------------------------------------------
    // Adds a new prescription for a resident (doctor only)
    public void addPrescription(Prescription p, int doctorId) {
        Prescription newPrescription = new Prescription(
                nextPrescriptionId++,
                p.getResidentId(),
                doctorId,
                p.getMedicationName(),
                p.getDosage(),
                p.getFrequency(),
                p.getInstructions()
        );
        prescriptions.add(newPrescription);
        PrescriptionDAO.insertPrescription(newPrescription);
        
        // Get resident name for better logging
        Resident resident = getResidentById(p.getResidentId());
        String residentName = resident != null ? resident.getName() : "ID:" + p.getResidentId();
        logAction(doctorId, "Created prescription: " + p.getMedicationName() + 
                " for resident " + residentName + " (Dosage: " + p.getDosage() + ")");
    }

    public void addPrescription(Prescription p, User actingUser) {
        if (actingUser == null || actingUser.getRole() != User.UserRole.DOCTOR) {
            throw new AuthorizationException("Only doctors can create prescriptions.");
        }
        addPrescription(p, actingUser.getUserId());
    }

    public List<Prescription> getPrescriptionsByResident(int residentId) {
        return PrescriptionDAO.listByResident(residentId);
    }

    // -------------------------------------------------------------------------
    // Medication administration (Nurse only)
    // -------------------------------------------------------------------------
    public void administerMedication(int prescriptionId, int nurseId, int residentId, String notes) {
        MedicationLog log = new MedicationLog(nextLogId++, prescriptionId, nurseId, residentId, notes);
        medicationLogs.add(log);
        logAction(nurseId, "Medication administered - Prescription ID: " + prescriptionId);
    }

    public void administerMedication(int prescriptionId, int residentId, String notes, User actingUser) {
        if (actingUser == null || actingUser.getRole() != User.UserRole.NURSE) {
            throw new AuthorizationException("Only nurses can administer medications.");
        }
        if (!isNurseRosteredNow(actingUser.getUserId())) {
            throw new RosterException("Nurse is not rostered for the current time.");
        }
        administerMedication(prescriptionId, actingUser.getUserId(), residentId, notes);
    }

    public List<MedicationLog> getMedicationLogsByResident(int residentId) {
        List<MedicationLog> list = new ArrayList<>();
        for (MedicationLog log : medicationLogs) {
            if (log.getResidentId() == residentId) list.add(log);
        }
        return list;
    }

    // -------------------------------------------------------------------------
    // Shift management
    // -------------------------------------------------------------------------
    public void addShift(Shift shift) {
        Shift newShift = new Shift(nextShiftId++, shift.getNurseId(), shift.getDate(),
                shift.getStartTime(), shift.getEndTime());
        shifts.add(newShift);
        logAction(0, "Added shift for nurse ID: " + shift.getNurseId());
    }

    public List<Shift> getShiftsByNurse(int nurseId) {
        List<Shift> list = new ArrayList<>();
        for (Shift s : shifts) {
            if (s.getNurseId() == nurseId) list.add(s);
        }
        return list;
    }

    public boolean validateShift(Shift newShift) {
        long totalHours = 0;
        for (Shift s : getShiftsByNurse(newShift.getNurseId())) {
            if (s.getDate().equals(newShift.getDate())) {
                totalHours += s.getHours();
            }
        }
        return (totalHours + newShift.getHours()) <= 8;
    }

    // -------------------------------------------------------------------------
    // Roster checks
    // -------------------------------------------------------------------------
    private boolean isNurseRosteredNow(int nurseUserId) {
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalTime now = java.time.LocalTime.now();
        for (Shift s : getShiftsByNurse(nurseUserId)) {
            if (s.getDate().equals(today) &&
                    (now.equals(s.getStartTime()) || now.equals(s.getEndTime()) ||
                            (now.isAfter(s.getStartTime()) && now.isBefore(s.getEndTime())))) {
                return true;
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // System logs
    // -------------------------------------------------------------------------
    public void logAction(int userId, String action) {
        String logEntry = LocalDateTime.now() + " | User ID: " + userId + " | " + action;
        systemLogs.add(logEntry);
        LogDAO.insertLog(userId, action);
    }

    public List<String> getSystemLogs() {
        return LogDAO.getAllLogs();
    }
}
