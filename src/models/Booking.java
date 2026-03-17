package models;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Booking class — represents a hall booking.
 * Demonstrates ENCAPSULATION — all fields private with getters/setters.
 */
public class Booking {
    private String bookingId;
    private String customerId;
    private String hallId;
    private String hallType;
    private String bookingDate;   // format: YYYY-MM-DD
    private String startTime;     // format: HH:MM
    private String endTime;       // format: HH:MM
    private double totalCost;
    private String status;        // CONFIRMED / CANCELLED

    public Booking(String bookingId, String customerId, String hallId, String hallType,
                   String bookingDate, String startTime, String endTime, double totalCost, String status) {
        this.bookingId   = bookingId;
        this.customerId  = customerId;
        this.hallId      = hallId;
        this.hallType    = hallType;
        this.bookingDate = bookingDate;
        this.startTime   = startTime;
        this.endTime     = endTime;
        this.totalCost   = totalCost;
        this.status      = status;
    }

    /**
     * Calculates total cost based on duration and hall rate.
     */
    public double calculateTotal(double ratePerHour) {
        try {
            LocalTime start = LocalTime.parse(startTime, DateTimeFormatter.ofPattern("HH:mm"));
            LocalTime end   = LocalTime.parse(endTime,   DateTimeFormatter.ofPattern("HH:mm"));
            long minutes = ChronoUnit.MINUTES.between(start, end);
            double hours = minutes / 60.0;
            this.totalCost = hours * ratePerHour;
            return totalCost;
        } catch (Exception e) {
            return 0.0;
        }
    }

    /**
     * THREE-DAY RULE: Returns true if cancellation is allowed (>= 3 days before booking).
     * Returns false if booking date is within 3 days (cancellation NOT allowed).
     */
    public boolean checkThreeDayRule() {
        try {
            LocalDate today       = LocalDate.now();
            LocalDate bookDate    = LocalDate.parse(bookingDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            long daysDifference   = ChronoUnit.DAYS.between(today, bookDate);
            return daysDifference >= 3;
        } catch (Exception e) {
            return false;
        }
    }

    public void saveToFile() {
        utils.FileHandler.saveBooking(this);
    }

    /**
     * Converts booking to comma-separated string for .txt storage.
     */
    public String toFileString() {
        return bookingId + "," + customerId + "," + hallId + "," + hallType + ","
             + bookingDate + "," + startTime + "," + endTime + ","
             + String.format("%.2f", totalCost) + "," + status;
    }

    // Getters
    public String getBookingId()   { return bookingId; }
    public String getCustomerId()  { return customerId; }
    public String getHallId()      { return hallId; }
    public String getHallType()    { return hallType; }
    public String getBookingDate() { return bookingDate; }
    public String getStartTime()   { return startTime; }
    public String getEndTime()     { return endTime; }
    public double getTotalCost()   { return totalCost; }
    public String getStatus()      { return status; }

    // Setters
    public void setBookingId(String bookingId)     { this.bookingId = bookingId; }
    public void setCustomerId(String customerId)   { this.customerId = customerId; }
    public void setHallId(String hallId)           { this.hallId = hallId; }
    public void setHallType(String hallType)       { this.hallType = hallType; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }
    public void setStartTime(String startTime)     { this.startTime = startTime; }
    public void setEndTime(String endTime)         { this.endTime = endTime; }
    public void setTotalCost(double totalCost)     { this.totalCost = totalCost; }
    public void setStatus(String status)           { this.status = status; }
}
