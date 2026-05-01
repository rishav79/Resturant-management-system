package ui;

import dao.MenuDAO;
import models.MenuItem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

import static ui.MainDashboard.*;

public class MenuPanel extends JPanel {

    private MenuDAO dao = new MenuDAO();
    private JTable table;
    private DefaultTableModel model;
    private JTextField tfSearch;

    public MenuPanel() {
        setBackground(BG_DARK);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 28, 24, 28));
        buildUI();
        refresh();
    }

    private void buildUI() {
        // ── Header ──────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("🍽  Menu Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(FG_WHITE);
        header.add(title, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);

        tfSearch = new JTextField(16);
        styleField(tfSearch, "Search items...");
        tfSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refresh(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refresh(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refresh(); }
        });
        controls.add(tfSearch);

        JButton btnAdd = makeAccentBtn("+ Add Item");
        btnAdd.addActionListener(e -> showAddDialog());
        controls.add(btnAdd);

        JButton btnCat = makeSecondaryBtn("+ Category");
        btnCat.addActionListener(e -> showAddCategoryDialog());
        controls.add(btnCat);

        header.add(controls, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        add(Box.createVerticalStrut(16), BorderLayout.NORTH);

        // ── Table ───────────────────────────────────────────────────────────
        String[] cols = {"ID", "Name", "Category", "Price (₹)", "Description", "Available"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
            public Class<?> getColumnClass(int c) { return c == 5 ? Boolean.class : String.class; }
        };
        table = new JTable(model);
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        styleScrollPane(scroll);
        add(scroll, BorderLayout.CENTER);

        // ── Action bar ──────────────────────────────────────────────────────
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actions.setOpaque(false);

        JButton btnEdit = makeSecondaryBtn("✏ Edit");
        btnEdit.addActionListener(e -> showEditDialog());
        actions.add(btnEdit);

        JButton btnDel = makeDangerBtn("🗑 Delete");
        btnDel.addActionListener(e -> deleteSelected());
        actions.add(btnDel);

        add(actions, BorderLayout.SOUTH);
    }

    public void refresh() {
        model.setRowCount(0);
        String query = tfSearch != null ? tfSearch.getText().trim().toLowerCase() : "";
        List<MenuItem> items = dao.getAllItems();
        for (MenuItem m : items) {
            if (!query.isEmpty() && !m.getName().toLowerCase().contains(query) &&
                    !m.getCategoryName().toLowerCase().contains(query)) continue;
            model.addRow(new Object[]{m.getId(), m.getName(), m.getCategoryName(),
                    String.format("%.2f", m.getPrice()), m.getDescription(), m.isAvailable()});
        }
    }

    private void showAddDialog() {
        JDialog dlg = makeDialog("Add Menu Item", 420, 400);
        JPanel form = makeForm();

        JTextField name = field();
        JComboBox<String> cat = new JComboBox<>(dao.getAllCategories().toArray(new String[0]));
        styleCmb(cat);
        JTextField price = field();
        JTextField desc = field();
        JCheckBox avail = new JCheckBox("Available");
        styleChk(avail);

        addFormRow(form, "Name",        name);
        addFormRow(form, "Category",    cat);
        addFormRow(form, "Price (₹)",   price);
        addFormRow(form, "Description", desc);
        addFormRow(form, "",            avail);

        JButton save = makeAccentBtn("Save");
        save.addActionListener(e -> {
            try {
                MenuItem m = new MenuItem();
                m.setName(name.getText().trim());
                m.setCategoryName((String) cat.getSelectedItem());
                m.setPrice(Double.parseDouble(price.getText().trim()));
                m.setDescription(desc.getText().trim());
                m.setAvailable(avail.isSelected());
                if (dao.addItem(m)) { refresh(); dlg.dispose(); showSuccess("Item added!"); }
            } catch (Exception ex) { showError("Invalid input: " + ex.getMessage()); }
        });

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(wrap(save), BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void showEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Select a row to edit."); return; }
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        String curName = model.getValueAt(row, 1).toString();
        String curCat  = model.getValueAt(row, 2).toString();
        double curPrc  = Double.parseDouble(model.getValueAt(row, 3).toString());
        String curDesc = model.getValueAt(row, 4).toString();
        boolean curAvail = (boolean) model.getValueAt(row, 5);

        JDialog dlg = makeDialog("Edit Menu Item", 420, 400);
        JPanel form = makeForm();

        JTextField name = field(); name.setText(curName);
        JComboBox<String> cat = new JComboBox<>(dao.getAllCategories().toArray(new String[0]));
        styleCmb(cat); cat.setSelectedItem(curCat);
        JTextField price = field(); price.setText(String.valueOf(curPrc));
        JTextField desc = field(); desc.setText(curDesc);
        JCheckBox avail = new JCheckBox("Available"); avail.setSelected(curAvail); styleChk(avail);

        addFormRow(form, "Name",        name);
        addFormRow(form, "Category",    cat);
        addFormRow(form, "Price (₹)",   price);
        addFormRow(form, "Description", desc);
        addFormRow(form, "",            avail);

        JButton save = makeAccentBtn("Update");
        save.addActionListener(e -> {
            try {
                MenuItem m = new MenuItem();
                m.setId(id);
                m.setName(name.getText().trim());
                m.setCategoryName((String) cat.getSelectedItem());
                m.setPrice(Double.parseDouble(price.getText().trim()));
                m.setDescription(desc.getText().trim());
                m.setAvailable(avail.isSelected());
                if (dao.updateItem(m)) { refresh(); dlg.dispose(); showSuccess("Item updated!"); }
            } catch (Exception ex) { showError("Invalid input: " + ex.getMessage()); }
        });

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(wrap(save), BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Select a row to delete."); return; }
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        int c  = JOptionPane.showConfirmDialog(this, "Delete this item?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION && dao.deleteItem(id)) { refresh(); showSuccess("Item deleted."); }
    }

    private void showAddCategoryDialog() {
        String name = JOptionPane.showInputDialog(this, "Enter category name:");
        if (name != null && !name.trim().isEmpty()) {
            if (dao.addCategory(name.trim())) showSuccess("Category added!"); else showError("Category already exists.");
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────
    private JDialog makeDialog(String title, int w, int h) {
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        d.setSize(w, h);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());
        d.getContentPane().setBackground(CARD_BG);
        return d;
    }

    private JPanel makeForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(20, 24, 10, 24));
        return p;
    }

    private void addFormRow(JPanel form, String lbl, Component comp) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 0, 6, 10);

        // Count existing rows
        int row = form.getComponentCount() / 2;
        gc.gridy = row; gc.gridx = 0; gc.weightx = 0.3;
        JLabel l = new JLabel(lbl);
        l.setForeground(FG_WHITE);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        form.add(l, gc);

        gc.gridx = 1; gc.weightx = 0.7; gc.insets = new Insets(6, 0, 6, 0);
        form.add(comp, gc);
    }

    private JTextField field() {
        JTextField f = new JTextField();
        styleField(f, "");
        return f;
    }

    private void styleField(JTextField f, String placeholder) {
        f.setBackground(new Color(38, 38, 60));
        f.setForeground(FG_WHITE);
        f.setCaretColor(ACCENT);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_C, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        if (!placeholder.isEmpty()) f.setToolTipText(placeholder);
    }

    private void styleCmb(JComboBox<?> c) {
        c.setBackground(new Color(38, 38, 60));
        c.setForeground(FG_WHITE);
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    private void styleChk(JCheckBox c) {
        c.setOpaque(false);
        c.setForeground(FG_WHITE);
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    private JPanel wrap(JButton btn) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
        p.setOpaque(false);
        p.add(btn);
        return p;
    }

    private void styleTable(JTable t) {
        t.setBackground(CARD_BG);
        t.setForeground(FG_WHITE);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(36);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 4));
        t.setSelectionBackground(SEL_BG);
        t.setSelectionForeground(ACCENT);
        t.setGridColor(BORDER_C);
        t.getTableHeader().setBackground(new Color(22, 22, 40));
        t.getTableHeader().setForeground(FG_MUTED);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_C));
        t.setFillsViewportHeight(true);
        // Column widths
        t.getColumnModel().getColumn(0).setPreferredWidth(40);
        t.getColumnModel().getColumn(1).setPreferredWidth(160);
        t.getColumnModel().getColumn(2).setPreferredWidth(100);
        t.getColumnModel().getColumn(3).setPreferredWidth(80);
        t.getColumnModel().getColumn(4).setPreferredWidth(200);
        t.getColumnModel().getColumn(5).setPreferredWidth(70);
    }

    private void styleScrollPane(JScrollPane sp) {
        sp.setBorder(BorderFactory.createLineBorder(BORDER_C, 1, true));
        sp.getViewport().setBackground(CARD_BG);
        sp.setBackground(CARD_BG);
    }

    JButton makeAccentBtn(String t) {
        JButton b = new JButton(t) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,ACCENT,getWidth(),getHeight(),ACCENT2));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.dispose(); super.paintComponent(g);
            }
        };
        b.setForeground(Color.WHITE); b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(120, 36));
        return b;
    }

    JButton makeSecondaryBtn(String t) {
        JButton b = new JButton(t);
        b.setForeground(FG_WHITE); b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setBackground(new Color(50, 50, 80));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_C, 1, true),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    JButton makeDangerBtn(String t) {
        JButton b = new JButton(t);
        b.setForeground(new Color(255, 100, 100)); b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setBackground(new Color(60, 20, 20));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(120, 40, 40), 1, true),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
