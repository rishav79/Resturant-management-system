package ui;

import dao.BillingDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * Login screen — the entry point of the application
 */
public class LoginFrame extends JFrame {

    private JTextField tfUser;
    private JPasswordField pfPass;
    private BillingDAO dao = new BillingDAO();

    // ── Brand colors ────────────────────────────────────────────────────────────
    private static final Color BG_DARK   = new Color(18, 18, 30);
    private static final Color CARD_BG   = new Color(28, 28, 46);
    private static final Color ACCENT    = new Color(255, 140, 50);   // warm orange
    private static final Color ACCENT2   = new Color(230, 80, 100);   // coral
    private static final Color FG_WHITE  = new Color(240, 240, 250);
    private static final Color FG_MUTED  = new Color(150, 150, 170);
    private static final Color FIELD_BG  = new Color(38, 38, 60);
    private static final Color BORDER_C  = new Color(60, 60, 90);

    public LoginFrame() {
        setTitle("Restaurant Management System — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        setBackground(BG_DARK);
        buildUI();
    }

    private void buildUI() {
        // Root panel with gradient background
        JPanel root = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, BG_DARK, getWidth(), getHeight(), new Color(30, 20, 50));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        root.setLayout(new GridBagLayout());
        setContentPane(root);

        // Card panel
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.setColor(BORDER_C);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 24, 24);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(40, 50, 40, 50));
        card.setPreferredSize(new Dimension(400, 460));

        // Logo / Icon area
        JLabel logo = new JLabel("🍽", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        logo.setAlignmentX(CENTER_ALIGNMENT);

        JLabel appName = new JLabel("RestaurantPro", SwingConstants.CENTER);
        appName.setFont(new Font("Segoe UI", Font.BOLD, 24));
        appName.setForeground(ACCENT);
        appName.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Management System", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(FG_MUTED);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        // Divider
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_C);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        // Username
        JLabel lUser = makeLabel("Username");
        tfUser = makeTextField();

        // Password
        JLabel lPass = makeLabel("Password");
        pfPass = new JPasswordField();
        styleField(pfPass);

        // Login button
        JButton btnLogin = new JButton("Sign In") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, ACCENT, getWidth(), getHeight(), ACCENT2);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnLogin.setAlignmentX(CENTER_ALIGNMENT);

        // Hover effect
        btnLogin.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnLogin.setOpaque(true); }
            public void mouseExited(MouseEvent e)  { btnLogin.setOpaque(false); }
        });

        // Hint label
        JLabel hint = new JLabel("Default: admin / admin123", SwingConstants.CENTER);
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(FG_MUTED);
        hint.setAlignmentX(CENTER_ALIGNMENT);

        // Action
        btnLogin.addActionListener(e -> doLogin());
        pfPass.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin(); }
        });

        // Assemble card
        card.add(logo);
        card.add(Box.createVerticalStrut(8));
        card.add(appName);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(24));
        card.add(sep);
        card.add(Box.createVerticalStrut(24));
        card.add(lUser);
        card.add(Box.createVerticalStrut(6));
        card.add(tfUser);
        card.add(Box.createVerticalStrut(16));
        card.add(lPass);
        card.add(Box.createVerticalStrut(6));
        card.add(pfPass);
        card.add(Box.createVerticalStrut(28));
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(12));
        card.add(hint);

        root.add(card);
    }

    private void doLogin() {
        String u = tfUser.getText().trim();
        String p = new String(pfPass.getPassword()).trim();
        if (u.isEmpty() || p.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }
        if (dao.verifyLogin(u, p)) {
            dispose();
            SwingUtilities.invokeLater(() -> new MainDashboard().setVisible(true));
        } else {
            showError("Invalid credentials. Please try again.");
            pfPass.setText("");
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Login Failed", JOptionPane.ERROR_MESSAGE);
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(FG_WHITE);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JTextField makeTextField() {
        JTextField f = new JTextField();
        styleField(f);
        return f;
    }

    private void styleField(JTextField f) {
        f.setBackground(FIELD_BG);
        f.setForeground(FG_WHITE);
        f.setCaretColor(ACCENT);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_C, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        f.setAlignmentX(CENTER_ALIGNMENT);
    }
}
