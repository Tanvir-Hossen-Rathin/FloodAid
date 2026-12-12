package com.floodaid.floodaidweb.controller;

import com.floodaid.floodaidweb.model.AuditLog;
import com.floodaid.floodaidweb.model.User;
import com.floodaid.floodaidweb.service.CsvExportService;
import com.floodaid.floodaidweb.service.FloodAidService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminController {

    @Autowired
    private FloodAidService service;

    @Autowired
    private CsvExportService csvExportService;

    // 1. Get System Summary (Counts of users, requests, etc.)
    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return service.summary();
    }

    // 2. Get All Users
    @GetMapping("/users")
    public List<User> users() {
        return service.getUsers();
    }

    // 3. Get Volunteers waiting for approval
    @GetMapping("/pending-volunteers")
    public List<User> pendingVolunteers() {
        return service.getPendingVolunteers();
    }

    // 4. Approve a Volunteer
    @PostMapping("/approve-volunteer")
    public User approve(@RequestParam String username) {
        return service.approveVolunteer(username);
    }

    // 5. View Audit Logs (history of actions)
    @GetMapping("/audit")
    public List<AuditLog> audit() {
        return service.getAuditLogs();
    }

    // 6. Download CSV Report
    @GetMapping("/export-csv")
    public ResponseEntity<String> exportCsv() {
        String csvData = csvExportService.exportRequestsToCsv();

        return ResponseEntity.ok()
                .header("Content-Type", "text/csv")
                .header("Content-Disposition", "attachment; filename=\"floodaid_requests.csv\"")
                .body(csvData);
    }
}