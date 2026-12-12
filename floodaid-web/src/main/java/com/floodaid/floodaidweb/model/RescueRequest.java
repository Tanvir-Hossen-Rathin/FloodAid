package com.floodaid.floodaidweb.model;

public class RescueRequest {
    private int id;
    private String victimName;
    private String victimPhone;
    private String location;
    private int peopleCount;
    private String vulnerablePeople;
    private String details;
    private String status;
    private String volunteerName;
    private String type;          // RESCUE, MEDICAL, RESCUE+MEDICAL, RELIEF
    private String transport;     // boat/vehicle name, empty if unassigned
    private String createdAt;

    public RescueRequest() {}

    public RescueRequest(int id, String victimName, String victimPhone, String location,
                         int peopleCount, String vulnerablePeople, String details, String type) {
        this.id = id;
        this.victimName = victimName;
        this.victimPhone = victimPhone;
        this.location = location;
        this.peopleCount = peopleCount;
        this.vulnerablePeople = vulnerablePeople;
        this.details = details;
        this.type = type;
        this.status = "PENDING";
        this.volunteerName = "Not assigned";
        this.transport = "";
        this.createdAt = java.time.LocalDateTime.now().toString();
    }

    public int getPriorityScore() {
        int score = 1;
        String v = vulnerablePeople == null ? "" : vulnerablePeople.toLowerCase();
        if (!v.equals("none") && !v.equals("no") && !v.isEmpty()) score += 5;
        if (peopleCount >= 5) score += 2;
        String d = details == null ? "" : details.toLowerCase();
        if (d.contains("medical") || d.contains("injured")) score += 5;
        if (d.contains("water rising") || d.contains("trapped")) score += 3;
        if ("MEDICAL".equals(type) || "RESCUE+MEDICAL".equals(type)) score += 4;
        return score;
    }

    public String getPriority() {
        int s = getPriorityScore();
        if (s >= 12) return "CRITICAL";
        if (s >= 8) return "HIGH";
        if (s >= 5) return "MEDIUM";
        return "NORMAL";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getVictimName() { return victimName; }
    public void setVictimName(String victimName) { this.victimName = victimName; }

    public String getVictimPhone() { return victimPhone; }
    public void setVictimPhone(String victimPhone) { this.victimPhone = victimPhone; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public int getPeopleCount() { return peopleCount; }
    public void setPeopleCount(int peopleCount) { this.peopleCount = peopleCount; }

    public String getVulnerablePeople() { return vulnerablePeople; }
    public void setVulnerablePeople(String vulnerablePeople) { this.vulnerablePeople = vulnerablePeople; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getVolunteerName() { return volunteerName; }
    public void setVolunteerName(String volunteerName) { this.volunteerName = volunteerName; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTransport() { return transport; }
    public void setTransport(String transport) { this.transport = transport; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}