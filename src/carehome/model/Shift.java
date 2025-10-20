package carehome.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Shift {
    private int id;
    private int nurseId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;

    public Shift(int id, int nurseId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        this.id = id;
        this.nurseId = nurseId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public int getId() { return id; }
    public int getNurseId() { return nurseId; }
    public LocalDate getDate() { return date; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }

    public long getHours() {
        return java.time.Duration.between(startTime, endTime).toHours();
    }
}