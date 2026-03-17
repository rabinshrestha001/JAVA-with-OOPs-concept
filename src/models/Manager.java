package models;

/**
 * Manager class — extends Staff (INHERITANCE).
 * Views sales reports and manages customer issues.
 */
public class Manager extends Staff {
    private String managerId;

    public Manager(String userId, String staffId, String managerId, String name, String email, String contactNo, String password) {
        super(userId, staffId, name, email, contactNo, password, "MANAGER");
        this.managerId = managerId;
    }

    public void viewWeeklySales()    { /* Handled via SalesDashboardFrame */ }
    public void viewMonthlySales()   { /* Handled via SalesDashboardFrame */ }
    public void viewYearlySales()    { /* Handled via SalesDashboardFrame */ }
    public void viewCustomerIssues() { /* Handled via IssueManagementFrame */ }
    public void respondToIssues()    { /* Handled via IssueManagementFrame */ }
    public void assignScheduler()    { /* Handled via IssueManagementFrame */ }
    public void changeIssuesStatus() { /* Handled via IssueManagementFrame */ }

    public void saveToFile()         { /* Handled via FileHandler */ }

    // Getter / Setter
    public String getManagerId()               { return managerId; }
    public void setManagerId(String managerId) { this.managerId = managerId; }
}
