package db.vehicleidentificationsystem.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import db.vehicleidentificationsystem.database.DatabaseConnection;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Button loginButton;
    @FXML private Label statusLabel;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        roleComboBox.getItems().addAll("ADMIN", "CUSTOMER", "WORKSHOP", "POLICE", "INSURANCE");
        roleComboBox.setValue("ADMIN");
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String role = roleComboBox.getValue();

        if (username.isEmpty() || password.isEmpty() || role == null) {
            statusLabel.setText("Please fill all fields.");
            return;
        }

        String sql = "SELECT id, role FROM users WHERE username = ? AND password = ? AND UPPER(role) = UPPER(?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, role);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int userId = rs.getInt("id");
                String dbRole = rs.getString("role");
                statusLabel.setText("Login successful!");
                openDashboard(dbRole, userId);
            } else {
                statusLabel.setText("Invalid credentials");
            }
            rs.close();
        } catch (SQLException e) {
            statusLabel.setText("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void openDashboard(String role, int userId) {
        String fxmlFile;
        switch (role.toUpperCase()) {
            case "ADMIN":
                fxmlFile = "/db/vehicleidentificationsystem/admin-view.fxml";
                break;
            case "CUSTOMER":
                fxmlFile = "/db/vehicleidentificationsystem/customer-view.fxml";
                break;
            case "WORKSHOP":
                fxmlFile = "/db/vehicleidentificationsystem/workshop-view.fxml";
                break;
            case "POLICE":
                fxmlFile = "/db/vehicleidentificationsystem/police-view.fxml";
                break;
            case "INSURANCE":
                fxmlFile = "/db/vehicleidentificationsystem/insurance-view.fxml";
                break;
            default:
                statusLabel.setText("Unknown role: " + role);
                return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();

            Object controller = loader.getController();
            if (controller instanceof AdminController) {
                ((AdminController) controller).setCurrentUserId(userId);
            } else if (controller instanceof CustomerController) {
                ((CustomerController) controller).setCurrentUserId(userId);
            } else if (controller instanceof WorkshopController) {
                ((WorkshopController) controller).setCurrentUserId(userId);
            } else if (controller instanceof PoliceController) {
                ((PoliceController) controller).setCurrentUserId(userId);
            } else if (controller instanceof InsuranceController) {
                ((InsuranceController) controller).setCurrentUserId(userId);
            }

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 700));
            stage.setTitle(role + " Dashboard - Vehicle Identification System");
            stage.show();
            statusLabel.setText("Dashboard loaded!");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error loading dashboard: " + e.getMessage());
        }
    }

    @FXML
    private void handleRegister() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/db/vehicleidentificationsystem/register-view.fxml"));
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root, 600, 500));
            stage.setTitle("Register - Vehicle Identification System");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error: " + e.getMessage());
        }
    }
}