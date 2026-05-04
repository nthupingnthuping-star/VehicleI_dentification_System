package db.vehicleidentificationsystem.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import db.vehicleidentificationsystem.database.DatabaseConnection;
import db.vehicleidentificationsystem.utils.SessionManager;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int userId = rs.getInt("id");
                    String dbRole = rs.getString("role");

                    SessionManager.setCurrentUser(userId, username, dbRole);
                    statusLabel.setText("Login successful!");
                    navigateToDashboard(dbRole);
                } else {
                    statusLabel.setText("Invalid credentials");
                }
            }
        } catch (SQLException e) {
            statusLabel.setText("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/db/vehicleidentificationsystem/register-view.fxml"));
            VBox root = loader.load();
            Scene scene = new Scene(root, 600, 500);
            String css = getClass().getResource("/db/vehicleidentificationsystem/style.css").toExternalForm();
            if (css != null) scene.getStylesheets().add(css);
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Register - Vehicle Identification System");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error loading registration: " + e.getMessage());
        }
    }

    private void navigateToDashboard(String role) {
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

        // DEBUG: Print the path being loaded
        System.out.println("=== DEBUG ===");
        System.out.println("Looking for FXML: " + fxmlFile);
        System.out.println("Resource URL: " + getClass().getResource(fxmlFile));

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            VBox root = loader.load();

            // Inject current user ID into the dashboard controller
            Object controller = loader.getController();
            int userId = SessionManager.getCurrentUserId();

            if (controller instanceof CustomerController) {
                ((CustomerController) controller).setCurrentUserId(userId);
            } else if (controller instanceof WorkshopController) {
                ((WorkshopController) controller).setCurrentUserId(userId);
            } else if (controller instanceof PoliceController) {
                ((PoliceController) controller).setCurrentUserId(userId);
            } else if (controller instanceof InsuranceController) {
                ((InsuranceController) controller).setCurrentUserId(userId);
            } else if (controller instanceof AdminController) {
                ((AdminController) controller).setCurrentUserId(userId);
            }

            Scene scene = new Scene(root, 1000, 700);
            String css = getClass().getResource("/db/vehicleidentificationsystem/style.css").toExternalForm();
            if (css != null) scene.getStylesheets().add(css);

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle(role + " Dashboard - Vehicle Identification System");
            stage.show();
            statusLabel.setText("Dashboard loaded successfully!");

        } catch (Exception e) {
            System.out.println("=== ERROR ===");
            e.printStackTrace();
            statusLabel.setText("Error loading dashboard: " + e.getMessage());
        }
    }
}