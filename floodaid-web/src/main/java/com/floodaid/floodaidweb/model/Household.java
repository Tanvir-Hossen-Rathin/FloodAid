package com.floodaid.floodaidweb.model;

public class Household {
    private int id;
    private String headName;
    private String phone;
    private String area;
    private int members;

    public Household() {}

    public Household(int id, String headName, String phone, String area, int members) {
        this.id = id;
        this.headName = headName;
        this.phone = phone;
        this.area = area;
        this.members = members;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getHeadName() { return headName; }
    public void setHeadName(String headName) { this.headName = headName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public int getMembers() { return members; }
    public void setMembers(int members) { this.members = members; }
}