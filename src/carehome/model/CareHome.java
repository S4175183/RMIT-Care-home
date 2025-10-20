package carehome.model;

import java.io.*;
import java.time.DayOfWeek;
import java.util.*;

public class CareHome implements Serializable {

    private String name;
    private List<Ward> wards;
    private List<Doctor> doctors;
    private List<Nurse> nurses;
    private List<Resident> residents;

    public CareHome(String name) {
        this.name = name;
        this.wards = new ArrayList<>();
        this.doctors = new ArrayList<>();
        this.nurses = new ArrayList<>();
        this.residents = new ArrayList<>();
    }

    // -------------------------------------------------------------------------
    // Ward management
    // -------------------------------------------------------------------------
    public void addWard(Ward ward) {
        if (ward != null) wards.add(ward);
    }

    public List<Ward> getWards() {
        return new ArrayList<>(wards);
    }

    // -------------------------------------------------------------------------
    // Staff management
    // -------------------------------------------------------------------------
    public void addDoctor(Doctor doctor) {
        if (doctor != null) doctors.add(doctor);
    }

    public void addNurse(Nurse nurse) {
        if (nurse != null) nurses.add(nurse);
    }

    public List<Doctor> getDoctors() {
        return new ArrayList<>(doctors);
    }

    public List<Nurse> getNurses() {
        return new ArrayList<>(nurses);
    }

    // -------------------------------------------------------------------------
    // Resident management
    // -------------------------------------------------------------------------
    public void addResident(Resident resident) {
        if (resident != null) residents.add(resident);
    }

    public List<Resident> getResidents() {
        return new ArrayList<>(residents);
    }

    // -------------------------------------------------------------------------
    // Compliance checking
    // -------------------------------------------------------------------------
    public void checkCompliance() throws Exception {
        for (Nurse nurse : nurses) {
            Map<DayOfWeek, List<String>> shiftMap = nurse.getShifts();

            for (DayOfWeek day : shiftMap.keySet()) {
                List<String> dayShifts = shiftMap.get(day);

                // Each shift = 8 hours; total cannot exceed 8 per day
                if (dayShifts != null && dayShifts.size() > 1) {
                    throw new Exception("Nurse " + nurse.getName()
                            + " exceeds allowed daily hours on " + day + ".");
                }
            }
        }

        if (doctors.isEmpty()) {
            throw new Exception("No doctor assigned in the system.");
        }
    }

    // -------------------------------------------------------------------------
    // Data persistence (save/load)
    // -------------------------------------------------------------------------
    public void saveData(String fileName) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(fileName);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(this);
            System.out.println("Data saved to " + fileName);
        }
    }

    public static CareHome loadData(String fileName) {
        try (FileInputStream fis = new FileInputStream(fileName);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (CareHome) ois.readObject();
        } catch (Exception e) {
            System.out.println("No existing save file found or failed to load data.");
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------
    @Override
    public String toString() {
        return "CareHome{name='" + name + "', wards=" + wards.size()
                + ", doctors=" + doctors.size()
                + ", nurses=" + nurses.size()
                + ", residents=" + residents.size() + "}";
    }
}
