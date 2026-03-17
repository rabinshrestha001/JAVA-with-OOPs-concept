package views.scheduler;

import models.*;
import utils.FileHandler;

import javax.swing.*;
import views.UITheme;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

/**
 * HallManagementFrame — Add, View/Filter, Edit, Delete halls.
 */
public class HallManagementFrame extends JFrame {

    private final Scheduler scheduler;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<Hall> halls;
    private JTextField txtSearch;
    private JComboBox<String> cmbFilterType;

    public HallManagementFrame(Scheduler scheduler) {
        this.scheduler = scheduler;
        setTitle("Hall Management");
        setMinimumSize(new Dimension(1000, 900));
        setSize(1000, 900);
        setLocationRelativeTo(null);
        setResizable(true);
        buildUI();
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(new Color(245, 248, 245));

        // Header
        main.add(headerPanel("   Hall Management"), BorderLayout.NORTH);

        // ── Filter Bar ────────────────────────────────────────────────────────
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        filterBar.setBackground(new Color(235, 245, 235));
        filterBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(180, 210, 180)));

        filterBar.add(boldLabel("Search ID:"));
        txtSearch = new JTextField(10);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterBar.add(txtSearch);

        filterBar.add(boldLabel("Type:"));
        cmbFilterType = new JComboBox<>(new String[]{"All", "Auditorium", "Banquet Hall", "Meeting Room"});
        cmbFilterType.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterBar.add(cmbFilterType);

        JButton btnFilter = smallBtn(" Filter", new Color(25, 90, 160));
        JButton btnReset  = smallBtn(" Reset",   new Color(120, 120, 120));
        filterBar.add(btnFilter);
        filterBar.add(btnReset);

        // ── Table ─────────────────────────────────────────────────────────────
        String[] cols = {"Hall ID", "Type", "Capacity (pax)", "Rate / hr (RM)", "Available"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(0, 12, 0, 12));

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(new Color(245, 248, 245));
        center.add(filterBar, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        main.add(center, BorderLayout.CENTER);

        // ── Buttons ───────────────────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 12));
        btnPanel.setBackground(new Color(245, 248, 245));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(180, 210, 180)));

        JButton btnAdd    = actionBtn("  Add Hall",    new Color(34, 120, 34));
        JButton btnEdit   = actionBtn("  Edit Hall",   new Color(25, 90, 160));
        JButton btnDelete = actionBtn("  Delete Hall", new Color(180, 50, 50));
        JButton btnRefresh= actionBtn("  Refresh",    new Color(100, 100, 100));
        JButton btnClose  = actionBtn("  Close",       new Color(80, 80, 80));

        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDelete);
        btnPanel.add(btnRefresh);
        btnPanel.add(btnClose);
        main.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(main);
        loadHalls();

        // Actions
        btnAdd.addActionListener(e     -> addHall());
        btnEdit.addActionListener(e    -> editHall());
        btnDelete.addActionListener(e  -> deleteHall());
        btnRefresh.addActionListener(e -> { txtSearch.setText(""); cmbFilterType.setSelectedIndex(0); loadHalls(); });
        btnClose.addActionListener(e   -> dispose());
        btnFilter.addActionListener(e  -> filterHalls());
        btnReset.addActionListener(e   -> { txtSearch.setText(""); cmbFilterType.setSelectedIndex(0); loadHalls(); });
    }

    // ── Load all halls into table ────────────────────────────────────────────
    private void loadHalls() {
        tableModel.setRowCount(0);
        halls = FileHandler.loadAllHalls();
        for (Hall h : halls) addRow(h);
    }

    private void addRow(Hall h) {
        tableModel.addRow(new Object[]{
            h.getHallId(),
            h.getHallType(),
            h.getCapacity() + " pax",
            "RM " + String.format("%.2f", h.getRate()),
            h.isAvailable() ? " Yes" : " No"
        });
    }

    // ── Filter halls by search text and type ────────────────────────────────
    private void filterHalls() {
        String search  = txtSearch.getText().trim().toLowerCase();
        String typeFilter = (String) cmbFilterType.getSelectedItem();

        tableModel.setRowCount(0);
        halls = FileHandler.loadAllHalls();
        List<Hall> filtered = new ArrayList<>();

        for (Hall h : halls) {
            boolean matchId   = search.isEmpty() || h.getHallId().toLowerCase().contains(search);
            boolean matchType = "All".equals(typeFilter) || h.getHallType().equals(typeFilter);
            if (matchId && matchType) {
                filtered.add(h);
                addRow(h);
            }
        }
        halls = filtered;

        if (halls.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No halls found matching the filter.", "No Results", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ── Add new hall ─────────────────────────────────────────────────────────
    private void addHall() {
        String[] types = {"Auditorium", "Banquet Hall", "Meeting Room"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        typeBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel p = new JPanel(new GridLayout(2, 2, 8, 8));
        p.add(boldLabel("Hall Type:")); p.add(typeBox);

        int result = JOptionPane.showConfirmDialog(this, p,
            "Add New Hall", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String type   = (String) typeBox.getSelectedItem();
        String hallId = FileHandler.generateHallId();
        Hall newHall;
        switch (type) {
            case "Auditorium":   newHall = new Auditorium(hallId);   break;
            case "Banquet Hall": newHall = new BanquetHall(hallId);  break;
            default:             newHall = new MeetingRoom(hallId);  break;
        }
        FileHandler.saveHall(newHall);
        JOptionPane.showMessageDialog(this,
            " Hall added successfully!\n\n" +
            "Hall ID   : " + hallId + "\n" +
            "Type      : " + type + "\n" +
            "Capacity  : " + newHall.getCapacity() + " pax\n" +
            "Rate      : RM " + String.format("%.2f", newHall.getRate()) + "/hr",
            "Hall Added", JOptionPane.INFORMATION_MESSAGE);
        loadHalls();
    }

    // ── Edit existing hall — change type and availability ────────────────────
    private void editHall() {
        int row = table.getSelectedRow();
        if (row < 0) { showSelectWarning(); return; }
        Hall h = halls.get(row);

        // Build edit dialog
        String[] types  = {"Auditorium", "Banquet Hall", "Meeting Room"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        typeBox.setSelectedItem(h.getHallType());
        typeBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        String[] avOptions = {"Available", "Not Available"};
        JComboBox<String> avBox = new JComboBox<>(avOptions);
        avBox.setSelectedIndex(h.isAvailable() ? 0 : 1);
        avBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel p = new JPanel(new GridLayout(3, 2, 10, 10));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.add(boldLabel("Hall ID:"));          p.add(new JLabel(h.getHallId()));
        p.add(boldLabel("Hall Type:"));        p.add(typeBox);
        p.add(boldLabel("Availability:"));     p.add(avBox);

        int result = JOptionPane.showConfirmDialog(this, p,
            "Edit Hall — " + h.getHallId(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String newType = (String) typeBox.getSelectedItem();
        boolean newAvail = avBox.getSelectedIndex() == 0;
        String hallId = h.getHallId();

        // Delete old, create new with same ID
        FileHandler.deleteHall(hallId);
        Hall updated;
        switch (newType) {
            case "Auditorium":   updated = new Auditorium(hallId, newAvail);   break;
            case "Banquet Hall": updated = new BanquetHall(hallId, newAvail);  break;
            default:             updated = new MeetingRoom(hallId, newAvail);  break;
        }
        FileHandler.saveHall(updated);
        JOptionPane.showMessageDialog(this,
            " Hall updated successfully!\n\n" +
            "Hall ID     : " + hallId + "\n" +
            "New Type    : " + newType + "\n" +
            "Available   : " + (newAvail ? "Yes" : "No"),
            "Hall Updated", JOptionPane.INFORMATION_MESSAGE);
        loadHalls();
    }

    // ── Delete hall ──────────────────────────────────────────────────────────
    private void deleteHall() {
        int row = table.getSelectedRow();
        if (row < 0) { showSelectWarning(); return; }
        Hall h = halls.get(row);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this hall?\n\n" +
            "Hall ID : " + h.getHallId() + "\n" +
            "Type    : " + h.getHallType() + "\n\n" +
            "⚠ This cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            FileHandler.deleteHall(h.getHallId());
            JOptionPane.showMessageDialog(this, " Hall deleted.");
            loadHalls();
        }
    }

    private void showSelectWarning() {
        JOptionPane.showMessageDialog(this,
            "Please select a hall from the table first.",
            "No Selection", JOptionPane.WARNING_MESSAGE);
    }

    private JLabel boldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return l;
    }

    private JPanel headerPanel(String title) {
        JPanel h = new JPanel();
        h.setBackground(new Color(34, 85, 34));
        h.setBorder(new EmptyBorder(14, 20, 14, 20));
        JLabel lbl = new JLabel(title, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lbl.setForeground(Color.WHITE);
        h.add(lbl);
        return h;
    }

    private JButton actionBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        return btn;
    }

    private JButton smallBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(6, 12, 6, 12));
        return btn;
    }

    private void styleTable(JTable t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(30);
        t.setGridColor(new Color(210, 230, 210));
        t.setShowGrid(true);
        t.setSelectionBackground(new Color(180, 230, 180));
        t.setSelectionForeground(Color.BLACK);
        JTableHeader th = t.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 13));
        th.setBackground(new Color(34, 85, 34));
        th.setForeground(Color.WHITE);
        th.setPreferredSize(new Dimension(0, 36));

        // Column widths
        t.getColumnModel().getColumn(0).setPreferredWidth(80);
        t.getColumnModel().getColumn(1).setPreferredWidth(140);
        t.getColumnModel().getColumn(2).setPreferredWidth(120);
        t.getColumnModel().getColumn(3).setPreferredWidth(120);
        t.getColumnModel().getColumn(4).setPreferredWidth(90);
    }
}
