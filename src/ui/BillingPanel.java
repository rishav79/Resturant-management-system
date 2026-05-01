package ui;

import dao.BillingDAO;
import dao.OrderDAO;
import dao.TableDAO;
import models.Order;
import models.OrderItem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

import static ui.MainDashboard.*;

public class BillingPanel extends JPanel {

    private OrderDAO   orderDAO  = new OrderDAO();
    private BillingDAO billingDAO = new BillingDAO();
    private TableDAO   tableDAO  = new TableDAO();

    private JTable ordersTable;
    private DefaultTableModel ordersModel;

    // Bill form fields
    private JLabel lblSubtotal   = styledLabel("₹0.00");
    private JLabel lblTax        = styledLabel("₹0.00");
    private JLabel lblTotal      = styledLabel("₹0.00");
    private JSpinner spnTax      ;
    private JSpinner spnDiscount ;
    private JComboBox<String> cmbPayment;

    private int selectedOrderId = -1;

    public BillingPanel() {
        setBackground(BG_DARK);
        setLayout(new BorderLayout(16, 0));
        setBorder(new EmptyBorder(24, 28, 24, 28));
        buildUI();
        refresh();
    }

    private void buildUI() {
        // Header
        JLabel title = new JLabel("💳  Billing");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(FG_WHITE);
        title.setBorder(new EmptyBorder(0, 0, 16, 0));
        add(title, BorderLayout.NORTH);

        // Left: served orders
        JPanel leftPane = new JPanel(new BorderLayout(0, 10));
        leftPane.setOpaque(false);

        JLabel lOrders = new JLabel("Served / Active Orders");
        lOrders.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lOrders.setForeground(FG_MUTED);
        leftPane.add(lOrders, BorderLayout.NORTH);

        String[] cols = {"Order ID", "Table", "Status", "Date"};
        ordersModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        ordersTable = new JTable(ordersModel);
        styleTable(ordersTable);

        ordersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadBillPreview();
        });

        JScrollPane scroll = new JScrollPane(ordersTable);
        styleScrollPane(scroll);
        leftPane.add(scroll, BorderLayout.CENTER);

        // Right: bill details
        JPanel rightPane = buildBillPane();

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPane, rightPane);
        split.setOpaque(false); split.setDividerLocation(480); split.setBorder(null);
        split.setBackground(BG_DARK);
        add(split, BorderLayout.CENTER);
    }

    private JPanel buildBillPane() {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG); g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
                g2.setColor(BORDER_C); g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,16,16); g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(24, 24, 24, 24));

        card.add(sectionLabel("Bill Preview"));
        card.add(Box.createVerticalStrut(16));

        // Items area
        card.add(divider());
        card.add(Box.createVerticalStrut(8));

        // Subtotal
        card.add(billRow("Subtotal:", lblSubtotal));
        card.add(Box.createVerticalStrut(6));

        // Tax
        spnTax = new JSpinner(new SpinnerNumberModel(5.0, 0.0, 30.0, 0.5));
        styleSpinner(spnTax);
        spnTax.addChangeListener(e -> recalculate());
        card.add(billRow("Tax (%):", spnTax));
        card.add(Box.createVerticalStrut(6));

        // Discount
        spnDiscount = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 10000.0, 10.0));
        styleSpinner(spnDiscount);
        spnDiscount.addChangeListener(e -> recalculate());
        card.add(billRow("Discount (₹):", spnDiscount));
        card.add(Box.createVerticalStrut(6));

        card.add(divider());
        card.add(Box.createVerticalStrut(8));

        // Tax amount
        card.add(billRow("Tax Amount:", lblTax));
        card.add(Box.createVerticalStrut(6));

        // Total
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotal.setForeground(ACCENT);
        card.add(billRow("TOTAL:", lblTotal));
        card.add(Box.createVerticalStrut(16));

        card.add(divider());
        card.add(Box.createVerticalStrut(12));

        // Payment method
        cmbPayment = new JComboBox<>(new String[]{"cash", "card", "upi"});
        cmbPayment.setBackground(new Color(38,38,60)); cmbPayment.setForeground(FG_WHITE);
        cmbPayment.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(billRow("Payment:", cmbPayment));
        card.add(Box.createVerticalStrut(20));

        // Generate Bill button
        JButton btnBill = new JButton("💳  Generate Bill") {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,ACCENT,getWidth(),getHeight(),ACCENT2));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12); g2.dispose(); super.paintComponent(g);
            }
        };
        btnBill.setForeground(Color.WHITE); btnBill.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBill.setContentAreaFilled(false); btnBill.setBorderPainted(false); btnBill.setFocusPainted(false);
        btnBill.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBill.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46)); btnBill.setAlignmentX(LEFT_ALIGNMENT);
        btnBill.addActionListener(e -> generateBill());
        card.add(btnBill);

        return card;
    }

    public void refresh() {
        ordersModel.setRowCount(0);
        List<Order> orders = orderDAO.getActiveOrders();
        for (Order o : orders) {
            ordersModel.addRow(new Object[]{o.getId(), "Table " + o.getTableNumber(),
                    o.getStatus().toUpperCase(), o.getCreatedAt() != null ? o.getCreatedAt().toString() : ""});
        }
        selectedOrderId = -1;
        lblSubtotal.setText("₹0.00"); lblTax.setText("₹0.00"); lblTotal.setText("₹0.00");
    }

    private void loadBillPreview() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) return;
        selectedOrderId = Integer.parseInt(ordersModel.getValueAt(row, 0).toString());
        double subtotal = orderDAO.getOrderTotal(selectedOrderId);
        lblSubtotal.setText(String.format("₹%.2f", subtotal));
        recalculate();
    }

    private void recalculate() {
        try {
            double sub  = Double.parseDouble(lblSubtotal.getText().replace("₹", ""));
            double tax  = (Double) spnTax.getValue();
            double disc = (Double) spnDiscount.getValue();
            double taxAmt  = sub * tax / 100;
            double total   = sub + taxAmt - disc;
            lblTax.setText(String.format("₹%.2f", taxAmt));
            lblTotal.setText(String.format("₹%.2f", Math.max(total, 0)));
        } catch (Exception ignored) {}
    }

    private void generateBill() {
        if (selectedOrderId < 0) { showError("Select an order."); return; }
        if (billingDAO.billExists(selectedOrderId)) { showError("Bill already generated for this order."); return; }

        double sub  = Double.parseDouble(lblSubtotal.getText().replace("₹", ""));
        double tax  = (Double) spnTax.getValue();
        double disc = (Double) spnDiscount.getValue();
        double total = Double.parseDouble(lblTotal.getText().replace("₹", ""));
        String pm   = (String) cmbPayment.getSelectedItem();

        boolean ok = billingDAO.generateBill(selectedOrderId, sub, tax, disc, total, pm);
        if (ok) {
            orderDAO.updateOrderStatus(selectedOrderId, "billed");
            showBillReceipt(selectedOrderId, sub, tax, disc, total, pm);
            refresh();
        } else showError("Failed to generate bill.");
    }

    private void showBillReceipt(int orderId, double sub, double tax, double disc, double total, String pm) {
        String line32 = "================================";
        StringBuilder sb = new StringBuilder();
        sb.append("+").append(line32).append("+\n");
        sb.append("|      RestaurantPro             |\n");
        sb.append("+").append(line32).append("+\n");
        sb.append(String.format("|  Order ID  : %-18d |\n", orderId));
        sb.append("+").append(line32).append("+\n");
        List<OrderItem> items = orderDAO.getOrderItems(orderId);
        for (OrderItem oi : items) {
            String itemLine = String.format("%s x%d = Rs.%.2f", oi.getItemName(), oi.getQuantity(), oi.getSubtotal());
            sb.append(String.format("|  %-30s |\n", itemLine.length() > 30 ? itemLine.substring(0, 30) : itemLine));
        }
        sb.append("+").append(line32).append("+\n");
        sb.append(String.format("|  Subtotal   : Rs.%-14.2f |\n", sub));
        sb.append(String.format("|  Tax (%.1f%%) : Rs.%-14.2f |\n", tax, sub * tax / 100));
        sb.append(String.format("|  Discount   : Rs.%-14.2f |\n", disc));
        sb.append("+").append(line32).append("+\n");
        sb.append(String.format("|  TOTAL      : Rs.%-14.2f |\n", total));
        sb.append(String.format("|  Payment    : %-18s |\n", pm.toUpperCase()));
        sb.append("+").append(line32).append("+\n");
        sb.append("|      Thank you! Visit again!   |\n");
        sb.append("+").append(line32).append("+");

        JTextArea receipt = new JTextArea(sb.toString());
        receipt.setFont(new Font("Monospaced", Font.PLAIN, 13));
        receipt.setEditable(false);
        receipt.setBackground(CARD_BG);
        receipt.setForeground(FG_WHITE);

        JOptionPane.showMessageDialog(this, new JScrollPane(receipt), "Bill Receipt — Order #" + orderId,
                JOptionPane.PLAIN_MESSAGE);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private static JLabel styledLabel(String t) {
        JLabel l = new JLabel(t);
        l.setForeground(FG_WHITE); l.setFont(new Font("Segoe UI", Font.PLAIN, 14)); return l;
    }

    private JPanel billRow(String label, Component comp) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false); row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel l = new JLabel(label); l.setForeground(FG_MUTED); l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        row.add(l, BorderLayout.WEST); row.add(comp, BorderLayout.EAST); return row;
    }

    private JLabel sectionLabel(String t) {
        JLabel l = new JLabel(t); l.setFont(new Font("Segoe UI", Font.BOLD, 16));
        l.setForeground(FG_WHITE); l.setAlignmentX(LEFT_ALIGNMENT); return l;
    }

    private JSeparator divider() {
        JSeparator s = new JSeparator(); s.setForeground(BORDER_C); s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    private void styleSpinner(JSpinner sp) {
        sp.setBackground(new Color(38,38,60)); sp.setForeground(FG_WHITE);
        sp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sp.setPreferredSize(new Dimension(100, 30));
        ((JSpinner.DefaultEditor) sp.getEditor()).getTextField().setBackground(new Color(38,38,60));
        ((JSpinner.DefaultEditor) sp.getEditor()).getTextField().setForeground(FG_WHITE);
        ((JSpinner.DefaultEditor) sp.getEditor()).getTextField().setCaretColor(ACCENT);
    }

    private void styleTable(JTable t) {
        t.setBackground(CARD_BG); t.setForeground(FG_WHITE); t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(34); t.setShowGrid(false);
        t.setSelectionBackground(SEL_BG); t.setSelectionForeground(ACCENT);
        t.getTableHeader().setBackground(new Color(22, 22, 40));
        t.getTableHeader().setForeground(FG_MUTED); t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.setFillsViewportHeight(true);
    }

    private void styleScrollPane(JScrollPane sp) {
        sp.setBorder(BorderFactory.createLineBorder(BORDER_C, 1, true));
        sp.getViewport().setBackground(CARD_BG);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
