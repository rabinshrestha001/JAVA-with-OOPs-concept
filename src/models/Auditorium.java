package models;

/**
 * Auditorium — extends Hall (INHERITANCE + POLYMORPHISM).
 * Overrides getRate() to return RM 300.00/hr.
 * Capacity: 1000 persons.
 */
public class Auditorium extends Hall {

    public Auditorium(String hallId) {
        super(hallId, "Auditorium", 1000, true);
    }

    public Auditorium(String hallId, boolean isAvailable) {
        super(hallId, "Auditorium", 1000, isAvailable);
    }

    /**
     * POLYMORPHISM — returns RM 300.00 per hour.
     */
    @Override
    public double getRate() {
        return 300.00;
    }
}
