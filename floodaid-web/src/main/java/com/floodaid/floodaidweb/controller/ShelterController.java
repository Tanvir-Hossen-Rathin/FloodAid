package com.floodaid.floodaidweb.controller;

import com.floodaid.floodaidweb.model.Shelter;
import com.floodaid.floodaidweb.service.FloodAidService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shelter")
@CrossOrigin
public class ShelterController {

    @Autowired
    private FloodAidService service;

    @GetMapping
    public List<Shelter> list() {
        return service.getShelters();
    }

    @PostMapping
    public Shelter add(@RequestBody Map<String, Object> b) {
        return service.addShelter(
                (String) b.get("name"),
                (String) b.get("address"),
                ((Number) b.get("capacity")).intValue(),
                ((Number) b.get("occupied")).intValue(),
                (String) b.get("contactPhone"),
                (String) b.getOrDefault("facilities", "")
        );
    }

    @PostMapping("/{index}/occupied")
    public Shelter updateOccupied(@PathVariable int index, @RequestBody Map<String, Object> b) {
        return service.updateShelterOccupied(index, ((Number) b.get("occupied")).intValue());
    }

    @PostMapping("/{index}/checkin")
    public Shelter checkIn(@PathVariable int index, @RequestBody Map<String, String> b) {
        return service.shelterCheckIn(index, b.get("person"));
    }

    @PostMapping("/{index}/checkout")
    public Shelter checkOut(@PathVariable int index, @RequestBody Map<String, String> b) {
        return service.shelterCheckOut(index, b.get("person"));
    }
}