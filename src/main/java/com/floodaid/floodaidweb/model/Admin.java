package com.floodaid.floodaidweb.model;

public class Admin extends User {
    public Admin(String username, String password, String name) {
        super(username, password, name, "N/A", "System");
        setApproved(true);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}