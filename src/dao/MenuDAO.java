package dao;

import db.DBConnection;
import models.MenuItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MenuDAO {

    public List<String> getAllCategories() {
        List<String> cats = new ArrayList<>();
        String sql = "SELECT name FROM menu_categories ORDER BY name";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) cats.add(rs.getString("name"));
        } catch (SQLException e) { e.printStackTrace(); }
        return cats;
    }

    public List<MenuItem> getAllItems() {
        List<MenuItem> list = new ArrayList<>();
        String sql = "SELECT mi.*, mc.name AS cat_name FROM menu_items mi " +
                     "LEFT JOIN menu_categories mc ON mi.category_id = mc.id ORDER BY mc.name, mi.name";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new MenuItem(
                    rs.getInt("id"), rs.getString("name"), rs.getInt("category_id"),
                    rs.getString("cat_name"), rs.getDouble("price"),
                    rs.getString("description"), rs.getBoolean("is_available")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<MenuItem> getAvailableItems() {
        List<MenuItem> list = new ArrayList<>();
        String sql = "SELECT mi.*, mc.name AS cat_name FROM menu_items mi " +
                     "LEFT JOIN menu_categories mc ON mi.category_id = mc.id " +
                     "WHERE mi.is_available = true ORDER BY mc.name, mi.name";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new MenuItem(
                    rs.getInt("id"), rs.getString("name"), rs.getInt("category_id"),
                    rs.getString("cat_name"), rs.getDouble("price"),
                    rs.getString("description"), rs.getBoolean("is_available")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean addItem(MenuItem item) {
        String sql = "INSERT INTO menu_items (name, category_id, price, description, is_available) " +
                     "VALUES (?, (SELECT id FROM menu_categories WHERE name=?), ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getCategoryName());
            ps.setDouble(3, item.getPrice());
            ps.setString(4, item.getDescription());
            ps.setBoolean(5, item.isAvailable());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateItem(MenuItem item) {
        String sql = "UPDATE menu_items SET name=?, category_id=(SELECT id FROM menu_categories WHERE name=?), " +
                     "price=?, description=?, is_available=? WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getCategoryName());
            ps.setDouble(3, item.getPrice());
            ps.setString(4, item.getDescription());
            ps.setBoolean(5, item.isAvailable());
            ps.setInt(6, item.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteItem(int id) {
        String sql = "DELETE FROM menu_items WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean addCategory(String name) {
        String sql = "INSERT IGNORE INTO menu_categories (name) VALUES (?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, name);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
