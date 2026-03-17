package models;

import utils.FileHandler;
import java.util.List;

/**
 * Customer class — extends User (INHERITANCE).
 * Represents a customer who can book halls.
 */
public class Customer extends User {
    private String email;
    private String contactNo;

    public Customer(String userId, String name, String email, String contactNo, String password) {
        super(userId, name, password, "CUSTOMER");
        this.email = email;
        this.contactNo = contactNo;
    }

    @Override
    public boolean login(String password) {
        return this.getPassword().equals(password);
    }

    public void register() {
        FileHandler.saveCustomer(this);
    }

    public void updateProfile() {
        // Profile update handled via GUI — FileHandler.saveCustomer replaces record
    }

    public void performBooking() {
        // Booking logic handled via BookingFrame GUI
    }

    public boolean cancelBooking(String bookingId) {
        List<Booking> bookings = FileHandler.loadAllBookings();
        for (Booking b : bookings) {
            if (b.getBookingId().equals(bookingId) && b.getCustomerId().equals(this.getUserId())) {
                if (b.checkThreeDayRule()) {
                    b.setStatus("CANCELLED");
                    FileHandler.updateBookingStatus(bookingId, "CANCELLED");
                    return true;
                } else {
                    return false; // Cannot cancel — within 3 days
                }
            }
        }
        return false;
    }

    public void viewReceipt() {
        // Handled via ReceiptFrame
    }

    public void viewAndFilterBookings() {
        // Handled via ViewBookingsFrame
    }

    public void raiseIssue() {
        // Handled via RaiseIssueFrame
    }

    public void saveToFile() {
        FileHandler.saveCustomer(this);
    }

    public void loadFromFile() {
        // Handled via FileHandler.loadAllCustomers()
    }

    // Getters
    public String getEmail()     { return email; }
    public String getContactNo() { return contactNo; }

    // Setters
    public void setEmail(String email)         { this.email = email; }
    public void setContactNo(String contactNo) { this.contactNo = contactNo; }

    /**
     * Converts this customer to a comma-separated string for .txt storage.
     */
    public String toFileString() {
        return getUserId() + "," + getName() + "," + email + "," + contactNo + "," + getPassword() + ",CUSTOMER";
    }
}
