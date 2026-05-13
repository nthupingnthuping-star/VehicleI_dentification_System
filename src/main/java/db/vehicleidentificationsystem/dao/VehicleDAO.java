package db.vehicleidentificationsystem.dao;

import db.vehicleidentificationsystem.database.DatabaseConnection;
import db.vehicleidentificationsystem.models.Vehicle;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {

    public List<Vehicle> getAllVehicles() {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT v.*, u.full_name as owner_name FROM vehicles v " +
                "LEFT JOIN users u ON v.owner_id = u.id ORDER BY v.id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Vehicle vehicle = new Vehicle();
                vehicle.setId(rs.getInt("id"));
                vehicle.setRegistrationNumber(rs.getString("registration_number"));
                vehicle.setMake(rs.getString("make"));
                vehicle.setModel(rs.getString("model"));
                vehicle.setYear(rs.getInt("year"));

                // Handle null owner_id
                int ownerId = rs.getInt("owner_id");
                if (rs.wasNull()) {
                    vehicle.setOwnerId(null);
                } else {
                    vehicle.setOwnerId(ownerId);
                }

                vehicle.setOwnerName(rs.getString("owner_name"));
                vehicles.add(vehicle);
            }
            System.out.println("✅ Loaded " + vehicles.size() + " vehicles");
        } catch (SQLException e) {
            System.err.println("Error loading vehicles: " + e.getMessage());
            e.printStackTrace();
        }
        return vehicles;
    }

    public List<Vehicle> getVehiclesByOwnerId(int ownerId) {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT v.*, u.full_name as owner_name FROM vehicles v " +
                "LEFT JOIN users u ON v.owner_id = u.id WHERE v.owner_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, ownerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vehicle vehicle = new Vehicle();
                vehicle.setId(rs.getInt("id"));
                vehicle.setRegistrationNumber(rs.getString("registration_number"));
                vehicle.setMake(rs.getString("make"));
                vehicle.setModel(rs.getString("model"));
                vehicle.setYear(rs.getInt("year"));
                vehicle.setOwnerId(rs.getInt("owner_id"));
                vehicle.setOwnerName(rs.getString("owner_name"));
                vehicles.add(vehicle);
            }
            System.out.println("✅ Loaded " + vehicles.size() + " vehicles for owner ID: " + ownerId);
        } catch (SQLException e) {
            System.err.println("Error loading vehicles by owner: " + e.getMessage());
            e.printStackTrace();
        }
        return vehicles;
    }

    public boolean addVehicle(Vehicle vehicle) {
        String sql = "INSERT INTO vehicles (registration_number, make, model, year, owner_id, created_at) " +
                "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, vehicle.getRegistrationNumber());
            pstmt.setString(2, vehicle.getMake());
            pstmt.setString(3, vehicle.getModel());
            pstmt.setInt(4, vehicle.getYear());

            // Handle null owner_id
            if (vehicle.getOwnerId() != null && vehicle.getOwnerId() > 0) {
                pstmt.setInt(5, vehicle.getOwnerId());
            } else {
                pstmt.setNull(5, Types.INTEGER);
            }

            int result = pstmt.executeUpdate();
            System.out.println("✅ Vehicle added: " + vehicle.getRegistrationNumber());
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error adding vehicle: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateVehicle(Vehicle vehicle) {
        String sql = "UPDATE vehicles SET registration_number = ?, make = ?, model = ?, year = ?, owner_id = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, vehicle.getRegistrationNumber());
            pstmt.setString(2, vehicle.getMake());
            pstmt.setString(3, vehicle.getModel());
            pstmt.setInt(4, vehicle.getYear());

            // Handle null owner_id
            if (vehicle.getOwnerId() != null && vehicle.getOwnerId() > 0) {
                pstmt.setInt(5, vehicle.getOwnerId());
            } else {
                pstmt.setNull(5, Types.INTEGER);
            }

            pstmt.setInt(6, vehicle.getId());

            int result = pstmt.executeUpdate();
            System.out.println("✅ Vehicle updated: " + vehicle.getRegistrationNumber());
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error updating vehicle: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteVehicle(int id) {
        String sql = "DELETE FROM vehicles WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int result = pstmt.executeUpdate();
            System.out.println("✅ Vehicle deleted: ID " + id);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting vehicle: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public int getVehicleCount() {
        String sql = "SELECT COUNT(*) FROM vehicles";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}