package com.floodaid.floodaidweb.model;

public class Broadcast {
    private String fromAdmin;
    private String area;      // "ALL" or a district/area name
    private String message;
    private String dateTime;

    public Broadcast() {}

    public Broadcast(String fromAdmin, String area, String message, String dateTime) {
        this.fromAdmin = fromAdmin;
        this.area = area;
        this.message = message;
        this.dateTime = dateTime;
    }

    public String getFromAdmin() { return fromAdmin; }
    public void setFromAdmin(String fromAdmin) { this.fromAdmin = fromAdmin; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getDateTime() { return dateTime; }
    public void setDateTime(String dateTime) { this.dateTime = dateTime; }
}