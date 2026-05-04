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
import java.time.LocalDate;
import java.util.ResourceBundle;

public class WorkshopController implements Initializable {

    @FXML private TextField regField, makeField, modelField, yearField, ownerIdField;
    @FXML private ComboBox<String> vehicleCombo;
    @FXML private DatePicker serviceDatePicker;
    @FXML private ComboBox<String> serviceTypeCombo;
    @FXML private TextField costField;
    @FXML private TextArea descriptionArea;
    @FXML private ComboBox<String> searchVehicleCombo;

    @FXML private TableView<ServiceItem> serviceHistoryTable;
    @FXML private TableColumn<ServiceItem, Integer> colServiceId;
    @FXML private TableColumn<ServiceItem, String> colServiceDate;
    @FXML private TableColumn<ServiceItem, String> colServiceType;
    @FXML private TableColumn<ServiceItem, String> colServiceDesc;
    @FXML private TableColumn<ServiceItem, Double> colCost;

    @FXML private TableView<QueryItem> queriesTable;
    @FXML private TableColumn<QueryItem, Integer> colQueryId;
    @FXML private TableColumn<QueryItem, String> colQueryCustomer;
    @FXML private TableColumn<QueryItem, String> colQueryVehicle;
    @FXML private TableColumn<QueryItem, String> colQueryDate;
    @FXML private TableColumn<QueryItem, String> colQueryText;
    @FXML private TableColumn<QueryItem, String> colQueryResponse;
    @FXML private TextArea responseArea;

    @FXML private ProgressBar progressBar;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private Pagination pagination;
    @FXML private Button shadowButton;
    @FXML private Button fadeButton;
    @FXML private Label statusLabel;

    private int currentUserId = -1;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Setup table columns
        colServiceId.setCellValueFactory(new PropertyValueFactory<>("serviceId"));
        colServiceDate.setCellValueFactory(new PropertyValueFactory<>("serviceDate"));
        colServiceType.setCellValueFactory(new PropertyValueFactory<>("serviceType"));
        colServiceDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colCost.setCellValueFactory(new PropertyValueFactory<>("cost"));

        colQueryId.setCellValueFactory(new PropertyValueFactory<>("queryId"));
        colQueryCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colQueryVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colQueryDate.setCellValueFactory(new PropertyValueFactory<>("queryDate"));
        colQueryText.setCellValueFactory(new PropertyValueFactory<>("queryText"));
        colQueryResponse.setCellValueFactory(new PropertyValueFactory<>("responseText"));

        // Load service type dropdown
        serviceTypeCombo.getItems().addAll(
                "Oil Change", "Tire Rotation", "Brake Service", "Engine Tune-up",
                "Battery Replacement", "Transmission Service", "Air Filter Replacement",
                "Coolant Flush", "Wheel Alignment", "Full Service"
        );

        loadVehicleDropdowns();
        setupFadeTransition();

        // Setup pagination
        refreshPagination();

        loadAllServiceRecords();
        loadQueries();
    }

    private void refreshPagination() {
        int totalRecords = 0;
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM service_records")) {
            if (rs.next()) {
                totalRecords = rs.getInt(1);
            }
        } catch (SQLException e) {
            statusLabel.setText("Error counting records: " + e.getMessage());
        }

        int pageCount = Math.max(1, (int) Math.ceil(totalRecords / 5.0));
        pagination.setPageCount(pageCount);
        pagination.setMaxPageIndicatorCount(5);
        pagination.setPageFactory(this::createPaginationPage);
        statusLabel.setText("Total service records: " + totalRecords + " (" + pageCount + " pages)");
    }

    private VBox createPaginationPage(int pageIndex) {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));
        vbox.setPrefHeight(380);

        TableView<ServiceItem> table = new TableView<>();
        table.setPrefHeight(350);
        table.setPrefWidth(950);

        // Create columns - same style as Admin
        TableColumn<ServiceItem, Integer> idCol = new TableColumn<>("Service ID");
        idCol.setPrefWidth(80);
        idCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getServiceId()).asObject());

        TableColumn<ServiceItem, String> dateCol = new TableColumn<>("Date");
        dateCol.setPrefWidth(120);
        dateCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getServiceDate()));

        TableColumn<ServiceItem, String> typeCol = new TableColumn<>("Service Type");
        typeCol.setPrefWidth(200);
        typeCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getServiceType()));

        TableColumn<ServiceItem, Double> costCol = new TableColumn<>("Cost (Kes)");
        costCol.setPrefWidth(120);
        costCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getCost()).asObject());

        TableColumn<ServiceItem, String> descCol = new TableColumn<>("Description");
        descCol.setPrefWidth(350);
        descCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDescription()));

        table.getColumns().addAll(idCol, dateCol, typeCol, costCol, descCol);

        // Load data for current page (5 records per page)
        int offset = pageIndex * 5;
        String sql = "SELECT service_id, service_date, service_type, description, cost FROM service_records ORDER BY service_date DESC LIMIT 5 OFFSET " + offset;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                table.getItems().add(new ServiceItem(
                        rs.getInt("service_id"),
                        rs.getDate("service_date").toString(),
                        rs.getString("service_type"),
                        rs.getString("description") != null ? rs.getString("description") : "",
                        rs.getDouble("cost")
                ));
            }
            statusLabel.setText("Page " + (pageIndex + 1) + ": " + table.getItems().size() + " service records");
        } catch (SQLException e) {
            statusLabel.setText("Error loading page: " + e.getMessage());
        }

        vbox.getChildren().add(table);
        return vbox;
    }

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

    @FXML
    private void startProgress() {
        progressBar.setProgress(0.0);
        progressIndicator.setProgress(0.0);

        // Get actual progress from service records count
        int serviceCount = 0;
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM service_records")) {
            if (rs.next()) serviceCount = rs.getInt(1);
        } catch (SQLException e) {}

        double targetProgress = Math.min(serviceCount / 10.0, 1.0);

        Thread thread = new Thread(() -> {
            double progress = 0.0;
            while (progress < targetProgress) {
                progress += 0.01;
                final double p = progress;
                javafx.application.Platform.runLater(() -> {
                    progressBar.setProgress(p);
                    progressIndicator.setProgress(p);
                    statusLabel.setText("Target: " + String.format("%.0f", p * 100) + "%");
                });
                try { Thread.sleep(30); } catch (InterruptedException e) {}
            }
            javafx.application.Platform.runLater(() -> statusLabel.setText("Monthly target updated!"));
        });
        thread.start();
    }

    public void setCurrentUserId(int userId) {
        this.currentUserId = userId;
        loadQueries();
    }

    private void loadVehicleDropdowns() {
        vehicleCombo.getItems().clear();
        searchVehicleCombo.getItems().clear();
        String sql = "SELECT id, registration_number FROM vehicles ORDER BY registration_number";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String item = rs.getInt("id") + " - " + rs.getString("registration_number");
                vehicleCombo.getItems().add(item);
                searchVehicleCombo.getItems().add(item);
            }
        } catch (SQLException e) {
            statusLabel.setText("Error loading vehicles: " + e.getMessage());
        }
    }

    @FXML
    public void loadAllServiceRecords() {
        serviceHistoryTable.getItems().clear();
        String sql = "SELECT service_id, service_date, service_type, description, cost FROM service_records ORDER BY service_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                serviceHistoryTable.getItems().add(new ServiceItem(
                        rs.getInt("service_id"),
                        rs.getDate("service_date").toString(),
                        rs.getString("service_type"),
                        rs.getString("description") != null ? rs.getString("description") : "",
                        rs.getDouble("cost")
                ));
            }
            statusLabel.setText("Loaded " + serviceHistoryTable.getItems().size() + " service records");
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void registerVehicle() {
        String reg = regField.getText();
        String make = makeField.getText();
        String model = modelField.getText();
        String yearText = yearField.getText();

        if (reg.isEmpty() || make.isEmpty() || model.isEmpty() || yearText.isEmpty()) {
            statusLabel.setText("Fill all required fields.");
            return;
        }

        int year;
        try { year = Integer.parseInt(yearText); }
        catch (NumberFormatException e) { statusLabel.setText("Invalid year"); return; }

        Integer ownerId = ownerIdField.getText().isEmpty() ? null : Integer.parseInt(ownerIdField.getText());

        String sql = "INSERT INTO vehicles (registration_number, make, model, year, owner_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, reg);
            pstmt.setString(2, make);
            pstmt.setString(3, model);
            pstmt.setInt(4, year);
            if (ownerId != null) pstmt.setInt(5, ownerId);
            else pstmt.setNull(5, Types.INTEGER);
            pstmt.executeUpdate();
            statusLabel.setText("Vehicle registered!");
            clearVehicleForm();
            loadVehicleDropdowns();
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void addService() {
        String selected = vehicleCombo.getValue();
        LocalDate serviceDate = serviceDatePicker.getValue();
        String serviceType = serviceTypeCombo.getValue();
        String costText = costField.getText();
        String description = descriptionArea.getText();

        if (selected == null) { statusLabel.setText("Select a vehicle."); return; }
        if (serviceDate == null) { statusLabel.setText("Select a date."); return; }
        if (serviceType == null) { statusLabel.setText("Select service type."); return; }
        if (costText.isEmpty()) { statusLabel.setText("Enter cost."); return; }

        double cost;
        try { cost = Double.parseDouble(costText); }
        catch (NumberFormatException e) { statusLabel.setText("Invalid cost"); return; }

        int vehicleId = Integer.parseInt(selected.split(" - ")[0]);

        String sql = "INSERT INTO service_records (vehicle_id, service_date, service_type, description, cost) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, vehicleId);
            pstmt.setDate(2, Date.valueOf(serviceDate));
            pstmt.setString(3, serviceType);
            pstmt.setString(4, description != null ? description : "");
            pstmt.setDouble(5, cost);
            pstmt.executeUpdate();
            statusLabel.setText("Service added!");
            clearServiceForm();
            loadAllServiceRecords();
            refreshPagination();
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void searchServiceHistory() {
        String selected = searchVehicleCombo.getValue();
        if (selected == null) {
            loadAllServiceRecords();
            return;
        }

        int vehicleId = Integer.parseInt(selected.split(" - ")[0]);
        serviceHistoryTable.getItems().clear();

        String sql = "SELECT service_id, service_date, service_type, description, cost FROM service_records WHERE vehicle_id = ? ORDER BY service_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, vehicleId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                serviceHistoryTable.getItems().add(new ServiceItem(
                        rs.getInt("service_id"),
                        rs.getDate("service_date").toString(),
                        rs.getString("service_type"),
                        rs.getString("description"),
                        rs.getDouble("cost")
                ));
            }
            statusLabel.setText("Found " + serviceHistoryTable.getItems().size() + " records");
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void loadQueries() {
        queriesTable.getItems().clear();
        String sql = "SELECT cq.query_id, u.username AS customer_name, v.registration_number AS vehicle_reg, " +
                "cq.query_date, cq.query_text, cq.response_text " +
                "FROM customer_queries cq " +
                "JOIN users u ON cq.customer_id = u.id " +
                "JOIN vehicles v ON cq.vehicle_id = v.id " +
                "WHERE cq.target_role = 'WORKSHOP' ORDER BY cq.query_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                queriesTable.getItems().add(new QueryItem(
                        rs.getInt("query_id"),
                        rs.getString("customer_name"),
                        rs.getString("vehicle_reg"),
                        rs.getDate("query_date").toString(),
                        rs.getString("query_text"),
                        rs.getString("response_text") != null ? rs.getString("response_text") : "No response"
                ));
            }
            statusLabel.setText("Loaded " + queriesTable.getItems().size() + " queries");
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void sendResponse() {
        QueryItem selected = queriesTable.getSelectionModel().getSelectedItem();
        String response = responseArea.getText();
        if (selected == null || response.isEmpty()) {
            statusLabel.setText("Select a query and enter response");
            return;
        }
        String sql = "UPDATE customer_queries SET response_text = ? WHERE query_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, response);
            pstmt.setInt(2, selected.getQueryId());
            pstmt.executeUpdate();
            statusLabel.setText("Response sent!");
            responseArea.clear();
            loadQueries();
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML public void clearVehicleForm() {
        regField.clear(); makeField.clear(); modelField.clear(); yearField.clear(); ownerIdField.clear();
        statusLabel.setText("Form cleared");
    }

    @FXML public void clearServiceForm() {
        vehicleCombo.setValue(null); serviceDatePicker.setValue(null); serviceTypeCombo.setValue(null);
        costField.clear(); descriptionArea.clear();
        statusLabel.setText("Form cleared");
    }

    @FXML private void handleLogout() { navigateToLogin(); }
    @FXML private void handleExit() { ((Stage) statusLabel.getScene().getWindow()).close(); }
    @FXML private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Vehicle Identification System");
        alert.setContentText("Workshop Dashboard v1.0\n\nFeatures:\n- TableView for service history\n- ScrollPane with 25+ log entries\n- Pagination for service records (5 per page)\n- Progress Bar & Indicator\n- DropShadow Effect\n- FadeTransition Effect");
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

    // Inner Classes
    public static class ServiceItem {
        private final int serviceId;
        private final String serviceDate;
        private final String serviceType;
        private final String description;
        private final double cost;
        public ServiceItem(int id, String date, String type, String desc, double cost) {
            this.serviceId = id;
            this.serviceDate = date;
            this.serviceType = type;
            this.description = desc;
            this.cost = cost;
        }
        public int getServiceId() { return serviceId; }
        public String getServiceDate() { return serviceDate; }
        public String getServiceType() { return serviceType; }
        public String getDescription() { return description; }
        public double getCost() { return cost; }
    }

    public static class QueryItem {
        private final int queryId;
        private final String customerName;
        private final String vehicleReg;
        private final String queryDate;
        private final String queryText;
        private final String responseText;
        public QueryItem(int id, String cust, String veh, String date, String text, String resp) {
            this.queryId = id;
            this.customerName = cust;
            this.vehicleReg = veh;
            this.queryDate = date;
            this.queryText = text;
            this.responseText = resp;
        }
        public int getQueryId() { return queryId; }
        public String getCustomerName() { return customerName; }
        public String getVehicleReg() { return vehicleReg; }
        public String getQueryDate() { return queryDate; }
        public String getQueryText() { return queryText; }
        public String getResponseText() { return responseText; }
    }
}