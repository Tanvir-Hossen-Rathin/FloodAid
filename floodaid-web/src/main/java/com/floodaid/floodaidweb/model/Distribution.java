package com.floodaid.floodaidweb.model;

public class Distribution {
    private int householdId;
    private String householdName;
    private String itemName;
    private int quantity;
    private String volunteerName;
    private String dateTime;

    public Distribution() {}

    public Distribution(int householdId, String householdName, String itemName,
                        int quantity, String volunteerName, String dateTime) {
        this.householdId = householdId;
        this.householdName = householdName;
        this.itemName = itemName;
        this.quantity = quantity;
        this.volunteerName = volunteerName;
        this.dateTime = dateTime;
    }

    public int getHouseholdId() { return householdId; }
    public void setHouseholdId(int householdId) { this.householdId = householdId; }

    public String getHouseholdName() { return householdName; }
    public void setHouseholdName(String householdName) { this.householdName = householdName; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getVolunteerName() { return volunteerName; }
    public void setVolunteerName(String volunteerName) { this.volunteerName = volunteerName; }

    public String getDateTime() { return dateTime; }
    public void setDateTime(String dateTime) { this.dateTime = dateTime; }
}