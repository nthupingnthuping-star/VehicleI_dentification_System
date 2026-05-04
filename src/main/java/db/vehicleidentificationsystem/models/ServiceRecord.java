package db.vehicleidentificationsystem.models;

import java.time.LocalDate;

public class ServiceRecord {
    private int serviceId;
    private int vehicleId;
    private LocalDate serviceDate;
    private String serviceType;
    private String description;
    private double cost;
    private String mechanicName;
    private String status;

    // Constructors
    public ServiceRecord() {}

    public ServiceRecord(int serviceId, int vehicleId, LocalDate serviceDate,
                         String serviceType, String description, double cost,
                         String mechanicName, String status) {
        this.serviceId = serviceId;
        this.vehicleId = vehicleId;
        this.serviceDate = serviceDate;
        this.serviceType = serviceType;
        this.description = description;
        this.cost = cost;
        this.mechanicName = mechanicName;
        this.status = status;
    }

    // Getters
    public int getServiceId() { return serviceId; }
    public int getVehicleId() { return vehicleId; }
    public LocalDate getServiceDate() { return serviceDate; }
    public String getServiceType() { return serviceType; }
    public String getDescription() { return description; }
    public double getCost() { return cost; }
    public String getMechanicName() { return mechanicName; }
    public String getStatus() { return status; }

    // Setters
    public void setServiceId(int serviceId) { this.serviceId = serviceId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public void setServiceDate(LocalDate serviceDate) { this.serviceDate = serviceDate; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }
    public void setDescription(String description) { this.description = description; }
    public void setCost(double cost) { this.cost = cost; }
    public void setMechanicName(String mechanicName) { this.mechanicName = mechanicName; }
    public void setStatus(String status) { this.status = status; }

    // Method
    public String getServiceInfo() {
        return serviceType + " on " + serviceDate + " - $" + cost;
    }

    @Override
    public String toString() {
        return "ServiceRecord{" +
                "serviceId=" + serviceId +
                ", vehicleId=" + vehicleId +
                ", serviceType='" + serviceType + '\'' +
                ", cost=" + cost +
                ", status='" + status + '\'' +
                '}';
    }
}