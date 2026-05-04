package db.vehicleidentificationsystem.dao;

import db.vehicleidentificationsystem.database.DatabaseConnection;
import db.vehicleidentificationsystem.models.InsuranceVehicle;
import db.vehicleidentificationsystem.models.Claim;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InsuranceDAO {

    public List<InsuranceVehicle> getAllInsuredVehicles() {
        List<InsuranceVehicle> vehicles = new ArrayList<>();
        String sql = "SELECT v.id, v.registration_number, v.make, v.model, v.year, v.owner_id, " +
                "ip.insurance_company, ip.policy_number, ip.coverage_details, ip.start_date, ip.end_date, ip.policy_id " +
                "FROM vehicles v " +
                "JOIN insurance_policies ip ON v.id = ip.vehicle_id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                InsuranceVehicle vehicle = new InsuranceVehicle(
                        rs.getInt("id"),
                        rs.getString("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getInt("year"),
                        rs.getInt("owner_id"),
                        rs.getString("insurance_company"),
                        rs.getString("policy_number"),
                        rs.getString("coverage_details")
                );
                vehicle.setStartDate(rs.getDate("start_date") != null ? rs.getDate("start_date").toLocalDate() : null);
                vehicle.setEndDate(rs.getDate("end_date") != null ? rs.getDate("end_date").toLocalDate() : null);
                vehicle.setPolicyId(rs.getInt("policy_id"));
                vehicles.add(vehicle);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vehicles;
    }

    public boolean addClaim(Claim claim) {
        String sql = "INSERT INTO claims (policy_id, claim_date, claim_amount, status, description) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, claim.getPolicyId());
            pstmt.setDate(2, claim.getClaimDate() != null ? Date.valueOf(claim.getClaimDate()) : Date.valueOf(LocalDate.now()));
            pstmt.setDouble(3, claim.getClaimAmount());
            pstmt.setString(4, claim.getStatus() != null ? claim.getStatus() : "Pending");
            pstmt.setString(5, claim.getDescription());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}