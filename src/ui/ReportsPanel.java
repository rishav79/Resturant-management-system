package ui;

import dao.BillingDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

import static ui.MainDashboard.*;

public class ReportsPanel extends JPanel {

    private BillingDAO dao = new BillingDAO();

    // Sales table
    private JTable salesTable;
    private DefaultTableModel salesModel;

    // Top items table
    private JTable itemsTable;
    private DefaultTableModel itemsModel;

    public ReportsPanel() {
        setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(24, 28, 24, 28));
        buildUI();
        refresh();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("📊  Reports & Analytics");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(FG_WHITE);
        header.add(title, BorderLayout.WEST);

        JButton btnRefresh = makeSecBtn("🔄 Refresh");
        btnRefresh.addActionListener(e -> refresh());
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        ctrl.setOpaque(false); ctrl.add(btnRefresh);
        header.add(ctrl, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Split into two report sections
        JPanel middle = new JPanel(new GridLayout(1, 2, 20, 0));
        middle.setOpaque(false);

        // ── Daily Sales ──────────────────────────────────────────────────────
        JPanel salesCard = makeCard();
        JLabel salesTitle = sectionLabel("📅  Daily Sales (Last 30 Days)");
        salesCard.add(salesTitle);
        salesCard.add(Box.createVerticalStrut(12));

        String[] sCols = {"Date", "Orders", "Revenue (₹)"};
        salesModel = new DefaultTableModel(sCols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        salesTable = new JTable(salesModel);
        styleTable(salesTable);
        JScrollPane sp1 = scroll(salesTable);
        salesCard.add(sp1);

        // ── Top Items ────────────────────────────────────────────────────────
        JPanel itemsCard = makeCard();
        JLabel itemsTitle = sectionLabel("🏆  Top Selling Items");
        itemsCard.add(itemsTitle);
        itemsCard.add(Box.createVerticalStrut(12));

        String[] iCols = {"Item Name", "Qty Sold", "Revenue (₹)"};
        itemsModel = new DefaultTableModel(iCols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        itemsTable = new JTable(itemsModel);
        styleTable(itemsTable);
        JScrollPane sp2 = scroll(itemsTable);
        itemsCard.add(sp2);

        middle.add(salesCard);
        middle.add(itemsCard);
        add(middle, BorderLayout.CENTER);

        // Summary bar (bottom)
        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 8));
        summary.setOpaque(false);
        summary.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_C),
                new EmptyBorder(8, 0, 0, 0)));

        JLabel note = new JLabel("💡  Revenue is calculated only for billed orders.");
        note.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        note.setForeground(FG_MUTED);
        summary.add(note);
        add(summary, BorderLayout.SOUTH);
    }

    public void refresh() {
        // Sales
        salesModel.setRowCount(0);
        List<String[]> sales = dao.getDailySalesReport();
        for (String[] row : sales) {
            double rev = row[2] != null ? Double.parseDouble(row[2]) : 0;
            salesModel.addRow(new Object[]{row[0], row[1], String.format("%.2f", rev)});
        }

        // Top Items
        itemsModel.setRowCount(0);
        List<String[]> items = dao.getTopItemsReport();
        for (String[] row : items) {
            double rev = row[2] != null ? Double.parseDouble(row[2]) : 0;
            itemsModel.addRow(new Object[]{row[0], row[1], String.format("%.2f", rev)});
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private JPanel makeCard() {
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
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        return card;
    }

    private JLabel sectionLabel(String t) {
        JLabel l = new JLabel(t); l.setFont(new Font("Segoe UI", Font.BOLD, 15));
        l.setForeground(FG_WHITE); l.setAlignmentX(LEFT_ALIGNMENT); return l;
    }

    private JScrollPane scroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_C, 1, true));
        sp.getViewport().setBackground(CARD_BG); sp.setBackground(CARD_BG);
        sp.setAlignmentX(LEFT_ALIGNMENT);
        return sp;
    }

    private void styleTable(JTable t) {
        t.setBackground(CARD_BG); t.setForeground(FG_WHITE); t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(34); t.setShowGrid(false);
        t.setSelectionBackground(SEL_BG); t.setSelectionForeground(ACCENT);
        t.getTableHeader().setBackground(new Color(22, 22, 40));
        t.getTableHeader().setForeground(FG_MUTED); t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.setFillsViewportHeight(true);
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_C));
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
}
