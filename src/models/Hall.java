package models;

/**
 * Abstract Hall class — demonstrates ABSTRACTION and POLYMORPHISM.
 * getRate() is abstract — each subclass returns a different rate.
 * Cannot be instantiated directly.
 */
public abstract class Hall {
    private String hallId;
    private String hallType;
    private int capacity;
    private boolean isAvailable;

    public Hall(String hallId, String hallType, int capacity, boolean isAvailable) {
        this.hallId = hallId;
        this.hallType = hallType;
        this.capacity = capacity;
        this.isAvailable = isAvailable;
    }

    /**
     * POLYMORPHISM — overridden in each subclass with different rate.
     * Auditorium → 300.0, BanquetHall → 100.0, MeetingRoom → 50.0
     */
    public abstract double getRate();

    public boolean checkAvailability() {
        return isAvailable;
    }

    // Getters
    public String  getHallId()     { return hallId; }
    public String  getHallType()   { return hallType; }
    public int     getCapacity()   { return capacity; }
    public boolean isAvailable()   { return isAvailable; }

    // Setters
    public void setHallId(String hallId)         { this.hallId = hallId; }
    public void setHallType(String hallType)     { this.hallType = hallType; }
    public void setCapacity(int capacity)        { this.capacity = capacity; }
    public void setAvailable(boolean available)  { this.isAvailable = available; }

    /**
     * Converts hall to comma-separated string for .txt storage.
     */
    public String toFileString() {
        return hallId + "," + hallType + "," + capacity + "," + getRate() + "," + isAvailable;
    }
}
