package com.floodaid.floodaidweb.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

public abstract class User {
    private String username;
    private String password;
    private String name;
    private String phone;
    private String area;
    private boolean approved = false;

    public User(String username, String password, String name, String phone, String area) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.phone = phone;
        this.area = area;
    }

    public boolean checkPassword(String enteredPassword) {
        return password.equals(enteredPassword);
    }

    public abstract String getRole();

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    @JsonIgnore
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }
}