package views.manager;

import models.Manager;
import views.LoginFrame;
import views.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class ManagerDashboard extends JFrame {
    private final Manager manager;

    public ManagerDashboard(Manager manager) {
        this.manager = manager;
        setTitle("Manager — " + manager.getName());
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
        hdr.setBackground(new Color(120, 30, 0));
        hdr.setBorder(new EmptyBorder(20, 28, 20, 28));
        JLabel ico = new JLabel("");
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 38));
        ico.setBorder(new EmptyBorder(0,0,0,14));
        JPanel htxt = new JPanel(new GridLayout(2,1,0,4));
        htxt.setBackground(new Color(120,30,0));
        JLabel ht = new JLabel("Manager Panel");
        ht.setFont(new Font("Segoe UI", Font.BOLD, 20)); ht.setForeground(Color.WHITE);
        JLabel hs = new JLabel("Welcome, " + manager.getName() + "   [" + manager.getUserId() + "]");
        hs.setFont(UITheme.F_SMALL); hs.setForeground(new Color(255,200,180));
        htxt.add(ht); htxt.add(hs);
        hdr.add(ico, BorderLayout.WEST); hdr.add(htxt, BorderLayout.CENTER);
        root.add(hdr, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 14, 14));
        grid.setBackground(UITheme.GREY_LIGHT);
        grid.setBorder(new EmptyBorder(30, 28, 14, 28));

        grid.add(card("", "Sales Dashboard",  "View weekly, monthly & yearly revenue",  new Color(150,60,0),  "sales"));
        grid.add(card("",  "Issue Management", "Handle and respond to customer issues",  UITheme.RED,          "issues"));

        JPanel logout = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        logout.setBackground(UITheme.GREY_LIGHT);
        JButton btnOut = UITheme.button("     Logout  ", UITheme.GREY_DARK);
        btnOut.addActionListener(e -> {
            if(JOptionPane.showConfirmDialog(this,"Logout?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
                { dispose(); new LoginFrame().setVisible(true); }
        });
        logout.add(btnOut);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.GREY_LIGHT);
        grid.setPreferredSize(new Dimension(820, 340));
        center.add(grid, BorderLayout.NORTH);
        center.add(logout, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);
        root.add(UITheme.footer("Hall Symphony Inc  ©  Manager Portal"), BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JPanel card(String emoji, String title, String sub, Color accent, String action) {
        JPanel p = new JPanel(new BorderLayout(0,10)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2=(Graphics2D)g.create();
                g2.setColor(accent); g2.fillRoundRect(0,0,5,getHeight(),4,4); g2.dispose();
            }
        };
        p.setBackground(UITheme.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER_CLR,1,true),new EmptyBorder(28,20,28,18)));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JLabel ico = new JLabel(emoji,SwingConstants.CENTER); ico.setFont(new Font("Segoe UI Emoji",Font.PLAIN,40));
        JPanel bot = new JPanel(new GridLayout(2,1,0,5)); bot.setOpaque(false);
        JLabel t = new JLabel(title,SwingConstants.CENTER); t.setFont(UITheme.F_BOLD13); t.setForeground(UITheme.TEXT_DARK);
        JLabel s = new JLabel("<html><center>"+sub+"</center></html>",SwingConstants.CENTER); s.setFont(UITheme.F_SMALL); s.setForeground(UITheme.TEXT_MID);
        bot.add(t); bot.add(s);
        p.add(ico,BorderLayout.CENTER); p.add(bot,BorderLayout.SOUTH);
        p.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { p.setBackground(new Color(255,248,244)); }
            public void mouseExited(MouseEvent e)  { p.setBackground(UITheme.WHITE); }
            public void mouseClicked(MouseEvent e) {
                if("sales".equals(action)) new SalesDashboardFrame(manager).setVisible(true);
                else                       new IssueManagementFrame(manager).setVisible(true);
            }
        });
        return p;
    }
}
