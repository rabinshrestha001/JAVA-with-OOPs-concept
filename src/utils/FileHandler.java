package utils;

import models.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * FileHandler — replaces the database entirely.
 * ALL reads and writes to .txt files go through this class.
 * Demonstrates separation of concerns and utility abstraction.
 */
public class FileHandler {

    // ─── File paths ───────────────────────────────────────────────────────────
    private static final String DATA_DIR     = "data/";
    private static final String CUSTOMERS    = DATA_DIR + "customers.txt";
    private static final String STAFF_FILE   = DATA_DIR + "staff.txt";
    private static final String HALLS        = DATA_DIR + "halls.txt";
    private static final String BOOKINGS     = DATA_DIR + "bookings.txt";
    private static final String ISSUES       = DATA_DIR + "issues.txt";
    private static final String SCHEDULES    = DATA_DIR + "schedules.txt";
    private static final String SALES        = DATA_DIR + "sales.txt";

    // ─── Ensure data directory and files exist ────────────────────────────────
    static {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            String[] files = { CUSTOMERS, STAFF_FILE, HALLS, BOOKINGS, ISSUES, SCHEDULES, SALES };
            for (String f : files) {
                File file = new File(f);
                if (!file.exists()) file.createNewFile();
            }
        } catch (IOException e) {
            System.err.println("Failed to initialise data directory: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  CUSTOMERS
    // ═══════════════════════════════════════════════════════════════════════════

    public static void saveCustomer(Customer c) {
        List<String> lines = readLines(CUSTOMERS);
        boolean found = false;
        for (int i = 0; i < lines.size(); i++) {
            if (!lines.get(i).trim().isEmpty() && lines.get(i).split(",")[0].equals(c.getUserId())) {
                lines.set(i, c.toFileString());
                found = true;
                break;
            }
        }
        if (!found) lines.add(c.toFileString());
        writeLines(CUSTOMERS, lines);
    }

    public static List<Customer> loadAllCustomers() {
        List<Customer> list = new ArrayList<>();
        for (String line : readLines(CUSTOMERS)) {
            if (line.trim().isEmpty()) continue;
            String[] p = line.split(",", -1);
            if (p.length >= 6) {
                // userId, name, email, contactNo, password, role
                list.add(new Customer(p[0], p[1], p[2], p[3], p[4]));
            }
        }
        return list;
    }

    public static Customer findCustomerById(String id) {
        for (Customer c : loadAllCustomers())
            if (c.getUserId().equals(id)) return c;
        return null;
    }

    public static Customer findCustomerByCredentials(String userId, String password) {
        for (Customer c : loadAllCustomers())
            if (c.getUserId().equals(userId) && c.getPassword().equals(password)) return c;
        return null;
    }

    public static void deleteCustomer(String userId) {
        List<String> lines = readLines(CUSTOMERS);
        lines.removeIf(l -> !l.trim().isEmpty() && l.split(",")[0].equals(userId));
        writeLines(CUSTOMERS, lines);
    }

    public static String generateCustomerId() {
        List<Customer> customers = loadAllCustomers();
        int max = 0;
        for (Customer c : customers) {
            try {
                int num = Integer.parseInt(c.getUserId().substring(1));
                if (num > max) max = num;
            } catch (Exception ignored) {}
        }
        return String.format("C%03d", max + 1);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  STAFF
    // ═══════════════════════════════════════════════════════════════════════════

    public static void saveStaff(Staff s) {
        List<String> lines = readLines(STAFF_FILE);
        boolean found = false;
        for (int i = 0; i < lines.size(); i++) {
            if (!lines.get(i).trim().isEmpty() && lines.get(i).split(",")[0].equals(s.getUserId())) {
                lines.set(i, s.toFileString());
                found = true;
                break;
            }
        }
        if (!found) lines.add(s.toFileString());
        writeLines(STAFF_FILE, lines);
    }

    public static List<Staff> loadAllStaff() {
        List<Staff> list = new ArrayList<>();
        for (String line : readLines(STAFF_FILE)) {
            if (line.trim().isEmpty()) continue;
            String[] p = line.split(",", -1);
            if (p.length >= 6) {
                String role = p[5].trim();
                switch (role) {
                    case "SCHEDULER":
                        list.add(new Scheduler(p[0], p[0], p[1], p[2], p[3], p[4]));
                        break;
                    case "ADMINISTRATOR":
                        list.add(new Administrator(p[0], p[0], p[0], p[1], p[2], p[3], p[4]));
                        break;
                    case "MANAGER":
                        list.add(new Manager(p[0], p[0], p[0], p[1], p[2], p[3], p[4]));
                        break;
                }
            }
        }
        return list;
    }

    public static Staff findStaffByCredentials(String userId, String password) {
        for (Staff s : loadAllStaff())
            if (s.getUserId().equals(userId) && s.getPassword().equals(password)) return s;
        return null;
    }

    public static List<Scheduler> loadAllSchedulers() {
        List<Scheduler> list = new ArrayList<>();
        for (Staff s : loadAllStaff())
            if (s instanceof Scheduler) list.add((Scheduler) s);
        return list;
    }

    public static void deleteStaff(String userId) {
        List<String> lines = readLines(STAFF_FILE);
        lines.removeIf(l -> !l.trim().isEmpty() && l.split(",")[0].equals(userId));
        writeLines(STAFF_FILE, lines);
    }

    public static String generateStaffId(String prefix) {
        List<Staff> staffList = loadAllStaff();
        int max = 0;
        for (Staff s : staffList) {
            if (s.getUserId().startsWith(prefix)) {
                try {
                    int num = Integer.parseInt(s.getUserId().substring(prefix.length()));
                    if (num > max) max = num;
                } catch (Exception ignored) {}
            }
        }
        return String.format(prefix + "%03d", max + 1);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  HALLS
    // ═══════════════════════════════════════════════════════════════════════════

    public static void saveHall(Hall h) {
        List<String> lines = readLines(HALLS);
        boolean found = false;
        for (int i = 0; i < lines.size(); i++) {
            if (!lines.get(i).trim().isEmpty() && lines.get(i).split(",")[0].equals(h.getHallId())) {
                lines.set(i, h.toFileString());
                found = true;
                break;
            }
        }
        if (!found) lines.add(h.toFileString());
        writeLines(HALLS, lines);
    }

    public static List<Hall> loadAllHalls() {
        List<Hall> list = new ArrayList<>();
        for (String line : readLines(HALLS)) {
            if (line.trim().isEmpty()) continue;
            String[] p = line.split(",", -1);
            if (p.length >= 5) {
                String id       = p[0].trim();
                String type     = p[1].trim();
                boolean avail   = Boolean.parseBoolean(p[4].trim());
                switch (type) {
                    case "Auditorium":  list.add(new Auditorium(id, avail));  break;
                    case "Banquet Hall": list.add(new BanquetHall(id, avail)); break;
                    case "Meeting Room": list.add(new MeetingRoom(id, avail)); break;
                }
            }
        }
        return list;
    }

    /**
     * Returns only halls that have been marked AVAILABLE by a scheduler.
     * This is what customers see when making a booking.
     */
    public static List<Hall> loadSchedulerAvailableHalls() {
        List<Hall> allHalls = loadAllHalls();
        List<HallSchedule> schedules = loadAllSchedules();

        List<String> availableHallIds = new ArrayList<>();
        for (HallSchedule hs : schedules) {
            if ("AVAILABILITY".equalsIgnoreCase(hs.getScheduleType())
                    && !availableHallIds.contains(hs.getHallId())) {
                availableHallIds.add(hs.getHallId());
            }
        }

        List<Hall> result = new ArrayList<>();
        for (Hall h : allHalls) {
            if (availableHallIds.contains(h.getHallId())) result.add(h);
        }
        return result;
    }

    public static Hall findHallById(String hallId) {
        for (Hall h : loadAllHalls())
            if (h.getHallId().equals(hallId)) return h;
        return null;
    }

    public static void deleteHall(String hallId) {
        List<String> lines = readLines(HALLS);
        lines.removeIf(l -> !l.trim().isEmpty() && l.split(",")[0].equals(hallId));
        writeLines(HALLS, lines);
    }

    public static void updateHallAvailability(String hallId, boolean available) {
        Hall h = findHallById(hallId);
        if (h != null) {
            h.setAvailable(available);
            saveHall(h);
        }
    }

    public static String generateHallId() {
        List<Hall> halls = loadAllHalls();
        int max = 0;
        for (Hall h : halls) {
            try {
                int num = Integer.parseInt(h.getHallId().substring(1));
                if (num > max) max = num;
            } catch (Exception ignored) {}
        }
        return String.format("H%03d", max + 1);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  BOOKINGS
    // ═══════════════════════════════════════════════════════════════════════════

    public static void saveBooking(Booking b) {
        List<String> lines = readLines(BOOKINGS);
        boolean found = false;
        for (int i = 0; i < lines.size(); i++) {
            if (!lines.get(i).trim().isEmpty() && lines.get(i).split(",")[0].equals(b.getBookingId())) {
                lines.set(i, b.toFileString());
                found = true;
                break;
            }
        }
        if (!found) lines.add(b.toFileString());
        writeLines(BOOKINGS, lines);
    }

    public static List<Booking> loadAllBookings() {
        List<Booking> list = new ArrayList<>();
        for (String line : readLines(BOOKINGS)) {
            if (line.trim().isEmpty()) continue;
            String[] p = line.split(",", -1);
            if (p.length >= 9) {
                try {
                    list.add(new Booking(p[0], p[1], p[2], p[3], p[4], p[5], p[6],
                                         Double.parseDouble(p[7]), p[8]));
                } catch (Exception ignored) {}
            }
        }
        return list;
    }

    public static List<Booking> loadBookingsByCustomer(String customerId) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : loadAllBookings())
            if (b.getCustomerId().equals(customerId)) result.add(b);
        return result;
    }

    public static void updateBookingStatus(String bookingId, String status) {
        List<String> lines = readLines(BOOKINGS);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (!line.trim().isEmpty() && line.split(",")[0].equals(bookingId)) {
                String[] p = line.split(",", -1);
                if (p.length >= 9) {
                    p[8] = status;
                    lines.set(i, String.join(",", p));
                }
                break;
            }
        }
        writeLines(BOOKINGS, lines);
    }

    public static String generateBookingId() {
        List<Booking> bookings = loadAllBookings();
        int max = 0;
        for (Booking b : bookings) {
            try {
                int num = Integer.parseInt(b.getBookingId().substring(1));
                if (num > max) max = num;
            } catch (Exception ignored) {}
        }
        return String.format("B%03d", max + 1);
    }

    /**
     * Checks if a hall is already booked at the specified date/time range.
     */
    public static boolean isHallBooked(String hallId, String date, String startTime, String endTime) {
        for (Booking b : loadAllBookings()) {
            if (!b.getHallId().equals(hallId)) continue;
            if (!b.getBookingDate().equals(date)) continue;
            if (b.getStatus().equals("CANCELLED")) continue;
            // Check time overlap
            if (timesOverlap(b.getStartTime(), b.getEndTime(), startTime, endTime)) return true;
        }
        return false;
    }

    private static boolean timesOverlap(String s1, String e1, String s2, String e2) {
        return s1.compareTo(e2) < 0 && s2.compareTo(e1) < 0;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ISSUES
    // ═══════════════════════════════════════════════════════════════════════════

    public static void saveIssue(Issue i) {
        List<String> lines = readLines(ISSUES);
        boolean found = false;
        for (int idx = 0; idx < lines.size(); idx++) {
            if (!lines.get(idx).trim().isEmpty() && lines.get(idx).split(",")[0].equals(i.getIssueId())) {
                lines.set(idx, i.toFileString());
                found = true;
                break;
            }
        }
        if (!found) lines.add(i.toFileString());
        writeLines(ISSUES, lines);
    }

    public static List<Issue> loadAllIssues() {
        List<Issue> list = new ArrayList<>();
        for (String line : readLines(ISSUES)) {
            if (line.trim().isEmpty()) continue;
            String[] p = line.split(",", -1);
            if (p.length >= 8) {
                list.add(new Issue(p[0], p[1], p[2], p[3],
                                   p[4].replace(";", ","), p[5], p[6],
                                   p[7].replace(";", ",")));
            }
        }
        return list;
    }

    public static void updateIssueStatus(String issueId, String status) {
        List<Issue> issues = loadAllIssues();
        for (Issue i : issues) {
            if (i.getIssueId().equals(issueId)) {
                i.setStatus(status);
                break;
            }
        }
        List<String> lines = new ArrayList<>();
        for (Issue i : issues) lines.add(i.toFileString());
        writeLines(ISSUES, lines);
    }

    public static void updateIssue(Issue updated) {
        List<Issue> issues = loadAllIssues();
        List<String> lines = new ArrayList<>();
        for (Issue i : issues) {
            if (i.getIssueId().equals(updated.getIssueId()))
                lines.add(updated.toFileString());
            else
                lines.add(i.toFileString());
        }
        writeLines(ISSUES, lines);
    }

    public static String generateIssueId() {
        List<Issue> issues = loadAllIssues();
        int max = 0;
        for (Issue i : issues) {
            try {
                int num = Integer.parseInt(i.getIssueId().substring(1));
                if (num > max) max = num;
            } catch (Exception ignored) {}
        }
        return String.format("I%03d", max + 1);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SCHEDULES
    // ═══════════════════════════════════════════════════════════════════════════

    public static void saveSchedule(HallSchedule hs) {
        List<String> lines = readLines(SCHEDULES);
        boolean found = false;
        for (int i = 0; i < lines.size(); i++) {
            if (!lines.get(i).trim().isEmpty() && lines.get(i).split(",")[0].equals(hs.getScheduleId())) {
                lines.set(i, hs.toFileString());
                found = true;
                break;
            }
        }
        if (!found) lines.add(hs.toFileString());
        writeLines(SCHEDULES, lines);
    }

    public static List<HallSchedule> loadAllSchedules() {
        List<HallSchedule> list = new ArrayList<>();
        for (String line : readLines(SCHEDULES)) {
            if (line.trim().isEmpty()) continue;
            String[] p = line.split(",", -1);
            if (p.length >= 6) {
                list.add(new HallSchedule(p[0], p[1], p[2], p[3],
                                          p[4].replace(";", ","), p[5]));
            }
        }
        return list;
    }

    public static String generateScheduleId() {
        List<HallSchedule> schedules = loadAllSchedules();
        int max = 0;
        for (HallSchedule s : schedules) {
            try {
                int num = Integer.parseInt(s.getScheduleId().substring(2));
                if (num > max) max = num;
            } catch (Exception ignored) {}
        }
        return String.format("SC%03d", max + 1);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SALES
    // ═══════════════════════════════════════════════════════════════════════════

    public static List<SalesRecord> loadSalesRecords() {
        List<SalesRecord> list = new ArrayList<>();
        for (String line : readLines(SALES)) {
            if (line.trim().isEmpty()) continue;
            String[] p = line.split(",", -1);
            if (p.length >= 5) {
                try {
                    list.add(new SalesRecord(p[0], p[1], p[2],
                                             Integer.parseInt(p[3].trim()),
                                             Double.parseDouble(p[4].trim())));
                } catch (Exception ignored) {}
            }
        }
        return list;
    }

    public static void saveSalesRecord(SalesRecord sr) {
        List<String> lines = readLines(SALES);
        boolean found = false;
        for (int i = 0; i < lines.size(); i++) {
            if (!lines.get(i).trim().isEmpty() && lines.get(i).split(",")[0].equals(sr.getRecordId())) {
                lines.set(i, sr.toFileString());
                found = true;
                break;
            }
        }
        if (!found) lines.add(sr.toFileString());
        writeLines(SALES, lines);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  LOW-LEVEL HELPERS
    // ═══════════════════════════════════════════════════════════════════════════

    private static List<String> readLines(String filePath) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) lines.add(line);
        } catch (IOException e) {
            System.err.println("Read error [" + filePath + "]: " + e.getMessage());
        }
        return lines;
    }

    private static void writeLines(String filePath, List<String> lines) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath, false))) {
            for (String line : lines) {
                if (!line.trim().isEmpty()) {
                    bw.write(line);
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Write error [" + filePath + "]: " + e.getMessage());
        }
    }

    /**
     * Seeds default data if files are empty (for first-run / demo).
     */
    public static void seedDefaultData() {
        // Seed default halls
        if (loadAllHalls().isEmpty()) {
            saveHall(new Auditorium("H001"));
            saveHall(new BanquetHall("H002"));
            saveHall(new MeetingRoom("H003"));
        }
        // Seed default staff accounts
        if (loadAllStaff().isEmpty()) {
            saveStaff(new Scheduler("S001", "S001", "Alice Scheduler", "alice@hallsymphony.com", "0112345678", "pass123"));
            saveStaff(new Administrator("A001", "A001", "A001", "Bob Admin", "bob@hallsymphony.com", "0198765432", "admin123"));
            saveStaff(new Manager("M001", "M001", "M001", "Carol Manager", "carol@hallsymphony.com", "0167891234", "mgr123"));
        }
    }
}
