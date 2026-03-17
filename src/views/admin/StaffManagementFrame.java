package views.admin;

import models.*;
import utils.FileHandler;

import javax.swing.*;
import views.UITheme;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class StaffManagementFrame extends JFrame {

    private final Administrator admin;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<Scheduler> schedulers;
    private List<Scheduler> allSchedulers;
    private JTextField txtSearch;
    private JComboBox<String> cmbFilterBy;

    private static final Color HEADER_BG = new Color(70, 0, 130);
    private static final Color BG        = new Color(248, 242, 255);

    public StaffManagementFrame(Administrator admin) {
        this.admin = admin;
        setTitle("Scheduler Staff Management");
        setMinimumSize(new Dimension(1000, 900));
        setSize(1000, 900);
        setLocationRelativeTo(null);
        setResizable(true);
        buildUI();
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(BG);

        // ── Header ─────────────────────────────────────────────────────────────
        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(HEADER_BG);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));
        JLabel t = new JLabel("   Scheduler Staff Management", SwingConstants.CENTER);
        t.setFont(new Font("Segoe UI", Font.BOLD, 20));
        t.setForeground(Color.WHITE);
        JLabel s = new JLabel("Add, view, edit and delete scheduler staff accounts", SwingConstants.CENTER);
        s.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        s.setForeground(new Color(210, 180, 255));
        header.add(t); header.add(s);
        main.add(header, BorderLayout.NORTH);

        // ── Filter Bar ─────────────────────────────────────────────────────────
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        filterBar.setBackground(Color.WHITE);
        filterBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 180, 230)));

        JLabel searchLbl = new JLabel("Search:");
        searchLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtSearch = new JTextField(14);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 150, 220), 1, true),
            new EmptyBorder(5, 8, 5, 8)));

        JLabel byLbl = new JLabel("By:");
        byLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cmbFilterBy = new JComboBox<>(new String[]{"Name", "Staff ID", "Email"});
        cmbFilterBy.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton btnFilter = smallBtn("  Search", new Color(70, 0, 130));
        JButton btnReset  = smallBtn("✖  Reset",   new Color(120, 120, 120));

        filterBar.add(searchLbl);
        filterBar.add(txtSearch);
        filterBar.add(byLbl);
        filterBar.add(cmbFilterBy);
        filterBar.add(btnFilter);
        filterBar.add(btnReset);

        // ── Table ──────────────────────────────────────────────────────────────
        String[] cols = {"Staff ID", "Name", "Email", "Contact No.", "Role"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(0, 14, 0, 14));

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(BG);
        center.add(filterBar, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        main.add(center, BorderLayout.CENTER);

        // ── Buttons ────────────────────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 12));
        btnPanel.setBackground(BG);
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 180, 230)));

        JButton btnAdd    = actionBtn("  Add Scheduler",   new Color(34, 120, 34));
        JButton btnEdit   = actionBtn("✏  Edit Selected",   new Color(30, 90, 180));
        JButton btnDelete = actionBtn("  Delete Selected", new Color(180, 40, 40));
        JButton btnRefresh= actionBtn("  Refresh",        new Color(90, 90, 90));
        JButton btnClose  = actionBtn("  Close",           new Color(70, 70, 70));

        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDelete);
        btnPanel.add(btnRefresh);
        btnPanel.add(btnClose);
        main.add(btnPanel, BorderLayout.SOUTH);
        setContentPane(main);

        loadStaff();

        // Actions
        btnAdd.addActionListener(e     -> addScheduler());
        btnEdit.addActionListener(e    -> editScheduler());
        btnDelete.addActionListener(e  -> deleteScheduler());
        btnRefresh.addActionListener(e -> { txtSearch.setText(""); loadStaff(); });
        btnClose.addActionListener(e   -> dispose());
        btnFilter.addActionListener(e  -> filterStaff());
        btnReset.addActionListener(e   -> { txtSearch.setText(""); loadStaff(); });
    }

    // ── Load all schedulers ────────────────────────────────────────────────────
    private void loadStaff() {
        tableModel.setRowCount(0);
        allSchedulers = FileHandler.loadAllSchedulers();
        schedulers = new ArrayList<>(allSchedulers);
        for (Scheduler s : schedulers) addTableRow(s);
    }

    private void addTableRow(Scheduler s) {
        tableModel.addRow(new Object[]{
            s.getUserId(), s.getName(), s.getEmail(), s.getContactNo(), s.getRole()
        });
    }

    // ── Filter by Name / ID / Email ───────────────────────────────────────────
    private void filterStaff() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        String by = (String) cmbFilterBy.getSelectedItem();

        if (keyword.isEmpty()) { loadStaff(); return; }

        tableModel.setRowCount(0);
        schedulers = new ArrayList<>();
        allSchedulers = FileHandler.loadAllSchedulers();

        for (Scheduler s : allSchedulers) {
            String target = "";
            switch (by) {
                case "Name":     target = s.getName().toLowerCase();    break;
                case "Staff ID": target = s.getUserId().toLowerCase();  break;
                case "Email":    target = s.getEmail().toLowerCase();   break;
            }
            if (target.contains(keyword)) {
                schedulers.add(s);
                addTableRow(s);
            }
        }

        if (schedulers.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No scheduler staff found matching: \"" + txtSearch.getText().trim() + "\"",
                "No Results", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ── Add new scheduler ──────────────────────────────────────────────────────
    private void addScheduler() {
        JTextField txtName    = styledField("");
        JTextField txtEmail   = styledField("");
        JTextField txtContact = styledField("");
        JPasswordField txtPwd = new JPasswordField();
        txtPwd.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 12));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(boldLabel("Full Name:"));    panel.add(txtName);
        panel.add(boldLabel("Email:"));        panel.add(txtEmail);
        panel.add(boldLabel("Contact No.:"));  panel.add(txtContact);
        panel.add(boldLabel("Password:"));     panel.add(txtPwd);

        int result = JOptionPane.showConfirmDialog(this, panel,
            "Add New Scheduler Staff", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String name    = txtName.getText().trim();
        String email   = txtEmail.getText().trim();
        String contact = txtContact.getText().trim();
        String pwd     = new String(txtPwd.getPassword()).trim();

        if (name.isEmpty() || pwd.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Name and Password are required fields.",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = FileHandler.generateStaffId("S");
        Scheduler s = new Scheduler(id, id, name, email, contact, pwd);
        FileHandler.saveStaff(s);
        JOptionPane.showMessageDialog(this,
            " Scheduler staff added!\n\nStaff ID : " + id + "\nName     : " + name,
            "Added Successfully", JOptionPane.INFORMATION_MESSAGE);
        loadStaff();
    }

    // ── Edit selected scheduler ────────────────────────────────────────────────
    private void editScheduler() {
        int row = table.getSelectedRow();
        if (row < 0) { warn(); return; }
        Scheduler s = schedulers.get(row);

        JTextField txtName    = styledField(s.getName());
        JTextField txtEmail   = styledField(s.getEmail());
        JTextField txtContact = styledField(s.getContactNo());

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 12));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(boldLabel("Staff ID:"));     panel.add(new JLabel(s.getUserId()));
        panel.add(boldLabel("Full Name:"));    panel.add(txtName);
        panel.add(boldLabel("Email:"));        panel.add(txtEmail);
        panel.add(boldLabel("Contact No.:"));  panel.add(txtContact);

        int result = JOptionPane.showConfirmDialog(this, panel,
            "Edit Scheduler — " + s.getUserId(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        s.setName(txtName.getText().trim());
        s.setEmail(txtEmail.getText().trim());
        s.setContactNo(txtContact.getText().trim());
        FileHandler.saveStaff(s);
        JOptionPane.showMessageDialog(this,
            " Scheduler updated successfully!\nStaff ID: " + s.getUserId(),
            "Updated", JOptionPane.INFORMATION_MESSAGE);
        loadStaff();
    }

    // ── Delete selected scheduler ──────────────────────────────────────────────
    private void deleteScheduler() {
        int row = table.getSelectedRow();
        if (row < 0) { warn(); return; }
        Scheduler s = schedulers.get(row);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this scheduler?\n\n" +
            "Staff ID : " + s.getUserId() + "\n" +
            "Name     : " + s.getName() + "\n\n" +
            "⚠ This cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            FileHandler.deleteStaff(s.getUserId());
            JOptionPane.showMessageDialog(this,
                " Scheduler deleted.\nStaff ID: " + s.getUserId(),
                "Deleted", JOptionPane.INFORMATION_MESSAGE);
            loadStaff();
        }
    }

    private void warn() {
        JOptionPane.showMessageDialog(this,
            "Please select a staff member from the table first.",
            "No Selection", JOptionPane.WARNING_MESSAGE);
    }

    private JLabel boldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return l;
    }

    private JTextField styledField(String text) {
        JTextField f = new JTextField(text);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 150, 220), 1, true),
            new EmptyBorder(5, 8, 5, 8)));
        return f;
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
        t.setGridColor(new Color(210, 190, 240));
        t.setShowGrid(true);
        t.setSelectionBackground(new Color(210, 180, 255));
        t.setSelectionForeground(Color.BLACK);
        JTableHeader th = t.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 13));
        th.setBackground(HEADER_BG);
        th.setForeground(Color.WHITE);
        th.setPreferredSize(new Dimension(0, 34));
        int[] widths = {80, 160, 200, 120, 100};
        for (int i = 0; i < widths.length; i++)
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }
}
