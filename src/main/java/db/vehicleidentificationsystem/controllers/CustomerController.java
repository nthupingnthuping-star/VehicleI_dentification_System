package db.vehicleidentificationsystem.controllers;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import db.vehicleidentificationsystem.database.DatabaseConnection;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class CustomerController implements Initializable {

    // TableView for Vehicles
    @FXML private TableView<VehicleItem> vehicleTable;
    @FXML private TableColumn<VehicleItem, Integer> colVehicleId;
    @FXML private TableColumn<VehicleItem, String> colRegistration;
    @FXML private TableColumn<VehicleItem, String> colMake;
    @FXML private TableColumn<VehicleItem, String> colModel;
    @FXML private TableColumn<VehicleItem, Integer> colYear;

    // Query Components
    @FXML private ComboBox<String> vehicleCombo;
    @FXML private ComboBox<String> targetRoleCombo;
    @FXML private TextArea queryTextArea;

    // TableView for Queries
    @FXML private TableView<QueryItem> queryTable;
    @FXML private TableColumn<QueryItem, String> colQueryDate;
    @FXML private TableColumn<QueryItem, String> colTargetRole;
    @FXML private TableColumn<QueryItem, String> colQueryText;
    @FXML private TableColumn<QueryItem, String> colResponseText;

    // Dashboard Info Tab
    @FXML private VBox updatesContainer;
    @FXML private Pagination pagination;
    @FXML private ProgressBar progressBar;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private Button refreshButton;
    @FXML private Button submitButton;
    @FXML private Button updateProgressBtn;
    @FXML private Label statusLabel;

    private int currentCustomerId = -1;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Setup table columns
        colVehicleId.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colRegistration.setCellValueFactory(new PropertyValueFactory<>("registrationNumber"));
        colMake.setCellValueFactory(new PropertyValueFactory<>("make"));
        colModel.setCellValueFactory(new PropertyValueFactory<>("model"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));

        colQueryDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colTargetRole.setCellValueFactory(new PropertyValueFactory<>("targetRole"));
        colQueryText.setCellValueFactory(new PropertyValueFactory<>("question"));
        colResponseText.setCellValueFactory(new PropertyValueFactory<>("response"));

        // Setup target role dropdown
        targetRoleCombo.getItems().addAll("WORKSHOP", "POLICE", "INSURANCE", "ADMIN");

        // Setup Visual Effects on existing buttons
        setupDropShadowOnSubmitButton();
        setupFadeTransitionOnRefreshButton();

        // Setup Pagination
        if (pagination != null) {
            pagination.setPageCount(5);
            pagination.setMaxPageIndicatorCount(5);
        }
    }

    private void setupDropShadowOnSubmitButton() {
        if (submitButton != null) {
            DropShadow dropShadow = new DropShadow();
            dropShadow.setRadius(12);
            dropShadow.setOffsetX(5);
            dropShadow.setOffsetY(5);
            dropShadow.setColor(Color.rgb(0, 0, 0, 0.5));
            submitButton.setEffect(dropShadow);

            submitButton.setOnMouseEntered(e -> {
                DropShadow biggerShadow = new DropShadow();
                biggerShadow.setRadius(18);
                biggerShadow.setOffsetX(8);
                biggerShadow.setOffsetY(8);
                biggerShadow.setColor(Color.rgb(0, 0, 0, 0.6));
                submitButton.setEffect(biggerShadow);
                submitButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
            });

            submitButton.setOnMouseExited(e -> {
                submitButton.setEffect(dropShadow);
                submitButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
            });

            submitButton.setOnMousePressed(e -> {
                DropShadow pressedShadow = new DropShadow();
                pressedShadow.setRadius(6);
                pressedShadow.setOffsetX(2);
                pressedShadow.setOffsetY(2);
                pressedShadow.setColor(Color.rgb(0, 0, 0, 0.8));
                submitButton.setEffect(pressedShadow);
                submitButton.setStyle("-fx-background-color: #1e8449; -fx-text-fill: white; -fx-font-weight: bold;");
            });

            submitButton.setOnMouseReleased(e -> {
                submitButton.setEffect(dropShadow);
                submitButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
            });
        }
    }

    private void setupFadeTransitionOnRefreshButton() {
        if (refreshButton != null) {
            FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1.2), refreshButton);
            fadeTransition.setFromValue(1.0);
            fadeTransition.setToValue(0.3);
            fadeTransition.setCycleCount(FadeTransition.INDEFINITE);
            fadeTransition.setAutoReverse(true);
            fadeTransition.play();

            refreshButton.setOnMouseEntered(e -> {
                fadeTransition.pause();
                refreshButton.setOpacity(1.0);
                refreshButton.setStyle("-fx-background-color: #45a049; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
            });

            refreshButton.setOnMouseExited(e -> {
                fadeTransition.play();
                refreshButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
            });

            refreshButton.setOnMousePressed(e -> {
                refreshButton.setStyle("-fx-background-color: #2c6e8f; -fx-text-fill: white; -fx-font-weight: bold;");
            });

            refreshButton.setOnMouseReleased(e -> {
                refreshButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
            });
        }
    }

    public void setCurrentUserId(int userId) {
        this.currentCustomerId = userId;
        loadMyVehicles();
        loadVehicleCombo();
        loadQueryHistory();
        loadRealUpdates();
        updateProgress();
        if (pagination != null) {
            pagination.setPageFactory(this::createPaginationPage);
        }
    }

    private void loadRealUpdates() {
        if (updatesContainer == null) return;
        updatesContainer.getChildren().clear();

        if (currentCustomerId == -1) {
            for (int i = 1; i <= 25; i++) {
                Label demoLabel = new Label(i + ". Please log in to see your vehicle updates.");
                demoLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-padding: 5;");
                updatesContainer.getChildren().add(demoLabel);
            }
            if (statusLabel != null) statusLabel.setText("Please log in");
            return;
        }

        String sql = "SELECT 'Your vehicle ' || registration_number || ' - ' || make || ' ' || model || ' (' || year || ')' as info " +
                "FROM vehicles WHERE owner_id = ? UNION ALL " +
                "SELECT 'Query submitted on ' || query_date || ' to ' || target_role as info " +
                "FROM customer_queries WHERE customer_id = ? ORDER BY info DESC LIMIT 30";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, currentCustomerId);
            pstmt.setInt(2, currentCustomerId);
            ResultSet rs = pstmt.executeQuery();
            int count = 0;
            while (rs.next()) {
                count++;
                Label updateLabel = new Label(count + ". " + rs.getString("info"));
                updateLabel.setStyle("-fx-text-fill: #bdc3c7; -fx-padding: 5; -fx-wrap-text: true;");
                updatesContainer.getChildren().add(updateLabel);
            }
            if (count == 0) {
                for (int i = 1; i <= 25; i++) {
                    Label sampleLabel = new Label(i + ". Welcome to Vehicle Identification System");
                    sampleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-padding: 5;");
                    updatesContainer.getChildren().add(sampleLabel);
                }
            }
            if (statusLabel != null) statusLabel.setText("Loaded " + count + " updates");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error loading updates: " + e.getMessage());
            for (int i = 1; i <= 25; i++) {
                Label errorLabel = new Label(i + ". Demo update - Connect to database for real data");
                errorLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-padding: 5;");
                updatesContainer.getChildren().add(errorLabel);
            }
        }
    }

    // ==================== REAL PROGRESS INDICATOR ====================
    private void updateProgress() {
        if (progressBar == null || progressIndicator == null) return;

        new Thread(() -> {
            try {
                int vehicleCount = 0;
                int queryCount = 0;

                String vehicleSql = "SELECT COUNT(*) FROM vehicles WHERE owner_id = ?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(vehicleSql)) {
                    pstmt.setInt(1, currentCustomerId);
                    ResultSet rs = pstmt.executeQuery();
                    if (rs.next()) {
                        vehicleCount = rs.getInt(1);
                    }
                }

                String querySql = "SELECT COUNT(*) FROM customer_queries WHERE customer_id = ?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(querySql)) {
                    pstmt.setInt(1, currentCustomerId);
                    ResultSet rs = pstmt.executeQuery();
                    if (rs.next()) {
                        queryCount = rs.getInt(1);
                    }
                }

                int totalScore = Math.min(vehicleCount, 10) + Math.min(queryCount, 10);
                double progress = totalScore / 20.0;
                int percentage = (int)(progress * 100);

                String message;
                if (percentage < 25) {
                    message = "Beginner - Add more vehicles";
                } else if (percentage < 50) {
                    message = "Getting started - Keep going!";
                } else if (percentage < 75) {
                    message = "Good progress!";
                } else if (percentage < 100) {
                    message = "Almost complete!";
                } else {
                    message = "Complete - Profile fully set up!";
                }

                final double finalProgress = progress;
                final int finalPercentage = percentage;
                final String finalMessage = message;
                final int finalVehicleCount = vehicleCount;
                final int finalQueryCount = queryCount;

                Platform.runLater(() -> {
                    progressBar.setProgress(finalProgress);
                    progressIndicator.setProgress(finalProgress);
                    if (statusLabel != null) {
                        statusLabel.setText("Profile: " + finalPercentage + "% - " + finalMessage + " (" + finalVehicleCount + " vehicles, " + finalQueryCount + " queries)");
                    }
                });
            } catch (SQLException e) {
                Platform.runLater(() -> {
                    if (statusLabel != null) statusLabel.setText("Error loading progress: " + e.getMessage());
                });
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void startProgress() {
        if (progressBar == null || progressIndicator == null) return;

        progressBar.setProgress(0.0);
        progressIndicator.setProgress(0.0);

        Thread thread = new Thread(() -> {
            try {
                int vehicleCount = 0;
                int queryCount = 0;

                String vehicleSql = "SELECT COUNT(*) FROM vehicles WHERE owner_id = ?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(vehicleSql)) {
                    pstmt.setInt(1, currentCustomerId);
                    ResultSet rs = pstmt.executeQuery();
                    if (rs.next()) {
                        vehicleCount = rs.getInt(1);
                    }
                }

                String querySql = "SELECT COUNT(*) FROM customer_queries WHERE customer_id = ?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(querySql)) {
                    pstmt.setInt(1, currentCustomerId);
                    ResultSet rs = pstmt.executeQuery();
                    if (rs.next()) {
                        queryCount = rs.getInt(1);
                    }
                }

                int totalScore = Math.min(vehicleCount, 10) + Math.min(queryCount, 10);
                double targetProgress = totalScore / 20.0;

                double progress = 0.0;
                while (progress < targetProgress) {
                    progress += 0.02;
                    final double p = progress;
                    Platform.runLater(() -> {
                        if (progressBar != null) progressBar.setProgress(p);
                        if (progressIndicator != null) progressIndicator.setProgress(p);
                        if (statusLabel != null) statusLabel.setText("Updating profile: " + String.format("%.0f", p * 100) + "%");
                    });
                    try { Thread.sleep(50); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }

                final int finalVehicleCount = vehicleCount;
                final int finalQueryCount = queryCount;
                final int finalPercentage = (int)(targetProgress * 100);

                String message;
                if (finalPercentage < 25) {
                    message = "Beginner - Add more vehicles";
                } else if (finalPercentage < 50) {
                    message = "Getting started - Keep going!";
                } else if (finalPercentage < 75) {
                    message = "Good progress!";
                } else if (finalPercentage < 100) {
                    message = "Almost complete!";
                } else {
                    message = "Complete - Profile fully set up!";
                }

                final String finalMessage = message;

                Platform.runLater(() -> {
                    if (statusLabel != null) statusLabel.setText("Profile: " + finalPercentage + "% - " + finalMessage + " (" + finalVehicleCount + " vehicles, " + finalQueryCount + " queries)");
                });
            } catch (SQLException e) {
                Platform.runLater(() -> {
                    if (statusLabel != null) statusLabel.setText("Error: " + e.getMessage());
                });
            }
        });
        thread.start();
    }

    private VBox createPaginationPage(int pageIndex) {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));
        vbox.setPrefHeight(320);
        vbox.setStyle("-fx-background-color: #34495e;");

        TableView<VehicleItem> table = new TableView<>();
        table.setPrefHeight(300);
        table.setPrefWidth(700);
        table.setStyle("-fx-background-color: #34495e;");

        TableColumn<VehicleItem, Integer> idCol = new TableColumn<>("Vehicle ID");
        idCol.setPrefWidth(80);
        idCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getVehicleId()).asObject());

        TableColumn<VehicleItem, String> regCol = new TableColumn<>("Registration");
        regCol.setPrefWidth(120);
        regCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getRegistrationNumber()));

        TableColumn<VehicleItem, String> makeCol = new TableColumn<>("Make");
        makeCol.setPrefWidth(100);
        makeCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getMake()));

        TableColumn<VehicleItem, String> modelCol = new TableColumn<>("Model");
        modelCol.setPrefWidth(100);
        modelCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getModel()));

        TableColumn<VehicleItem, Integer> yearCol = new TableColumn<>("Year");
        yearCol.setPrefWidth(80);
        yearCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getYear()).asObject());

        table.getColumns().addAll(idCol, regCol, makeCol, modelCol, yearCol);

        if (currentCustomerId != -1) {
            int offset = pageIndex * 5;
            String sql = "SELECT id, registration_number, make, model, year FROM vehicles WHERE owner_id = ? ORDER BY id LIMIT 5 OFFSET " + offset;
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, currentCustomerId);
                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    VehicleItem item = new VehicleItem(
                            rs.getInt("id"),
                            rs.getString("registration_number"),
                            rs.getString("make"),
                            rs.getString("model"),
                            rs.getInt("year")
                    );
                    table.getItems().add(item);
                }
                final int pageNum = pageIndex + 1;
                final int itemCount = table.getItems().size();
                Platform.runLater(() -> {
                    if (statusLabel != null) statusLabel.setText("Page " + pageNum + ": " + itemCount + " vehicles");
                });
            } catch (SQLException e) {
                Platform.runLater(() -> {
                    if (statusLabel != null) statusLabel.setText("Error: " + e.getMessage());
                });
            }
        }

        vbox.getChildren().add(table);
        return vbox;
    }

    @FXML
    private void loadMyVehicles() {
        if (vehicleTable == null) return;
        vehicleTable.getItems().clear();
        if (currentCustomerId == -1) {
            if (statusLabel != null) statusLabel.setText("No user logged in");
            return;
        }
        String sql = "SELECT id, registration_number, make, model, year FROM vehicles WHERE owner_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, currentCustomerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                VehicleItem item = new VehicleItem(
                        rs.getInt("id"),
                        rs.getString("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getInt("year")
                );
                vehicleTable.getItems().add(item);
            }
            updateProgress();
            final int vehicleCount = vehicleTable.getItems().size();
            if (statusLabel != null) statusLabel.setText("Loaded " + vehicleCount + " vehicles.");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("DB error: " + e.getMessage());
        }
    }

    private void loadVehicleCombo() {
        if (vehicleCombo == null) return;
        vehicleCombo.getItems().clear();
        if (currentCustomerId == -1) return;
        String sql = "SELECT id, registration_number FROM vehicles WHERE owner_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, currentCustomerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                vehicleCombo.getItems().add(rs.getInt("id") + " - " + rs.getString("registration_number"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void newQuery() {
        if (queryTextArea != null) queryTextArea.clear();
        if (targetRoleCombo != null) targetRoleCombo.setValue(null);
        if (statusLabel != null) statusLabel.setText("Select vehicle, recipient and enter your question.");
    }

    @FXML
    private void submitQuery() {
        String selected = vehicleCombo != null ? vehicleCombo.getValue() : null;
        String targetRole = targetRoleCombo != null ? targetRoleCombo.getValue() : null;
        String queryText = queryTextArea != null ? queryTextArea.getText() : null;

        if (selected == null || targetRole == null || queryText == null || queryText.isEmpty()) {
            if (statusLabel != null) statusLabel.setText("Select vehicle, recipient, and enter a question.");
            return;
        }
        int vehicleId = Integer.parseInt(selected.split(" - ")[0]);
        String sql = "INSERT INTO customer_queries (customer_id, vehicle_id, query_date, query_text, target_role, response_text) VALUES (?, ?, CURRENT_DATE, ?, ?, NULL)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, currentCustomerId);
            pstmt.setInt(2, vehicleId);
            pstmt.setString(3, queryText);
            pstmt.setString(4, targetRole);
            pstmt.executeUpdate();
            if (statusLabel != null) statusLabel.setText("Query submitted to " + targetRole);
            if (queryTextArea != null) queryTextArea.clear();
            if (targetRoleCombo != null) targetRoleCombo.setValue(null);
            loadQueryHistory();
            loadRealUpdates();
            updateProgress();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Submit failed: " + e.getMessage());
        }
    }

    @FXML
    private void loadQueryHistory() {
        if (queryTable == null) return;
        queryTable.getItems().clear();
        if (currentCustomerId == -1) return;
        String sql = "SELECT query_date, query_text, response_text, target_role FROM customer_queries WHERE customer_id = ? ORDER BY query_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, currentCustomerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                QueryItem item = new QueryItem(
                        rs.getDate("query_date").toString(),
                        rs.getString("target_role"),
                        rs.getString("query_text"),
                        rs.getString("response_text") != null ? rs.getString("response_text") : "Awaiting response"
                );
                queryTable.getItems().add(item);
            }
            final int queryCount = queryTable.getItems().size();
            if (statusLabel != null) statusLabel.setText("Loaded " + queryCount + " queries.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleRefresh() {
        loadMyVehicles();
        loadVehicleCombo();
        loadQueryHistory();
        loadRealUpdates();
        updateProgress();
        if (pagination != null) {
            pagination.setPageFactory(this::createPaginationPage);
        }
        if (statusLabel != null) statusLabel.setText("All data refreshed!");
    }

    @FXML
    private void handleLogout() {
        navigateToLogin();
    }

    @FXML
    private void handleExit() {
        if (statusLabel != null && statusLabel.getScene() != null) {
            ((Stage) statusLabel.getScene().getWindow()).close();
        }
    }

    @FXML
    private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Vehicle Identification System");
        alert.setContentText("Customer Dashboard v2.0\n\nFeatures:\n- TableView for vehicles and queries\n- ScrollPane with real vehicle updates\n- Pagination for vehicles (5 per page)\n- Progress Bar & Indicator (based on vehicles + queries)\n- DropShadow Effect on Submit Button\n- FadeTransition Effect on Refresh Button");
        alert.showAndWait();
    }

    private void navigateToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/db/vehicleidentificationsystem/login-view.fxml"));
            VBox root = loader.load();
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 600, 500));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Inner Classes for TableView Items
    public static class VehicleItem {
        private final int vehicleId;
        private final String registrationNumber;
        private final String make;
        private final String model;
        private final int year;

        public VehicleItem(int id, String reg, String make, String model, int year) {
            this.vehicleId = id;
            this.registrationNumber = reg;
            this.make = make;
            this.model = model;
            this.year = year;
        }

        public int getVehicleId() { return vehicleId; }
        public String getRegistrationNumber() { return registrationNumber; }
        public String getMake() { return make; }
        public String getModel() { return model; }
        public int getYear() { return year; }
    }

    public static class QueryItem {
        private final String date;
        private final String targetRole;
        private final String question;
        private final String response;

        public QueryItem(String date, String targetRole, String q, String r) {
            this.date = date;
            this.targetRole = targetRole;
            this.question = q;
            this.response = r;
        }

        public String getDate() { return date; }
        public String getTargetRole() { return targetRole; }
        public String getQuestion() { return question; }
        public String getResponse() { return response; }
    }
}