package views.manager;

import models.*;
import utils.FileHandler;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * IssueManagementFrame — Manager views, responds to, assigns, and changes issue status.
 */
public class IssueManagementFrame extends JFrame {

    private final Manager manager;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<Issue> issues;

    public IssueManagementFrame(Manager manager) {
        this.manager = manager;
        setTitle("Issue Management");
        setSize(1000, 900);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Color.WHITE);

        JPanel header = new JPanel();
        header.setBackground(new Color(100, 20, 0));
        header.setBorder(new EmptyBorder(12, 20, 12, 20));
        JLabel lbl = new JLabel("  Customer Issue Management", SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(Color.WHITE);
        header.add(lbl);
        main.add(header, BorderLayout.NORTH);

        String[] cols = {"Issue ID", "Customer", "Assigned Scheduler", "Description", "Status", "Date Raised", "Manager Response"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);
        // Set column widths
        table.getColumnModel().getColumn(3).setPreferredWidth(200);
        table.getColumnModel().getColumn(6).setPreferredWidth(200);
        main.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        btnPanel.setBackground(Color.WHITE);

        JButton btnRespond  = styledBtn("  Respond",          new Color(30, 100, 180));
        JButton btnAssign   = styledBtn("  Assign Scheduler", new Color(40, 120, 40));
        JButton btnStatus   = styledBtn("  Change Status",    new Color(150, 80, 0));
        JButton btnRefresh  = styledBtn("  Refresh",          new Color(100, 100, 100));
        JButton btnClose    = styledBtn("Close",                 new Color(80, 80, 80));

        btnPanel.add(btnRespond);
        btnPanel.add(btnAssign);
        btnPanel.add(btnStatus);
        btnPanel.add(btnRefresh);
        btnPanel.add(btnClose);
        main.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(main);
        loadIssues();

        btnRespond.addActionListener(e  -> respondToIssue());
        btnAssign.addActionListener(e   -> assignScheduler());
        btnStatus.addActionListener(e   -> changeStatus());
        btnRefresh.addActionListener(e  -> loadIssues());
        btnClose.addActionListener(e    -> dispose());
    }

    private void loadIssues() {
        tableModel.setRowCount(0);
        issues = FileHandler.loadAllIssues();
        for (Issue i : issues) {
            tableModel.addRow(new Object[]{
                i.getIssueId(), i.getCustomerName(), i.getSchedulerId(),
                i.getDescription(), i.getStatus(), i.getDateRaised(), i.getManagerResponse()
            });
        }
    }

    private void respondToIssue() {
        int row = table.getSelectedRow();
        if (row < 0) { warn(); return; }
        Issue issue = issues.get(row);

        String response = JOptionPane.showInputDialog(this,
            "Enter response for Issue " + issue.getIssueId() + ":",
            issue.getManagerResponse());
        if (response != null) {
            issue.setManagerResponse(response.trim());
            FileHandler.updateIssue(issue);
            JOptionPane.showMessageDialog(this, "Response saved.");
            loadIssues();
        }
    }

    private void assignScheduler() {
        int row = table.getSelectedRow();
        if (row < 0) { warn(); return; }
        Issue issue = issues.get(row);

        List<Scheduler> schedulers = FileHandler.loadAllSchedulers();
        if (schedulers.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No schedulers available.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] options = schedulers.stream()
            .map(s -> s.getUserId() + " — " + s.getName())
            .toArray(String[]::new);

        String chosen = (String) JOptionPane.showInputDialog(this,
            "Assign scheduler to issue " + issue.getIssueId() + ":",
            "Assign Scheduler", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

        if (chosen != null) {
            String schedulerId = chosen.split("—")[0].trim();
            issue.setSchedulerId(schedulerId);
            FileHandler.updateIssue(issue);
            JOptionPane.showMessageDialog(this, "Scheduler assigned.");
            loadIssues();
        }
    }

    private void changeStatus() {
        int row = table.getSelectedRow();
        if (row < 0) { warn(); return; }
        Issue issue = issues.get(row);

        String[] statuses = {"In Progress", "Done", "Closed", "Cancelled"};
        String chosen = (String) JOptionPane.showInputDialog(this,
            "Change status for Issue " + issue.getIssueId() + ":",
            "Change Status", JOptionPane.QUESTION_MESSAGE, null, statuses, issue.getStatus());

        if (chosen != null) {
            issue.setStatus(chosen);
            FileHandler.updateIssue(issue);
            JOptionPane.showMessageDialog(this, "Status updated to: " + chosen);
            loadIssues();
        }
    }

    private void warn() {
        JOptionPane.showMessageDialog(this, "Please select an issue first.", "No Selection", JOptionPane.WARNING_MESSAGE);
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
        t.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        t.setRowHeight(24);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        t.setSelectionBackground(new Color(255, 220, 200));
    }
}
