import db.DBConnection;
import ui.LoginFrame;

import javax.swing.*;

/**
 * Application entry point — Restaurant Management System
 * Stack: Java + Java Swing + MySQL + JDBC
 */
public class Main {
    public static void main(String[] args) {
        // Verify DB connection before launching UI
        if (DBConnection.getConnection() == null) {
            JOptionPane.showMessageDialog(null,
                "❌ Could not connect to the database.\n\n" +
                "Please ensure:\n" +
                "  1. MySQL is running\n" +
                "  2. Database 'restaurant_db' exists (run setup.sql)\n" +
                "  3. Credentials in DBConnection.java are correct",
                "Database Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Apply FlatLaf-style tweaks via UIManager for a modern look
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Override key Swing defaults for dark theming
        UIManager.put("OptionPane.background",         new java.awt.Color(28, 28, 46));
        UIManager.put("Panel.background",              new java.awt.Color(28, 28, 46));
        UIManager.put("OptionPane.messageForeground",  new java.awt.Color(240, 240, 250));
        UIManager.put("Button.background",             new java.awt.Color(50, 50, 80));
        UIManager.put("Button.foreground",             new java.awt.Color(240, 240, 250));
        UIManager.put("TextField.background",          new java.awt.Color(38, 38, 60));
        UIManager.put("TextField.foreground",          new java.awt.Color(240, 240, 250));
        UIManager.put("ComboBox.background",           new java.awt.Color(38, 38, 60));
        UIManager.put("ComboBox.foreground",           new java.awt.Color(240, 240, 250));
        UIManager.put("Table.background",              new java.awt.Color(28, 28, 46));
        UIManager.put("Table.foreground",              new java.awt.Color(240, 240, 250));
        UIManager.put("ScrollPane.background",         new java.awt.Color(28, 28, 46));
        UIManager.put("Viewport.background",           new java.awt.Color(28, 28, 46));
        UIManager.put("Label.foreground",              new java.awt.Color(240, 240, 250));

        // Launch login window on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
