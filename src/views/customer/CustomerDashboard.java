package views.customer;

import models.Customer;
import utils.FileHandler;
import views.LoginFrame;
import views.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class CustomerDashboard extends JFrame {
    private final Customer customer;

    public CustomerDashboard(Customer customer) {
        this.customer = customer;
        setTitle("Customer — " + customer.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 900));
        setSize(1000, 900);
        setLocationRelativeTo(null);
        setResizable(true);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.GREY_LIGHT);

        // Header
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(UITheme.NAVY);
        hdr.setBorder(new EmptyBorder(20, 30, 20, 30));
        JPanel hLeft = new JPanel(new GridLayout(2,1,0,4));
        hLeft.setBackground(UITheme.NAVY);
        JLabel hName = new JLabel("Welcome back, " + customer.getName() + "!");
        hName.setFont(new Font("Segoe UI", Font.BOLD, 20));
        hName.setForeground(Color.WHITE);
        JLabel hId = new JLabel("Customer ID: " + customer.getUserId() + "   ·   Hall Symphony Inc");
        hId.setFont(UITheme.F_SMALL);
        hId.setForeground(new Color(160,195,235));
        hLeft.add(hName); hLeft.add(hId);
        JLabel hIco = new JLabel("");
        hIco.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 38));
        hIco.setBorder(new EmptyBorder(0,0,0,8));
        hdr.add(hIco, BorderLayout.WEST);
        hdr.add(hLeft, BorderLayout.CENTER);
        root.add(hdr, BorderLayout.NORTH);

        // Grid of menu cards
        JPanel grid = new JPanel(new GridLayout(4, 2, 14, 14));
        grid.setBackground(UITheme.GREY_LIGHT);
        grid.setBorder(new EmptyBorder(20, 22, 10, 22));

        grid.add(card("", "Perform Booking",  "Select hall, date & time",        UITheme.NAVY_LIGHT, "booking"));
        grid.add(card("", "View My Bookings", "Upcoming & past bookings",         UITheme.TEAL,       "viewBookings"));
        grid.add(card("", "View Receipt",     "Booking payment details",          UITheme.PURPLE,     "receipt"));
        grid.add(card("", "Cancel Booking",   "Must cancel ≥ 3 days before",      UITheme.RED,        "cancel"));
        grid.add(card("",  "Raise Issue",      "Send complaint to manager",        UITheme.ORANGE,     "issue"));
        grid.add(card("", "Update Profile",   "Edit name, email & password",      UITheme.GREEN_DARK, "profile"));
        grid.add(new JLabel());
        grid.add(card("", "Logout",           "End your session",                 UITheme.GREY_DARK,  "logout"));

        // Wrap grid so cards don't stretch to fill full window
        JPanel gridWrap = new JPanel(new BorderLayout());
        gridWrap.setBackground(UITheme.GREY_LIGHT);
        grid.setPreferredSize(new Dimension(820, 560));
        grid.setMaximumSize(new Dimension(820, 560));
        gridWrap.add(grid, BorderLayout.NORTH);
        root.add(gridWrap, BorderLayout.CENTER);
        root.add(UITheme.footer("Hall Symphony Inc  ©  Customer Portal"), BorderLayout.SOUTH);
        setContentPane(root);
    }

    // Card button: white card with coloured left stripe + icon/title/subtitle
    private JPanel card(String emoji, String title, String subtitle, Color accent, String action) {
        JPanel outer = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 5, getHeight(), 4, 4);
                g2.dispose();
            }
        };
        outer.setBackground(UITheme.WHITE);
        outer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_CLR, 1, true),
            new EmptyBorder(16, 18, 16, 16)));
        outer.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel ico = new JLabel(emoji);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        ico.setBorder(new EmptyBorder(0, 0, 0, 14));

        JPanel txt = new JPanel(new GridLayout(2, 1, 0, 3));
        txt.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(UITheme.F_BOLD13);
        t.setForeground(UITheme.TEXT_DARK);
        JLabel s = new JLabel(subtitle);
        s.setFont(UITheme.F_SMALL);
        s.setForeground(UITheme.TEXT_MID);
        txt.add(t); txt.add(s);

        outer.add(ico, BorderLayout.WEST);
        outer.add(txt, BorderLayout.CENTER);

        // Hover effect
        outer.addMouseListener(new MouseAdapter() {
            Color orig = UITheme.WHITE;
            public void mouseEntered(MouseEvent e) { outer.setBackground(new Color(245, 247, 252)); }
            public void mouseExited(MouseEvent e)  { outer.setBackground(orig); }
            public void mouseClicked(MouseEvent e) { handleAction(action); }
        });
        return outer;
    }

    private void handleAction(String action) {
        switch (action) {
            case "booking":      new BookingFrame(customer).setVisible(true); break;
            case "viewBookings": new ViewBookingsFrame(customer).setVisible(true); break;
            case "receipt":      new ReceiptFrame(customer).setVisible(true); break;
            case "cancel":       new ViewBookingsFrame(customer, true).setVisible(true); break;
            case "issue":        new RaiseIssueFrame(customer).setVisible(true); break;
            case "profile":      openProfile(); break;
            case "logout":
                if (JOptionPane.showConfirmDialog(this, "Logout from your account?",
                    "Confirm Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
                    { dispose(); new LoginFrame().setVisible(true); }
                break;
        }
    }

    private void openProfile() {
        JTextField n = new JTextField(customer.getName());
        JTextField e = new JTextField(customer.getEmail());
        JTextField c = new JTextField(customer.getContactNo());
        JPasswordField p = new JPasswordField();
        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 10));
        panel.setBorder(new EmptyBorder(8,8,8,8));
        panel.add(UITheme.boldLabel("Full Name:")); panel.add(n);
        panel.add(UITheme.boldLabel("Email:"));     panel.add(e);
        panel.add(UITheme.boldLabel("Contact:"));   panel.add(c);
        panel.add(UITheme.boldLabel("New Password (leave blank to keep):")); panel.add(p);
        if (JOptionPane.showConfirmDialog(this, panel, "Update Profile", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            customer.setName(n.getText().trim());
            customer.setEmail(e.getText().trim());
            customer.setContactNo(c.getText().trim());
            String np = new String(p.getPassword()).trim();
            if (!np.isEmpty()) customer.setPassword(np);
            FileHandler.saveCustomer(customer);
            JOptionPane.showMessageDialog(this, "  Profile updated!");
        }
    }
}
