package com.floodaid.floodaidweb.model;

public class MissingPerson {
    private int id;
    private String name;
    private String description;
    private String lastSeen;
    private String reporterContact;
    private String reportedBy;
    private boolean found;
    private String reportedAt;

    public MissingPerson() {}

    public MissingPerson(int id, String name, String description, String lastSeen,
                         String reporterContact, String reportedBy) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.lastSeen = lastSeen;
        this.reporterContact = reporterContact;
        this.reportedBy = reportedBy;
        this.found = false;
        this.reportedAt = java.time.LocalDateTime.now().toString();
    }

    public void markFound() { this.found = true; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLastSeen() { return lastSeen; }
    public void setLastSeen(String lastSeen) { this.lastSeen = lastSeen; }

    public String getReporterContact() { return reporterContact; }
    public void setReporterContact(String reporterContact) { this.reporterContact = reporterContact; }

    public String getReportedBy() { return reportedBy; }
    public void setReportedBy(String reportedBy) { this.reportedBy = reportedBy; }

    public boolean isFound() { return found; }
    public void setFound(boolean found) { this.found = found; }

    public String getReportedAt() { return reportedAt; }
    public void setReportedAt(String reportedAt) { this.reportedAt = reportedAt; }
}