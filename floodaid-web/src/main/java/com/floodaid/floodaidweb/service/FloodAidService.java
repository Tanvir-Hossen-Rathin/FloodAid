package com.floodaid.floodaidweb.service;

import com.floodaid.floodaidweb.model.*;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class FloodAidService {

    public final List<User> users = new ArrayList<>();
    public final List<RescueRequest> requests = new ArrayList<>();
    public final List<Shelter> shelters = new ArrayList<>();
    public final List<ReliefItem> reliefItems = new ArrayList<>();
    public final List<MissingPerson> missingPersons = new ArrayList<>();
    public final List<Household> households = new ArrayList<>();
    public final List<Distribution> distributions = new ArrayList<>();
    public final List<Broadcast> broadcasts = new ArrayList<>();
    public final List<AuditLog> auditLogs = new ArrayList<>();

    public int nextRequestId = 1001;
    public int nextMissingId = 5001;
    public int nextHouseholdId = 1;

    @Autowired
    private PersistenceService persistence;

    @PostConstruct
    public void init() {
        Map<String, Object> state = stateMap();
        if (persistence.dataFileExists()) {
            persistence.load(state);
            nextRequestId = (int) state.get("nextRequestId");
            nextMissingId = (int) state.get("nextMissingId");
            nextHouseholdId = (int) state.get("nextHouseholdId");
        }
        if (users.isEmpty()) loadSampleData();
        auditLogs.add(new AuditLog("START", "App started at " + now(), now()));
    }

    public void saveNow() {
        persistence.save(stateMap());
    }

    private Map<String, Object> stateMap() {
        Map<String, Object> m = new HashMap<>();
        m.put("users", users);
        m.put("requests", requests);
        m.put("shelters", shelters);
        m.put("items", reliefItems);
        m.put("missing", missingPersons);
        m.put("households", households);
        m.put("distributions", distributions);
        m.put("broadcasts", broadcasts);
        m.put("auditLogs", auditLogs);
        m.put("nextRequestId", nextRequestId);
        m.put("nextMissingId", nextMissingId);
        m.put("nextHouseholdId", nextHouseholdId);
        return m;
    }

    private void loadSampleData() {
        users.add(new Admin("admin", "admin123", "System Administrator"));
        Volunteer v = new Volunteer("volunteer", "1234", "Rahim", "01700000001", "Sylhet");
        v.setApproved(true);
        users.add(v);
        Volunteer mv = new MedicalVolunteer("doctor", "1234", "Dr. Nusrat", "01700000009", "Sylhet", "General");
        mv.setApproved(true);
        users.add(mv);
        users.add(new Victim("victim", "1234", "Karim", "01700000002", "Sylhet"));

        Shelter s1 = new Shelter("Sylhet Govt. High School", "Zindabazar, Sylhet", 200, 85, "01711111111");
        s1.addFacility("water"); s1.addFacility("electricity"); s1.addFacility("medical");
        shelters.add(s1);
        shelters.add(new Shelter("Community Flood Shelter", "Beanibazar, Sylhet", 120, 120, "01722222222"));

        reliefItems.add(new ReliefItem("Drinking Water", 300, "litres"));
        reliefItems.add(new ReliefItem("Dry Food Pack", 75, "packs"));
        reliefItems.add(new ReliefItem("First Aid Kit", 25, "kits"));
        reliefItems.add(new ReliefItem("Oral Rehydration Salts", 200, "sachets"));

        households.add(new Household(nextHouseholdId++, "Karim", "01700000002", "Zindabazar, Sylhet", 5));
        broadcasts.add(new Broadcast("admin", "ALL", "Water rising in Sylhet. Move to nearest shelter.", now()));
    }

    // ---------- Auth ----------
    public User login(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username) && u.checkPassword(password)) {
                if (u instanceof Volunteer && !u.isApproved()) return null;
                log("LOGIN", username);
                return u;
            }
        }
        return null;
    }

    public User register(String role, String username, String password, String name,
                         String phone, String area, String specialization) {
        if (username == null || username.trim().length() < 3) throw new IllegalArgumentException("Username must be at least 3 characters.");
        if (password == null || password.length() < 4) throw new IllegalArgumentException("Password must be at least 4 characters.");
        if (name == null || name.isBlank() || phone == null || phone.isBlank() || area == null || area.isBlank())
            throw new IllegalArgumentException("Please complete all required fields.");
        username = username.trim();
        role = role == null ? "VICTIM" : role.trim().toUpperCase(Locale.ROOT);
        if (findUser(username) != null) throw new IllegalArgumentException("Username is already taken.");
        User u;
        switch (role) {
            case "VICTIM" -> u = new Victim(username, password, name.trim(), phone.trim(), area.trim());
            case "MEDICAL_VOLUNTEER" -> u = new MedicalVolunteer(username, password, name.trim(), phone.trim(), area.trim(),
                    specialization == null || specialization.isBlank() ? "General" : specialization.trim());
            case "VOLUNTEER" -> u = new Volunteer(username, password, name.trim(), phone.trim(), area.trim());
            default -> throw new IllegalArgumentException("Please select a valid account role.");
        }
        users.add(u);
        log("REGISTER", role + " " + username);
        saveNow();
        return u;
    }

    public User findUser(String username) {
        for (User u : users) if (u.getUsername().equalsIgnoreCase(username.trim())) return u;
        return null;
    }

    // ---------- SOS ----------
    public RescueRequest submitSOS(String victimName, String victimPhone, String location,
                                   int people, String vulnerable, String details, String type) {
        RescueRequest r = new RescueRequest(nextRequestId++, victimName, victimPhone,
                location, people, vulnerable, details,
                type == null ? "RESCUE" : type);
        requests.add(r);
        log("SOS", r.getId() + " " + location);
        saveNow();
        return r;
    }

    public List<RescueRequest> getPending() {
        List<RescueRequest> out = new ArrayList<>();
        for (RescueRequest r : requests) if ("PENDING".equals(r.getStatus())) out.add(r);
        out.sort((a, b) -> b.getPriorityScore() - a.getPriorityScore());
        return out;
    }

    public List<RescueRequest> getAllRequests() { return new ArrayList<>(requests); }

    public List<RescueRequest> getMyRequests(String victimName, String victimPhone) {
        List<RescueRequest> out = new ArrayList<>();
        for (RescueRequest r : requests)
            if (r.getVictimName().equalsIgnoreCase(victimName) && r.getVictimPhone().equals(victimPhone))
                out.add(r);
        return out;
    }

    public RescueRequest findRequest(int id) {
        for (RescueRequest r : requests) if (r.getId() == id) return r;
        return null;
    }

    public RescueRequest acceptRequest(int id, String volunteerName) {
        RescueRequest r = findRequest(id);
        if (r == null || !"PENDING".equals(r.getStatus()))
            throw new IllegalArgumentException("Not available");
        r.setVolunteerName(volunteerName);
        r.setStatus("ACCEPTED");
        log("ACCEPT", volunteerName + " -> " + id);
        saveNow();
        return r;
    }

    public RescueRequest updateStatus(int id, String status, String byVolunteer) {
        RescueRequest r = findRequest(id);
        if (r == null) throw new IllegalArgumentException("Not found");
        if (byVolunteer != null && !r.getVolunteerName().equalsIgnoreCase(byVolunteer))
            throw new IllegalArgumentException("Not your assignment");
        r.setStatus(status);
        log("STATUS", id + " -> " + status);
        saveNow();
        return r;
    }

    public RescueRequest assignTransport(int id, String transport) {
        RescueRequest r = findRequest(id);
        if (r == null) throw new IllegalArgumentException("Not found");
        r.setTransport(transport);
        log("TRANSPORT", transport + " -> " + id);
        saveNow();
        return r;
    }

    public List<RescueRequest> getMyAssignments(String volunteerName) {
        List<RescueRequest> out = new ArrayList<>();
        for (RescueRequest r : requests)
            if (r.getVolunteerName().equalsIgnoreCase(volunteerName)) out.add(r);
        return out;
    }

    // ---------- Shelters ----------
    public List<Shelter> getShelters() { return new ArrayList<>(shelters); }

    public Shelter addShelter(String name, String address, int capacity, int occupied,
                              String phone, String facilitiesCsv) {
        if (capacity < 1 || occupied < 0 || occupied > capacity)
            throw new IllegalArgumentException("Invalid capacity");
        Shelter s = new Shelter(name, address, capacity, occupied, phone);
        if (facilitiesCsv != null)
            for (String f : facilitiesCsv.split(",")) s.addFacility(f);
        shelters.add(s);
        log("SHELTER", "Added " + name);
        saveNow();
        return s;
    }

    public Shelter updateShelterOccupied(int index, int occupied) {
        if (index < 0 || index >= shelters.size()) throw new IllegalArgumentException("Bad index");
        Shelter s = shelters.get(index);
        if (occupied < 0 || occupied > s.getCapacity())
            throw new IllegalArgumentException("Occupied must be 0.." + s.getCapacity());
        s.setOccupied(occupied);
        s.setStatus(occupied >= s.getCapacity() ? "FULL" : "OPEN");
        log("SHELTER", s.getName() + " -> " + occupied);
        saveNow();
        return s;
    }

    public Shelter shelterCheckIn(int index, String person) {
        if (index < 0 || index >= shelters.size()) throw new IllegalArgumentException("Bad index");
        Shelter s = shelters.get(index);
        if (!s.checkIn(person)) throw new IllegalArgumentException("Shelter full or closed");
        log("CHECKIN", person + " -> " + s.getName());
        saveNow();
        return s;
    }

    public Shelter shelterCheckOut(int index, String person) {
        if (index < 0 || index >= shelters.size()) throw new IllegalArgumentException("Bad index");
        Shelter s = shelters.get(index);
        if (!s.checkOut(person)) throw new IllegalArgumentException("Not found");
        log("CHECKOUT", person + " -> " + s.getName());
        saveNow();
        return s;
    }

    // ---------- Relief stock ----------
    public List<ReliefItem> getReliefItems() { return new ArrayList<>(reliefItems); }

    public ReliefItem addStock(String name, int qty, String unit) {
        if (qty < 1) throw new IllegalArgumentException("Quantity must be positive");
        ReliefItem e = findReliefItem(name);
        if (e != null) { e.addQuantity(qty); saveNow(); return e; }
        ReliefItem item = new ReliefItem(name, qty, unit);
        reliefItems.add(item);
        log("STOCK", name + " +" + qty);
        saveNow();
        return item;
    }

    public ReliefItem findReliefItem(String name) {
        for (ReliefItem i : reliefItems) if (i.getName().equalsIgnoreCase(name)) return i;
        return null;
    }

    // ---------- Households & distribution ----------
    public List<Household> getHouseholds() { return new ArrayList<>(households); }

    public Household addHousehold(String headName, String phone, String area, int members) {
        Household h = new Household(nextHouseholdId++, headName, phone, area, members);
        households.add(h);
        log("HOUSEHOLD", h.getId() + " " + headName);
        saveNow();
        return h;
    }

    public Distribution recordDistribution(int householdId, String itemName, int qty,
                                           String volunteerName, boolean override) {
        Household h = null;
        for (Household x : households) if (x.getId() == householdId) { h = x; break; }
        if (h == null) throw new IllegalArgumentException("Household not found");
        ReliefItem ri = findReliefItem(itemName);
        if (ri == null) throw new IllegalArgumentException("Item not in stock");
        if (qty < 1) throw new IllegalArgumentException("Bad quantity");
        if (!override && alreadyServedToday(householdId, itemName))
            throw new IllegalArgumentException("Already served today (override to force)");
        if (!ri.reduceQuantity(qty))
            throw new IllegalArgumentException("Not enough stock. Available: " + ri.getQuantity());
        Distribution d = new Distribution(householdId, h.getHeadName(), itemName, qty, volunteerName, now());
        distributions.add(d);
        log("DISTRIBUTION", volunteerName + " -> HH" + householdId + " " + itemName + " x" + qty);
        saveNow();
        return d;
    }

    private boolean alreadyServedToday(int hid, String item) {
        String today = now().substring(0, 10);
        for (Distribution d : distributions)
            if (d.getHouseholdId() == hid && d.getItemName().equalsIgnoreCase(item)
                    && d.getDateTime().startsWith(today)) return true;
        return false;
    }

    public List<Distribution> getMyDistributions(String volunteerName) {
        List<Distribution> out = new ArrayList<>();
        for (Distribution d : distributions)
            if (d.getVolunteerName().equalsIgnoreCase(volunteerName)) out.add(d);
        return out;
    }

    // ---------- Missing persons ----------
    public List<MissingPerson> getMissingPersons() { return new ArrayList<>(missingPersons); }

    public MissingPerson reportMissing(String name, String desc, String lastSeen,
                                       String contact, String reporter) {
        MissingPerson m = new MissingPerson(nextMissingId++, name, desc, lastSeen, contact, reporter);
        missingPersons.add(m);
        log("MISSING", name + " ID " + m.getId());
        saveNow();
        return m;
    }

    public List<MissingPerson> searchMissing(String q) {
        List<MissingPerson> out = new ArrayList<>();
        if (q == null || q.isBlank()) return getMissingPersons();
        for (MissingPerson m : missingPersons)
            if (m.getName().toLowerCase().contains(q.toLowerCase())
                    || m.getLastSeen().toLowerCase().contains(q.toLowerCase())) out.add(m);
        return out;
    }

    public MissingPerson markMissingFound(int id) {
        for (MissingPerson m : missingPersons) if (m.getId() == id) {
            m.markFound();
            log("MISSING_FOUND", String.valueOf(id));
            saveNow();
            return m;
        }
        throw new IllegalArgumentException("Not found");
    }

    // ---------- Alerts ----------
    public List<Broadcast> getBroadcasts() { return new ArrayList<>(broadcasts); }

    public Broadcast broadcast(String admin, String area, String message) {
        Broadcast b = new Broadcast(admin, area, message, now());
        broadcasts.add(b);
        log("BROADCAST", area + " : " + message);
        saveNow();
        return b;
    }

    public List<Broadcast> alertsFor(String area) {
        List<Broadcast> out = new ArrayList<>();
        for (Broadcast b : broadcasts)
            if (b.getArea().equalsIgnoreCase("ALL") || b.getArea().equalsIgnoreCase(area)) out.add(b);
        return out;
    }

    // ---------- Admin ----------
    public Map<String, Object> summary() {
        Map<String, Object> m = new LinkedHashMap<>();
        int pending = 0, accepted = 0, progress = 0, completed = 0, spam = 0;
        for (RescueRequest r : requests) {
            switch (r.getStatus()) {
                case "PENDING" -> pending++;
                case "ACCEPTED" -> accepted++;
                case "IN_PROGRESS" -> progress++;
                case "COMPLETED" -> completed++;
                case "SPAM" -> spam++;
            }
        }
        int vols = 0, victims = 0, pendingApproval = 0;
        for (User u : users) {
            if (u instanceof Volunteer) { vols++; if (!u.isApproved()) pendingApproval++; }
            if (u instanceof Victim) victims++;
        }
        m.put("victims", victims);
        m.put("volunteers", vols);
        m.put("pendingApprovals", pendingApproval);
        m.put("totalRequests", requests.size());
        m.put("pending", pending);
        m.put("accepted", accepted);
        m.put("inProgress", progress);
        m.put("completed", completed);
        m.put("spam", spam);
        m.put("shelters", shelters.size());
        m.put("reliefItemTypes", reliefItems.size());
        m.put("households", households.size());
        m.put("distributions", distributions.size());
        m.put("missingPersons", missingPersons.size());
        return m;
    }

    public List<User> getUsers() { return new ArrayList<>(users); }

    public List<User> getPendingVolunteers() {
        List<User> out = new ArrayList<>();
        for (User u : users) if (u instanceof Volunteer && !u.isApproved()) out.add(u);
        return out;
    }

    public User approveVolunteer(String username) {
        User u = findUser(username);
        if (u == null || !(u instanceof Volunteer))
            throw new IllegalArgumentException("Not a volunteer");
        u.setApproved(true);
        log("APPROVE", username);
        saveNow();
        return u;
    }

    public List<AuditLog> getAuditLogs() {
        List<AuditLog> out = new ArrayList<>(auditLogs);
        Collections.reverse(out);
        if (out.size() > 200) out = out.subList(0, 200);
        return out;
    }

    public void log(String action, String detail) {
        auditLogs.add(new AuditLog(action, detail, now()));
    }

    public static String now() {
        return LocalDateTime.now().toString();
    }
}