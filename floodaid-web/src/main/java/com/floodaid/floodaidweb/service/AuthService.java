package com.floodaid.floodaidweb.service;

import com.floodaid.floodaidweb.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private FloodAidService floodAidService;

    /**
     * Attempts to log in a user.
     * Returns the User object if credentials are valid AND the account is approved.
     * Returns null otherwise.
     */
    public User login(String username, String password) {
        if (username == null || password == null) return null;

        for (User u : floodAidService.users) {
            if (u.getUsername().equals(username) && u.checkPassword(password)) {
                // Volunteers (and Medical Volunteers) need admin approval before login
                if (u instanceof Volunteer && !u.isApproved()) {
                    return null;
                }
                floodAidService.log("LOGIN", username);
                return u;
            }
        }
        return null;
    }

    /**
     * Registers a new user.
     * Victims are auto-approved. Volunteers require admin approval.
     * Throws IllegalArgumentException if username is taken.
     */
    public User register(String role, String username, String password,
                         String name, String phone, String area, String specialization) {
        if (findUser(username) != null) {
            throw new IllegalArgumentException("Username is already taken.");
        }

        User newUser;
        switch (role) {
            case "VICTIM":
                newUser = new Victim(username, password, name, phone, area);
                newUser.setApproved(true); // Victims don't need approval
                break;
            case "MEDICAL_VOLUNTEER":
                newUser = new MedicalVolunteer(username, password, name, phone, area,
                        specialization == null ? "General" : specialization);
                break;
            default: // "VOLUNTEER"
                newUser = new Volunteer(username, password, name, phone, area);
                break;
        }

        floodAidService.users.add(newUser);
        floodAidService.log("REGISTER", role + " : " + username);
        floodAidService.saveNow();
        return newUser;
    }

    /**
     * Looks up a user by username (case-insensitive).
     */
    public User findUser(String username) {
        if (username == null) return null;
        for (User u : floodAidService.users) {
            if (u.getUsername().equalsIgnoreCase(username)) return u;
        }
        return null;
    }
}