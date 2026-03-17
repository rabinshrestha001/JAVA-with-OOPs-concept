package views.admin;

import models.*;
import utils.FileHandler;
import views.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class BookingManagementFrame extends JFrame {

    private final Administrator admin;
    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> cmbPeriod, cmbStatus, cmbHallType;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public BookingManagementFrame(Administrator admin) {
        this.admin = admin;
        setTitle("Booking Management — All Customer Bookings");
        setMinimumSize(new Dimension(1000, 900));
        setSize(1000, 900);
        setLocationRelativeTo(null);
        setResizable(true);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.GREY_LIGHT);

        root.add(UITheme.header("  Booking Management",
            "View and filter upcoming and past bookings for all customers", UITheme.PURPLE), BorderLayout.NORTH);

        // ── Filter bar ────────────────────────────────────────────────────────
        JPanel fbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 12));
        fbar.setBackground(UITheme.WHITE);
        fbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_CLR));

        fbar.add(UITheme.boldLabel("Period:"));
        cmbPeriod = UITheme.combo(new String[]{"All Bookings", "Upcoming", "Past"});
        cmbPeriod.addActionListener(e -> load());
        fbar.add(cmbPeriod);

        fbar.add(Box.createHorizontalStrut(14));
        fbar.add(UITheme.boldLabel("Status:"));
        cmbStatus = UITheme.combo(new String[]{"All Status", "CONFIRMED", "CANCELLED"});
        cmbStatus.addActionListener(e -> load());
        fbar.add(cmbStatus);

        fbar.add(Box.createHorizontalStrut(14));
        fbar.add(UITheme.boldLabel("Hall Type:"));
        cmbHallType = UITheme.combo(new String[]{"All Types", "Auditorium", "Banquet Hall", "Meeting Room"});
        cmbHallType.addActionListener(e -> load());
        fbar.add(cmbHallType);

        // ── Table ─────────────────────────────────────────────────────────────
        String[] cols = {"Booking ID", "Customer ID", "Hall Type", "Date", "Start", "End", "Total (RM)", "Status", "Days Left"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model) {
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    String st = (String) getModel().getValueAt(row, 7);
                    c.setBackground("CANCELLED".equals(st)
                        ? new Color(255, 235, 235)
                        : row % 2 == 0 ? Color.WHITE : new Color(248, 249, 252));
                }
                return c;
            }
        };
        UITheme.styleTable(table, UITheme.PURPLE);
        int[] ws = {100, 110, 130, 105, 70, 70, 115, 110, 90};
        for (int i = 0; i < ws.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(ws[i]);

        JScrollPane scroll = new JScrollPane(table);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.WHITE);
        center.add(fbar, BorderLayout.NORTH);
        JPanel sw = new JPanel(new BorderLayout());
        sw.setBackground(UITheme.WHITE);
        sw.setBorder(new EmptyBorder(0, 14, 0, 14));
        sw.add(scroll);
        center.add(sw, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        // ── Buttons ───────────────────────────────────────────────────────────
        JPanel btns = UITheme.btnRow(12);
        JButton btnRef = UITheme.button("🔄  Refresh", UITheme.PURPLE);
        btnRef.addActionListener(e -> load());
        btns.add(btnRef);
        JButton btnClose = UITheme.button("✖  Close", UITheme.GREY_DARK);
        btnClose.addActionListener(e -> dispose());
        btns.add(btnClose);
        root.add(btns, BorderLayout.SOUTH);

        setContentPane(root);
        load();
    }

    private void load() {
        model.setRowCount(0);
        String period  = (String) cmbPeriod.getSelectedItem();
        String status  = (String) cmbStatus.getSelectedItem();
        String type    = (String) cmbHallType.getSelectedItem();
        LocalDate today = LocalDate.now();

        // Load ALL customer bookings (not schedules)
        for (Booking b : FileHandler.loadAllBookings()) {
            try {
                LocalDate bd = LocalDate.parse(b.getBookingDate(), FMT);
                boolean upcoming = !bd.isBefore(today);

                // Period filter
                if ("Upcoming".equals(period) && !upcoming) continue;
                if ("Past".equals(period) && upcoming) continue;

                // Status filter
                if (!"All Status".equals(status) && !b.getStatus().equals(status)) continue;

                // Hall type filter
                if (!"All Types".equals(type) && !b.getHallType().equals(type)) continue;

                long dl = ChronoUnit.DAYS.between(today, bd);
                String ds = "CANCELLED".equals(b.getStatus()) ? "—"
                    : dl < 0 ? "Past" : dl == 0 ? "Today" : dl + " days";

                model.addRow(new Object[]{
                    b.getBookingId(), b.getCustomerId(), b.getHallType(),
                    b.getBookingDate(), b.getStartTime(), b.getEndTime(),
                    "RM " + String.format("%.2f", b.getTotalCost()),
                    b.getStatus(), ds
                });
            } catch (Exception ignored) {}
        }
    }
}
