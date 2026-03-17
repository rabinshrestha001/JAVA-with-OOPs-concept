package views;

import models.Customer;
import utils.FileHandler;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class RegisterFrame extends JDialog {

    private JTextField     txtName, txtEmail, txtContact;
    private JPasswordField txtPwd, txtConfirm;
    private JLabel         lblStatus;

    public RegisterFrame(JFrame parent) {
        super(parent, "Create Customer Account", true);
        setMinimumSize(new Dimension(1000, 1000));
        setSize(1000, 900);
        setLocationRelativeTo(parent);
        setResizable(true);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.GREEN_DARK);

        // ── Top banner ────────────────────────────────────────────────────────
        JPanel top = new JPanel(new GridLayout(3, 1, 0, 8));
        top.setBackground(UITheme.GREEN_DARK);
        top.setBorder(new EmptyBorder(36, 40, 28, 40));

        JLabel ico = new JLabel("", SwingConstants.CENTER);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));

        JLabel title = new JLabel("Create Account", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Register as a new customer — Hall Symphony Inc", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(new Color(180, 230, 195));

        top.add(ico); top.add(title); top.add(sub);
        root.add(top, BorderLayout.NORTH);

        // ── White form — scroll pane so nothing is ever cut off ───────────────
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(30, 0, 24, 0));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Color.WHITE);
        inner.setPreferredSize(new Dimension(500, 620));

        // Section — Personal Info
        JLabel sec1 = sectionLabel("Personal Information");
        txtName    = UITheme.field(""); txtName.setAlignmentX(LEFT_ALIGNMENT);
        txtEmail   = UITheme.field(""); txtEmail.setAlignmentX(LEFT_ALIGNMENT);
        txtContact = UITheme.field(""); txtContact.setAlignmentX(LEFT_ALIGNMENT);

        // Section — Security
        JLabel sec2 = sectionLabel("Security");
        txtPwd     = UITheme.pwField(); txtPwd.setAlignmentX(LEFT_ALIGNMENT);
        txtConfirm = UITheme.pwField(); txtConfirm.setAlignmentX(LEFT_ALIGNMENT);

        lblStatus = new JLabel(" ");
        lblStatus.setFont(UITheme.F_SMALL);
        lblStatus.setForeground(UITheme.RED);
        lblStatus.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnReg = UITheme.button("     CREATE ACCOUNT  ", UITheme.GREEN_DARK);
        btnReg.setAlignmentX(LEFT_ALIGNMENT);
        btnReg.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btnReg.addActionListener(e -> doRegister());

        JButton btnCan = UITheme.ghostBtn("✖  Cancel", UITheme.GREY_DARK);
        btnCan.setAlignmentX(LEFT_ALIGNMENT);
        btnCan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnCan.addActionListener(e -> dispose());

        inner.add(sec1);
        inner.add(Box.createVerticalStrut(12));
        inner.add(row("Full Name",      txtName));    inner.add(Box.createVerticalStrut(12));
        inner.add(row("Email Address",  txtEmail));   inner.add(Box.createVerticalStrut(12));
        inner.add(row("Contact Number", txtContact)); inner.add(Box.createVerticalStrut(20));
        inner.add(sec2);
        inner.add(Box.createVerticalStrut(12));
        inner.add(row("Password  (min. 6 characters)", txtPwd));     inner.add(Box.createVerticalStrut(12));
        inner.add(row("Confirm Password",              txtConfirm)); inner.add(Box.createVerticalStrut(12));
        inner.add(lblStatus);
        inner.add(Box.createVerticalStrut(14));
        inner.add(btnReg);
        inner.add(Box.createVerticalStrut(10));
        inner.add(btnCan);
        inner.add(Box.createVerticalStrut(10));

        form.add(inner);

        // Wrap in scroll pane so it's always fully visible
        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        // ── Footer ────────────────────────────────────────────────────────────
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.CENTER));
        foot.setBackground(Color.WHITE);
        foot.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_CLR));
        JLabel fl = new JLabel("Already have an account? Close this window and login.");
        fl.setFont(UITheme.F_SMALL); fl.setForeground(UITheme.TEXT_MID);
        foot.add(fl);
        root.add(foot, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(UITheme.GREEN_DARK);
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 3, 0, 0, UITheme.GREEN_DARK),
            new EmptyBorder(0, 8, 0, 0)));
        return l;
    }

    private JPanel row(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Color.WHITE);
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        p.add(UITheme.boldLabel(label), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private void doRegister() {
        String name    = txtName.getText().trim();
        String email   = txtEmail.getText().trim();
        String contact = txtContact.getText().trim();
        String pwd     = new String(txtPwd.getPassword());
        String confirm = new String(txtConfirm.getPassword());

        if (name.isEmpty() || email.isEmpty() || contact.isEmpty() || pwd.isEmpty()) {
            lblStatus.setText("⚠  All fields are required."); return;
        }
        if (!pwd.equals(confirm)) {
            lblStatus.setText("⚠  Passwords do not match."); return;
        }
        if (pwd.length() < 6) {
            lblStatus.setText("⚠  Password must be at least 6 characters."); return;
        }
        String id = FileHandler.generateCustomerId();
        FileHandler.saveCustomer(new Customer(id, name, email, contact, pwd));
        JOptionPane.showMessageDialog(this,
            "  Account created successfully!\n\nYour User ID is:  " + id +
            "\n\nPlease save your User ID — you need it to login.",
            "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}
