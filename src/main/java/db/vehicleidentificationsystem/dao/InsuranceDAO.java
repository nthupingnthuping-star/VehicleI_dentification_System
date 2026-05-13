package db.vehicleidentificationsystem.dao;

import db.vehicleidentificationsystem.database.DatabaseConnection;
import db.vehicleidentificationsystem.models.InsuranceVehicle;
import db.vehicleidentificationsystem.models.Vehicle;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InsuranceDAO {

    // ========== GET ALL INSURANCE POLICIES WITH VEHICLE DETAILS ==========
    public List<InsuranceVehicle> getAllInsurancePolicies() {
        List<InsuranceVehicle> policies = new ArrayList<>();
        String sql = "SELECT ip.policy_id, ip.vehicle_id, ip.insurance_company, ip.policy_number, " +
                "ip.start_date, ip.end_date, ip.coverage_details, ip.premium_amount, " +
                "v.registration_number, v.make, v.model, v.year, v.owner_id " +
                "FROM insurance_policies ip " +
                "JOIN vehicles v ON ip.vehicle_id = v.id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                InsuranceVehicle insuranceVehicle = new InsuranceVehicle();

                // Set InsuranceVehicle specific fields
                insuranceVehicle.setPolicyId(rs.getInt("policy_id"));
                insuranceVehicle.setInsuranceCompany(rs.getString("insurance_company"));
                insuranceVehicle.setPolicyNumber(rs.getString("policy_number"));
                insuranceVehicle.setStartDate(rs.getDate("start_date"));
                insuranceVehicle.setEndDate(rs.getDate("end_date"));
                insuranceVehicle.setCoverageDetails(rs.getString("coverage_details"));
                insuranceVehicle.setPremiumAmount(rs.getDouble("premium_amount"));

                // Set Vehicle fields (inherited)
                insuranceVehicle.setId(rs.getInt("vehicle_id"));
                insuranceVehicle.setRegistrationNumber(rs.getString("registration_number"));
                insuranceVehicle.setMake(rs.getString("make"));
                insuranceVehicle.setModel(rs.getString("model"));
                insuranceVehicle.setYear(rs.getInt("year"));

                // Handle null owner_id
                int ownerId = rs.getInt("owner_id");
                if (rs.wasNull()) {
                    insuranceVehicle.setOwnerId(null);
                } else {
                    insuranceVehicle.setOwnerId(ownerId);
                }

                policies.add(insuranceVehicle);
            }
            System.out.println("✅ Loaded " + policies.size() + " insurance policies");
        } catch (SQLException e) {
            System.err.println("Error loading insurance policies: " + e.getMessage());
            e.printStackTrace();
        }
        return policies;
    }

    // ========== GET INSURANCE POLICY BY VEHICLE ID ==========
    public InsuranceVehicle getInsurancePolicyByVehicleId(int vehicleId) {
        String sql = "SELECT ip.policy_id, ip.vehicle_id, ip.insurance_company, ip.policy_number, " +
                "ip.start_date, ip.end_date, ip.coverage_details, ip.premium_amount, " +
                "v.registration_number, v.make, v.model, v.year, v.owner_id " +
                "FROM insurance_policies ip " +
                "JOIN vehicles v ON ip.vehicle_id = v.id " +
                "WHERE ip.vehicle_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, vehicleId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                InsuranceVehicle insuranceVehicle = new InsuranceVehicle();

                insuranceVehicle.setPolicyId(rs.getInt("policy_id"));
                insuranceVehicle.setInsuranceCompany(rs.getString("insurance_company"));
                insuranceVehicle.setPolicyNumber(rs.getString("policy_number"));
                insuranceVehicle.setStartDate(rs.getDate("start_date"));
                insuranceVehicle.setEndDate(rs.getDate("end_date"));
                insuranceVehicle.setCoverageDetails(rs.getString("coverage_details"));
                insuranceVehicle.setPremiumAmount(rs.getDouble("premium_amount"));

                insuranceVehicle.setId(rs.getInt("vehicle_id"));
                insuranceVehicle.setRegistrationNumber(rs.getString("registration_number"));
                insuranceVehicle.setMake(rs.getString("make"));
                insuranceVehicle.setModel(rs.getString("model"));
                insuranceVehicle.setYear(rs.getInt("year"));

                int ownerId = rs.getInt("owner_id");
                if (rs.wasNull()) {
                    insuranceVehicle.setOwnerId(null);
                } else {
                    insuranceVehicle.setOwnerId(ownerId);
                }

                return insuranceVehicle;
            }
        } catch (SQLException e) {
            System.err.println("Error loading insurance policy: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // ========== ADD INSURANCE POLICY ==========
    public boolean addInsurancePolicy(int vehicleId, String insuranceCompany, String policyNumber,
                                      Date startDate, Date endDate, String coverageDetails, double premiumAmount) {
        String sql = "INSERT INTO insurance_policies (vehicle_id, insurance_company, policy_number, " +
                "start_date, end_date, coverage_details, premium_amount) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, vehicleId);
            pstmt.setString(2, insuranceCompany);
            pstmt.setString(3, policyNumber);
            pstmt.setDate(4, startDate);
            pstmt.setDate(5, endDate);
            pstmt.setString(6, coverageDetails);
            pstmt.setDouble(7, premiumAmount);

            int result = pstmt.executeUpdate();
            System.out.println("✅ Insurance policy added for vehicle ID: " + vehicleId);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error adding insurance policy: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ========== UPDATE INSURANCE POLICY ==========
    public boolean updateInsurancePolicy(int policyId, String insuranceCompany, String policyNumber,
                                         Date startDate, Date endDate, String coverageDetails, double premiumAmount) {
        String sql = "UPDATE insurance_policies SET insurance_company = ?, policy_number = ?, " +
                "start_date = ?, end_date = ?, coverage_details = ?, premium_amount = ? " +
                "WHERE policy_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, insuranceCompany);
            pstmt.setString(2, policyNumber);
            pstmt.setDate(3, startDate);
            pstmt.setDate(4, endDate);
            pstmt.setString(5, coverageDetails);
            pstmt.setDouble(6, premiumAmount);
            pstmt.setInt(7, policyId);

            int result = pstmt.executeUpdate();
            System.out.println("✅ Insurance policy updated: " + policyId);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error updating insurance policy: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ========== DELETE INSURANCE POLICY ==========
    public boolean deleteInsurancePolicy(int policyId) {
        String sql = "DELETE FROM insurance_policies WHERE policy_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, policyId);
            int result = pstmt.executeUpdate();
            System.out.println("✅ Insurance policy deleted: " + policyId);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting insurance policy: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ========== GET ACTIVE POLICIES ==========
    public List<InsuranceVehicle> getActivePolicies() {
        List<InsuranceVehicle> policies = new ArrayList<>();
        String sql = "SELECT ip.policy_id, ip.vehicle_id, ip.insurance_company, ip.policy_number, " +
                "ip.start_date, ip.end_date, ip.coverage_details, ip.premium_amount, " +
                "v.registration_number, v.make, v.model, v.year, v.owner_id " +
                "FROM insurance_policies ip " +
                "JOIN vehicles v ON ip.vehicle_id = v.id " +
                "WHERE ip.end_date >= CURRENT_DATE";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                InsuranceVehicle insuranceVehicle = new InsuranceVehicle();

                insuranceVehicle.setPolicyId(rs.getInt("policy_id"));
                insuranceVehicle.setInsuranceCompany(rs.getString("insurance_company"));
                insuranceVehicle.setPolicyNumber(rs.getString("policy_number"));
                insuranceVehicle.setStartDate(rs.getDate("start_date"));
                insuranceVehicle.setEndDate(rs.getDate("end_date"));
                insuranceVehicle.setCoverageDetails(rs.getString("coverage_details"));
                insuranceVehicle.setPremiumAmount(rs.getDouble("premium_amount"));

                insuranceVehicle.setId(rs.getInt("vehicle_id"));
                insuranceVehicle.setRegistrationNumber(rs.getString("registration_number"));
                insuranceVehicle.setMake(rs.getString("make"));
                insuranceVehicle.setModel(rs.getString("model"));
                insuranceVehicle.setYear(rs.getInt("year"));

                int ownerId = rs.getInt("owner_id");
                if (rs.wasNull()) {
                    insuranceVehicle.setOwnerId(null);
                } else {
                    insuranceVehicle.setOwnerId(ownerId);
                }

                policies.add(insuranceVehicle);
            }
        } catch (SQLException e) {
            System.err.println("Error loading active policies: " + e.getMessage());
            e.printStackTrace();
        }
        return policies;
    }
}