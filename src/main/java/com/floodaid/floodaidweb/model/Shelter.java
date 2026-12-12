package com.floodaid.floodaidweb.model;

import java.util.ArrayList;
import java.util.List;

public class Shelter {
    private String name;
    private String address;
    private int capacity;
    private int occupied;
    private String contactPhone;
    private String status;                  // OPEN, FULL, CLOSED, NEEDS_SUPPLIES
    private List<String> facilities = new ArrayList<>();
    private List<String> checkedIn = new ArrayList<>();
    private int specialNeedsCount;

    public Shelter() {}

    public Shelter(String name, String address, int capacity, int occupied, String contactPhone) {
        this.name = name;
        this.address = address;
        this.capacity = capacity;
        this.occupied = occupied;
        this.contactPhone = contactPhone;
        this.status = occupied >= capacity ? "FULL" : "OPEN";
    }

    public int getAvailable() { return capacity - occupied; }

    public boolean checkIn(String personName) {
        if (occupied >= capacity || "CLOSED".equals(status)) return false;
        checkedIn.add(personName);
        occupied++;
        if (occupied >= capacity) status = "FULL";
        return true;
    }

    public boolean checkOut(String personName) {
        boolean removed = checkedIn.remove(personName);
        if (removed) {
            occupied = Math.max(0, occupied - 1);
            if (!"CLOSED".equals(status)) status = "OPEN";
        }
        return removed;
    }

    public void addFacility(String facility) {
        if (facility != null && !facility.trim().isEmpty()) facilities.add(facility.trim());
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getOccupied() { return occupied; }
    public void setOccupied(int occupied) { this.occupied = occupied; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<String> getFacilities() { return facilities; }
    public void setFacilities(List<String> facilities) { this.facilities = facilities; }

    public List<String> getCheckedIn() { return checkedIn; }
    public void setCheckedIn(List<String> checkedIn) { this.checkedIn = checkedIn; }

    public int getSpecialNeedsCount() { return specialNeedsCount; }
    public void setSpecialNeedsCount(int specialNeedsCount) { this.specialNeedsCount = specialNeedsCount; }
}