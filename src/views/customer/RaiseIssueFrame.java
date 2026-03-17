package views.customer;

import models.*;
import utils.FileHandler;
import views.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDate;

public class RaiseIssueFrame extends JFrame {

    private final Customer customer;
    private JTextArea txtDesc;

    public RaiseIssueFrame(Customer customer) {
        this.customer = customer;
        setTitle("Raise an Issue");
        setMinimumSize(new Dimension(1000, 900));
        setSize(1000, 900);
        setLocationRelativeTo(null);
        setResizable(true);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0,0));
        root.setBackground(UITheme.GREY_LIGHT);
        root.add(UITheme.header("⚠   Raise an Issue", "Describe your issue and we'll pass it to the Manager", UITheme.ORANGE), BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout(0,14));
        card.setBackground(UITheme.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(16,18,16,18),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_CLR,1,true),
                new EmptyBorder(20,24,20,24))));

        // Info row
        JPanel infoRow = new JPanel(new GridLayout(1,2,10,0));
        infoRow.setBackground(UITheme.GREY_LIGHT);
        infoRow.setBorder(new EmptyBorder(10,14,10,14));
        JLabel nm = UITheme.boldLabel("Customer: " + customer.getName());
        JLabel id = UITheme.mutedLabel("ID: " + customer.getUserId());
        infoRow.add(nm); infoRow.add(id);

        card.add(infoRow, BorderLayout.NORTH);

        JPanel mid = new JPanel(new BorderLayout(0,8));
        mid.setBackground(UITheme.WHITE);
        JLabel lbl = UITheme.boldLabel("Describe your issue:");
        txtDesc = new JTextArea(8, 30);
        txtDesc.setFont(UITheme.F_BODY);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_CLR,1,true),
            new EmptyBorder(8,10,8,10)));
        JScrollPane scroll = new JScrollPane(txtDesc);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_CLR,1,true));

        JLabel hint = UITheme.mutedLabel("Be as specific as possible — your issue ID will be provided on submission.");
        mid.add(lbl,BorderLayout.NORTH);
        mid.add(scroll,BorderLayout.CENTER);
        mid.add(hint,BorderLayout.SOUTH);
        card.add(mid,BorderLayout.CENTER);
        JPanel cardWrap = new JPanel(new GridBagLayout());
        cardWrap.setBackground(UITheme.GREY_LIGHT);
        card.setPreferredSize(new Dimension(660, 400));
        cardWrap.add(card);
        root.add(cardWrap,BorderLayout.CENTER);

        JPanel btns = UITheme.btnRow(12);
        JButton btnSub = UITheme.button("  Submit Issue", UITheme.ORANGE);
        JButton btnCan = UITheme.button("  Cancel",        UITheme.GREY_DARK);
        btns.add(btnSub); btns.add(btnCan);
        root.add(btns,BorderLayout.SOUTH);
        setContentPane(root);

        btnSub.addActionListener(e -> submit());
        btnCan.addActionListener(e -> dispose());
    }

    private void submit() {
        String desc = txtDesc.getText().trim();
        if (desc.isEmpty()) { JOptionPane.showMessageDialog(this,"Please describe your issue.","Validation",JOptionPane.WARNING_MESSAGE); return; }
        String id = FileHandler.generateIssueId();
        FileHandler.saveIssue(new Issue(id,customer.getUserId(),customer.getName(),"",desc,"In Progress",LocalDate.now().toString(),""));
        JOptionPane.showMessageDialog(this,
            "  Issue submitted!\n\nIssue ID: "+id+"\nStatus: In Progress\n\nThe Manager will review your issue.",
            "Submitted",JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}
