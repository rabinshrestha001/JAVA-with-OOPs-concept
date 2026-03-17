package views.admin;

import models.Administrator;
import views.LoginFrame;
import views.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class AdminDashboard extends JFrame {
    private final Administrator admin;

    public AdminDashboard(Administrator admin) {
        this.admin = admin;
        setTitle("Admin — " + admin.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 900));
        setSize(1000, 900);
        setLocationRelativeTo(null);
        setResizable(true);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.GREY_LIGHT);

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(new Color(60, 0, 110));
        hdr.setBorder(new EmptyBorder(20, 28, 20, 28));
        JLabel ico = new JLabel("🔑");
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 38));
        ico.setBorder(new EmptyBorder(0,0,0,14));
        JPanel htxt = new JPanel(new GridLayout(2,1,0,4));
        htxt.setBackground(new Color(60,0,110));
        JLabel ht = new JLabel("Administrator Panel");
        ht.setFont(new Font("Segoe UI", Font.BOLD, 20)); ht.setForeground(Color.WHITE);
        JLabel hs = new JLabel("Welcome, " + admin.getName() + "   [" + admin.getUserId() + "]");
        hs.setFont(UITheme.F_SMALL); hs.setForeground(new Color(210,185,245));
        htxt.add(ht); htxt.add(hs);
        hdr.add(ico, BorderLayout.WEST); hdr.add(htxt, BorderLayout.CENTER);
        root.add(hdr, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 14, 14));
        grid.setBackground(UITheme.GREY_LIGHT);
        grid.setBorder(new EmptyBorder(22, 22, 10, 22));

        grid.add(card("👥", "Staff Management",   "Add, edit & delete scheduler staff",    UITheme.PURPLE,     "staff"));
        grid.add(card("👤", "User Management",    "View & manage customer accounts",        UITheme.NAVY_LIGHT, "users"));
        grid.add(card("📋", "Booking Management", "View and monitor all hall bookings",     UITheme.TEAL,       "bookings"));
        grid.add(card("🚪", "Logout",             "Exit administrator session",             UITheme.GREY_DARK,  "logout"));

        // Wrap grid so cards keep a sensible size
        JPanel gridWrap = new JPanel(new BorderLayout());
        gridWrap.setBackground(UITheme.GREY_LIGHT);
        grid.setPreferredSize(new java.awt.Dimension(820, 480));
        gridWrap.add(grid, BorderLayout.NORTH);
        root.add(gridWrap, BorderLayout.CENTER);
        root.add(UITheme.footer("Hall Symphony Inc  ©  Admin Portal"), BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JPanel card(String emoji, String title, String sub, Color accent, String action) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2=(Graphics2D)g.create();
                g2.setColor(accent); g2.fillRoundRect(0,0,5,getHeight(),4,4); g2.dispose();
            }
        };
        p.setBackground(UITheme.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER_CLR,1,true),new EmptyBorder(20,18,20,16)));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JLabel ico = new JLabel(emoji); ico.setFont(new Font("Segoe UI Emoji",Font.PLAIN,30)); ico.setBorder(new EmptyBorder(0,0,0,14));
        JPanel txt = new JPanel(new GridLayout(2,1,0,4)); txt.setOpaque(false);
        JLabel t = new JLabel(title); t.setFont(UITheme.F_BOLD13); t.setForeground(UITheme.TEXT_DARK);
        JLabel s = new JLabel(sub);   s.setFont(UITheme.F_SMALL);  s.setForeground(UITheme.TEXT_MID);
        txt.add(t); txt.add(s);
        p.add(ico,BorderLayout.WEST); p.add(txt,BorderLayout.CENTER);
        p.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { p.setBackground(new Color(248,244,255)); }
            public void mouseExited(MouseEvent e)  { p.setBackground(UITheme.WHITE); }
            public void mouseClicked(MouseEvent e) {
                switch(action) {
                    case "staff":    new StaffManagementFrame(admin).setVisible(true);   break;
                    case "users":    new UserManagementFrame(admin).setVisible(true);    break;
                    case "bookings": new BookingManagementFrame(admin).setVisible(true); break;
                    case "logout":
                        if(JOptionPane.showConfirmDialog(AdminDashboard.this,"Logout?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
                            { dispose(); new LoginFrame().setVisible(true); }
                        break;
                }
            }
        });
        return p;
    }
}
