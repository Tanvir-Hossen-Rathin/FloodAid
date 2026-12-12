package com.floodaid.floodaidweb.model;

public class Victim extends User {
    public Victim(String username, String password, String name, String phone, String area) {
        super(username, password, name, phone, area);
    }

    @Override
    public String getRole() {
        return "VICTIM";
    }
}