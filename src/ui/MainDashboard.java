package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * Main dashboard with sidebar navigation and content switching
 */
public class MainDashboard extends JFrame {

    // ── Brand colors ─────────────────────────────────────────────────────────
    public static final Color BG_DARK   = new Color(18, 18, 30);
    public static final Color SIDEBAR   = new Color(22, 22, 38);
    public static final Color CARD_BG   = new Color(28, 28, 46);
    public static final Color ACCENT    = new Color(255, 140, 50);
    public static final Color ACCENT2   = new Color(230, 80, 100);
    public static final Color FG_WHITE  = new Color(240, 240, 250);
    public static final Color FG_MUTED  = new Color(150, 150, 170);
    public static final Color BORDER_C  = new Color(60, 60, 90);
    public static final Color SEL_BG    = new Color(255, 140, 50, 40);

    private JPanel contentPanel;
    private CardLayout cardLayout;

    // Panel instances (lazy-loaded)
    private MenuPanel    menuPanel;
    private OrderPanel   orderPanel;
    private TablePanel   tablePanel;
    private StaffPanel   staffPanel;
    private BillingPanel billingPanel;
    private ReportsPanel reportsPanel;

    public MainDashboard() {
        setTitle("RestaurantPro — Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1024, 640));
        setLocationRelativeTo(null);
        setBackground(BG_DARK);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_DARK);
        setContentPane(root);

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildContent(), BorderLayout.CENTER);
    }

    // ─── Sidebar ──────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(SIDEBAR);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // right border
                g2.setColor(BORDER_C);
                g2.drawLine(getWidth()-1, 0, getWidth()-1, getHeight());
                g2.dispose();
            }
        };
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Brand header
        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(28, 24, 20, 24));
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        JLabel icon = new JLabel("🍽");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
        icon.setAlignmentX(LEFT_ALIGNMENT);

        JLabel name = new JLabel("RestaurantPro");
        name.setFont(new Font("Segoe UI", Font.BOLD, 16));
        name.setForeground(ACCENT);
        name.setAlignmentX(LEFT_ALIGNMENT);

        JLabel ver = new JLabel("v1.0 Management Suite");
        ver.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        ver.setForeground(FG_MUTED);
        ver.setAlignmentX(LEFT_ALIGNMENT);

        brand.add(icon);
        brand.add(Box.createVerticalStrut(6));
        brand.add(name);
        brand.add(ver);
        sidebar.add(brand);

        // Separator
        sidebar.add(makeSepLine());
        sidebar.add(Box.createVerticalStrut(10));

        // Nav items
        String[][] navItems = {
            {"🏠", "Dashboard",  "home"},
            {"🍽",  "Menu",       "menu"},
            {"🛒",  "Orders",     "orders"},
            {"🪑",  "Tables",     "tables"},
            {"👨‍💼", "Staff",      "staff"},
            {"💳",  "Billing",    "billing"},
            {"📊",  "Reports",    "reports"}
        };

        ButtonGroup bg = new ButtonGroup();
        boolean first = true;
        for (String[] item : navItems) {
            JToggleButton btn = makeNavButton(item[0], item[1], item[2]);
            bg.add(btn);
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(2));
            if (first) { btn.setSelected(true); first = false; }
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(makeSepLine());
        sidebar.add(Box.createVerticalStrut(8));

        // Logout
        JButton logout = new JButton("  🔐  Logout");
        styleLogout(logout);
        logout.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });
        sidebar.add(logout);

        return sidebar;
    }

    private JToggleButton makeNavButton(String emoji, String label, String card) {
        JToggleButton btn = new JToggleButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected()) {
                    g2.setColor(SEL_BG);
                    g2.fillRoundRect(8, 2, getWidth()-16, getHeight()-4, 10, 10);
                    g2.setColor(ACCENT);
                    g2.fillRoundRect(4, 8, 3, getHeight()-16, 3, 3);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(255,255,255,12));
                    g2.fillRoundRect(8, 2, getWidth()-16, getHeight()-4, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setText("  " + emoji + "  " + label);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(FG_WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        btn.addActionListener(e -> showPanel(card));
        return btn;
    }

    private void styleLogout(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(new Color(255, 100, 100));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setBorder(new EmptyBorder(0, 24, 0, 0));
    }

    private Component makeSepLine() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_C);
        sep.setBackground(BORDER_C);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    // ─── Content area ─────────────────────────────────────────────────────────
    private JPanel buildContent() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_DARK);

        // Add all sub-panels
        contentPanel.add(buildHomePanel(), "home");

        menuPanel    = new MenuPanel();
        orderPanel   = new OrderPanel();
        tablePanel   = new TablePanel();
        staffPanel   = new StaffPanel();
        billingPanel = new BillingPanel();
        reportsPanel = new ReportsPanel();

        contentPanel.add(menuPanel,    "menu");
        contentPanel.add(orderPanel,   "orders");
        contentPanel.add(tablePanel,   "tables");
        contentPanel.add(staffPanel,   "staff");
        contentPanel.add(billingPanel, "billing");
        contentPanel.add(reportsPanel, "reports");

        return contentPanel;
    }

    private void showPanel(String name) {
        // Refresh data on each visit
        switch (name) {
            case "menu"    -> menuPanel.refresh();
            case "orders"  -> orderPanel.refresh();
            case "tables"  -> tablePanel.refresh();
            case "staff"   -> staffPanel.refresh();
            case "billing" -> billingPanel.refresh();
            case "reports" -> reportsPanel.refresh();
        }
        cardLayout.show(contentPanel, name);
    }

    // ─── Home / Dashboard panel ───────────────────────────────────────────────
    private JPanel buildHomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Header
        JLabel title = new JLabel("Welcome to RestaurantPro");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(FG_WHITE);

        JLabel sub = new JLabel("Select a module from the sidebar to get started.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(FG_MUTED);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(sub);

        // Stats grid (decorative)
        JPanel statsGrid = new JPanel(new GridLayout(2, 3, 20, 20));
        statsGrid.setOpaque(false);
        statsGrid.setBorder(new EmptyBorder(30, 0, 0, 0));

        String[][] stats = {
            {"🍽", "Menu Management",   "Manage food items & categories"},
            {"🛒", "Order Management",  "Place & track customer orders"},
            {"🪑", "Table Management",  "Monitor table availability"},
            {"👨‍💼", "Staff Management", "Manage staff records"},
            {"💳", "Billing",           "Generate bills & payments"},
            {"📊", "Reports",           "View sales & analytics"}
        };

        for (String[] s : stats) {
            statsGrid.add(makeHomeCard(s[0], s[1], s[2]));
        }

        panel.add(header, BorderLayout.NORTH);
        panel.add(statsGrid, BorderLayout.CENTER);
        return panel;
    }

    private JPanel makeHomeCard(String emoji, String title, String desc) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(BORDER_C);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel icoLbl = new JLabel(emoji);
        icoLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        icoLbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel tLbl = new JLabel(title);
        tLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tLbl.setForeground(FG_WHITE);
        tLbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel dLbl = new JLabel("<html>" + desc + "</html>");
        dLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dLbl.setForeground(FG_MUTED);
        dLbl.setAlignmentX(LEFT_ALIGNMENT);

        card.add(icoLbl);
        card.add(Box.createVerticalStrut(12));
        card.add(tLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(dLbl);

        // Hover highlight
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT, 1, true),
                new EmptyBorder(23, 23, 23, 23))); }
            public void mouseExited(MouseEvent e) { card.setBorder(new EmptyBorder(24, 24, 24, 24)); }
        });

        return card;
    }
}
