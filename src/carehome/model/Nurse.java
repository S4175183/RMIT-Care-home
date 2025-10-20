package carehome.model;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.util.*;

public class Nurse extends Staff implements Serializable {
    private Map<DayOfWeek, List<String>> shifts;

    // Primary constructor
    public Nurse(String id, String name, String contact) {
        super(id.hashCode(), name, contact, "Nurse"); // Convert string ID to int
        this.shifts = new EnumMap<>(DayOfWeek.class);
    }

    // Overloaded constructor for 2-argument version
    public Nurse(String id, String name) {
        this(id, name, "N/A");
    }

    public void addShift(DayOfWeek day, String shiftTime) {
        shifts.computeIfAbsent(day, k -> new ArrayList<>()).add(shiftTime);
    }

    public List<String> getShifts(DayOfWeek day) {
        return shifts.getOrDefault(day, Collections.emptyList());
    }

    public Map<DayOfWeek, List<String>> getShifts() {
        return shifts;
    }

    public int getTotalDailyHours(DayOfWeek day) {
        return getShifts(day).size() * 8;
    }

    @Override
    public String toString() {
        return getName() + " (" + getRole() + ")";
    }
}
