package views.customer;

import models.*;
import utils.FileHandler;
import views.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.*;
import java.time.format.*;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class BookingFrame extends JFrame {

    private final Customer customer;
    private JComboBox<String> cmbHall;
    private JTextField txtDate, txtStart, txtEnd;
    private JLabel lblCost, lblInfo, lblNote;
    private List<Hall> halls;

    public BookingFrame(Customer customer) {
        this.customer = customer;
        setTitle("New Booking");
        setMinimumSize(new Dimension(1000, 900));
        setSize(1000, 900);
        setLocationRelativeTo(null);
        setResizable(true);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.GREY_LIGHT);
        root.add(UITheme.header("  New Hall Booking", "Book a hall for your event", UITheme.NAVY), BorderLayout.NORTH);

        // ── Form card ─────────────────────────────────────────────────────────
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UITheme.WHITE);
        card.setBorder(new EmptyBorder(24, 36, 20, 36));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(8,4,8,4);

        halls = FileHandler.loadSchedulerAvailableHalls();
        String[] names = halls.stream()
            .map(h -> h.getHallId()+" — "+h.getHallType()+" ("+h.getCapacity()+" pax · RM"+String.format("%.0f",h.getRate())+"/hr)")
            .toArray(String[]::new);
        cmbHall = UITheme.combo(names.length > 0 ? names : new String[]{"⚠  No halls available — Scheduler must set availability"});
        cmbHall.addActionListener(e -> refreshInfo());

        lblNote = new JLabel(halls.isEmpty()
            ? "⚠  No halls set available by Scheduler yet"
            : "  Showing halls approved by Scheduler");
        lblNote.setFont(UITheme.F_SMALL);
        lblNote.setForeground(halls.isEmpty() ? UITheme.ORANGE : UITheme.GREEN);

        String tomorrow = LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        txtDate  = UITheme.field(""); txtDate.setText(tomorrow);
        txtStart = UITheme.field(""); txtStart.setText("09:00");
        txtEnd   = UITheme.field(""); txtEnd.setText("11:00");

        lblInfo = new JLabel("Capacity: —   ·   Rate: —");
        lblInfo.setFont(UITheme.F_SMALL); lblInfo.setForeground(UITheme.TEXT_MID);

        // Cost box
        JPanel costBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        costBox.setBackground(new Color(235, 248, 240));
        costBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.GREEN, 1, true),
            new EmptyBorder(10, 14, 10, 14)));
        lblCost = new JLabel("Total Cost:  RM 0.00");
        lblCost.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblCost.setForeground(UITheme.GREEN_DARK);
        costBox.add(lblCost);

        addRow(card, g, 0, "Select Hall:", cmbHall);
        g.gridx=0; g.gridy=1; g.gridwidth=2; card.add(lblNote, g); g.gridwidth=1;
        addRow(card, g, 2, "Hall Info:", lblInfo);
        addRow(card, g, 3, "Booking Date  (YYYY-MM-DD):", txtDate);
        addRow(card, g, 4, "Start Time  (HH:MM):", txtStart);
        addRow(card, g, 5, "End Time  (HH:MM):", txtEnd);
        JLabel hint = new JLabel("Operating hours: 08:00 – 18:00 daily");
        hint.setFont(UITheme.F_SMALL); hint.setForeground(UITheme.TEXT_MID);
        g.gridx=0; g.gridy=6; g.gridwidth=2; card.add(hint, g); g.gridwidth=1;
        g.gridx=0; g.gridy=7; g.gridwidth=2; g.insets=new Insets(14,4,4,4); card.add(costBox, g);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(UITheme.GREY_LIGHT);
        wrap.setBorder(new EmptyBorder(14, 18, 14, 18));
        wrap.add(card, BorderLayout.CENTER);
        JPanel outerWrap = new JPanel(new GridBagLayout());
        outerWrap.setBackground(UITheme.GREY_LIGHT);
        wrap.setPreferredSize(new Dimension(600, 540));
        outerWrap.add(wrap);
        root.add(outerWrap, BorderLayout.CENTER);

        // Buttons
        JPanel btns = UITheme.btnRow(12);
        JButton btnCalc   = UITheme.button("  Calculate Cost",  UITheme.NAVY_LIGHT);
        JButton btnBook   = UITheme.button("  Confirm Booking", UITheme.GREEN_DARK);
        JButton btnCancel = UITheme.button("  Cancel",           UITheme.GREY_DARK);
        btns.add(btnCalc); btns.add(btnBook); btns.add(btnCancel);
        root.add(btns, BorderLayout.SOUTH);

        setContentPane(root);
        refreshInfo();
        btnCalc.addActionListener(e -> calcCost());
        btnBook.addActionListener(e -> confirmBooking());
        btnCancel.addActionListener(e -> dispose());
    }

    private void refreshInfo() {
        int i = cmbHall.getSelectedIndex();
        if (i >= 0 && i < halls.size()) {
            Hall h = halls.get(i);
            lblInfo.setText("Capacity: " + h.getCapacity() + " persons   ·   Rate: RM " + String.format("%.2f", h.getRate()) + " / hour");
        }
    }

    private double calcCost() {
        if (halls.isEmpty()) return 0;
        try {
            LocalTime s = LocalTime.parse(txtStart.getText().trim());
            LocalTime e = LocalTime.parse(txtEnd.getText().trim());
            if (!e.isAfter(s)) { JOptionPane.showMessageDialog(this,"End time must be after start time.","Error",JOptionPane.WARNING_MESSAGE); return 0; }
            if (s.isBefore(LocalTime.of(8,0))||e.isAfter(LocalTime.of(18,0))) { JOptionPane.showMessageDialog(this,"Booking must be within 08:00 – 18:00.","Error",JOptionPane.WARNING_MESSAGE); return 0; }
            Hall h = halls.get(cmbHall.getSelectedIndex());
            double cost = (ChronoUnit.MINUTES.between(s,e)/60.0)*h.getRate();
            lblCost.setText("Total Cost:  RM " + String.format("%.2f", cost));
            return cost;
        } catch (Exception ex) { JOptionPane.showMessageDialog(this,"Invalid time format. Use HH:MM","Error",JOptionPane.ERROR_MESSAGE); return 0; }
    }

    private void confirmBooking() {
        if (halls.isEmpty()) { JOptionPane.showMessageDialog(this,"No halls available.","Error",JOptionPane.WARNING_MESSAGE); return; }
        double cost = calcCost();
        if (cost <= 0) return;
        Hall hall = halls.get(cmbHall.getSelectedIndex());
        String date = txtDate.getText().trim(), start = txtStart.getText().trim(), end = txtEnd.getText().trim();
        LocalDate bDate;
        try { bDate = LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd")); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this,"Invalid date format. Use YYYY-MM-DD","Error",JOptionPane.ERROR_MESSAGE); return; }
        if (!bDate.isAfter(LocalDate.now())) { JOptionPane.showMessageDialog(this,"  Cannot book for today or a past date.\nPlease select a future date.","Past Date",JOptionPane.ERROR_MESSAGE); return; }
        if (FileHandler.isHallBooked(hall.getHallId(),date,start,end)) { JOptionPane.showMessageDialog(this,"Hall already booked for this time slot.","Unavailable",JOptionPane.WARNING_MESSAGE); return; }
        int ok = JOptionPane.showConfirmDialog(this,
            "Hall:    " + hall.getHallType() + "  (" + hall.getHallId() + ")\n" +
            "Date:    " + date + "\nTime:    " + start + " – " + end +
            "\nTotal:   RM " + String.format("%.2f",cost) + "\n\nConfirm booking?",
            "Confirm Booking", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        String id = FileHandler.generateBookingId();
        Booking b = new Booking(id,customer.getUserId(),hall.getHallId(),hall.getHallType(),date,start,end,cost,"CONFIRMED");
        FileHandler.saveBooking(b);
        JOptionPane.showMessageDialog(this,"  Booking confirmed!\nBooking ID: " + id,"Booking Successful",JOptionPane.INFORMATION_MESSAGE);
        new ReceiptFrame(customer, b).setVisible(true);
        dispose();
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String lbl, JComponent comp) {
        JLabel l = UITheme.boldLabel(lbl);
        g.gridx=0; g.gridy=row; g.weightx=0.38; g.gridwidth=1; g.insets=new Insets(8,4,8,4); p.add(l,g);
        g.gridx=1; g.weightx=0.62; p.add(comp,g);
    }
}
