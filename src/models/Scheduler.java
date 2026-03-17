package models;

/**
 * Scheduler class — extends Staff (INHERITANCE).
 * Responsible for managing halls and schedules.
 */
public class Scheduler extends Staff {

    public Scheduler(String userId, String staffId, String name, String email, String contactNo, String password) {
        super(userId, staffId, name, email, contactNo, password, "SCHEDULER");
    }

    public void addHall()              { /* Handled via HallManagementFrame */ }
    public void editHall()             { /* Handled via HallManagementFrame */ }
    public void viewHall()             { /* Handled via HallManagementFrame */ }
    public void deleteHall()           { /* Handled via HallManagementFrame */ }
    public void setAvailabilitySchedule() { /* Handled via AvailabilityFrame */ }
    public void setMaintenanceSchedule()  { /* Handled via MaintenanceFrame  */ }
}
