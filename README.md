# 🍽 Restaurant Management System

A fully-featured **GUI-based Restaurant Management System** built with:

- **Java** — Core application logic
- **Java Swing** — Desktop GUI
- **MySQL** — Relational database
- **JDBC** — Database connectivity

---

## 📦 Features

| Module | Description |
|--------|-------------|
| 🔐 Login | Admin / Staff authentication |
| 🍽 Menu Management | Add, update, delete menu items & categories |
| 🛒 Order Management | Place and track customer orders |
| 🪑 Table Management | Monitor table availability with color-coded status |
| 👨‍💼 Staff Management | Manage staff records and roles |
| 💳 Billing | Generate bills with tax/discount, payment method, receipt |
| 📊 Reports | Daily sales report and top-selling items |

---

## 🗄 Database Setup

1. Make sure **MySQL Server** is running.
2. Run the setup script:

```bash
mysql -u root -p < setup.sql
```

This creates the `restaurant_db` database with all tables and sample data.

**Default credentials in `src/db/DBConnection.java`:**
- Host: `localhost:3306`
- User: `root`
- Password: *(your MySQL password)*

---

## 🚀 Running the Application

### Prerequisites
- Java 17+
- MySQL 8.x
- MySQL Connector/J JAR in `lib/`

### Steps

```bash
# 1. Compile
javac -encoding UTF-8 -cp "lib/mysql-connector-j-8.0.33.jar" -sourcepath src -d out src/Main.java ...

# 2. Run
java -cp "out;lib/mysql-connector-j-8.0.33.jar" Main
```

Or simply double-click **`run.bat`** on Windows.

---

## 🔑 Default Login

| Username | Password | Role  |
|----------|----------|-------|
| admin    | admin123 | Admin |
| staff    | staff123 | Staff |

---

## 📁 Project Structure

```
src/
├── db/           # JDBC connection
├── models/       # Data models
├── dao/          # Database access objects
└── ui/           # Swing GUI panels
lib/              # MySQL JDBC driver
setup.sql         # Database initialization script
run.bat           # Windows build & run script
```

---

## 📸 Screenshots

> Login screen → Dashboard → Menu, Orders, Tables, Staff, Billing, Reports

---

## 📄 License
MIT License
