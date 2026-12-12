package com.floodaid.floodaidweb.controller;

import com.floodaid.floodaidweb.model.MissingPerson;
import com.floodaid.floodaidweb.service.FloodAidService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/missing")
@CrossOrigin
public class MissingPersonController {

    @Autowired
    private FloodAidService service;

    // 1. Get all missing person reports
    @GetMapping
    public List<MissingPerson> all() {
        return service.getMissingPersons();
    }

    // 2. Search missing persons by name or area
    @GetMapping("/search")
    public List<MissingPerson> search(@RequestParam(required = false) String q) {
        return service.searchMissing(q);
    }

    // 3. Report a new missing person
    @PostMapping
    public MissingPerson report(@RequestBody Map<String, String> body) {
        return service.reportMissing(
                body.get("name"),
                body.get("description"),
                body.get("lastSeen"),
                body.get("reporterContact"),
                body.getOrDefault("reportedBy", "public")
        );
    }

    // 4. Mark a missing person as FOUND
    @PostMapping("/{id}/found")
    public MissingPerson markFound(@PathVariable int id) {
        return service.markMissingFound(id);
    }
}