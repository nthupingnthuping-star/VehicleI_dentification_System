package db.vehicleidentificationsystem.models;

import java.time.LocalDate;

public class Claim {
    private int claimId;
    private int policyId;
    private LocalDate claimDate;
    private double claimAmount;
    private String status;
    private String description;
    private String policyNumber;
    private String registrationNumber;

    public Claim() {}

    public Claim(int claimId, int policyId, LocalDate claimDate,
                 double claimAmount, String status, String description,
                 String policyNumber, String registrationNumber) {
        this.claimId = claimId;
        this.policyId = policyId;
        this.claimDate = claimDate;
        this.claimAmount = claimAmount;
        this.status = status;
        this.description = description;
        this.policyNumber = policyNumber;
        this.registrationNumber = registrationNumber;
    }

    public Claim(int claimId, int policyId, LocalDate claimDate,
                 double claimAmount, String status, String description) {
        this(claimId, policyId, claimDate, claimAmount, status, description, null, null);
    }

    // Getters and Setters
    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }

    public int getPolicyId() { return policyId; }
    public void setPolicyId(int policyId) { this.policyId = policyId; }

    public LocalDate getClaimDate() { return claimDate; }
    public void setClaimDate(LocalDate claimDate) { this.claimDate = claimDate; }

    public double getClaimAmount() { return claimAmount; }
    public void setClaimAmount(double claimAmount) { this.claimAmount = claimAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
}