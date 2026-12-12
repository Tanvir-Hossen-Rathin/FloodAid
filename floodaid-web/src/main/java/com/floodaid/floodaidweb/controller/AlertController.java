package com.floodaid.floodaidweb.controller;

import com.floodaid.floodaidweb.model.Broadcast;
import com.floodaid.floodaidweb.service.FloodAidService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alert")
@CrossOrigin
public class AlertController {

    @Autowired
    private FloodAidService service;

    // 1. Get all broadcasts (for the public home page)
    @GetMapping("/public")
    public List<Broadcast> all() {
        return service.getBroadcasts();
    }

    // 2. Get broadcasts for a specific area (e.g., "Sylhet")
    @GetMapping("/for")
    public List<Broadcast> forArea(@RequestParam String area) {
        return service.alertsFor(area);
    }

    // 3. Send a new broadcast (Admin only)
    @PostMapping("/broadcast")
    public Broadcast send(@RequestBody Map<String, String> body) {
        return service.broadcast(
                body.getOrDefault("fromAdmin", "admin"),
                body.getOrDefault("area", "ALL"),
                body.get("message")
        );
    }
}