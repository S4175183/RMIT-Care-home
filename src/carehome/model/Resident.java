package carehome.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Resident implements Serializable {
    private int id;
    private String name;
    private int age;
    private String gender;
    private String medicalInfo;
    private String emergencyContact;
    private int bedNumber;
    private LocalDate admissionDate;
    private boolean isActive;
    private boolean isolation;

    // Full constructor (used by DataManager and GUI)
    public Resident(int id, String name, int age, String gender, String medicalInfo, String emergencyContact) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.medicalInfo = medicalInfo;
        this.emergencyContact = emergencyContact;
        this.bedNumber = 0;
        this.admissionDate = LocalDate.now();
        this.isActive = true;
        this.isolation = false;
    }

    // Simplified constructor (used by Main.java for demo/testing)
    public Resident(String id, String name, String gender, String medicalInfo) {
        this.id = id.hashCode(); // generate numeric ID from string
        this.name = name;
        this.gender = gender;
        this.medicalInfo = medicalInfo;
        this.age = 0;
        this.emergencyContact = "N/A";
        this.bedNumber = 0;
        this.admissionDate = LocalDate.now();
        this.isActive = true;
        this.isolation = false;
    }

    // -------------------------------------------------------------------------
    // Bed assignment handling
    // -------------------------------------------------------------------------
    public void assignBed(Bed bed) {
        if (bed != null) {
            this.bedNumber = bed.getBedNumber();
        } else {
            this.bedNumber = 0; // cleared when vacated
        }
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------
    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public String getMedicalInfo() { return medicalInfo; }
    public String getEmergencyContact() { return emergencyContact; }
    public int getBedNumber() { return bedNumber; }
    public LocalDate getAdmissionDate() { return admissionDate; }
    public boolean isActive() { return isActive; }
    public boolean isIsolation() { return isolation; }

    // -------------------------------------------------------------------------
    // Setters
    // -------------------------------------------------------------------------
    public void setBedNumber(int bedNumber) { this.bedNumber = bedNumber; }
    public void setActive(boolean active) { this.isActive = active; }
    public void setIsolation(boolean isolation) { this.isolation = isolation; }

    // -------------------------------------------------------------------------
    // Utility
    // -------------------------------------------------------------------------
    @Override
    public String toString() {
        return name + " (ID: " + id + ")";
    }
}
