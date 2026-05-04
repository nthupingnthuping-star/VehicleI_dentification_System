package db.vehicleidentificationsystem.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import db.vehicleidentificationsystem.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class RegisterController {

    @FXML private TextField usernameField, emailField, phoneField;
    @FXML private PasswordField passwordField, confirmPasswordField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Button registerButton, backToLoginButton;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        roleComboBox.getItems().addAll("Customer", "Workshop");
    }

    @FXML
    public void handleRegister() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirm = confirmPasswordField.getText();
        String role = roleComboBox.getValue();

        if (username.isEmpty() || password.isEmpty() || confirm.isEmpty() || role == null) {
            statusLabel.setText("Fill all required fields.");
            return;
        }
        if (!password.equals(confirm)) {
            statusLabel.setText("Passwords do not match.");
            return;
        }

        String sql = "INSERT INTO users (username, password, role, is_active) VALUES (?, ?, ?, 1)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);  // In production, hash the password
            pstmt.setString(3, role);
            pstmt.executeUpdate();
            statusLabel.setText("Registration successful! Please login.");
            clearForm();
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void handleBackToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/db/vehicleidentificationsystem/login-view.fxml"));
            VBox root = loader.load();
            Stage stage = (Stage) backToLoginButton.getScene().getWindow();
            stage.setScene(new Scene(root, 600, 500));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void clearForm() {
        usernameField.clear(); passwordField.clear(); confirmPasswordField.clear();
        emailField.clear(); phoneField.clear(); roleComboBox.setValue(null);
    }
}