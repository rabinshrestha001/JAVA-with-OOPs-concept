package models;

/**
 * Abstract Staff class — extends User (INHERITANCE).
 * Common base for Scheduler, Administrator, and Manager.
 * Demonstrates ABSTRACTION — cannot be instantiated directly.
 */
public abstract class Staff extends User {
    private String staffId;
    private String email;
    private String contactNo;

    public Staff(String userId, String staffId, String name, String email, String contactNo, String password, String role) {
        super(userId, name, password, role);
        this.staffId = staffId;
        this.email = email;
        this.contactNo = contactNo;
    }

    @Override
    public boolean login(String password) {
        return this.getPassword().equals(password);
    }

    // Getters
    public String getStaffId()   { return staffId; }
    public String getEmail()     { return email; }
    public String getContactNo() { return contactNo; }

    // Setters
    public void setStaffId(String staffId)     { this.staffId = staffId; }
    public void setEmail(String email)         { this.email = email; }
    public void setContactNo(String contactNo) { this.contactNo = contactNo; }

    /**
     * Converts staff to comma-separated string for .txt storage.
     */
    public String toFileString() {
        return getUserId() + "," + getName() + "," + email + "," + contactNo + "," + getPassword() + "," + getRole();
    }
}
