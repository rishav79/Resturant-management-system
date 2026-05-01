package dao;

import db.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BillingDAO {

    public boolean generateBill(int orderId, double subtotal, double taxPct, double discount, double total, String paymentMethod) {
        String sql = "INSERT INTO bills (order_id, subtotal, tax_percent, discount_amount, total_amount, payment_method) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setDouble(2, subtotal);
            ps.setDouble(3, taxPct);
            ps.setDouble(4, discount);
            ps.setDouble(5, total);
            ps.setString(6, paymentMethod);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean billExists(int orderId) {
        String sql = "SELECT id FROM bills WHERE order_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /** Daily sales report: returns rows of {date, count, total} */
    public List<String[]> getDailySalesReport() {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT DATE(b.billed_at) AS sale_date, COUNT(*) AS bill_count, SUM(b.total_amount) AS revenue " +
                     "FROM bills b GROUP BY DATE(b.billed_at) ORDER BY sale_date DESC LIMIT 30";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new String[]{rs.getString("sale_date"), rs.getString("bill_count"), rs.getString("revenue")});
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return rows;
    }

    /** Top items report: returns rows of {name, total_qty, revenue} */
    public List<String[]> getTopItemsReport() {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT mi.name, SUM(oi.quantity) AS total_qty, SUM(oi.quantity * oi.unit_price) AS revenue " +
                     "FROM order_items oi JOIN menu_items mi ON oi.menu_item_id = mi.id " +
                     "GROUP BY mi.id ORDER BY total_qty DESC LIMIT 10";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new String[]{rs.getString("name"), rs.getString("total_qty"), rs.getString("revenue")});
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return rows;
    }

    public boolean verifyLogin(String username, String password) {
        String sql = "SELECT id FROM users WHERE username=? AND password=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            return ps.executeQuery().next();
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
