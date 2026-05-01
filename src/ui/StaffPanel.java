package ui;

import dao.StaffDAO;
import models.Staff;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import static ui.MainDashboard.*;

public class StaffPanel extends JPanel {

    private StaffDAO dao = new StaffDAO();
    private JTable table;
    private DefaultTableModel model;

    public StaffPanel() {
        setBackground(BG_DARK);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 28, 24, 28));
        buildUI();
        refresh();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("👨‍💼  Staff Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(FG_WHITE);
        header.add(title, BorderLayout.WEST);

        JButton btnAdd = makeAccentBtn("+ Add Staff");
        btnAdd.addActionListener(e -> showAddDialog());
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        ctrl.setOpaque(false); ctrl.add(btnAdd);
        header.add(ctrl, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Phone", "Role", "Salary (₹)", "Join Date", "Active"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
            public Class<?> getColumnClass(int c) { return c == 6 ? Boolean.class : String.class; }
        };
        table = new JTable(model);
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        styleScrollPane(scroll);
        add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actions.setOpaque(false);
        JButton btnEdit = makeSecBtn("✏ Edit");
        JButton btnDel  = makeDangerBtn("🗑 Delete");
        btnEdit.addActionListener(e -> showEditDialog());
        btnDel.addActionListener(e -> deleteSelected());
        actions.add(btnEdit); actions.add(btnDel);
        add(actions, BorderLayout.SOUTH);
    }

    public void refresh() {
        model.setRowCount(0);
        for (Staff s : dao.getAllStaff()) {
            model.addRow(new Object[]{s.getId(), s.getName(), s.getPhone(), s.getRole(),
                    String.format("%.2f", s.getSalary()),
                    s.getJoinDate() != null ? s.getJoinDate().toString() : "", s.isActive()});
        }
    }

    private void showAddDialog() {
        JDialog dlg = buildStaffDialog("Add Staff Member", null);
        dlg.setVisible(true);
    }

    private void showEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { showMsg("Select a staff member."); return; }
        Staff s = new Staff();
        s.setId(Integer.parseInt(model.getValueAt(row,0).toString()));
        s.setName(model.getValueAt(row,1).toString());
        s.setPhone(model.getValueAt(row,2).toString());
        s.setRole(model.getValueAt(row,3).toString());
        s.setSalary(Double.parseDouble(model.getValueAt(row,4).toString()));
        String jd = model.getValueAt(row,5).toString();
        if (!jd.isEmpty()) s.setJoinDate(Date.valueOf(jd));
        s.setActive((boolean) model.getValueAt(row, 6));
        buildStaffDialog("Edit Staff Member", s).setVisible(true);
    }

    private JDialog buildStaffDialog(String title, Staff existing) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        dlg.setSize(420, 400);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(CARD_BG);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false); form.setBorder(new EmptyBorder(20, 24, 10, 24));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL; gc.insets = new Insets(8, 0, 8, 10);

        JTextField tfName = field(); if (existing != null) tfName.setText(existing.getName());
        JTextField tfPhone = field(); if (existing != null) tfPhone.setText(existing.getPhone());
        JTextField tfRole = field(); if (existing != null) tfRole.setText(existing.getRole());
        JTextField tfSalary = field(); if (existing != null) tfSalary.setText(String.valueOf(existing.getSalary()));
        JTextField tfDate = field(); tfDate.setText(existing != null && existing.getJoinDate() != null
                ? existing.getJoinDate().toString() : LocalDate.now().toString());
        JCheckBox cbActive = new JCheckBox("Active");
        cbActive.setOpaque(false); cbActive.setForeground(FG_WHITE); cbActive.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        if (existing != null) cbActive.setSelected(existing.isActive()); else cbActive.setSelected(true);

        String[][] rows = {{"Name", null}, {"Phone", null}, {"Role", null}, {"Salary (₹)", null}, {"Join Date", null}, {"", null}};
        Component[] comps = {tfName, tfPhone, tfRole, tfSalary, tfDate, cbActive};
        String[] labels = {"Name", "Phone", "Role", "Salary (₹)", "Join Date (YYYY-MM-DD)", ""};

        for (int i = 0; i < labels.length; i++) {
            gc.gridy = i; gc.gridx = 0; gc.weightx = 0.35;
            JLabel l = new JLabel(labels[i]); l.setForeground(FG_WHITE); l.setFont(new Font("Segoe UI", Font.BOLD, 12));
            form.add(l, gc);
            gc.gridx = 1; gc.weightx = 0.65;
            form.add(comps[i], gc);
        }

        JButton save = makeAccentBtn(existing == null ? "Save" : "Update");
        save.addActionListener(e -> {
            try {
                Staff s = existing != null ? existing : new Staff();
                s.setName(tfName.getText().trim());
                s.setPhone(tfPhone.getText().trim());
                s.setRole(tfRole.getText().trim());
                s.setSalary(Double.parseDouble(tfSalary.getText().trim()));
                s.setJoinDate(Date.valueOf(tfDate.getText().trim()));
                s.setActive(cbActive.isSelected());
                boolean ok = existing == null ? dao.addStaff(s) : dao.updateStaff(s);
                if (ok) { refresh(); dlg.dispose(); }
            } catch (Exception ex) { JOptionPane.showMessageDialog(dlg, "Invalid input: " + ex.getMessage()); }
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER)); btnRow.setOpaque(false);
        btnRow.add(save);
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnRow, BorderLayout.SOUTH);
        return dlg;
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showMsg("Select a staff member."); return; }
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        int c = JOptionPane.showConfirmDialog(this, "Delete this staff member?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION && dao.deleteStaff(id)) refresh();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private void showMsg(String m) { JOptionPane.showMessageDialog(this, m); }

    private JTextField field() {
        JTextField f = new JTextField();
        f.setBackground(new Color(38,38,60)); f.setForeground(FG_WHITE); f.setCaretColor(ACCENT);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_C, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return f;
    }

    private void styleTable(JTable t) {
        t.setBackground(CARD_BG); t.setForeground(FG_WHITE); t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(36); t.setShowGrid(false);
        t.setSelectionBackground(SEL_BG); t.setSelectionForeground(ACCENT);
        t.getTableHeader().setBackground(new Color(22, 22, 40));
        t.getTableHeader().setForeground(FG_MUTED); t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.setFillsViewportHeight(true);
    }

    private void styleScrollPane(JScrollPane sp) {
        sp.setBorder(BorderFactory.createLineBorder(BORDER_C, 1, true));
        sp.getViewport().setBackground(CARD_BG);
    }

    private JButton makeAccentBtn(String t) {
        JButton b = new JButton(t) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,ACCENT,getWidth(),getHeight(),ACCENT2));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10); g2.dispose(); super.paintComponent(g);
            }
        };
        b.setForeground(Color.WHITE); b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(130, 36)); return b;
    }

    private JButton makeSecBtn(String t) {
        JButton b = new JButton(t);
        b.setForeground(FG_WHITE); b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setBackground(new Color(50,50,80));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_C, 1, true),
                BorderFactory.createEmptyBorder(6,12,6,12)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }

    private JButton makeDangerBtn(String t) {
        JButton b = new JButton(t);
        b.setForeground(new Color(255,100,100)); b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setBackground(new Color(60,20,20));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(120,40,40), 1, true),
                BorderFactory.createEmptyBorder(6,12,6,12)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }
}
