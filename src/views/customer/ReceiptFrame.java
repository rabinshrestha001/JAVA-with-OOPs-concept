package views.customer;

import models.*;
import utils.FileHandler;
import views.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class ReceiptFrame extends JFrame {

    private final Customer customer;

    public ReceiptFrame(Customer customer, Booking booking) {
        this.customer = customer;
        setTitle("Receipt — " + booking.getBookingId());
        setMinimumSize(new Dimension(1000, 900));
        setSize(1000, 900);
        setLocationRelativeTo(null);
        setResizable(true);
        buildReceipt(booking);
    }

    public ReceiptFrame(Customer customer) {
        this.customer = customer;
        setTitle("View Receipt");
        setMinimumSize(new Dimension(1000, 900));
        setSize(1000, 900);
        setLocationRelativeTo(null);
        setResizable(true);

        List<Booking> list = FileHandler.loadBookingsByCustomer(customer.getUserId());
        if (list.isEmpty()) {
            JOptionPane.showMessageDialog(null,"No bookings found.","Receipt",JOptionPane.INFORMATION_MESSAGE);
            dispose(); return;
        }
        String[] opts = list.stream()
            .map(b -> b.getBookingId()+" | "+b.getHallType()+" | "+b.getBookingDate()+" ["+b.getStatus()+"]")
            .toArray(String[]::new);
        String chosen = (String) JOptionPane.showInputDialog(null,"Select booking:","View Receipt",
            JOptionPane.QUESTION_MESSAGE,null,opts,opts[0]);
        if (chosen==null) { dispose(); return; }
        String bid = chosen.split("\\|")[0].trim();
        Booking sel = list.stream().filter(b->b.getBookingId().equals(bid)).findFirst().orElse(null);
        if (sel!=null) buildReceipt(sel); else dispose();
    }

    private void buildReceipt(Booking b) {
        JPanel root = new JPanel(new BorderLayout(0,0));
        root.setBackground(UITheme.GREY_LIGHT);

        // Header
        JPanel hdr = new JPanel(new GridLayout(2,1,0,4));
        hdr.setBackground(UITheme.NAVY);
        hdr.setBorder(new EmptyBorder(18,20,18,20));
        JLabel t = new JLabel("  Hall Symphony Inc — Receipt", SwingConstants.CENTER);
        t.setFont(UITheme.F_HEAD2); t.setForeground(Color.WHITE);
        JLabel s = new JLabel("Official Booking Receipt", SwingConstants.CENTER);
        s.setFont(UITheme.F_SMALL); s.setForeground(new Color(160,195,235));
        hdr.add(t); hdr.add(s);
        root.add(hdr, BorderLayout.NORTH);

        // Receipt card
        JPanel card = new JPanel(new BorderLayout(0,16));
        card.setBackground(UITheme.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(16,18,16,18),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_CLR,1,true),
                new EmptyBorder(20,24,20,24))));

        // Rows
        JPanel rows = new JPanel(new GridLayout(0,2,0,12));
        rows.setBackground(UITheme.WHITE);

        Hall hall = FileHandler.findHallById(b.getHallId());
        String hallName = hall!=null ? hall.getHallType() : b.getHallType();

        addRow(rows,"Booking ID",   b.getBookingId(),    false);
        addRow(rows,"Customer ID",  customer.getUserId(), false);
        addRow(rows,"Name",         customer.getName(),   false);
        addRow(rows,"Hall",         hallName+" ("+b.getHallId()+")", false);
        addRow(rows,"Date",         b.getBookingDate(),   false);
        addRow(rows,"Start Time",   b.getStartTime(),     false);
        addRow(rows,"End Time",     b.getEndTime(),       false);
        addRow(rows,"Status",       b.getStatus(),        false);

        // Divider
        JSeparator sep = new JSeparator(); sep.setForeground(UITheme.BORDER_CLR);

        // Total cost highlighted
        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setBackground(new Color(235,248,240));
        totalRow.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.GREEN,1,true),
            new EmptyBorder(10,14,10,14)));
        JLabel tl = UITheme.boldLabel("Total Cost");
        JLabel tv = new JLabel("RM "+String.format("%.2f",b.getTotalCost()));
        tv.setFont(new Font("Segoe UI",Font.BOLD,18)); tv.setForeground(UITheme.GREEN_DARK);
        tv.setHorizontalAlignment(SwingConstants.RIGHT);
        totalRow.add(tl,BorderLayout.WEST); totalRow.add(tv,BorderLayout.EAST);

        card.add(rows, BorderLayout.CENTER);
        JPanel bot = new JPanel(new BorderLayout(0,10)); bot.setBackground(UITheme.WHITE);
        bot.add(sep,BorderLayout.NORTH); bot.add(totalRow,BorderLayout.CENTER);
        card.add(bot, BorderLayout.SOUTH);
        JPanel cardWrap = new JPanel(new GridBagLayout());
        cardWrap.setBackground(UITheme.GREY_LIGHT);
        card.setPreferredSize(new Dimension(560, 440));
        cardWrap.add(card);
        root.add(cardWrap, BorderLayout.CENTER);

        // Button
        JPanel btns = UITheme.btnRow(0);
        JButton btnClose = UITheme.button("  Close  ", UITheme.NAVY);
        btnClose.addActionListener(e->dispose());
        btns.add(btnClose);
        root.add(btns, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void addRow(JPanel p, String label, String value, boolean big) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.F_SMALL); lbl.setForeground(UITheme.TEXT_MID);
        JLabel val = new JLabel(value);
        val.setFont(big ? new Font("Segoe UI",Font.BOLD,15) : UITheme.F_BODY);
        val.setForeground(UITheme.TEXT_DARK);
        p.add(lbl); p.add(val);
    }
}
