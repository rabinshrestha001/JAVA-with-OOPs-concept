package views;

import models.*;
import utils.FileHandler;
import views.customer.CustomerDashboard;
import views.scheduler.SchedulerDashboard;
import views.admin.AdminDashboard;
import views.manager.ManagerDashboard;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {

    private JTextField     txtId;
    private JPasswordField txtPwd;
    private JLabel         lblErr;

    public LoginFrame() {
        setTitle("Hall Symphony Inc — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 900));
        setSize(1000, 900);
        setLocationRelativeTo(null);
        setResizable(true);
        buildUI();
        FileHandler.seedDefaultData();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.NAVY);

        // ── Top navy banner ───────────────────────────────────────────────────
        JPanel top = new JPanel(new GridLayout(3, 1, 0, 8));
        top.setBackground(UITheme.NAVY);
        top.setBorder(new EmptyBorder(50, 40, 40, 40));

        JLabel ico = new JLabel("", SwingConstants.CENTER);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));

        JLabel brand = new JLabel("Hall Symphony Inc", SwingConstants.CENTER);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 30));
        brand.setForeground(Color.WHITE);

        JLabel tagline = new JLabel("Hall Booking Management System", SwingConstants.CENTER);
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tagline.setForeground(new Color(160, 195, 235));

        top.add(ico); top.add(brand); top.add(tagline);
        root.add(top, BorderLayout.NORTH);

        // ── White form fills the rest ─────────────────────────────────────────
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(40, 0, 30, 0));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Color.WHITE);
        inner.setPreferredSize(new Dimension(440, 380));

        JLabel hdr = new JLabel("Sign in to your account");
        hdr.setFont(new Font("Segoe UI", Font.BOLD, 20));
        hdr.setForeground(UITheme.NAVY);
        hdr.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Enter your User ID and password below");
        sub.setFont(UITheme.F_SMALL);
        sub.setForeground(UITheme.TEXT_MID);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtId  = UITheme.field(""); txtId.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPwd = UITheme.pwField(); txtPwd.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPwd.addActionListener(e -> doLogin());

        lblErr = new JLabel(" ");
        lblErr.setFont(UITheme.F_SMALL);
        lblErr.setForeground(UITheme.RED);
        lblErr.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnLogin = UITheme.button("  LOGIN  ", UITheme.NAVY_LIGHT);
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btnLogin.addActionListener(e -> doLogin());

        JSeparator div = new JSeparator();
        div.setForeground(UITheme.BORDER_CLR);
        div.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        JButton btnReg = UITheme.ghostBtn("New customer? Register here", UITheme.BLUE_ACCENT);
        btnReg.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnReg.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnReg.addActionListener(e -> new RegisterFrame(this).setVisible(true));

        inner.add(hdr);
        inner.add(Box.createVerticalStrut(6));
        inner.add(sub);
        inner.add(Box.createVerticalStrut(26));
        inner.add(fieldRow("User ID", txtId));
        inner.add(Box.createVerticalStrut(16));
        inner.add(fieldRow("Password", txtPwd));
        inner.add(Box.createVerticalStrut(10));
        inner.add(lblErr);
        inner.add(Box.createVerticalStrut(8));
        inner.add(btnLogin);
        inner.add(Box.createVerticalStrut(18));
        inner.add(div);
        inner.add(Box.createVerticalStrut(16));
        inner.add(btnReg);

        form.add(inner);
        root.add(form, BorderLayout.CENTER);

        // ── Footer ────────────────────────────────────────────────────────────
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.CENTER));
        foot.setBackground(Color.WHITE);
        foot.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_CLR));
        JLabel fl = new JLabel("© Hall Symphony Inc — Hall Booking Management System");
        fl.setFont(UITheme.F_SMALL);
        fl.setForeground(UITheme.TEXT_MID);
        foot.add(fl);
        root.add(foot, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel fieldRow(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Color.WHITE);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        p.add(UITheme.boldLabel(label), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private void doLogin() {
        String id  = txtId.getText().trim();
        String pwd = new String(txtPwd.getPassword());
        if (id.isEmpty() || pwd.isEmpty()) { lblErr.setText("⚠  Please enter User ID and Password."); return; }
        Customer c = FileHandler.findCustomerByCredentials(id, pwd);
        if (c != null) { dispose(); new CustomerDashboard(c).setVisible(true); return; }
        Staff s = FileHandler.findStaffByCredentials(id, pwd);
        if (s != null) {
            dispose();
            switch (s.getRole()) {
                case "SCHEDULER":     new SchedulerDashboard((models.Scheduler) s).setVisible(true);     break;
                case "ADMINISTRATOR": new AdminDashboard((models.Administrator) s).setVisible(true);     break;
                case "MANAGER":       new ManagerDashboard((models.Manager) s).setVisible(true);         break;
            }
            return;
        }
        lblErr.setText("✗  Invalid User ID or Password. Please try again.");
        txtPwd.setText("");
    }
}



