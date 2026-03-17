package models;

/**
 * Administrator class — extends Staff (INHERITANCE).
 * Manages staff accounts, users, and bookings.
 */
public class Administrator extends Staff {
    private String adminId;

    public Administrator(String userId, String staffId, String adminId, String name, String email, String contactNo, String password) {
        super(userId, staffId, name, email, contactNo, password, "ADMINISTRATOR");
        this.adminId = adminId;
    }

    public void addSchedulerStaff()     { /* Handled via StaffManagementFrame */ }
    public void viewSchedulerStaff()    { /* Handled via StaffManagementFrame */ }
    public void editSchedulerStaff()    { /* Handled via StaffManagementFrame */ }
    public void deleteSchedulerStaff()  { /* Handled via StaffManagementFrame */ }
    public void viewAndFilterUsers()    { /* Handled via UserManagementFrame  */ }
    public void blockDeleteUser()       { /* Handled via UserManagementFrame  */ }
    public void viewAllBookings()       { /* Handled via BookingManagementFrame */ }

    // Getter
    public String getAdminId() { return adminId; }
    public void setAdminId(String adminId) { this.adminId = adminId; }
}
