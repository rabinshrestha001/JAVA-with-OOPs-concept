package views.admin;

import models.*;
import utils.FileHandler;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * UserManagementFrame — Admin views, filters, and deletes customer accounts.
 */
public class UserManagementFrame extends JFrame {

    private final Administrator admin;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private List<Customer> customers;

    public UserManagementFrame(Administrator admin) {
        this.admin = admin;
        setTitle("User Management — Customers");
        setSize(1000, 900);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(60, 0, 100));
        header.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("👤  User Management — Customers", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(Color.WHITE);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        searchPanel.setBackground(new Color(60, 0, 100));
        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setForeground(Color.WHITE);
        txtSearch = new JTextField(15);
        JButton btnSearch = new JButton("🔍");
        btnSearch.setBackground(new Color(150, 100, 200));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setBorderPainted(false);
        btnSearch.addActionListener(e -> filterCustomers());
        searchPanel.add(lblSearch);
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);

        header.add(title, BorderLayout.WEST);
        header.add(searchPanel, BorderLayout.EAST);
        main.add(header, BorderLayout.NORTH);

        String[] cols = {"User ID", "Name", "Email", "Contact No"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);
        main.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        btnPanel.setBackground(Color.WHITE);
        JButton btnDelete  = styledBtn("  Delete User",  new Color(180, 50, 50));
        JButton btnRefresh = styledBtn("  Refresh",      new Color(100, 100, 100));
        JButton btnClose   = styledBtn("Close",             new Color(80, 80, 80));

        btnPanel.add(btnDelete);
        btnPanel.add(btnRefresh);
        btnPanel.add(btnClose);
        main.add(btnPanel, BorderLayout.SOUTH);
        setContentPane(main);

        loadCustomers();
        btnDelete.addActionListener(e  -> deleteCustomer());
        btnRefresh.addActionListener(e -> loadCustomers());
        btnClose.addActionListener(e   -> dispose());
        txtSearch.addActionListener(e  -> filterCustomers());
    }

    private void loadCustomers() {
        tableModel.setRowCount(0);
        customers = FileHandler.loadAllCustomers();
        for (Customer c : customers)
            tableModel.addRow(new Object[]{ c.getUserId(), c.getName(), c.getEmail(), c.getContactNo() });
    }

    private void filterCustomers() {
        String query = txtSearch.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        customers = FileHandler.loadAllCustomers();
        for (Customer c : customers) {
            if (c.getName().toLowerCase().contains(query)
             || c.getEmail().toLowerCase().contains(query)
             || c.getUserId().toLowerCase().contains(query)) {
                tableModel.addRow(new Object[]{ c.getUserId(), c.getName(), c.getEmail(), c.getContactNo() });
            }
        }
    }

    private void deleteCustomer() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a user to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String userId = (String) tableModel.getValueAt(row, 0);
        String name   = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete customer " + name + " (" + userId + ")? This is permanent.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            FileHandler.deleteCustomer(userId);
            JOptionPane.showMessageDialog(this, "Customer deleted.");
            loadCustomers();
        }
    }

    private JButton styledBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void styleTable(JTable t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setRowHeight(24);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.setSelectionBackground(new Color(220, 200, 255));
    }
}
