package db.vehicleidentificationsystem.models;

import java.time.LocalDate;

public class InsuranceVehicle extends Vehicle {
    private String insuranceCompany;
    private String policyNumber;
    private String coverageDetails;
    private LocalDate startDate;
    private LocalDate endDate;
    private int policyId;

    public InsuranceVehicle() {
        super();
    }

    public InsuranceVehicle(int id, String registrationNumber, String make, String model,
                            int year, int ownerId, String insuranceCompany,
                            String policyNumber, String coverageDetails) {
        super(id, registrationNumber, make, model, year, ownerId);
        this.insuranceCompany = insuranceCompany;
        this.policyNumber = policyNumber;
        this.coverageDetails = coverageDetails;
    }

    // Getters and Setters
    public String getInsuranceCompany() { return insuranceCompany; }
    public void setInsuranceCompany(String insuranceCompany) { this.insuranceCompany = insuranceCompany; }

    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }

    public String getCoverageDetails() { return coverageDetails; }
    public void setCoverageDetails(String coverageDetails) { this.coverageDetails = coverageDetails; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public int getPolicyId() { return policyId; }
    public void setPolicyId(int policyId) { this.policyId = policyId; }

    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return startDate != null && endDate != null &&
                !today.isBefore(startDate) && !today.isAfter(endDate);
    }

    @Override
    public String getInfo() {
        String status = isActive() ? "ACTIVE" : "EXPIRED";
        return super.getInfo() + " | Insured by: " + insuranceCompany +
                " | Policy: " + policyNumber + " | Status: " + status;
    }
}