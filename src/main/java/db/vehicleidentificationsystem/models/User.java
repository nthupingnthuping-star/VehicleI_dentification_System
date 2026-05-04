package db.vehicleidentificationsystem.models;

import java.time.LocalDateTime;

public class User {
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private String driverLicense;
    private String role;
    private boolean isActive;
    private Integer createdBy;
    private LocalDateTime createdAt;

    public User() {
        this.role = "CUSTOMER";
        this.isActive = true;
    }

    public User(int id, String username, String password, String fullName,
                String email, String phone, String address, String driverLicense,
                String role, boolean isActive, Integer createdBy) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.driverLicense = driverLicense;
        this.role = role;
        this.isActive = isActive;
        this.createdBy = createdBy;
    }

    // Getters
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getDriverLicense() { return driverLicense; }
    public String getRole() { return role; }
    public boolean isActive() { return isActive; }
    public Integer getCreatedBy() { return createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
    public void setDriverLicense(String driverLicense) { this.driverLicense = driverLicense; }
    public void setRole(String role) { this.role = role; }
    public void setActive(boolean active) { isActive = active; }
    public void setCreatedBy(Integer createdBy) { this.createdBy = createdBy; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // Role check methods
    public boolean isAdmin() { return "ADMIN".equals(role); }
    public boolean isPolice() { return "POLICE".equals(role); }
    public boolean isInsurance() { return "INSURANCE".equals(role); }
    public boolean isWorkshop() { return "WORKSHOP".equals(role); }
    public boolean isCustomer() { return "CUSTOMER".equals(role); }

    public String getDashboardTitle() {
        switch (role) {
            case "ADMIN": return "Admin Dashboard";
            case "POLICE": return "Police Dashboard";
            case "INSURANCE": return "Insurance Dashboard";
            case "WORKSHOP": return "Workshop Dashboard";
            default: return "Customer Dashboard";
        }
    }

    public String getRoleIcon() {
        switch (role) {
            case "ADMIN": return "👑";
            case "POLICE": return "👮";
            case "INSURANCE": return "🏢";
            case "WORKSHOP": return "🔧";
            default: return "👤";
        }
    }

    @Override
    public String toString() {
        return getRoleIcon() + " " + fullName + " (" + role + ")";
    }
}