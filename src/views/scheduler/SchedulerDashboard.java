package views.scheduler;

import models.Scheduler;
import views.LoginFrame;
import views.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class SchedulerDashboard extends JFrame {
    private final Scheduler scheduler;

    public SchedulerDashboard(Scheduler scheduler) {
        this.scheduler = scheduler;
        setTitle("Scheduler — " + scheduler.getName());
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

        // Header
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(new Color(22, 90, 50));
        hdr.setBorder(new EmptyBorder(20, 28, 20, 28));
        JLabel ico = new JLabel("");
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 38));
        ico.setBorder(new EmptyBorder(0,0,0,14));
        JPanel htxt = new JPanel(new GridLayout(2,1,0,4));
        htxt.setBackground(new Color(22,90,50));
        JLabel ht = new JLabel("Scheduler Panel");
        ht.setFont(new Font("Segoe UI", Font.BOLD, 20)); ht.setForeground(Color.WHITE);
        JLabel hs = new JLabel("Welcome, " + scheduler.getName() + "   [" + scheduler.getUserId() + "]");
        hs.setFont(UITheme.F_SMALL); hs.setForeground(new Color(160,220,180));
        htxt.add(ht); htxt.add(hs);
        hdr.add(ico, BorderLayout.WEST); hdr.add(htxt, BorderLayout.CENTER);
        root.add(hdr, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 14, 14));
        grid.setBackground(UITheme.GREY_LIGHT);
        grid.setBorder(new EmptyBorder(22, 22, 10, 22));

        grid.add(card("", "Hall Management",   "Add, view, edit & delete halls",       new Color(22,90,50),   "halls"));
        grid.add(card("", "Hall Availability", "Set halls available for booking",       UITheme.NAVY_LIGHT,    "avail"));
        grid.add(card("", "Hall Maintenance",  "Schedule maintenance operations",       new Color(140,80,0),   "maint"));
        grid.add(card("", "Logout",            "Exit scheduler session",                UITheme.GREY_DARK,     "logout"));

        // Wrap grid so cards keep a sensible size
        JPanel gridWrap = new JPanel(new BorderLayout());
        gridWrap.setBackground(UITheme.GREY_LIGHT);
        grid.setPreferredSize(new java.awt.Dimension(820, 480));
        gridWrap.add(grid, BorderLayout.NORTH);
        root.add(gridWrap, BorderLayout.CENTER);
        root.add(UITheme.footer("Hall Symphony Inc  ©  Scheduler Portal"), BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JPanel card(String emoji, String title, String sub, Color accent, String action) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(accent);
                g2.fillRoundRect(0,0,5,getHeight(),4,4);
                g2.dispose();
            }
        };
        p.setBackground(UITheme.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_CLR,1,true),
            new EmptyBorder(20,18,20,16)));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JLabel ico = new JLabel(emoji);
        ico.setFont(new Font("Segoe UI Emoji",Font.PLAIN,30));
        ico.setBorder(new EmptyBorder(0,0,0,14));
        JPanel txt = new JPanel(new GridLayout(2,1,0,4)); txt.setOpaque(false);
        JLabel t = new JLabel(title); t.setFont(UITheme.F_BOLD13); t.setForeground(UITheme.TEXT_DARK);
        JLabel s = new JLabel(sub);   s.setFont(UITheme.F_SMALL);  s.setForeground(UITheme.TEXT_MID);
        txt.add(t); txt.add(s);
        p.add(ico,BorderLayout.WEST); p.add(txt,BorderLayout.CENTER);
        p.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { p.setBackground(new Color(245,250,246)); }
            public void mouseExited(MouseEvent e)  { p.setBackground(UITheme.WHITE); }
            public void mouseClicked(MouseEvent e) {
                switch(action) {
                    case "halls":  new HallManagementFrame(scheduler).setVisible(true); break;
                    case "avail":  new AvailabilityFrame(scheduler).setVisible(true);   break;
                    case "maint":  new MaintenanceFrame(scheduler).setVisible(true);    break;
                    case "logout":
                        if(JOptionPane.showConfirmDialog(SchedulerDashboard.this,"Logout?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
                            { dispose(); new LoginFrame().setVisible(true); }
                        break;
                }
            }
        });
        return p;
    }
}
