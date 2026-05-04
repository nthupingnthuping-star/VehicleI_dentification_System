package db.vehicleidentificationsystem.dao;

import db.vehicleidentificationsystem.database.DatabaseConnection;
import db.vehicleidentificationsystem.models.PoliceReport;
import db.vehicleidentificationsystem.models.Violation;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PoliceDAO {

    // ========== POLICE REPORT METHODS ==========

    /**
     * Get all police reports
     */
    public List<PoliceReport> getAllPoliceReports() {
        List<PoliceReport> reports = new ArrayList<>();
        String sql = "SELECT pr.*, v.registration_number, v.make, v.model " +
                "FROM police_reports pr " +
                "JOIN vehicles v ON pr.vehicle_id = v.id " +
                "ORDER BY pr.report_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                PoliceReport report = new PoliceReport(
                        rs.getInt("report_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("report_date") != null ? rs.getDate("report_date").toLocalDate() : null,
                        rs.getString("report_type"),
                        rs.getString("description"),
                        rs.getString("officer_name"),
                        rs.getString("status")
                );
                report.setRegistrationNumber(rs.getString("registration_number"));
                report.setVehicleMake(rs.getString("make"));
                report.setVehicleModel(rs.getString("model"));
                reports.add(report);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reports;
    }

    /**
     * Get police reports by vehicle ID
     */
    public List<PoliceReport> getReportsByVehicleId(int vehicleId) {
        List<PoliceReport> reports = new ArrayList<>();
        String sql = "SELECT * FROM police_reports WHERE vehicle_id = ? ORDER BY report_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, vehicleId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                PoliceReport report = new PoliceReport(
                        rs.getInt("report_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("report_date") != null ? rs.getDate("report_date").toLocalDate() : null,
                        rs.getString("report_type"),
                        rs.getString("description"),
                        rs.getString("officer_name"),
                        rs.getString("status")
                );
                reports.add(report);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reports;
    }

    /**
     * Get police reports by type (Accident, Theft, Violation)
     */
    public List<PoliceReport> getReportsByType(String reportType) {
        List<PoliceReport> reports = new ArrayList<>();
        String sql = "SELECT pr.*, v.registration_number " +
                "FROM police_reports pr " +
                "JOIN vehicles v ON pr.vehicle_id = v.id " +
                "WHERE pr.report_type = ? " +
                "ORDER BY pr.report_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, reportType);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                PoliceReport report = new PoliceReport(
                        rs.getInt("report_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("report_date") != null ? rs.getDate("report_date").toLocalDate() : null,
                        rs.getString("report_type"),
                        rs.getString("description"),
                        rs.getString("officer_name"),
                        rs.getString("status")
                );
                report.setRegistrationNumber(rs.getString("registration_number"));
                reports.add(report);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reports;
    }

    /**
     * Get police report by ID
     */
    public PoliceReport getPoliceReportById(int reportId) {
        String sql = "SELECT pr.*, v.registration_number, v.make, v.model " +
                "FROM police_reports pr " +
                "JOIN vehicles v ON pr.vehicle_id = v.id " +
                "WHERE pr.report_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, reportId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                PoliceReport report = new PoliceReport(
                        rs.getInt("report_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("report_date") != null ? rs.getDate("report_date").toLocalDate() : null,
                        rs.getString("report_type"),
                        rs.getString("description"),
                        rs.getString("officer_name"),
                        rs.getString("status")
                );
                report.setRegistrationNumber(rs.getString("registration_number"));
                report.setVehicleMake(rs.getString("make"));
                report.setVehicleModel(rs.getString("model"));
                return report;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Add new police report
     */
    public boolean addPoliceReport(PoliceReport report) {
        String sql = "INSERT INTO police_reports (vehicle_id, report_date, report_type, description, officer_name, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, report.getVehicleId());
            pstmt.setDate(2, report.getReportDate() != null ? Date.valueOf(report.getReportDate()) : Date.valueOf(LocalDate.now()));
            pstmt.setString(3, report.getReportType());
            pstmt.setString(4, report.getDescription());
            pstmt.setString(5, report.getOfficerName());
            pstmt.setString(6, report.getStatus() != null ? report.getStatus() : "Open");

            int affected = pstmt.executeUpdate();

            if (affected > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    report.setReportId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Update police report
     */
    public boolean updatePoliceReport(PoliceReport report) {
        String sql = "UPDATE police_reports SET report_type = ?, description = ?, officer_name = ?, status = ? " +
                "WHERE report_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, report.getReportType());
            pstmt.setString(2, report.getDescription());
            pstmt.setString(3, report.getOfficerName());
            pstmt.setString(4, report.getStatus());
            pstmt.setInt(5, report.getReportId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Delete police report
     */
    public boolean deletePoliceReport(int reportId) {
        String sql = "DELETE FROM police_reports WHERE report_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, reportId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Close police report (update status to Closed)
     */
    public boolean closePoliceReport(int reportId, String resolution) {
        String sql = "UPDATE police_reports SET status = 'Closed', resolution = ? WHERE report_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, resolution);
            pstmt.setInt(2, reportId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ========== VIOLATION METHODS ==========

    /**
     * Get all violations
     */
    public List<Violation> getAllViolations() {
        List<Violation> violations = new ArrayList<>();
        String sql = "SELECT v.*, vh.registration_number, vh.make, vh.model " +
                "FROM violations v " +
                "JOIN vehicles vh ON v.vehicle_id = vh.id " +
                "ORDER BY v.violation_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Violation violation = new Violation(
                        rs.getInt("violation_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("violation_date") != null ? rs.getDate("violation_date").toLocalDate() : null,
                        rs.getString("violation_type"),
                        rs.getDouble("fine_amount"),
                        rs.getString("status")
                );
                violation.setRegistrationNumber(rs.getString("registration_number"));
                violation.setVehicleMake(rs.getString("make"));
                violation.setVehicleModel(rs.getString("model"));
                violations.add(violation);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return violations;
    }

    /**
     * Get violations by vehicle ID
     */
    public List<Violation> getViolationsByVehicleId(int vehicleId) {
        List<Violation> violations = new ArrayList<>();
        String sql = "SELECT * FROM violations WHERE vehicle_id = ? ORDER BY violation_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, vehicleId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Violation violation = new Violation(
                        rs.getInt("violation_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("violation_date") != null ? rs.getDate("violation_date").toLocalDate() : null,
                        rs.getString("violation_type"),
                        rs.getDouble("fine_amount"),
                        rs.getString("status")
                );
                violations.add(violation);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return violations;
    }

    /**
     * Get unpaid violations
     */
    public List<Violation> getUnpaidViolations() {
        List<Violation> violations = new ArrayList<>();
        String sql = "SELECT v.*, vh.registration_number " +
                "FROM violations v " +
                "JOIN vehicles vh ON v.vehicle_id = vh.id " +
                "WHERE v.status = 'Unpaid' " +
                "ORDER BY v.violation_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Violation violation = new Violation(
                        rs.getInt("violation_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("violation_date") != null ? rs.getDate("violation_date").toLocalDate() : null,
                        rs.getString("violation_type"),
                        rs.getDouble("fine_amount"),
                        rs.getString("status")
                );
                violation.setRegistrationNumber(rs.getString("registration_number"));
                violations.add(violation);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return violations;
    }

    /**
     * Get violation by ID
     */
    public Violation getViolationById(int violationId) {
        String sql = "SELECT v.*, vh.registration_number, vh.make, vh.model " +
                "FROM violations v " +
                "JOIN vehicles vh ON v.vehicle_id = vh.id " +
                "WHERE v.violation_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, violationId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Violation violation = new Violation(
                        rs.getInt("violation_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("violation_date") != null ? rs.getDate("violation_date").toLocalDate() : null,
                        rs.getString("violation_type"),
                        rs.getDouble("fine_amount"),
                        rs.getString("status")
                );
                violation.setRegistrationNumber(rs.getString("registration_number"));
                violation.setVehicleMake(rs.getString("make"));
                violation.setVehicleModel(rs.getString("model"));
                return violation;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Add new violation
     */
    public boolean addViolation(Violation violation) {
        String sql = "INSERT INTO violations (vehicle_id, violation_date, violation_type, fine_amount, status) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, violation.getVehicleId());
            pstmt.setDate(2, violation.getViolationDate() != null ? Date.valueOf(violation.getViolationDate()) : Date.valueOf(LocalDate.now()));
            pstmt.setString(3, violation.getViolationType());
            pstmt.setDouble(4, violation.getFineAmount());
            pstmt.setString(5, violation.getStatus() != null ? violation.getStatus() : "Unpaid");

            int affected = pstmt.executeUpdate();

            if (affected > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    violation.setViolationId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Update violation
     */
    public boolean updateViolation(Violation violation) {
        String sql = "UPDATE violations SET violation_type = ?, fine_amount = ?, status = ? WHERE violation_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, violation.getViolationType());
            pstmt.setDouble(2, violation.getFineAmount());
            pstmt.setString(3, violation.getStatus());
            pstmt.setInt(4, violation.getViolationId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Pay violation (update status to Paid)
     */
    public boolean payViolation(int violationId) {
        String sql = "UPDATE violations SET status = 'Paid' WHERE violation_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, violationId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Delete violation
     */
    public boolean deleteViolation(int violationId) {
        String sql = "DELETE FROM violations WHERE violation_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, violationId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get total unpaid fines by vehicle
     */
    public double getTotalUnpaidFinesByVehicle(int vehicleId) {
        String sql = "SELECT SUM(fine_amount) as total FROM violations WHERE vehicle_id = ? AND status = 'Unpaid'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, vehicleId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * Get violation statistics
     */
    public ViolationStatistics getViolationStatistics() {
        ViolationStatistics stats = new ViolationStatistics();
        String sql = "SELECT " +
                "COUNT(*) as total_violations, " +
                "SUM(CASE WHEN status = 'Paid' THEN 1 ELSE 0 END) as paid, " +
                "SUM(CASE WHEN status = 'Unpaid' THEN 1 ELSE 0 END) as unpaid, " +
                "SUM(fine_amount) as total_fines, " +
                "SUM(CASE WHEN status = 'Unpaid' THEN fine_amount ELSE 0 END) as unpaid_fines " +
                "FROM violations";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                stats.totalViolations = rs.getInt("total_violations");
                stats.paidViolations = rs.getInt("paid");
                stats.unpaidViolations = rs.getInt("unpaid");
                stats.totalFines = rs.getDouble("total_fines");
                stats.unpaidFines = rs.getDouble("unpaid_fines");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }

    /**
     * Inner class for violation statistics
     */
    public static class ViolationStatistics {
        public int totalViolations;
        public int paidViolations;
        public int unpaidViolations;
        public double totalFines;
        public double unpaidFines;

        @Override
        public String toString() {
            return String.format("Total: %d | Paid: %d | Unpaid: %d | Fines: $%.2f | Unpaid: $%.2f",
                    totalViolations, paidViolations, unpaidViolations, totalFines, unpaidFines);
        }
    }
}