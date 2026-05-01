package ui;

import dao.OrderDAO;
import dao.MenuDAO;
import dao.TableDAO;
import models.Order;
import models.OrderItem;
import models.MenuItem;
import models.Table;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static ui.MainDashboard.*;

public class OrderPanel extends JPanel {

    private OrderDAO  orderDAO  = new OrderDAO();
    private MenuDAO   menuDAO   = new MenuDAO();
    private TableDAO  tableDAO  = new TableDAO();

    private JTable ordersTable;
    private DefaultTableModel ordersModel;
    private JComboBox<String> filterStatus;

    public OrderPanel() {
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

        JLabel title = new JLabel("🛒  Order Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(FG_WHITE);
        header.add(title, BorderLayout.WEST);

        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        ctrl.setOpaque(false);

        filterStatus = new JComboBox<>(new String[]{"All", "pending", "preparing", "served", "billed", "cancelled"});
        filterStatus.setBackground(new Color(38, 38, 60));
        filterStatus.setForeground(FG_WHITE);
        filterStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterStatus.addActionListener(e -> refresh());
        ctrl.add(new JLabel("Filter: ") {{ setForeground(FG_MUTED); setFont(new Font("Segoe UI", Font.PLAIN, 13)); }});
        ctrl.add(filterStatus);

        JButton btnNew = makeAccentBtn("+ New Order");
        btnNew.addActionListener(e -> showNewOrderDialog());
        ctrl.add(btnNew);

        header.add(ctrl, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Orders table
        String[] cols = {"Order ID", "Table", "Status", "Date & Time", "Notes"};
        ordersModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        ordersTable = new JTable(ordersModel);
        styleTable(ordersTable);

        JScrollPane scroll = new JScrollPane(ordersTable);
        styleScrollPane(scroll);
        add(scroll, BorderLayout.CENTER);

        // Action bar
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actions.setOpaque(false);

        JButton btnView     = makeSecBtn("👁 View Items");
        JButton btnPrepare  = makeSecBtn("🔥 Preparing");
        JButton btnServe    = makeSecBtn("✅ Mark Served");
        JButton btnCancel   = makeDangerBtn("✖ Cancel Order");

        btnView.addActionListener(e -> viewOrderItems());
        btnPrepare.addActionListener(e -> updateStatus("preparing"));
        btnServe.addActionListener(e -> updateStatus("served"));
        btnCancel.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this, "Cancel this order?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) updateStatus("cancelled");
        });

        actions.add(btnView); actions.add(btnPrepare); actions.add(btnServe); actions.add(btnCancel);
        add(actions, BorderLayout.SOUTH);
    }

    public void refresh() {
        ordersModel.setRowCount(0);
        String filter = filterStatus != null ? (String) filterStatus.getSelectedItem() : "All";
        List<Order> orders = orderDAO.getAllOrders();
        for (Order o : orders) {
            if (!"All".equals(filter) && !o.getStatus().equals(filter)) continue;
            ordersModel.addRow(new Object[]{
                o.getId(), "Table " + o.getTableNumber(), o.getStatus().toUpperCase(),
                o.getCreatedAt() != null ? o.getCreatedAt().toString() : "", o.getNotes()
            });
        }
    }

    private void showNewOrderDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "New Order", true);
        dlg.setSize(680, 560);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(CARD_BG);
        dlg.setLayout(new BorderLayout(12, 12));

        // Left: menu items
        JPanel leftPane = new JPanel(new BorderLayout(0, 8));
        leftPane.setOpaque(false);
        leftPane.setBorder(new EmptyBorder(16, 16, 8, 8));

        JLabel lMenu = lbl("Select Items");
        leftPane.add(lMenu, BorderLayout.NORTH);

        List<MenuItem> menuItems = menuDAO.getAvailableItems();
        String[] menuNames = menuItems.stream().map(m -> m.getName() + " ₹" + m.getPrice()).toArray(String[]::new);
        JList<String> itemList = new JList<>(menuNames);
        itemList.setBackground(new Color(38, 38, 60));
        itemList.setForeground(FG_WHITE);
        itemList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        itemList.setSelectionBackground(SEL_BG);
        itemList.setSelectionForeground(ACCENT);

        JScrollPane sp = new JScrollPane(itemList);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_C));
        sp.getViewport().setBackground(new Color(38, 38, 60));
        leftPane.add(sp, BorderLayout.CENTER);

        JPanel qtyRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        qtyRow.setOpaque(false);
        JLabel qtyLbl = new JLabel("Qty:"); qtyLbl.setForeground(FG_WHITE); qtyLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
        qtySpinner.setPreferredSize(new Dimension(60, 30));
        JButton btnAdd = makeAccentBtn("Add →");
        qtyRow.add(qtyLbl); qtyRow.add(qtySpinner); qtyRow.add(btnAdd);
        leftPane.add(qtyRow, BorderLayout.SOUTH);

        // Right: order summary
        JPanel rightPane = new JPanel(new BorderLayout(0, 8));
        rightPane.setOpaque(false);
        rightPane.setBorder(new EmptyBorder(16, 8, 8, 16));

        JLabel lOrder = lbl("Order Summary");
        rightPane.add(lOrder, BorderLayout.NORTH);

        String[] oCols = {"Item", "Qty", "Price"};
        DefaultTableModel orderModel = new DefaultTableModel(oCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable orderTable = new JTable(orderModel);
        styleTable(orderTable);
        JScrollPane sp2 = new JScrollPane(orderTable);
        sp2.setBorder(BorderFactory.createLineBorder(BORDER_C));
        sp2.getViewport().setBackground(CARD_BG);
        rightPane.add(sp2, BorderLayout.CENTER);

        JLabel totalLabel = new JLabel("Total: ₹0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        totalLabel.setForeground(ACCENT);
        rightPane.add(totalLabel, BorderLayout.SOUTH);

        // Table selector + notes
        JPanel bottomPane = new JPanel(new GridBagLayout());
        bottomPane.setOpaque(false);
        bottomPane.setBorder(new EmptyBorder(0, 16, 0, 16));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL; gc.insets = new Insets(4, 4, 4, 4);

        List<Table> tables = tableDAO.getAllTables();
        String[] tableNames = tables.stream().map(t -> "Table " + t.getTableNumber()).toArray(String[]::new);
        JComboBox<String> tableCmb = new JComboBox<>(tableNames);
        tableCmb.setBackground(new Color(38, 38, 60));
        tableCmb.setForeground(FG_WHITE);

        JTextField notesFld = new JTextField("Special instructions...");
        styleFieldPlain(notesFld);

        gc.gridy=0; gc.gridx=0; gc.weightx=0.3;
        bottomPane.add(lbl("Table:"), gc);
        gc.gridx=1; gc.weightx=0.7;
        bottomPane.add(tableCmb, gc);
        gc.gridy=1; gc.gridx=0; gc.weightx=0.3;
        bottomPane.add(lbl("Notes:"), gc);
        gc.gridx=1; gc.weightx=0.7;
        bottomPane.add(notesFld, gc);

        // Tracked items for placing
        List<OrderItem> cartItems = new ArrayList<>();
        double[] totalRef = {0};

        btnAdd.addActionListener(e -> {
            int idx = itemList.getSelectedIndex();
            if (idx < 0) { JOptionPane.showMessageDialog(dlg, "Select an item."); return; }
            MenuItem mi = menuItems.get(idx);
            int qty = (Integer) qtySpinner.getValue();
            cartItems.add(new OrderItem(mi.getId(), mi.getName(), qty, mi.getPrice()));
            orderModel.addRow(new Object[]{mi.getName(), qty, String.format("%.2f", qty * mi.getPrice())});
            totalRef[0] += qty * mi.getPrice();
            totalLabel.setText(String.format("Total: ₹%.2f", totalRef[0]));
        });

        JButton btnPlace = makeAccentBtn("Place Order");
        btnPlace.setPreferredSize(new Dimension(160, 40));
        btnPlace.addActionListener(e -> {
            if (cartItems.isEmpty()) { JOptionPane.showMessageDialog(dlg, "Add at least one item."); return; }
            int tableIdx = tableCmb.getSelectedIndex();
            if (tableIdx < 0) { JOptionPane.showMessageDialog(dlg, "Select a table."); return; }
            int tableId = tables.get(tableIdx).getId();
            String notes = notesFld.getText();
            int orderId = orderDAO.createOrder(tableId, notes);
            if (orderId > 0) {
                for (OrderItem oi : cartItems) {
                    orderDAO.addOrderItem(orderId, oi.getMenuItemId(), oi.getQuantity(), oi.getUnitPrice());
                }
                dlg.dispose();
                refresh();
                JOptionPane.showMessageDialog(this, "Order #" + orderId + " placed!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(dlg, "Failed to create order.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPane, rightPane);
        split.setOpaque(false); split.setDividerLocation(300); split.setBorder(null);
        split.setBackground(CARD_BG);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.setBorder(new EmptyBorder(0, 0, 12, 0));
        south.add(bottomPane, BorderLayout.CENTER);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER)); btnRow.setOpaque(false);
        btnRow.add(btnPlace);
        south.add(btnRow, BorderLayout.SOUTH);

        dlg.add(split, BorderLayout.CENTER);
        dlg.add(south, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void viewOrderItems() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an order."); return; }
        int orderId = Integer.parseInt(ordersModel.getValueAt(row, 0).toString());
        List<OrderItem> items = orderDAO.getOrderItems(orderId);
        double total = orderDAO.getOrderTotal(orderId);

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Order #" + orderId + " Items", true);
        dlg.setSize(450, 380);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(CARD_BG);

        String[] cols = {"Item", "Qty", "Unit Price", "Subtotal"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        for (OrderItem oi : items) {
            m.addRow(new Object[]{oi.getItemName(), oi.getQuantity(),
                    String.format("%.2f", oi.getUnitPrice()), String.format("%.2f", oi.getSubtotal())});
        }
        JTable t = new JTable(m); styleTable(t);
        JScrollPane sp = new JScrollPane(t); sp.setBorder(BorderFactory.createLineBorder(BORDER_C));
        sp.getViewport().setBackground(CARD_BG);

        JLabel tot = new JLabel(String.format("  Grand Total: ₹%.2f", total));
        tot.setFont(new Font("Segoe UI", Font.BOLD, 15)); tot.setForeground(ACCENT);
        tot.setBorder(new EmptyBorder(10, 10, 10, 10));

        dlg.add(sp, BorderLayout.CENTER);
        dlg.add(tot, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void updateStatus(String status) {
        int row = ordersTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an order."); return; }
        int orderId = Integer.parseInt(ordersModel.getValueAt(row, 0).toString());
        if (orderDAO.updateOrderStatus(orderId, status)) { refresh(); }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private JLabel lbl(String t) {
        JLabel l = new JLabel(t); l.setForeground(FG_WHITE); l.setFont(new Font("Segoe UI", Font.BOLD, 13)); return l;
    }

    private void styleFieldPlain(JTextField f) {
        f.setBackground(new Color(38,38,60)); f.setForeground(FG_WHITE); f.setCaretColor(ACCENT);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_C, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }

    private void styleTable(JTable t) {
        t.setBackground(CARD_BG); t.setForeground(FG_WHITE); t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(34); t.setShowGrid(false); t.setIntercellSpacing(new Dimension(0, 4));
        t.setSelectionBackground(SEL_BG); t.setSelectionForeground(ACCENT);
        t.getTableHeader().setBackground(new Color(22, 22, 40));
        t.getTableHeader().setForeground(FG_MUTED);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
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
                BorderFactory.createEmptyBorder(6,14,6,14)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }

    private JButton makeDangerBtn(String t) {
        JButton b = new JButton(t);
        b.setForeground(new Color(255,100,100)); b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setBackground(new Color(60,20,20));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(120,40,40), 1, true),
                BorderFactory.createEmptyBorder(6,14,6,14)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }
}
