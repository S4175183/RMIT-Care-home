package carehome.model;

import java.io.Serializable;

public class Bed implements Serializable {
    private int bedNumber;
    private Resident occupant;

    public Bed(int bedNumber) {
        this.bedNumber = bedNumber;
        this.occupant = null;
    }

    // -------------------------------------------------------------------------
    // Status
    // -------------------------------------------------------------------------
    public boolean isOccupied() {
        return occupant != null;
    }

    // -------------------------------------------------------------------------
    // Assign and Vacate
    // -------------------------------------------------------------------------
    public void assignResident(Resident resident) throws Exception {
        if (isOccupied()) {
            throw new Exception("Bed already occupied.");
        }
        this.occupant = resident;
        resident.assignBed(this); // link back to resident
    }

    public void vacate() {
        if (occupant != null) {
            occupant.assignBed(null);
            occupant = null;
        }
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------
    public int getBedNumber() {
        return bedNumber;
    }

    public Resident getOccupant() {
        return occupant;
    }

    @Override
    public String toString() {
        return "Bed " + bedNumber + (isOccupied() ? " - Occupied by " + occupant.getName() : " - Empty");
    }
}
