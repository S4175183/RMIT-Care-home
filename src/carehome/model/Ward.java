package carehome.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Ward implements Serializable {
    private String name;
    private List<Room> rooms;

    public Ward(String name) {
        this.name = name;
        this.rooms = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public void addRoom(Room room) {
        if (room != null) {
            rooms.add(room);
        }
    }

    public boolean isFull() {
        for (Room room : rooms) {
            if (!room.isFull()) {
                return false;
            }
        }
        return true;
    }

    public void assignResidentToAvailableBed(Resident resident) throws Exception {
        for (Room room : rooms) {
            for (Bed bed : room.getBeds()) {
                if (!bed.isOccupied()) {
                    bed.assignResident(resident);
                    return;
                }
            }
        }
        throw new Exception("No available beds in " + name);
    }

    @Override
    public String toString() {
        return "Ward: " + name + " (" + rooms.size() + " rooms)";
    }
}
