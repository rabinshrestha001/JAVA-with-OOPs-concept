package models;

/**
 * HallSchedule class — represents hall availability or maintenance schedule.
 * Demonstrates ENCAPSULATION — all fields private.
 */
public class HallSchedule {
    private String scheduleId;
    private String hallId;
    private String startDateTime;  // format: YYYY-MM-DD HH:MM
    private String endDateTime;    // format: YYYY-MM-DD HH:MM
    private String remarks;
    private String scheduleType;   // AVAILABILITY / MAINTENANCE

    public HallSchedule(String scheduleId, String hallId,
                        String startDateTime, String endDateTime,
                        String remarks, String scheduleType) {
        this.scheduleId    = scheduleId;
        this.hallId        = hallId;
        this.startDateTime = startDateTime;
        this.endDateTime   = endDateTime;
        this.remarks       = remarks;
        this.scheduleType  = scheduleType;
    }

    public void setAvailability() {
        this.scheduleType = "AVAILABILITY";
    }

    public void setMaintenance() {
        this.scheduleType = "MAINTENANCE";
    }

    /**
     * Converts schedule to comma-separated string for .txt storage.
     */
    public String toFileString() {
        return scheduleId + "," + hallId + "," + startDateTime + ","
             + endDateTime + "," + remarks.replace(",", ";") + "," + scheduleType;
    }

    // Getters
    public String getScheduleId()    { return scheduleId; }
    public String getHallId()        { return hallId; }
    public String getStartDateTime() { return startDateTime; }
    public String getEndDateTime()   { return endDateTime; }
    public String getRemarks()       { return remarks; }
    public String getScheduleType()  { return scheduleType; }

    // Setters
    public void setScheduleId(String scheduleId)       { this.scheduleId = scheduleId; }
    public void setHallId(String hallId)               { this.hallId = hallId; }
    public void setStartDateTime(String startDateTime) { this.startDateTime = startDateTime; }
    public void setEndDateTime(String endDateTime)     { this.endDateTime = endDateTime; }
    public void setRemarks(String remarks)             { this.remarks = remarks; }
    public void setScheduleType(String scheduleType)   { this.scheduleType = scheduleType; }
}
