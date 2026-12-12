package com.floodaid.floodaidweb.controller;

import com.floodaid.floodaidweb.model.User;
import com.floodaid.floodaidweb.model.Volunteer;
import com.floodaid.floodaidweb.service.FloodAidService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {
    @Autowired private FloodAidService service;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        Map<String, Object> out = new HashMap<>();
        String username = body.get("username");
        String password = body.get("password");
        User existing = service.findUser(username);
        if (existing == null || password == null || !existing.checkPassword(password)) {
            out.put("ok", false);
            out.put("error", "Invalid username or password.");
            return out;
        }
        if (existing instanceof Volunteer && !existing.isApproved()) {
            out.put("ok", false);
            out.put("pendingApproval", true);
            out.put("error", "Your volunteer account is registered but is waiting for admin approval. Please try again after an admin approves it.");
            return out;
        }
        User u = service.login(username, password);
        if (u == null) {
            out.put("ok", false);
            out.put("error", "Unable to sign in. Please check your account status.");
            return out;
        }
        out.put("ok", true);
        out.put("username", u.getUsername());
        out.put("name", u.getName());
        out.put("role", u.getRole());
        out.put("area", u.getArea());
        out.put("phone", u.getPhone());
        return out;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> body) {
        Map<String, Object> out = new HashMap<>();
        try {
            String role = body.getOrDefault("role", "VICTIM").trim().toUpperCase();
            service.register(role, body.get("username"), body.get("password"), body.get("name"),
                    body.get("phone"), body.get("area"), body.getOrDefault("specialization", "General"));
            out.put("ok", true);
            out.put("approvalRequired", "VOLUNTEER".equals(role) || "MEDICAL_VOLUNTEER".equals(role));
        } catch (Exception e) {
            out.put("ok", false);
            out.put("error", e.getMessage() == null ? "Registration failed." : e.getMessage());
        }
        return out;
    }
}
