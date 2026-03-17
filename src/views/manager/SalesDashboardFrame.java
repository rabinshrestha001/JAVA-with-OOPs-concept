package views.manager;

import models.*;
import utils.FileHandler;
import views.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.*;
import java.time.format.*;
import java.time.temporal.*;
import java.util.*;
import java.util.List;
import java.util.stream.*;

public class SalesDashboardFrame extends JFrame {

    private final Manager manager;
    private JTabbedPane tabs;
    private static final Color ACCENT = new Color(120, 40, 0);

    public SalesDashboardFrame(Manager manager) {
        this.manager = manager;
        setTitle("Sales Dashboard");
        setMinimumSize(new Dimension(1000, 900));
        setSize(1000, 900);
        setLocationRelativeTo(null);
        setResizable(true);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.GREY_LIGHT);

        root.add(UITheme.header("  Sales Dashboard",
            "Revenue summary from completed past bookings", ACCENT), BorderLayout.NORTH);

        // ── Summary cards row ─────────────────────────────────────────────────
        List<Booking> pastConfirmed = getPastConfirmedBookings();
        double totalRev = pastConfirmed.stream().mapToDouble(Booking::getTotalCost).sum();
        int totalCount  = pastConfirmed.size();

        // Count by hall type
        long audCount  = pastConfirmed.stream().filter(b -> b.getHallType().contains("Auditorium")).count();
        long banCount  = pastConfirmed.stream().filter(b -> b.getHallType().contains("Banquet")).count();
        long meetCount = pastConfirmed.stream().filter(b -> b.getHallType().contains("Meeting")).count();

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.setBackground(UITheme.GREY_LIGHT);
        cards.setBorder(new EmptyBorder(16, 18, 8, 18));
        cards.add(summaryCard("  Total Bookings",  String.valueOf(totalCount),      UITheme.NAVY_LIGHT));
        cards.add(summaryCard("  Total Revenue",   "RM "+String.format("%.2f", totalRev), ACCENT));
        cards.add(summaryCard("  Auditorium",      audCount  + " bookings",         UITheme.PURPLE));
        cards.add(summaryCard("  Banquet / Mtg",   banCount+meetCount + " bookings",UITheme.TEAL));

        // ── Tabs ──────────────────────────────────────────────────────────────
        tabs = new JTabbedPane();
        tabs.setFont(UITheme.F_BOLD13);
        tabs.setBackground(UITheme.WHITE);
        tabs.addTab("  Weekly",  buildTab("WEEKLY",  pastConfirmed));
        tabs.addTab("  Monthly", buildTab("MONTHLY", pastConfirmed));
        tabs.addTab("  Yearly",  buildTab("YEARLY",  pastConfirmed));
        tabs.addTab("  All Past Bookings", buildDetailTab(pastConfirmed));

        JPanel center = new JPanel(new BorderLayout(0, 0));
        center.setBackground(UITheme.GREY_LIGHT);
        center.add(cards, BorderLayout.NORTH);
        center.add(tabs,  BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        // ── Buttons ───────────────────────────────────────────────────────────
        JPanel btns = UITheme.btnRow(12);
        JButton btnRef = UITheme.button("  Refresh", ACCENT);
        btnRef.addActionListener(e -> refresh());
        btns.add(btnRef);
        JButton btnClose = UITheme.button("✖  Close", UITheme.GREY_DARK);
        btnClose.addActionListener(e -> dispose());
        btns.add(btnClose);
        root.add(btns, BorderLayout.SOUTH);

        setContentPane(root);
    }

    // Only CONFIRMED bookings whose date is already in the past
    private List<Booking> getPastConfirmedBookings() {
        LocalDate today = LocalDate.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return FileHandler.loadAllBookings().stream()
            .filter(b -> "CONFIRMED".equals(b.getStatus()))
            .filter(b -> {
                try { return LocalDate.parse(b.getBookingDate(), fmt).isBefore(today); }
                catch (Exception e) { return false; }
            })
            .collect(Collectors.toList());
    }

    private JPanel buildTab(String period, List<Booking> bookings) {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(UITheme.WHITE);

        String[] cols;
        switch (period) {
            case "WEEKLY":  cols = new String[]{"Week", "Year", "Bookings", "Revenue (RM)"}; break;
            case "MONTHLY": cols = new String[]{"Month", "Year", "Bookings", "Revenue (RM)"}; break;
            default:        cols = new String[]{"Year", "Bookings", "Revenue (RM)"}; break;
        }

        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        UITheme.styleTable(table, ACCENT);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        double totalRevenue = 0; int totalBookings = 0;

        if ("WEEKLY".equals(period)) {
            Map<String, double[]> map = new LinkedHashMap<>();
            for (Booking b : bookings) {
                try {
                    LocalDate d = LocalDate.parse(b.getBookingDate(), fmt);
                    int week = d.get(WeekFields.ISO.weekOfWeekBasedYear());
                    int year = d.getYear();
                    String key = String.format("%d-W%02d", year, week);
                    map.computeIfAbsent(key, k -> new double[]{0, 0, year, week})[0]++;
                    map.get(key)[1] += b.getTotalCost();
                } catch (Exception ignored) {}
            }
            for (Map.Entry<String, double[]> e : map.entrySet()) {
                double[] v = e.getValue();
                model.addRow(new Object[]{"Week " + (int)v[3], (int)v[2], (int)v[0], String.format("%.2f", v[1])});
                totalRevenue += v[1]; totalBookings += (int)v[0];
            }
        } else if ("MONTHLY".equals(period)) {
            Map<String, double[]> map = new LinkedHashMap<>();
            for (Booking b : bookings) {
                try {
                    LocalDate d = LocalDate.parse(b.getBookingDate(), fmt);
                    String key = d.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + d.getYear();
                    map.computeIfAbsent(key, k -> new double[]{0, 0})[0]++;
                    map.get(key)[1] += b.getTotalCost();
                } catch (Exception ignored) {}
            }
            for (Map.Entry<String, double[]> e : map.entrySet()) {
                double[] v = e.getValue();
                String[] parts = e.getKey().split(" ");
                model.addRow(new Object[]{parts[0], parts[1], (int)v[0], String.format("%.2f", v[1])});
                totalRevenue += v[1]; totalBookings += (int)v[0];
            }
        } else {
            Map<Integer, double[]> map = new TreeMap<>();
            for (Booking b : bookings) {
                try {
                    int year = LocalDate.parse(b.getBookingDate(), fmt).getYear();
                    map.computeIfAbsent(year, k -> new double[]{0, 0})[0]++;
                    map.get(year)[1] += b.getTotalCost();
                } catch (Exception ignored) {}
            }
            for (Map.Entry<Integer, double[]> e : map.entrySet()) {
                double[] v = e.getValue();
                model.addRow(new Object[]{e.getKey(), (int)v[0], String.format("%.2f", v[1])});
                totalRevenue += v[1]; totalBookings += (int)v[0];
            }
        }

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Summary footer inside tab
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 10));
        foot.setBackground(new Color(255, 248, 244));
        foot.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_CLR));
        JLabel sumLbl = new JLabel("  Total: " + totalBookings + " bookings   |     Revenue: RM " + String.format("%.2f", totalRevenue));
        sumLbl.setFont(UITheme.F_BOLD13);
        sumLbl.setForeground(ACCENT);
        foot.add(sumLbl);
        panel.add(foot, BorderLayout.SOUTH);
        return panel;
    }

    // New tab — shows every individual past booking
    private JPanel buildDetailTab(List<Booking> bookings) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.WHITE);

        String[] cols = {"Booking ID", "Customer ID", "Hall Type", "Date", "Start", "End", "Revenue (RM)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model) {
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row))
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(255, 249, 245));
                return c;
            }
        };
        UITheme.styleTable(table, ACCENT);
        int[] ws = {100, 110, 130, 105, 70, 70, 120};
        for (int i = 0; i < ws.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(ws[i]);

        double total = 0;
        for (Booking b : bookings) {
            model.addRow(new Object[]{
                b.getBookingId(), b.getCustomerId(), b.getHallType(),
                b.getBookingDate(), b.getStartTime(), b.getEndTime(),
                "RM " + String.format("%.2f", b.getTotalCost())
            });
            total += b.getTotalCost();
        }

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel foot = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 10));
        foot.setBackground(new Color(255, 248, 244));
        foot.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_CLR));
        JLabel sumLbl = new JLabel("  " + bookings.size() + " past booking(s)   |     Total Revenue: RM " + String.format("%.2f", total));
        sumLbl.setFont(UITheme.F_BOLD13);
        sumLbl.setForeground(ACCENT);
        foot.add(sumLbl);
        panel.add(foot, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel summaryCard(String label, String value, Color accent) {
        JPanel p = new JPanel(new BorderLayout(0, 8)) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 5, getHeight(), 4, 4);
                g2.dispose();
            }
        };
        p.setBackground(UITheme.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_CLR, 1, true),
            new EmptyBorder(14, 18, 14, 14)));
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.F_SMALL); lbl.setForeground(UITheme.TEXT_MID);
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 16)); val.setForeground(UITheme.TEXT_DARK);
        p.add(lbl, BorderLayout.NORTH);
        p.add(val, BorderLayout.CENTER);
        return p;
    }

    private void refresh() {
        dispose();
        new SalesDashboardFrame(manager).setVisible(true);
    }
}
