package models;

/**
 * MeetingRoom — extends Hall (INHERITANCE + POLYMORPHISM).
 * Overrides getRate() to return RM 50.00/hr.
 * Capacity: 30 persons.
 */
public class MeetingRoom extends Hall {

    public MeetingRoom(String hallId) {
        super(hallId, "Meeting Room", 30, true);
    }

    public MeetingRoom(String hallId, boolean isAvailable) {
        super(hallId, "Meeting Room", 30, isAvailable);
    }

    /**
     * POLYMORPHISM — returns RM 50.00 per hour.
     */
    @Override
    public double getRate() {
        return 50.00;
    }
}
