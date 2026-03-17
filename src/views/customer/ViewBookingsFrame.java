package views.customer;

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
import java.util.*;
import java.util.List;

public class ViewBookingsFrame extends JFrame {

    private final Customer customer;
    private final boolean cancelMode;
    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> cmbPeriod, cmbStatus;
    private List<Booking> shown = new ArrayList<>();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public ViewBookingsFrame(Customer c) { this(c, false); }

    public ViewBookingsFrame(Customer customer, boolean cancelMode) {
        this.customer = customer; this.cancelMode = cancelMode;
        setTitle(cancelMode ? "Cancel Booking" : "My Bookings");
        setMinimumSize(new Dimension(1000, 900));
        setSize(1000, 900);
        setLocationRelativeTo(null);
        setResizable(true);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.GREY_LIGHT);

        Color hc = cancelMode ? UITheme.RED : UITheme.NAVY;
        String hs = cancelMode
            ? "Select a booking and click Cancel  ·  Must be ≥ 3 days before booking date"
            : "View and filter your upcoming and past hall bookings";
        root.add(UITheme.header(cancelMode ? "  Cancel a Booking" : "📋  My Bookings", hs, hc), BorderLayout.NORTH);

        // ── Filter bar ────────────────────────────────────────────────────────
        JPanel fbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 12));
        fbar.setBackground(UITheme.WHITE);
        fbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_CLR));

        fbar.add(UITheme.boldLabel("Period:"));
        cmbPeriod = UITheme.combo(new String[]{"All Bookings", "Upcoming", "Past"});
        cmbPeriod.addActionListener(e -> load());
        fbar.add(cmbPeriod);

        fbar.add(Box.createHorizontalStrut(16));
        fbar.add(UITheme.boldLabel("Status:"));
        cmbStatus = UITheme.combo(new String[]{"All Status", "CONFIRMED", "CANCELLED"});
        cmbStatus.addActionListener(e -> load());
        fbar.add(cmbStatus);

        if (cancelMode) {
            fbar.add(Box.createHorizontalStrut(16));
            JLabel rule = new JLabel("⚠  3-day cancellation rule applies");
            rule.setFont(UITheme.F_SMALL); rule.setForeground(UITheme.RED);
            fbar.add(rule);
        }

        // ── Table ─────────────────────────────────────────────────────────────
        String[] cols = {"Booking ID","Hall Type","Date","Start","End","Total (RM)","Status","Days Left"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model) {
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    String st = (String) getModel().getValueAt(row, 6);
                    c.setBackground("CANCELLED".equals(st)
                        ? new Color(255, 235, 235)
                        : row % 2 == 0 ? Color.WHITE : new Color(248, 249, 252));
                }
                return c;
            }
        };
        UITheme.styleTable(table, cancelMode ? UITheme.RED : UITheme.NAVY);
        int[] ws = {100, 140, 105, 70, 70, 115, 110, 90};
        for (int i = 0; i < ws.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(ws[i]);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));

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
        JButton btnRef = UITheme.button("  Refresh", UITheme.NAVY_LIGHT);
        btnRef.addActionListener(e -> load());
        btns.add(btnRef);
        if (cancelMode) {
            JButton btnCan = UITheme.button("  Cancel Selected Booking", UITheme.RED);
            btnCan.addActionListener(e -> cancelSelected());
            btns.add(btnCan);
        }
        JButton btnClose = UITheme.button("✖  Close", UITheme.GREY_DARK);
        btnClose.addActionListener(e -> dispose());
        btns.add(btnClose);
        root.add(btns, BorderLayout.SOUTH);
        setContentPane(root);
        load();
    }

    private void load() {
        model.setRowCount(0); shown.clear();
        String period = (String) cmbPeriod.getSelectedItem();
        String status = (String) cmbStatus.getSelectedItem();
        LocalDate today = LocalDate.now();

        for (Booking b : FileHandler.loadBookingsByCustomer(customer.getUserId())) {
            try {
                LocalDate bd = LocalDate.parse(b.getBookingDate(), FMT);
                boolean upcoming = !bd.isBefore(today);

                // Period filter
                if ("Upcoming".equals(period) && !upcoming) continue;
                if ("Past".equals(period) && upcoming) continue;

                // Status filter
                if (!"All Status".equals(status) && !b.getStatus().equals(status)) continue;

                long dl = ChronoUnit.DAYS.between(today, bd);
                String ds = "CANCELLED".equals(b.getStatus()) ? "—"
                    : dl < 0 ? "Past" : dl == 0 ? "Today" : dl + " days";
                shown.add(b);
                model.addRow(new Object[]{
                    b.getBookingId(), b.getHallType(), b.getBookingDate(),
                    b.getStartTime(), b.getEndTime(),
                    "RM " + String.format("%.2f", b.getTotalCost()),
                    b.getStatus(), ds
                });
            } catch (Exception ignored) {}
        }
    }

    private void cancelSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select a booking first.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
        Booking b = shown.get(row);
        if ("CANCELLED".equals(b.getStatus())) { JOptionPane.showMessageDialog(this, "Already cancelled.", "Info", JOptionPane.INFORMATION_MESSAGE); return; }
        LocalDate today = LocalDate.now();
        LocalDate bd;
        try { bd = LocalDate.parse(b.getBookingDate(), FMT); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid date.", "Error", JOptionPane.ERROR_MESSAGE); return; }
        long days = ChronoUnit.DAYS.between(today, bd);
        if (days < 3) {
            JOptionPane.showMessageDialog(this,
                "  Cannot Cancel — Too Late!\n\n" +
                "Booking Date       :  " + b.getBookingDate() + "\n" +
                "Today              :  " + today.format(FMT) + "\n" +
                "Days Remaining     :  " + days + " day(s)\n\n" +
                "Deadline was       :  " + bd.minusDays(3).format(FMT) + "\n" +
                "Must cancel at least 3 days before the booking date.",
                "Cancellation Not Allowed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
            "Cancel this booking?\n\n" +
            "Booking ID :  " + b.getBookingId() + "\n" +
            "Hall       :  " + b.getHallType() + "\n" +
            "Date       :  " + b.getBookingDate() + "\n" +
            "Time       :  " + b.getStartTime() + "  " + b.getEndTime() + "\n" +
            "Total      :  RM " + String.format("%.2f", b.getTotalCost()) + "\n\n" +
            "⚠  This cannot be undone.",
            "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            FileHandler.updateBookingStatus(b.getBookingId(), "CANCELLED");
            JOptionPane.showMessageDialog(this, "  Booking cancelled.\nID: " + b.getBookingId(), "Cancelled", JOptionPane.INFORMATION_MESSAGE);
            load();
        }
    }
}
