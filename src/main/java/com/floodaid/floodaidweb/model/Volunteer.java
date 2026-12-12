package com.floodaid.floodaidweb.model;

public class Volunteer extends User {
    public Volunteer(String username, String password, String name, String phone, String area) {
        super(username, password, name, phone, area);
    }

    @Override
    public String getRole() {
        return "VOLUNTEER";
    }
}