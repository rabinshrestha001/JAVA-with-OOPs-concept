package models;

/**
 * Issue class — represents a customer-raised issue.
 * Demonstrates ENCAPSULATION — all fields private.
 */
public class Issue {
    private String issueId;
    private String customerId;
    private String customerName;
    private String schedulerId;      // Assigned scheduler (may be empty)
    private String description;
    private String status;           // In Progress / Done / Closed / Cancelled
    private String dateRaised;       // format: YYYY-MM-DD
    private String managerResponse;  // Manager's response text

    public Issue(String issueId, String customerId, String customerName,
                 String schedulerId, String description, String status,
                 String dateRaised, String managerResponse) {
        this.issueId         = issueId;
        this.customerId      = customerId;
        this.customerName    = customerName;
        this.schedulerId     = schedulerId;
        this.description     = description;
        this.status          = status;
        this.dateRaised      = dateRaised;
        this.managerResponse = managerResponse;
    }

    public void updateStatus(String newStatus) {
        this.status = newStatus;
        utils.FileHandler.updateIssueStatus(issueId, newStatus);
    }

    public void assignScheduler(String schedulerId) {
        this.schedulerId = schedulerId;
    }

    public void saveToFile() {
        utils.FileHandler.saveIssue(this);
    }

    /**
     * Converts issue to comma-separated string for .txt storage.
     * Pipe | used inside description to avoid comma conflicts.
     */
    public String toFileString() {
        return issueId + "," + customerId + "," + customerName + ","
             + schedulerId + "," + description.replace(",", ";") + ","
             + status + "," + dateRaised + "," + managerResponse.replace(",", ";");
    }

    // Getters
    public String getIssueId()         { return issueId; }
    public String getCustomerId()      { return customerId; }
    public String getCustomerName()    { return customerName; }
    public String getSchedulerId()     { return schedulerId; }
    public String getDescription()     { return description; }
    public String getStatus()          { return status; }
    public String getDateRaised()      { return dateRaised; }
    public String getManagerResponse() { return managerResponse; }

    // Setters
    public void setIssueId(String issueId)               { this.issueId = issueId; }
    public void setCustomerId(String customerId)         { this.customerId = customerId; }
    public void setCustomerName(String customerName)     { this.customerName = customerName; }
    public void setSchedulerId(String schedulerId)       { this.schedulerId = schedulerId; }
    public void setDescription(String description)       { this.description = description; }
    public void setStatus(String status)                 { this.status = status; }
    public void setDateRaised(String dateRaised)         { this.dateRaised = dateRaised; }
    public void setManagerResponse(String managerResponse) { this.managerResponse = managerResponse; }
}
