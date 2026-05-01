package models;

import java.sql.Timestamp;

public class Order {
    private int id;
    private int tableId;
    private String tableNumber;
    private String status;
    private Timestamp createdAt;
    private String notes;
    private double totalAmount;

    public Order() {}

    public Order(int id, int tableId, String tableNumber, String status, Timestamp createdAt, String notes) {
        this.id = id;
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.status = status;
        this.createdAt = createdAt;
        this.notes = notes;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTableId() { return tableId; }
    public void setTableId(int tableId) { this.tableId = tableId; }

    public String getTableNumber() { return tableNumber; }
    public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
}
