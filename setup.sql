-- ============================================================
-- Restaurant Management System - Database Setup Script
-- Run this file in MySQL before starting the application
-- ============================================================

CREATE DATABASE IF NOT EXISTS restaurant_db;
USE restaurant_db;

-- --------------------------------------------------------
-- Users table (Login authentication)
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role ENUM('admin', 'staff') DEFAULT 'staff',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Default admin login: admin / admin123
INSERT IGNORE INTO users (username, password, role) VALUES ('admin', 'admin123', 'admin');
INSERT IGNORE INTO users (username, password, role) VALUES ('staff', 'staff123', 'staff');

-- --------------------------------------------------------
-- Menu Categories
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS menu_categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

INSERT IGNORE INTO menu_categories (name) VALUES 
('Starters'), ('Main Course'), ('Beverages'), ('Desserts'), ('Breads');

-- --------------------------------------------------------
-- Menu Items
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS menu_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    category_id INT,
    price DECIMAL(10,2) NOT NULL,
    description TEXT,
    is_available BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (category_id) REFERENCES menu_categories(id) ON DELETE SET NULL
);

INSERT IGNORE INTO menu_items (name, category_id, price, description) VALUES
('Chicken Soup', 1, 120.00, 'Hot chicken soup with herbs'),
('Spring Rolls', 1, 90.00, 'Crispy veg spring rolls'),
('Garlic Bread', 5, 60.00, 'Toasted garlic bread'),
('Butter Chicken', 2, 280.00, 'Creamy butter chicken curry'),
('Paneer Tikka Masala', 2, 250.00, 'Spiced paneer in tomato gravy'),
('Fried Rice', 2, 160.00, 'Wok-tossed fried rice'),
('Mango Lassi', 3, 80.00, 'Fresh mango yogurt drink'),
('Cold Coffee', 3, 100.00, 'Chilled coffee with cream'),
('Mineral Water', 3, 30.00, 'Packaged drinking water'),
('Gulab Jamun', 4, 70.00, 'Soft milk-solid balls in syrup'),
('Ice Cream', 4, 90.00, 'Vanilla / Chocolate / Strawberry'),
('Naan', 5, 40.00, 'Soft leavened bread');

-- --------------------------------------------------------
-- Tables (Dining tables)
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS restaurant_tables (
    id INT AUTO_INCREMENT PRIMARY KEY,
    table_number INT NOT NULL UNIQUE,
    capacity INT DEFAULT 4,
    status ENUM('available', 'occupied', 'reserved') DEFAULT 'available'
);

INSERT IGNORE INTO restaurant_tables (table_number, capacity) VALUES
(1, 2), (2, 4), (3, 4), (4, 6), (5, 6), (6, 8), (7, 2), (8, 4);

-- --------------------------------------------------------
-- Staff
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS staff (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(15),
    role VARCHAR(50),
    salary DECIMAL(10,2),
    join_date DATE,
    is_active BOOLEAN DEFAULT TRUE
);

INSERT IGNORE INTO staff (name, phone, role, salary, join_date) VALUES
('Ramesh Kumar', '9876543210', 'Waiter', 15000.00, '2024-01-15'),
('Sunita Sharma', '9812345678', 'Chef', 25000.00, '2023-06-01'),
('Mohan Das', '9898989898', 'Manager', 35000.00, '2022-11-10');

-- --------------------------------------------------------
-- Orders
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    table_id INT,
    status ENUM('pending', 'preparing', 'served', 'billed', 'cancelled') DEFAULT 'pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    notes TEXT,
    FOREIGN KEY (table_id) REFERENCES restaurant_tables(id) ON DELETE SET NULL
);

-- --------------------------------------------------------
-- Order Items
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    menu_item_id INT NOT NULL,
    quantity INT DEFAULT 1,
    unit_price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (menu_item_id) REFERENCES menu_items(id) ON DELETE CASCADE
);

-- --------------------------------------------------------
-- Bills
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS bills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL UNIQUE,
    subtotal DECIMAL(10,2) NOT NULL,
    tax_percent DECIMAL(5,2) DEFAULT 5.00,
    discount_amount DECIMAL(10,2) DEFAULT 0.00,
    total_amount DECIMAL(10,2) NOT NULL,
    payment_method ENUM('cash', 'card', 'upi') DEFAULT 'cash',
    billed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

-- ============================================================
-- END OF SETUP SCRIPT
-- ============================================================
