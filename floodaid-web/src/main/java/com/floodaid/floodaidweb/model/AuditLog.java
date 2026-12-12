package com.floodaid.floodaidweb.model;

public class AuditLog {
    private String action;
    private String detail;
    private String dateTime;

    public AuditLog() {}

    public AuditLog(String action, String detail, String dateTime) {
        this.action = action;
        this.detail = detail;
        this.dateTime = dateTime;
    }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }

    public String getDateTime() { return dateTime; }
    public void setDateTime(String dateTime) { this.dateTime = dateTime; }
}