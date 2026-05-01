package ui;

import dao.TableDAO;
import models.Table;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

import static ui.MainDashboard.*;

public class TablePanel extends JPanel {

    private TableDAO dao = new TableDAO();
    private JTable table;
    private DefaultTableModel model;

    public TablePanel() {
        setBackground(BG_DARK);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 28, 24, 28));
        buildUI();
        refresh();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("🪑  Table Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(FG_WHITE);
        header.add(title, BorderLayout.WEST);

        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        ctrl.setOpaque(false);

        JButton btnAdd = makeAccentBtn("+ Add Table");
        btnAdd.addActionListener(e -> showAddDialog());
        ctrl.add(btnAdd);

        header.add(ctrl, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Grid + table display
        // Table list
        String[] cols = {"ID", "Table No.", "Capacity", "Status"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int col) {
                Component c = super.prepareRenderer(renderer, row, col);
                String status = model.getValueAt(row, 3).toString().toLowerCase();
                if (!isRowSelected(row)) {
                    switch (status) {
                        case "occupied" -> c.setBackground(new Color(100, 40, 40));
                        case "reserved" -> c.setBackground(new Color(60, 60, 20));
                        default         -> c.setBackground(new Color(30, 70, 40));
                    }
                }
                c.setForeground(FG_WHITE);
                return c;
            }
        };
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        styleScrollPane(scroll);
        add(scroll, BorderLayout.CENTER);

        // Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actions.setOpaque(false);

        JButton btnAvail    = makeSecBtn("✅ Mark Available");
        JButton btnOccupied = makeSecBtn("🔴 Mark Occupied");
        JButton btnReserve  = makeSecBtn("📌 Mark Reserved");
        JButton btnDelete   = makeDangerBtn("🗑 Delete");

        btnAvail.addActionListener(e -> updateStatus("available"));
        btnOccupied.addActionListener(e -> updateStatus("occupied"));
        btnReserve.addActionListener(e -> updateStatus("reserved"));
        btnDelete.addActionListener(e -> deleteSelected());

        actions.add(btnAvail); actions.add(btnOccupied); actions.add(btnReserve); actions.add(btnDelete);
        add(actions, BorderLayout.SOUTH);

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        legend.setOpaque(false);
        legend.add(legendItem(new Color(30, 70, 40),   "Available"));
        legend.add(legendItem(new Color(100, 40, 40),  "Occupied"));
        legend.add(legendItem(new Color(60, 60, 20),   "Reserved"));
        header.add(legend, BorderLayout.CENTER);
    }

    public void refresh() {
        model.setRowCount(0);
        List<Table> tables = dao.getAllTables();
        for (Table t : tables) {
            model.addRow(new Object[]{t.getId(), t.getTableNumber(), t.getCapacity(), t.getStatus()});
        }
    }

    private void showAddDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Table", true);
        dlg.setSize(360, 200);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(CARD_BG);
        dlg.setLayout(new GridBagLayout());

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL; gc.insets = new Insets(8, 16, 8, 16);

        JTextField tfNum = field("Table Number");
        JTextField tfCap = field("Capacity");

        gc.gridy = 0; gc.gridx = 0; gc.weightx = 0.4;
        dlg.add(lbl("Table No:"), gc);
        gc.gridx = 1; gc.weightx = 0.6;
        dlg.add(tfNum, gc);

        gc.gridy = 1; gc.gridx = 0; gc.weightx = 0.4;
        dlg.add(lbl("Capacity:"), gc);
        gc.gridx = 1; gc.weightx = 0.6;
        dlg.add(tfCap, gc);

        JButton save = makeAccentBtn("Add");
        save.addActionListener(e -> {
            try {
                int num = Integer.parseInt(tfNum.getText().trim());
                int cap = Integer.parseInt(tfCap.getText().trim());
                if (dao.addTable(num, cap)) { refresh(); dlg.dispose(); }
                else JOptionPane.showMessageDialog(dlg, "Table number already exists.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Enter valid numbers.");
            }
        });

        gc.gridy = 2; gc.gridx = 0; gc.gridwidth = 2;
        JPanel p = new JPanel(); p.setOpaque(false); p.add(save);
        dlg.add(p, gc);
        dlg.setVisible(true);
    }

    private void updateStatus(String status) {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a table."); return; }
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        if (dao.updateStatus(id, status)) refresh();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a table."); return; }
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        int c = JOptionPane.showConfirmDialog(this, "Delete this table?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION && dao.deleteTable(id)) refresh();
    }

    private JPanel legendItem(Color color, String label) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0)); p.setOpaque(false);
        JLabel sq = new JLabel("  ") { protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(color); g2.fillRoundRect(0,0,getWidth(),getHeight(),4,4); g2.dispose();
        }};
        sq.setPreferredSize(new Dimension(14, 14));
        JLabel lbl = new JLabel(label); lbl.setForeground(FG_MUTED); lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        p.add(sq); p.add(lbl);
        return p;
    }

    // ── Style helpers ─────────────────────────────────────────────────────────
    private JLabel lbl(String t) {
        JLabel l = new JLabel(t); l.setForeground(FG_WHITE); l.setFont(new Font("Segoe UI", Font.BOLD, 12)); return l;
    }

    private JTextField field(String tip) {
        JTextField f = new JTextField();
        f.setBackground(new Color(38,38,60)); f.setForeground(FG_WHITE); f.setCaretColor(ACCENT);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_C, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        f.setToolTipText(tip); return f;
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
        sp.getViewport().setBackground(CARD_BG); sp.setBackground(CARD_BG);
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
