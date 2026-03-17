package models;

/**
 * SalesRecord class — represents aggregated sales data.
 * Used by Manager to view weekly/monthly/yearly sales.
 */
public class SalesRecord {
    private String recordId;
    private String period;         // WEEKLY / MONTHLY / YEARLY
    private String periodLabel;    // e.g. "Week 32 2024" / "August 2024" / "2024"
    private int bookingCount;
    private double totalRevenue;

    public SalesRecord(String recordId, String period, String periodLabel,
                       int bookingCount, double totalRevenue) {
        this.recordId     = recordId;
        this.period       = period;
        this.periodLabel  = periodLabel;
        this.bookingCount = bookingCount;
        this.totalRevenue = totalRevenue;
    }

    public void generateReport() {
        System.out.println("Period: " + periodLabel);
        System.out.println("Bookings: " + bookingCount);
        System.out.printf("Revenue: RM %.2f%n", totalRevenue);
    }

    public void loadFromFile() {
        // Handled via FileHandler.loadSalesRecords()
    }

    /**
     * Converts record to comma-separated string for .txt storage.
     */
    public String toFileString() {
        return recordId + "," + period + "," + periodLabel + ","
             + bookingCount + "," + String.format("%.2f", totalRevenue);
    }

    // Getters
    public String getRecordId()      { return recordId; }
    public String getPeriod()        { return period; }
    public String getPeriodLabel()   { return periodLabel; }
    public int    getBookingCount()  { return bookingCount; }
    public double getTotalRevenue()  { return totalRevenue; }

    // Setters
    public void setRecordId(String recordId)       { this.recordId = recordId; }
    public void setPeriod(String period)           { this.period = period; }
    public void setPeriodLabel(String periodLabel) { this.periodLabel = periodLabel; }
    public void setBookingCount(int bookingCount)  { this.bookingCount = bookingCount; }
    public void setTotalRevenue(double revenue)    { this.totalRevenue = revenue; }
}
