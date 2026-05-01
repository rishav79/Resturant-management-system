package models;

import java.sql.Date;

public class Staff {
    private int id;
    private String name;
    private String phone;
    private String role;
    private double salary;
    private Date joinDate;
    private boolean active;

    public Staff() {}

    public Staff(int id, String name, String phone, String role, double salary, Date joinDate, boolean active) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.role = role;
        this.salary = salary;
        this.joinDate = joinDate;
        this.active = active;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public Date getJoinDate() { return joinDate; }
    public void setJoinDate(Date joinDate) { this.joinDate = joinDate; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
