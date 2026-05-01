package dao;

import db.DBConnection;
import models.Order;
import models.OrderItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    /** Create a new order and return its generated ID */
    public int createOrder(int tableId, String notes) {
        String sql = "INSERT INTO orders (table_id, notes, status) VALUES (?, ?, 'pending')";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, tableId);
            ps.setString(2, notes);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    /** Add a single item to an existing order */
    public boolean addOrderItem(int orderId, int menuItemId, int qty, double unitPrice) {
        String sql = "INSERT INTO order_items (order_id, menu_item_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, menuItemId);
            ps.setInt(3, qty);
            ps.setDouble(4, unitPrice);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /** Get all orders with a join on table number */
    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, rt.table_number FROM orders o " +
                     "LEFT JOIN restaurant_tables rt ON o.table_id = rt.id ORDER BY o.created_at DESC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Order o = new Order(rs.getInt("id"), rs.getInt("table_id"),
                        String.valueOf(rs.getInt("table_number")),
                        rs.getString("status"), rs.getTimestamp("created_at"),
                        rs.getString("notes"));
                list.add(o);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Get active (non-billed, non-cancelled) orders */
    public List<Order> getActiveOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, rt.table_number FROM orders o " +
                     "LEFT JOIN restaurant_tables rt ON o.table_id = rt.id " +
                     "WHERE o.status NOT IN ('billed', 'cancelled') ORDER BY o.created_at DESC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Order o = new Order(rs.getInt("id"), rs.getInt("table_id"),
                        String.valueOf(rs.getInt("table_number")),
                        rs.getString("status"), rs.getTimestamp("created_at"),
                        rs.getString("notes"));
                list.add(o);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Get items belonging to a specific order */
    public List<OrderItem> getOrderItems(int orderId) {
        List<OrderItem> list = new ArrayList<>();
        String sql = "SELECT oi.*, mi.name AS item_name FROM order_items oi " +
                     "JOIN menu_items mi ON oi.menu_item_id = mi.id WHERE oi.order_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                OrderItem oi = new OrderItem(rs.getInt("menu_item_id"), rs.getString("item_name"),
                        rs.getInt("quantity"), rs.getDouble("unit_price"));
                oi.setId(rs.getInt("id"));
                oi.setOrderId(orderId);
                list.add(oi);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean updateOrderStatus(int orderId, String status) {
        String sql = "UPDATE orders SET status=? WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public double getOrderTotal(int orderId) {
        String sql = "SELECT SUM(quantity * unit_price) AS total FROM order_items WHERE order_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("total");
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
