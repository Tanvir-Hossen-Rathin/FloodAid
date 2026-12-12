package com.floodaid.floodaidweb.service;

import com.floodaid.floodaidweb.model.*;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.*;

/**
 * Simple tab-separated file persistence.
 * Every record starts with a type tag: USER, REQ, SHELTER, ITEM, MISSING, HH, DIST, BC, LOG
 * Fields separated by \t, newlines escaped as \\n
 */
@Service
public class PersistenceService {

    private static final String FILE = "floodaid_data.txt";

    public boolean dataFileExists() {
        return new File(FILE).exists();
    }

    public void save(Map<String, Object> state) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE))) {
            pw.println("#FLOODAID_V2");

            @SuppressWarnings("unchecked")
            List<User> users = (List<User>) state.get("users");
            for (User u : users) {
                String cls = u.getClass().getSimpleName();
                String extra = "";
                if (u instanceof MedicalVolunteer)
                    extra = ((MedicalVolunteer) u).getSpecialization();
                pw.println("USER\t" + cls + "\t" + esc(u.getUsername()) + "\t" + esc(u.getPassword())
                        + "\t" + esc(u.getName()) + "\t" + esc(u.getPhone()) + "\t" + esc(u.getArea())
                        + "\t" + u.isApproved() + "\t" + esc(extra));
            }

            @SuppressWarnings("unchecked")
            List<RescueRequest> reqs = (List<RescueRequest>) state.get("requests");
            for (RescueRequest r : reqs) {
                pw.println("REQ\t" + r.getId() + "\t" + esc(r.getVictimName()) + "\t" + esc(r.getVictimPhone())
                        + "\t" + esc(r.getLocation()) + "\t" + r.getPeopleCount() + "\t"
                        + esc(r.getVulnerablePeople()) + "\t" + esc(r.getDetails()) + "\t"
                        + esc(r.getStatus()) + "\t" + esc(r.getVolunteerName()) + "\t"
                        + esc(r.getType()) + "\t" + esc(r.getTransport()) + "\t" + esc(r.getCreatedAt()));
            }

            @SuppressWarnings("unchecked")
            List<Shelter> shelters = (List<Shelter>) state.get("shelters");
            for (Shelter s : shelters) {
                pw.println("SHELTER\t" + esc(s.getName()) + "\t" + esc(s.getAddress()) + "\t"
                        + s.getCapacity() + "\t" + s.getOccupied() + "\t" + esc(s.getContactPhone())
                        + "\t" + esc(s.getStatus()) + "\t" + esc(String.join(",", s.getFacilities()))
                        + "\t" + esc(String.join(",", s.getCheckedIn())) + "\t" + s.getSpecialNeedsCount());
            }

            @SuppressWarnings("unchecked")
            List<ReliefItem> items = (List<ReliefItem>) state.get("items");
            for (ReliefItem i : items) {
                pw.println("ITEM\t" + esc(i.getName()) + "\t" + i.getQuantity() + "\t" + esc(i.getUnit()));
            }

            @SuppressWarnings("unchecked")
            List<MissingPerson> miss = (List<MissingPerson>) state.get("missing");
            for (MissingPerson m : miss) {
                pw.println("MISSING\t" + m.getId() + "\t" + esc(m.getName()) + "\t" + esc(m.getDescription())
                        + "\t" + esc(m.getLastSeen()) + "\t" + esc(m.getReporterContact()) + "\t"
                        + esc(m.getReportedBy()) + "\t" + m.isFound() + "\t" + esc(m.getReportedAt()));
            }

            @SuppressWarnings("unchecked")
            List<Household> hhs = (List<Household>) state.get("households");
            for (Household h : hhs) {
                pw.println("HH\t" + h.getId() + "\t" + esc(h.getHeadName()) + "\t" + esc(h.getPhone())
                        + "\t" + esc(h.getArea()) + "\t" + h.getMembers());
            }

            @SuppressWarnings("unchecked")
            List<Distribution> dists = (List<Distribution>) state.get("distributions");
            for (Distribution d : dists) {
                pw.println("DIST\t" + d.getHouseholdId() + "\t" + esc(d.getHouseholdName()) + "\t"
                        + esc(d.getItemName()) + "\t" + d.getQuantity() + "\t"
                        + esc(d.getVolunteerName()) + "\t" + esc(d.getDateTime()));
            }

            @SuppressWarnings("unchecked")
            List<Broadcast> bcs = (List<Broadcast>) state.get("broadcasts");
            for (Broadcast b : bcs) {
                pw.println("BC\t" + esc(b.getFromAdmin()) + "\t" + esc(b.getArea()) + "\t"
                        + esc(b.getMessage()) + "\t" + esc(b.getDateTime()));
            }

            @SuppressWarnings("unchecked")
            List<AuditLog> logs = (List<AuditLog>) state.get("auditLogs");
            for (AuditLog a : logs) {
                pw.println("LOG\t" + esc(a.getAction()) + "\t" + esc(a.getDetail()) + "\t" + esc(a.getDateTime()));
            }

            pw.println("NEXT\t" + state.get("nextRequestId") + "\t" + state.get("nextMissingId")
                    + "\t" + state.get("nextHouseholdId"));
        } catch (IOException e) {
            System.err.println("Save failed: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void load(Map<String, Object> state) {
        File f = new File(FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split("\t", -1);
                switch (p[0]) {
                    case "USER" -> {
                        String cls = p[1], un = unesc(p[2]), pw = unesc(p[3]), nm = unesc(p[4]);
                        String ph = unesc(p[5]), ar = unesc(p[6]);
                        boolean approved = Boolean.parseBoolean(p[7]);
                        String extra = p.length > 8 ? unesc(p[8]) : "";
                        User u;
                        if (cls.equals("Admin")) u = new Admin(un, pw, nm);
                        else if (cls.equals("MedicalVolunteer")) u = new MedicalVolunteer(un, pw, nm, ph, ar, extra);
                        else if (cls.equals("Volunteer")) u = new Volunteer(un, pw, nm, ph, ar);
                        else u = new Victim(un, pw, nm, ph, ar);
                        u.setApproved(approved);
                        ((List<User>) state.get("users")).add(u);
                    }
                    case "REQ" -> {
                        RescueRequest r = new RescueRequest();
                        r.setId(Integer.parseInt(p[1]));
                        r.setVictimName(unesc(p[2]));
                        r.setVictimPhone(unesc(p[3]));
                        r.setLocation(unesc(p[4]));
                        r.setPeopleCount(Integer.parseInt(p[5]));
                        r.setVulnerablePeople(unesc(p[6]));
                        r.setDetails(unesc(p[7]));
                        r.setStatus(unesc(p[8]));
                        r.setVolunteerName(unesc(p[9]));
                        r.setType(unesc(p[10]));
                        r.setTransport(unesc(p[11]));
                        r.setCreatedAt(unesc(p[12]));
                        ((List<RescueRequest>) state.get("requests")).add(r);
                    }
                    case "SHELTER" -> {
                        Shelter s = new Shelter(unesc(p[1]), unesc(p[2]),
                                Integer.parseInt(p[3]), Integer.parseInt(p[4]), unesc(p[5]));
                        s.setStatus(unesc(p[6]));
                        if (!p[7].isEmpty())
                            for (String fac : unesc(p[7]).split(",")) s.addFacility(fac);
                        if (!p[8].isEmpty())
                            for (String ci : unesc(p[8]).split(",")) s.getCheckedIn().add(ci);
                        s.setSpecialNeedsCount(Integer.parseInt(p[9]));
                        ((List<Shelter>) state.get("shelters")).add(s);
                    }
                    case "ITEM" -> ((List<ReliefItem>) state.get("items"))
                            .add(new ReliefItem(unesc(p[1]), Integer.parseInt(p[2]), unesc(p[3])));
                    case "MISSING" -> {
                        MissingPerson m = new MissingPerson(Integer.parseInt(p[1]), unesc(p[2]),
                                unesc(p[3]), unesc(p[4]), unesc(p[5]), unesc(p[6]));
                        m.setFound(Boolean.parseBoolean(p[7]));
                        m.setReportedAt(unesc(p[8]));
                        ((List<MissingPerson>) state.get("missing")).add(m);
                    }
                    case "HH" -> ((List<Household>) state.get("households"))
                            .add(new Household(Integer.parseInt(p[1]), unesc(p[2]), unesc(p[3]),
                                    unesc(p[4]), Integer.parseInt(p[5])));
                    case "DIST" -> ((List<Distribution>) state.get("distributions"))
                            .add(new Distribution(Integer.parseInt(p[1]), unesc(p[2]), unesc(p[3]),
                                    Integer.parseInt(p[4]), unesc(p[5]), unesc(p[6])));
                    case "BC" -> ((List<Broadcast>) state.get("broadcasts"))
                            .add(new Broadcast(unesc(p[1]), unesc(p[2]), unesc(p[3]), unesc(p[4])));
                    case "LOG" -> ((List<AuditLog>) state.get("auditLogs"))
                            .add(new AuditLog(unesc(p[1]), unesc(p[2]), unesc(p[3])));
                    case "NEXT" -> {
                        state.put("nextRequestId", Integer.parseInt(p[1]));
                        state.put("nextMissingId", Integer.parseInt(p[2]));
                        state.put("nextHouseholdId", Integer.parseInt(p[3]));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Load failed: " + e.getMessage());
        }
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\t", " ")
                .replace("\n", "\\n").replace("\r", "");
    }

    private static String unesc(String s) {
        return s == null ? "" : s.replace("\\n", "\n");
    }
}