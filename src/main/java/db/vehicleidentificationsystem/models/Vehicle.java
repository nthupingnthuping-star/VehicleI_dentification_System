package db.vehicleidentificationsystem.models;

public class Vehicle {
    private int id;
    private String registrationNumber;
    private String make;
    private String model;
    private int year;
    private int ownerId;
    private String ownerName;

    public Vehicle() {}

    public Vehicle(int id, String registrationNumber, String make, String model, int year, int ownerId) {
        this.id = id;
        this.registrationNumber = registrationNumber;
        this.make = make;
        this.model = model;
        this.year = year;
        this.ownerId = ownerId;
    }

    // Getters
    public int getId() { return id; }
    public String getRegistrationNumber() { return registrationNumber; }
    public String getMake() { return make; }
    public String getModel() { return model; }
    public int getYear() { return year; }
    public int getOwnerId() { return ownerId; }
    public String getOwnerName() { return ownerName; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public void setMake(String make) { this.make = make; }
    public void setModel(String model) { this.model = model; }
    public void setYear(int year) { this.year = year; }
    public void setOwnerId(int ownerId) { this.ownerId = ownerId; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getInfo() {
        return year + " " + make + " " + model + " (" + registrationNumber + ")";
    }

    @Override
    public String toString() {
        return getInfo();
    }
}