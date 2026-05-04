package db.vehicleidentificationsystem.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Update these to match your PostgreSQL database
    private static final String URL = "jdbc:postgresql://localhost:5432/vehicle_db";   // your database name
    private static final String USER = "postgres";
    private static final String PASSWORD = "12345678";

    // Do NOT keep a single static connection – return a fresh one each time
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC Driver not found", e);
        }
    }

    // Optional: close a connection safely
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}