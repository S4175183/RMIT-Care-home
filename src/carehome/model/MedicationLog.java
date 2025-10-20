package carehome.model;

import java.time.LocalDateTime;

public class MedicationLog {
    private int id;
    private int prescriptionId;
    private int nurseId;
    private int residentId;
    private LocalDateTime administeredTime;
    private String notes;

    public MedicationLog(int id, int prescriptionId, int nurseId, int residentId, String notes) {
        this.id = id;
        this.prescriptionId = prescriptionId;
        this.nurseId = nurseId;
        this.residentId = residentId;
        this.administeredTime = LocalDateTime.now();
        this.notes = notes;
    }

    public int getId() { return id; }
    public int getPrescriptionId() { return prescriptionId; }
    public int getNurseId() { return nurseId; }
    public int getResidentId() { return residentId; }
    public LocalDateTime getAdministeredTime() { return administeredTime; }
    public String getNotes() { return notes; }
}
