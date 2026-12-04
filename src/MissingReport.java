import java.time.LocalDate;

public class MissingReport {
    private final int reportId;
    private final String reporterName;
    private final String description;
    private final LocalDate approximateDate;
    private final String location;
    private final String identifyingDetails;

    public MissingReport(int reportId, String reporterName, String description,
                         LocalDate approximateDate, String location, String identifyingDetails) {
        this.reportId = reportId;
        this.reporterName = reporterName;
        this.description = description;
        this.approximateDate = approximateDate;
        this.location = location;
        this.identifyingDetails = identifyingDetails;
    }

    public int getReportId() { return reportId; }
    public String getReporterName() { return reporterName; }
    public String getDescription() { return description; }
    public LocalDate getApproximateDate() { return approximateDate; }
    public String getLocation() { return location; }
    public String getIdentifyingDetails() { return identifyingDetails; }

    public void display() {
        System.out.println("Report ID: " + reportId + " | Name: " + reporterName
                + " | Description: " + description + " | Approx. date: " + approximateDate
                + " | Location: " + location + " | Details: " + identifyingDetails);
    }
}
