package com.floodaid.floodaidweb.service;

import com.floodaid.floodaidweb.model.RescueRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CsvExportService {

    @Autowired
    private FloodAidService floodAidService;

    /**
     * Generates a CSV formatted string containing all rescue requests.
     * Returns a String that can be downloaded as a .csv file by the browser.
     */
    public String exportRequestsToCsv() {
        List<RescueRequest> requests = floodAidService.getAllRequests();

        StringBuilder csv = new StringBuilder();

        // 1. Write the Header Row
        csv.append("Request ID,Victim Name,Phone,Location,People,Priority,Status,Assigned Volunteer,Type\n");

        // 2. Write the Data Rows
        for (RescueRequest r : requests) {
            csv.append(r.getId()).append(",")
                    .append(escapeCsv(r.getVictimName())).append(",")
                    .append(escapeCsv(r.getVictimPhone())).append(",")
                    .append(escapeCsv(r.getLocation())).append(",")
                    .append(r.getPeopleCount()).append(",")
                    .append(r.getPriority()).append(",")
                    .append(r.getStatus()).append(",")
                    .append(escapeCsv(r.getVolunteerName())).append(",")
                    .append(r.getType()).append("\n");
        }

        return csv.toString();
    }

    /**
     * Helper method to prevent commas inside text from breaking the CSV format.
     * If a name is "Karim, Jr.", it wraps it in quotes: "Karim, Jr."
     */
    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}