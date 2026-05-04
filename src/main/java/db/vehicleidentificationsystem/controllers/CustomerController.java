package db.vehicleidentificationsystem.controllers;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import db.vehicleidentificationsystem.database.DatabaseConnection;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class CustomerController implements Initializable {

    @FXML private TableView<VehicleItem> vehicleTable;
    @FXML private TableColumn<VehicleItem, Integer> colVehicleId;
    @FXML private TableColumn<VehicleItem, String> colRegistration;
    @FXML private TableColumn<VehicleItem, String> colMake;
    @FXML private TableColumn<VehicleItem, String> colModel;
    @FXML private TableColumn<VehicleItem, Integer> colYear;

    @FXML private ComboBox<String> vehicleCombo;
    @FXML private ComboBox<String> targetRoleCombo;
    @FXML private TextArea queryTextArea;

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
    @FXML private Button shadowButton;
    @FXML private Button fadeButton;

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

        // Load real data into ScrollPane
        loadRealUpdates();

        // Setup Pagination
        pagination.setPageCount(5);
        pagination.setMaxPageIndicatorCount(5);
        pagination.setPageFactory(this::createPaginationPage);

        // Setup FadeTransition
        setupFadeTransition();
    }

    public void setCurrentUserId(int userId) {
        this.currentCustomerId = userId;
        loadMyVehicles();
        loadVehicleCombo();
        loadQueryHistory();
        loadRealUpdates();
        pagination.setPageFactory(this::createPaginationPage);
    }

    // ==================== SCROLLPANE WITH REAL DATA ====================
    private void loadRealUpdates() {
        updatesContainer.getChildren().clear();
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
            statusLabel.setText("Loaded " + count + " updates");
        } catch (SQLException e) {
            statusLabel.setText("Error loading updates: " + e.getMessage());
            for (int i = 1; i <= 25; i++) {
                Label errorLabel = new Label(i + ". Demo update - Connect to database for real data");
                errorLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-padding: 5;");
                updatesContainer.getChildren().add(errorLabel);
            }
        }
    }

    // ==================== FADE TRANSITION ====================
    private void setupFadeTransition() {
        if (fadeButton != null) {
            FadeTransition ft = new FadeTransition(Duration.seconds(1), fadeButton);
            ft.setFromValue(1.0);
            ft.setToValue(0.1);
            ft.setCycleCount(FadeTransition.INDEFINITE);
            ft.setAutoReverse(true);
            ft.play();
        }
    }

    // ==================== PROGRESS INDICATORS ====================
    @FXML
    private void startProgress() {
        progressBar.setProgress(0.0);
        progressIndicator.setProgress(0.0);
        Thread thread = new Thread(() -> {
            double progress = 0.0;
            while (progress < 1.0) {
                progress += 0.01;
                final double p = progress;
                javafx.application.Platform.runLater(() -> {
                    progressBar.setProgress(p);
                    progressIndicator.setProgress(p);
                    statusLabel.setText("Profile completion: " + String.format("%.0f", p * 100) + "%");
                });
                try { Thread.sleep(50); } catch (InterruptedException e) {}
            }
            javafx.application.Platform.runLater(() -> statusLabel.setText("Profile updated!"));
        });
        thread.start();
    }

    // ==================== PAGINATION ====================
    private VBox createPaginationPage(int pageIndex) {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));
        vbox.setPrefHeight(320);

        TableView<VehicleItem> table = new TableView<>();
        table.setPrefHeight(300);
        table.setPrefWidth(700);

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

        int offset = pageIndex * 5;
        String sql = "SELECT id, registration_number, make, model, year FROM vehicles WHERE owner_id = ? ORDER BY id LIMIT 5 OFFSET " + offset;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, currentCustomerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                table.getItems().add(new VehicleItem(
                        rs.getInt("id"),
                        rs.getString("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getInt("year")
                ));
            }
            statusLabel.setText("Page " + (pageIndex + 1) + ": " + table.getItems().size() + " vehicles");
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
        }

        vbox.getChildren().add(table);
        return vbox;
    }

    // ==================== VEHICLE METHODS ====================
    @FXML
    private void loadMyVehicles() {
        vehicleTable.getItems().clear();
        if (currentCustomerId == -1) return;
        String sql = "SELECT id, registration_number, make, model, year FROM vehicles WHERE owner_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, currentCustomerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                vehicleTable.getItems().add(new VehicleItem(
                        rs.getInt("id"),
                        rs.getString("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getInt("year")
                ));
            }
            statusLabel.setText("Loaded " + vehicleTable.getItems().size() + " vehicles.");
        } catch (SQLException e) {
            statusLabel.setText("DB error: " + e.getMessage());
        }
    }

    private void loadVehicleCombo() {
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
        queryTextArea.clear();
        targetRoleCombo.setValue(null);
        statusLabel.setText("Select vehicle, recipient and enter your question.");
    }

    @FXML
    private void submitQuery() {
        String selected = vehicleCombo.getValue();
        String targetRole = targetRoleCombo.getValue();
        String queryText = queryTextArea.getText();

        if (selected == null || targetRole == null || queryText.isEmpty()) {
            statusLabel.setText("Select vehicle, recipient, and enter a question.");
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
            statusLabel.setText("Query submitted to " + targetRole);
            queryTextArea.clear();
            targetRoleCombo.setValue(null);
            loadQueryHistory();
            loadRealUpdates();
        } catch (SQLException e) {
            statusLabel.setText("Submit failed: " + e.getMessage());
        }
    }

    @FXML
    private void loadQueryHistory() {
        queryTable.getItems().clear();
        if (currentCustomerId == -1) return;
        String sql = "SELECT query_date, query_text, response_text, target_role FROM customer_queries WHERE customer_id = ? ORDER BY query_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, currentCustomerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                queryTable.getItems().add(new QueryItem(
                        rs.getDate("query_date").toString(),
                        rs.getString("target_role"),
                        rs.getString("query_text"),
                        rs.getString("response_text") != null ? rs.getString("response_text") : "Awaiting response"
                ));
            }
            statusLabel.setText("Loaded " + queryTable.getItems().size() + " queries.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==================== MENU HANDLERS ====================
    @FXML private void handleLogout() { navigateToLogin(); }
    @FXML private void handleExit() { ((Stage) statusLabel.getScene().getWindow()).close(); }
    @FXML private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Vehicle Identification System");
        alert.setContentText("Customer Dashboard v1.0\n\nFeatures:\n- TableView for vehicles and queries\n- ScrollPane with real vehicle updates\n- Pagination for vehicles (5 per page)\n- Progress Bar & Indicator\n- DropShadow Effect\n- FadeTransition Effect");
        alert.showAndWait();
    }

    private void navigateToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/db/vehicleidentificationsystem/login-view.fxml"));
            VBox root = loader.load();
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 600, 500));
            stage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ==================== INNER CLASSES ====================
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