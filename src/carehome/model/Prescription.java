package carehome.model;

import java.time.LocalDateTime;

public class Prescription {
    private int id;
    private int residentId;
    private int doctorId;
    private String medicationName;
    private String dosage;
    private String frequency;
    private LocalDateTime dateCreated;
    private String instructions;

    public Prescription(int id, int residentId, int doctorId, String medicationName,
                        String dosage, String frequency, String instructions) {
        this.id = id;
        this.residentId = residentId;
        this.doctorId = doctorId;
        this.medicationName = medicationName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.instructions = instructions;
        this.dateCreated = LocalDateTime.now();
    }

    public int getId() { return id; }
    public int getResidentId() { return residentId; }
    public int getDoctorId() { return doctorId; }
    public String getMedicationName() { return medicationName; }
    public String getDosage() { return dosage; }
    public String getFrequency() { return frequency; }
    public LocalDateTime getDateCreated() { return dateCreated; }
    public String getInstructions() { return instructions; }
}