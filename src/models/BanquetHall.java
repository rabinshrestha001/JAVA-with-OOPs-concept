package models;

/**
 * BanquetHall — extends Hall (INHERITANCE + POLYMORPHISM).
 * Overrides getRate() to return RM 100.00/hr.
 * Capacity: 300 persons.
 */
public class BanquetHall extends Hall {

    public BanquetHall(String hallId) {
        super(hallId, "Banquet Hall", 300, true);
    }

    public BanquetHall(String hallId, boolean isAvailable) {
        super(hallId, "Banquet Hall", 300, isAvailable);
    }

    /**
     * POLYMORPHISM — returns RM 100.00 per hour.
     */
    @Override
    public double getRate() {
        return 100.00;
    }
}
