package com.floodaid.floodaidweb.controller;

import com.floodaid.floodaidweb.model.RescueRequest;
import com.floodaid.floodaidweb.service.FloodAidService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rescue")
@CrossOrigin
public class RescueController {

    @Autowired private FloodAidService service;

    @PostMapping("/sos")
    public RescueRequest submit(@RequestBody Map<String, Object> b) {
        return service.submitSOS(
                (String) b.get("victimName"),
                (String) b.get("victimPhone"),
                (String) b.get("location"),
                ((Number) b.get("peopleCount")).intValue(),
                (String) b.getOrDefault("vulnerablePeople", "None"),
                (String) b.getOrDefault("details", ""),
                (String) b.getOrDefault("type", "RESCUE"));
    }

    @GetMapping("/pending")
    public List<RescueRequest> pending() { return service.getPending(); }

    @GetMapping("/all")
    public List<RescueRequest> all() { return service.getAllRequests(); }

    @GetMapping("/mine")
    public List<RescueRequest> mine(@RequestParam String name, @RequestParam String phone) {
        return service.getMyRequests(name, phone);
    }

    @GetMapping("/assignments")
    public List<RescueRequest> assignments(@RequestParam String volunteer) {
        return service.getMyAssignments(volunteer);
    }

    @PostMapping("/{id}/accept")
    public RescueRequest accept(@PathVariable int id, @RequestParam String volunteer) {
        return service.acceptRequest(id, volunteer);
    }

    @PostMapping("/{id}/status")
    public RescueRequest status(@PathVariable int id, @RequestBody Map<String, String> b) {
        return service.updateStatus(id, b.get("status"), b.get("volunteer"));
    }

    @PostMapping("/{id}/transport")
    public RescueRequest transport(@PathVariable int id, @RequestParam String transport) {
        return service.assignTransport(id, transport);
    }
}