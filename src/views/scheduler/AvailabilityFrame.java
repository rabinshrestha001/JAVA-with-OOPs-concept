package views.scheduler;

import models.*;
import utils.FileHandler;
import views.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AvailabilityFrame extends JFrame {

    private final Scheduler scheduler;
    private JComboBox<String> cmbHall;
    private JTextField txtStart, txtEnd, txtRemarks;
    private JTable table;
    private DefaultTableModel model;
    private List<Hall> halls;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final Color ACCENT = new Color(20, 90, 160);

    public AvailabilityFrame(Scheduler scheduler) {
        this.scheduler = scheduler;
        setTitle("Hall Availability Schedule");
        setMinimumSize(new Dimension(1500, 900));
        setSize(1500, 900);
        setLocationRelativeTo(null);
        setResizable(true);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.GREY_LIGHT);
        root.add(UITheme.header("  Hall Availability Schedule","Set halls as available for customer booking",ACCENT),BorderLayout.NORTH);

        // ── Form card ─────────────────────────────────────────────────────────
        JPanel formCard = new JPanel(new BorderLayout(0,14));
        formCard.setBackground(UITheme.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(14,14,14,7),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_CLR,1,true),
                new EmptyBorder(20,22,20,22))));

        JLabel ct = new JLabel("  New Availability Entry");
        ct.setFont(UITheme.F_HEAD2); ct.setForeground(ACCENT);
        formCard.add(ct, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.fill=GridBagConstraints.HORIZONTAL; g.insets=new Insets(8,4,8,4);

        halls = FileHandler.loadAllHalls();
        cmbHall = UITheme.combo(halls.stream().map(h->h.getHallId()+" — "+h.getHallType()+" (Cap: "+h.getCapacity()+")").toArray(String[]::new));
        if (halls.isEmpty()) cmbHall = UITheme.combo(new String[]{"No halls found"});

        String now = LocalDateTime.now().format(FMT);
        String end = LocalDateTime.now().plusHours(2).format(FMT);
        txtStart   = UITheme.field(""); txtStart.setText(now);
        txtEnd     = UITheme.field(""); txtEnd.setText(end);
        txtRemarks = UITheme.field(""); txtRemarks.setText("Available for booking");

        addRow(form,g,0,"Select Hall:",cmbHall);
        addRow(form,g,1,"Start (YYYY-MM-DD HH:MM):",txtStart);
        addRow(form,g,2,"End   (YYYY-MM-DD HH:MM):",txtEnd);
        addRow(form,g,3,"Remarks (optional):",txtRemarks);

        JLabel note = new JLabel("⚠  Start date/time must be today or in the future");
        note.setFont(UITheme.F_SMALL); note.setForeground(UITheme.ORANGE);
        g.gridx=0;g.gridy=4;g.gridwidth=2; form.add(note,g);

        JButton btnSave = UITheme.button("  Save Availability", UITheme.GREEN_DARK);
        g.gridy=5; g.insets=new Insets(14,4,4,4); form.add(btnSave,g);
        btnSave.addActionListener(e->save());
        formCard.add(form,BorderLayout.CENTER);

        // ── Table card ────────────────────────────────────────────────────────
        JPanel tblCard = new JPanel(new BorderLayout(0,10));
        tblCard.setBackground(UITheme.WHITE);
        tblCard.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(14,7,14,14),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_CLR,1,true),
                new EmptyBorder(16,16,16,16))));

        JLabel tt = new JLabel("  Saved Availability Schedules");
        tt.setFont(UITheme.F_HEAD2); tt.setForeground(ACCENT);
        tblCard.add(tt,BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Sched ID","Hall ID","Start","End","Remarks"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        table = new JTable(model);
        UITheme.styleTable(table, ACCENT);
        tblCard.add(new JScrollPane(table),BorderLayout.CENTER);

        JPanel tbtns = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        tbtns.setBackground(UITheme.WHITE);
        JButton btnDel = UITheme.button("  Delete Selected", UITheme.RED);
        JButton btnRef = UITheme.button("  Refresh",         UITheme.GREY_DARK);
        btnDel.addActionListener(e->deleteSelected());
        btnRef.addActionListener(e->loadTable());
        tbtns.add(btnRef); tbtns.add(btnDel);
        tblCard.add(tbtns,BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formCard, tblCard);
        split.setDividerLocation(650); split.setBorder(null);
        root.add(split,BorderLayout.CENTER);

        JPanel btns = UITheme.btnRow(0);
        JButton btnClose = UITheme.button("  ✖  Close  ", UITheme.GREY_DARK);
        btnClose.addActionListener(e->dispose());
        btns.add(btnClose);
        root.add(btns,BorderLayout.SOUTH);

        setContentPane(root);
        loadTable();
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String label, JComponent comp) {
        JLabel l = UITheme.boldLabel(label);
        g.gridx=0;g.gridy=row;g.weightx=0.38;g.gridwidth=1;g.insets=new Insets(8,4,8,4); p.add(l,g);
        g.gridx=1;g.weightx=0.62; p.add(comp,g);
    }

    private void save() {
        if (halls.isEmpty()) return;
        String s=txtStart.getText().trim(), e=txtEnd.getText().trim(), rem=txtRemarks.getText().trim();
        LocalDateTime sd, ed;
        try{ sd=LocalDateTime.parse(s,FMT); } catch(Exception ex){ JOptionPane.showMessageDialog(this," Invalid Start format.\nUse: YYYY-MM-DD HH:MM","Error",JOptionPane.ERROR_MESSAGE); return; }
        try{ ed=LocalDateTime.parse(e,FMT); } catch(Exception ex){ JOptionPane.showMessageDialog(this," Invalid End format.\nUse: YYYY-MM-DD HH:MM","Error",JOptionPane.ERROR_MESSAGE); return; }
        if(sd.isBefore(LocalDateTime.now())){ JOptionPane.showMessageDialog(this," Start cannot be in the past!\n\nNow:        "+LocalDateTime.now().format(FMT)+"\nEntered: "+s,"Past Date",JOptionPane.ERROR_MESSAGE); return; }
        if(!ed.isAfter(sd)){ JOptionPane.showMessageDialog(this," End must be after Start.","Validation",JOptionPane.ERROR_MESSAGE); return; }
        Hall h=halls.get(cmbHall.getSelectedIndex());
        String id=FileHandler.generateScheduleId();
        FileHandler.saveSchedule(new HallSchedule(id,h.getHallId(),s,e,rem.isEmpty()?"Available for booking":rem,"AVAILABILITY"));
        JOptionPane.showMessageDialog(this," Saved!\n\nSchedule ID: "+id+"\nHall: "+h.getHallType()+"\nFrom: "+s+"\nTo:   "+e,"Saved",JOptionPane.INFORMATION_MESSAGE);
        txtStart.setText(LocalDateTime.now().format(FMT));
        txtEnd.setText(LocalDateTime.now().plusHours(2).format(FMT));
        loadTable();
    }

    private void deleteSelected() {
        int row=table.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(this,"Select a schedule first.","No Selection",JOptionPane.WARNING_MESSAGE);return;}
        String id=(String)model.getValueAt(row,0);
        if(JOptionPane.showConfirmDialog(this,"Delete schedule "+id+"?","Confirm",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)==JOptionPane.YES_OPTION){
            List<HallSchedule> all=FileHandler.loadAllSchedules();
            all.removeIf(x->x.getScheduleId().equals(id));
            java.util.List<String> lines=new java.util.ArrayList<>();
            for(HallSchedule x:all) lines.add(x.toFileString());
            try{java.nio.file.Files.write(java.nio.file.Paths.get("data/schedules.txt"),lines);}catch(Exception ex){ex.printStackTrace();}
            loadTable();
        }
    }

    private void loadTable() {
        model.setRowCount(0);
        for(HallSchedule hs:FileHandler.loadAllSchedules())
            if("AVAILABILITY".equals(hs.getScheduleType()))
                model.addRow(new Object[]{hs.getScheduleId(),hs.getHallId(),hs.getStartDateTime(),hs.getEndDateTime(),hs.getRemarks()});
    }
}
