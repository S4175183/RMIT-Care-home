package carehome.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Room implements Serializable {
    private int roomNumber;
    private List<Bed> beds;

    public Room(int roomNumber, int bedCount) {
        this.roomNumber = roomNumber;
        this.beds = new ArrayList<>();
        for (int i = 1; i <= bedCount; i++) {
            beds.add(new Bed(i));
        }
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public List<Bed> getBeds() {
        return beds;
    }

    public boolean isFull() {
        for (Bed bed : beds) {
            if (!bed.isOccupied()) {
                return false;
            }
        }
        return true;
    }

    public void assignResidentToBed(Resident resident) throws Exception {
        for (Bed bed : beds) {
            if (!bed.isOccupied()) {
                bed.assignResident(resident);
                return;
            }
        }
        throw new Exception("No vacant beds available in room " + roomNumber);
    }

    @Override
    public String toString() {
        return "Room " + roomNumber + " (" + beds.size() + " beds)";
    }
}
