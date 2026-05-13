package db.vehicleidentificationsystem.models;

import java.sql.Date;

public class InsuranceVehicle extends Vehicle {
    private int policyId;
    private String insuranceCompany;
    private String policyNumber;
    private Date startDate;
    private Date endDate;
    private String coverageDetails;
    private double premiumAmount;

    public InsuranceVehicle() {
        super();
    }

    public InsuranceVehicle(int id, String registrationNumber, String make, String model,
                            int year, Integer ownerId, int policyId, String insuranceCompany,
                            String policyNumber, Date startDate, Date endDate,
                            String coverageDetails, double premiumAmount) {
        super(id, registrationNumber, make, model, year, ownerId);
        this.policyId = policyId;
        this.insuranceCompany = insuranceCompany;
        this.policyNumber = policyNumber;
        this.startDate = startDate;
        this.endDate = endDate;
        this.coverageDetails = coverageDetails;
        this.premiumAmount = premiumAmount;
    }

    // Getters and Setters
    public int getPolicyId() {
        return policyId;
    }

    public void setPolicyId(int policyId) {
        this.policyId = policyId;
    }

    public String getInsuranceCompany() {
        return insuranceCompany;
    }

    public void setInsuranceCompany(String insuranceCompany) {
        this.insuranceCompany = insuranceCompany;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public void setPolicyNumber(String policyNumber) {
        this.policyNumber = policyNumber;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public String getCoverageDetails() {
        return coverageDetails;
    }

    public void setCoverageDetails(String coverageDetails) {
        this.coverageDetails = coverageDetails;
    }

    public double getPremiumAmount() {
        return premiumAmount;
    }

    public void setPremiumAmount(double premiumAmount) {
        this.premiumAmount = premiumAmount;
    }
}