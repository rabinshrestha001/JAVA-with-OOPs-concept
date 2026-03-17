package views;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

/**
 * UITheme — shared design system for all screens.
 * One place to control fonts, colours, and component styles.
 */
public class UITheme {

    // ── Colour palette ────────────────────────────────────────────────────────
    public static final Color NAVY        = new Color(18,  42,  82);
    public static final Color NAVY_LIGHT  = new Color(30,  65, 120);
    public static final Color BLUE_ACCENT = new Color(41, 128, 185);
    public static final Color GREEN       = new Color(39, 174,  96);
    public static final Color GREEN_DARK  = new Color(27, 120,  66);
    public static final Color RED         = new Color(192,  57,  43);
    public static final Color ORANGE      = new Color(211, 130,  18);
    public static final Color PURPLE      = new Color(103,  58, 183);
    public static final Color TEAL        = new Color(22,  160, 133);
    public static final Color GREY_DARK   = new Color( 80,  80,  90);
    public static final Color GREY_MED    = new Color(150, 155, 165);
    public static final Color GREY_LIGHT  = new Color(245, 246, 248);
    public static final Color WHITE       = Color.WHITE;
    public static final Color BORDER_CLR  = new Color(220, 225, 235);
    public static final Color TEXT_DARK   = new Color( 30,  35,  50);
    public static final Color TEXT_MID    = new Color( 90, 100, 115);

    // ── Fonts ─────────────────────────────────────────────────────────────────
    public static final Font  F_TITLE  = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font  F_HEAD2  = new Font("Segoe UI", Font.BOLD,  16);
    public static final Font  F_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font  F_BOLD13 = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font  F_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font  F_BTN    = new Font("Segoe UI", Font.BOLD,  13);

    /** Top header banner with title + subtitle */
    public static JPanel header(String title, String subtitle, Color bg) {
        JPanel p = new JPanel(new GridLayout(subtitle.isEmpty() ? 1 : 2, 1, 0, 4));
        p.setBackground(bg);
        p.setBorder(new EmptyBorder(22, 30, 18, 30));
        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(F_TITLE); t.setForeground(WHITE);
        p.add(t);
        if (!subtitle.isEmpty()) {
            JLabel s = new JLabel(subtitle, SwingConstants.CENTER);
            s.setFont(F_SMALL);
            s.setForeground(new Color(200, 215, 240));
            p.add(s);
        }
        return p;
    }

    /** Rounded filled button */
    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed()  ? bg.darker().darker()
                           : getModel().isRollover() ? bg.darker()
                           : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(F_BTN);
        b.setForeground(WHITE);
        b.setBackground(bg);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(11, 22, 11, 22));
        return b;
    }

    /** Outlined (ghost) button */
    public static JButton ghostBtn(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(F_BTN);
        b.setForeground(color);
        b.setBackground(WHITE);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 1, true),
            new EmptyBorder(9, 20, 9, 20)));
        return b;
    }

    /** Styled text field with rounded border */
    public static JTextField field(String placeholder) {
        JTextField f = new JTextField();
        f.setFont(F_BODY);
        f.setPreferredSize(new Dimension(0, 40));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            new EmptyBorder(6, 10, 6, 10)));
        return f;
    }

    /** Styled password field */
    public static JPasswordField pwField() {
        JPasswordField f = new JPasswordField();
        f.setFont(F_BODY);
        f.setPreferredSize(new Dimension(0, 40));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            new EmptyBorder(6, 10, 6, 10)));
        return f;
    }

    /** Styled combo box */
    public static JComboBox<String> combo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(F_BODY);
        c.setBackground(WHITE);
        c.setPreferredSize(new Dimension(0, 38));
        return c;
    }

    /** Bold label */
    public static JLabel boldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(F_BOLD13);
        l.setForeground(TEXT_DARK);
        return l;
    }

    /** Muted label */
    public static JLabel mutedLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(F_SMALL);
        l.setForeground(TEXT_MID);
        return l;
    }

    /** Card panel (white, rounded shadow border) */
    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            new EmptyBorder(20, 24, 20, 24)));
        return p;
    }

    /** Style a JTable consistently */
    public static void styleTable(JTable t, Color headerBg) {
        t.setFont(F_BODY);
        t.setRowHeight(32);
        t.setGridColor(new Color(230, 233, 240));
        t.setShowGrid(true);
        t.setSelectionBackground(new Color(210, 228, 255));
        t.setSelectionForeground(TEXT_DARK);
        t.setBackground(WHITE);
        JTableHeader th = t.getTableHeader();
        th.setFont(F_BOLD13);
        th.setBackground(headerBg);
        th.setForeground(WHITE);
        th.setPreferredSize(new Dimension(0, 36));
        th.setReorderingAllowed(false);
    }

    /** Horizontal separator line */
    public static JSeparator sep() {
        JSeparator s = new JSeparator();
        s.setForeground(BORDER_CLR);
        return s;
    }

    /** Footer bar */
    public static JPanel footer(String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
        p.setBackground(GREY_LIGHT);
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));
        JLabel l = new JLabel(text);
        l.setFont(F_SMALL);
        l.setForeground(GREY_MED);
        p.add(l);
        return p;
    }

    /** Button row panel */
    public static JPanel btnRow(int gap) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, gap, 12));
        p.setBackground(GREY_LIGHT);
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));
        return p;
    }
}
