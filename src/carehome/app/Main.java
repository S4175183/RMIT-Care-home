package carehome.app;

import carehome.dao.DoctorDAO;
import carehome.dao.NurseDAO;
import carehome.dao.ResidentDAO;
import carehome.model.*;
import carehome.util.DatabaseManager;
import carehome.util.DatabaseSetup;

import java.time.DayOfWeek;

public class Main {

    public static void main(String[] args) {

        // --- Create CareHome instance ---
        CareHome home = new CareHome("RMIT Care Home");

        // --- Setup ward and rooms ---
        Ward ward1 = new Ward("Ward 1");
        ward1.addRoom(new Room(1, 2));  // Room 1 with 2 beds
        ward1.addRoom(new Room(2, 3));  // Room 2 with 3 beds
        home.addWard(ward1);

        // --- Add staff ---
        Doctor doc1 = new Doctor("D01", "Dr. Adams");
        Nurse nurse1 = new Nurse("N01", "Nurse Riley", "123-456-7890");
        Nurse nurse2 = new Nurse("N02", "Nurse Kim", "987-654-3210");

        nurse1.addShift(DayOfWeek.MONDAY, "8am-4pm");
        nurse2.addShift(DayOfWeek.MONDAY, "2pm-10pm");

        home.addDoctor(doc1);
        home.addNurse(nurse1);
        home.addNurse(nurse2);

        // --- Add residents ---
        Resident res1 = new Resident("R01", "Alex", "M", "Diabetes");
        Resident res2 = new Resident("R02", "Sophia", "F", "Heart Condition");
        home.addResident(res1);
        home.addResident(res2);

        // --- Assign residents to beds ---
        try {
            ward1.getRooms().get(0).getBeds().get(0).assignResident(res1);
            ward1.getRooms().get(0).getBeds().get(1).assignResident(res2);
        } catch (Exception e) {
            System.out.println("Error assigning resident: " + e.getMessage());
        }

        // --- Display structure ---
        System.out.println(home);
        for (Ward w : home.getWards()) {
            System.out.println(" " + w);
            for (Room r : w.getRooms()) {
                System.out.println("   " + r);
                for (Bed b : r.getBeds()) {
                    System.out.println("     " + b);
                }
            }
        }

        // --- Check compliance ---
        try {
            home.checkCompliance();
            System.out.println("All shift assignments compliant.");
        } catch (Exception e) {
            System.out.println("Compliance issue: " + e.getMessage());
        }

        // --- Save serialized data ---
        try {
            home.saveData("carehome_data.ser");
            System.out.println("System data saved successfully.");
        } catch (Exception e) {
            System.out.println("Error saving data: " + e.getMessage());
        }

        // --- Database setup ---
        System.out.println("\nSetting up database...");
        DatabaseSetup.createTables();

        // --- Save and view residents ---
        System.out.println("\nSaving residents to database...");
        ResidentDAO.insertResident(res1);
        ResidentDAO.insertResident(res2);

        System.out.println("\nReading all residents from database...");
        ResidentDAO.viewResidents();

        // --- Save and view staff ---
        System.out.println("\nSaving staff to database...");
        DoctorDAO.insertDoctor(doc1);
        NurseDAO.insertNurse(nurse1);
        NurseDAO.insertNurse(nurse2);

        System.out.println("\nReading all doctors from database...");
        DoctorDAO.viewDoctors();

        System.out.println("\nReading all nurses from database...");
        NurseDAO.viewNurses();

        // --- Close DB connection ---
        DatabaseManager.closeConnection();

        // --- Exception Handling Example ---
        System.out.println("\nTesting unauthorized action...");
        try {
            if (nurse1.getRole().equals("Nurse")) {
                throw new Exception("Unauthorized action: Nurse cannot prescribe medicine.");
            }
        } catch (Exception e) {
            System.out.println("Exception caught: " + e.getMessage());
        }
    }
}
