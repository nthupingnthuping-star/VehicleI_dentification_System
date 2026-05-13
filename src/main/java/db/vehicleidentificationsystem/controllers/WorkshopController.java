package db.vehicleidentificationsystem.controllers;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.*;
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

    // Statistics Labels
    @FXML private Label totalServicesLabel;
    @FXML private Label totalRevenueLabel;
    @FXML private Label avgServiceCostLabel;
    @FXML private Label totalVehiclesServicedLabel;

    // Progress Bars
    @FXML private ProgressBar servicesProgressBar;
    @FXML private ProgressBar revenueProgressBar;

    // Charts
    @FXML private BarChart<String, Number> servicesByTypeChart;
    @FXML private PieChart revenueByServiceTypeChart;
    @FXML private BarChart<String, Number> monthlyRevenueChart;

    @FXML private ProgressBar progressBar;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private Pagination pagination;
    @FXML private Label statusLabel;
    @FXML private Button refreshChartBtn;

    // Existing buttons for effects
    @FXML private Button registerVehicleBtn;
    @FXML private Button addServiceBtn;
    @FXML private Button searchBtn;
    @FXML private Button showAllBtn;
    @FXML private Button sendResponseBtn;
    @FXML private Button refreshQueriesBtn;
    @FXML private Button startProgressBtn;
    @FXML private Button refreshBtn;
    @FXML private Button updateProgressBtn;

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

        // Apply Visual Effects to existing buttons
        applyDropShadowToButtons();
        applyFadeTransitionToButtons();

        // Setup pagination
        refreshPagination();

        loadAllServiceRecords();
        loadQueries();

        // Load statistics and charts
        updateStatistics();
        loadCharts();

        if (statusLabel != null) statusLabel.setText("Workshop Dashboard Ready");
    }

    // ==================== UPDATE STATISTICS ====================
    private void updateStatistics() {
        new Thread(() -> {
            try {
                int totalServices = 0;
                double totalRevenue = 0;
                double avgCost = 0;
                int uniqueVehicles = 0;

                String sql = "SELECT COUNT(*) as count, COALESCE(SUM(cost), 0) as total, COALESCE(AVG(cost), 0) as average, " +
                        "COUNT(DISTINCT vehicle_id) as unique_vehicles FROM service_records";
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(sql)) {
                    if (rs.next()) {
                        totalServices = rs.getInt("count");
                        totalRevenue = rs.getDouble("total");
                        avgCost = rs.getDouble("average");
                        uniqueVehicles = rs.getInt("unique_vehicles");
                    }
                }

                int finalTotalServices = totalServices;
                double finalTotalRevenue = totalRevenue;
                double finalAvgCost = avgCost;
                int finalUniqueVehicles = uniqueVehicles;

                // Calculate progress (target: 100 services, 500,000 Maloti revenue)
                double serviceProgress = Math.min(finalTotalServices / 100.0, 1.0);
                double revenueProgress = Math.min(finalTotalRevenue / 500000.0, 1.0);

                double finalServiceProgress = serviceProgress;
                double finalRevenueProgress = revenueProgress;

                Platform.runLater(() -> {
                    if (totalServicesLabel != null) totalServicesLabel.setText(String.valueOf(finalTotalServices));
                    if (totalRevenueLabel != null) totalRevenueLabel.setText(String.format("%,.0f M", finalTotalRevenue));
                    if (avgServiceCostLabel != null) avgServiceCostLabel.setText(String.format("%,.0f M", finalAvgCost));
                    if (totalVehiclesServicedLabel != null) totalVehiclesServicedLabel.setText(String.valueOf(finalUniqueVehicles));

                    if (servicesProgressBar != null) servicesProgressBar.setProgress(finalServiceProgress);
                    if (revenueProgressBar != null) revenueProgressBar.setProgress(finalRevenueProgress);
                    if (progressBar != null) progressBar.setProgress(finalServiceProgress);
                    if (progressIndicator != null) progressIndicator.setProgress(finalServiceProgress);

                    if (statusLabel != null) {
                        statusLabel.setText(String.format("Services: %d | Revenue: %,.0f M | Target: %.0f%%",
                                finalTotalServices, finalTotalRevenue, finalServiceProgress * 100));
                    }
                });
            } catch (SQLException e) {
                Platform.runLater(() -> {
                    if (statusLabel != null) statusLabel.setText("Error loading statistics: " + e.getMessage());
                });
                e.printStackTrace();
            }
        }).start();
    }

    // ==================== LOAD CHARTS ====================
    private void loadCharts() {
        loadServicesByTypeChart();
        loadRevenueByServiceTypeChart();
        loadMonthlyRevenueChart();
    }

    @FXML
    private void refreshCharts() {
        loadCharts();
        updateStatistics();
        if (statusLabel != null) statusLabel.setText("Charts and statistics refreshed!");
    }

    private void loadServicesByTypeChart() {
        if (servicesByTypeChart == null) return;

        servicesByTypeChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Number of Services");

        String sql = "SELECT service_type, COUNT(*) as count FROM service_records " +
                "GROUP BY service_type ORDER BY count DESC LIMIT 5";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String type = rs.getString("service_type");
                if (type != null && type.length() > 15) {
                    type = type.substring(0, 12) + "...";
                }
                series.getData().add(new XYChart.Data<>(type != null ? type : "Other", rs.getInt("count")));
            }

            if (series.getData().isEmpty()) {
                series.getData().add(new XYChart.Data<>("No Data", 0));
            }
        } catch (SQLException e) {
            series.getData().add(new XYChart.Data<>("Error", 0));
            e.printStackTrace();
        }

        servicesByTypeChart.getData().add(series);
        servicesByTypeChart.setTitle("Services by Type");
    }

    private void loadRevenueByServiceTypeChart() {
        if (revenueByServiceTypeChart == null) return;

        revenueByServiceTypeChart.getData().clear();
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

        String sql = "SELECT service_type, COALESCE(SUM(cost), 0) as total FROM service_records " +
                "GROUP BY service_type ORDER BY total DESC LIMIT 5";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String type = rs.getString("service_type");
                if (type != null && type.length() > 15) {
                    type = type.substring(0, 12) + "...";
                }
                pieChartData.add(new PieChart.Data((type != null ? type : "Other") + " (" + String.format("%,.0f", rs.getDouble("total")) + " M)", rs.getDouble("total")));
            }

            if (pieChartData.isEmpty()) {
                pieChartData.add(new PieChart.Data("No Data", 1));
            }
        } catch (SQLException e) {
            pieChartData.add(new PieChart.Data("Error", 1));
            e.printStackTrace();
        }

        revenueByServiceTypeChart.setData(pieChartData);
        revenueByServiceTypeChart.setTitle("Revenue by Service Type (Maloti)");
    }

    private void loadMonthlyRevenueChart() {
        if (monthlyRevenueChart == null) return;

        monthlyRevenueChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Revenue (M)");

        String sql = "SELECT TO_CHAR(service_date, 'Mon YYYY') as month, COALESCE(SUM(cost), 0) as total " +
                "FROM service_records WHERE service_date IS NOT NULL " +
                "GROUP BY TO_CHAR(service_date, 'Mon YYYY') " +
                "ORDER BY MIN(service_date) DESC LIMIT 6";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(rs.getString("month"), rs.getDouble("total")));
            }

            if (series.getData().isEmpty()) {
                series.getData().add(new XYChart.Data<>("No Data", 0));
            }
        } catch (SQLException e) {
            series.getData().add(new XYChart.Data<>("Error", 0));
            e.printStackTrace();
        }

        monthlyRevenueChart.getData().add(series);
        monthlyRevenueChart.setTitle("Monthly Revenue Trend (Maloti)");
    }

    @FXML
    private void startProgress() {
        if (progressBar == null || progressIndicator == null) return;

        progressBar.setProgress(0.0);
        progressIndicator.setProgress(0.0);

        if (servicesProgressBar != null) servicesProgressBar.setProgress(0.0);
        if (revenueProgressBar != null) revenueProgressBar.setProgress(0.0);

        Thread thread = new Thread(() -> {
            try {
                int totalServices = 0;
                double totalRevenue = 0;

                String sql = "SELECT COUNT(*) as count, COALESCE(SUM(cost), 0) as total FROM service_records";
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(sql)) {
                    if (rs.next()) {
                        totalServices = rs.getInt("count");
                        totalRevenue = rs.getDouble("total");
                    }
                }

                double targetServices = Math.min(totalServices / 100.0, 1.0);
                double targetRevenue = Math.min(totalRevenue / 500000.0, 1.0);

                double currentServices = 0;
                double currentRevenue = 0;

                while (currentServices < targetServices || currentRevenue < targetRevenue) {
                    currentServices = Math.min(currentServices + 0.03, targetServices);
                    currentRevenue = Math.min(currentRevenue + 0.03, targetRevenue);

                    double s = currentServices;
                    double r = currentRevenue;

                    Platform.runLater(() -> {
                        if (progressBar != null) progressBar.setProgress(s);
                        if (progressIndicator != null) progressIndicator.setProgress(s);
                        if (servicesProgressBar != null) servicesProgressBar.setProgress(s);
                        if (revenueProgressBar != null) revenueProgressBar.setProgress(r);
                        if (statusLabel != null) statusLabel.setText(String.format("Target: Services %.0f%% | Revenue %.0f%%", s * 100, r * 100));
                    });

                    try { Thread.sleep(80); } catch (InterruptedException e) { break; }
                }

                Platform.runLater(() -> {
                    updateStatistics();
                    loadCharts();
                    if (statusLabel != null) statusLabel.setText("Statistics updated successfully!");
                });

            } catch (SQLException e) {
                Platform.runLater(() -> {
                    if (statusLabel != null) statusLabel.setText("Error: " + e.getMessage());
                });
            }
        });
        thread.start();
    }

    // ==================== DROP SHADOW EFFECT ON EXISTING BUTTONS ====================
    private void applyDropShadowToButtons() {
        if (registerVehicleBtn != null) {
            DropShadow shadow = new DropShadow();
            shadow.setRadius(10);
            shadow.setOffsetX(4);
            shadow.setOffsetY(4);
            shadow.setColor(Color.rgb(0, 0, 0, 0.5));
            registerVehicleBtn.setEffect(shadow);

            registerVehicleBtn.setOnMouseEntered(e -> {
                DropShadow bigger = new DropShadow();
                bigger.setRadius(15);
                bigger.setOffsetX(6);
                bigger.setOffsetY(6);
                bigger.setColor(Color.rgb(0, 0, 0, 0.6));
                registerVehicleBtn.setEffect(bigger);
            });
            registerVehicleBtn.setOnMouseExited(e -> registerVehicleBtn.setEffect(shadow));
        }

        if (addServiceBtn != null) {
            DropShadow shadow = new DropShadow();
            shadow.setRadius(10);
            shadow.setOffsetX(4);
            shadow.setOffsetY(4);
            shadow.setColor(Color.rgb(0, 0, 0, 0.5));
            addServiceBtn.setEffect(shadow);

            addServiceBtn.setOnMouseEntered(e -> {
                DropShadow bigger = new DropShadow();
                bigger.setRadius(15);
                bigger.setOffsetX(6);
                bigger.setOffsetY(6);
                bigger.setColor(Color.rgb(0, 0, 0, 0.6));
                addServiceBtn.setEffect(bigger);
            });
            addServiceBtn.setOnMouseExited(e -> addServiceBtn.setEffect(shadow));
        }

        if (searchBtn != null) {
            DropShadow shadow = new DropShadow();
            shadow.setRadius(10);
            shadow.setOffsetX(4);
            shadow.setOffsetY(4);
            shadow.setColor(Color.rgb(0, 0, 0, 0.5));
            searchBtn.setEffect(shadow);

            searchBtn.setOnMouseEntered(e -> {
                DropShadow bigger = new DropShadow();
                bigger.setRadius(15);
                bigger.setOffsetX(6);
                bigger.setOffsetY(6);
                bigger.setColor(Color.rgb(0, 0, 0, 0.6));
                searchBtn.setEffect(bigger);
            });
            searchBtn.setOnMouseExited(e -> searchBtn.setEffect(shadow));
        }

        if (showAllBtn != null) {
            DropShadow shadow = new DropShadow();
            shadow.setRadius(10);
            shadow.setOffsetX(4);
            shadow.setOffsetY(4);
            shadow.setColor(Color.rgb(0, 0, 0, 0.5));
            showAllBtn.setEffect(shadow);

            showAllBtn.setOnMouseEntered(e -> {
                DropShadow bigger = new DropShadow();
                bigger.setRadius(15);
                bigger.setOffsetX(6);
                bigger.setOffsetY(6);
                bigger.setColor(Color.rgb(0, 0, 0, 0.6));
                showAllBtn.setEffect(bigger);
            });
            showAllBtn.setOnMouseExited(e -> showAllBtn.setEffect(shadow));
        }

        if (sendResponseBtn != null) {
            DropShadow shadow = new DropShadow();
            shadow.setRadius(10);
            shadow.setOffsetX(4);
            shadow.setOffsetY(4);
            shadow.setColor(Color.rgb(0, 0, 0, 0.5));
            sendResponseBtn.setEffect(shadow);

            sendResponseBtn.setOnMouseEntered(e -> {
                DropShadow bigger = new DropShadow();
                bigger.setRadius(15);
                bigger.setOffsetX(6);
                bigger.setOffsetY(6);
                bigger.setColor(Color.rgb(0, 0, 0, 0.6));
                sendResponseBtn.setEffect(bigger);
            });
            sendResponseBtn.setOnMouseExited(e -> sendResponseBtn.setEffect(shadow));
        }

        if (refreshBtn != null) {
            DropShadow shadow = new DropShadow();
            shadow.setRadius(10);
            shadow.setOffsetX(4);
            shadow.setOffsetY(4);
            shadow.setColor(Color.rgb(0, 0, 0, 0.5));
            refreshBtn.setEffect(shadow);

            refreshBtn.setOnMouseEntered(e -> {
                DropShadow bigger = new DropShadow();
                bigger.setRadius(15);
                bigger.setOffsetX(6);
                bigger.setOffsetY(6);
                bigger.setColor(Color.rgb(0, 0, 0, 0.6));
                refreshBtn.setEffect(bigger);
            });
            refreshBtn.setOnMouseExited(e -> refreshBtn.setEffect(shadow));
        }
    }

    // ==================== FADE TRANSITION ON EXISTING BUTTONS ====================
    private void applyFadeTransitionToButtons() {
        if (startProgressBtn != null) {
            FadeTransition ft = new FadeTransition(Duration.seconds(1.2), startProgressBtn);
            ft.setFromValue(1.0);
            ft.setToValue(0.4);
            ft.setCycleCount(FadeTransition.INDEFINITE);
            ft.setAutoReverse(true);
            ft.play();

            startProgressBtn.setOnMouseEntered(e -> {
                ft.pause();
                startProgressBtn.setOpacity(1.0);
            });
            startProgressBtn.setOnMouseExited(e -> ft.play());
        }

        if (refreshQueriesBtn != null) {
            FadeTransition ft = new FadeTransition(Duration.seconds(1.2), refreshQueriesBtn);
            ft.setFromValue(1.0);
            ft.setToValue(0.4);
            ft.setCycleCount(FadeTransition.INDEFINITE);
            ft.setAutoReverse(true);
            ft.play();

            refreshQueriesBtn.setOnMouseEntered(e -> {
                ft.pause();
                refreshQueriesBtn.setOpacity(1.0);
            });
            refreshQueriesBtn.setOnMouseExited(e -> ft.play());
        }

        if (updateProgressBtn != null) {
            FadeTransition ft = new FadeTransition(Duration.seconds(1.2), updateProgressBtn);
            ft.setFromValue(1.0);
            ft.setToValue(0.4);
            ft.setCycleCount(FadeTransition.INDEFINITE);
            ft.setAutoReverse(true);
            ft.play();

            updateProgressBtn.setOnMouseEntered(e -> {
                ft.pause();
                updateProgressBtn.setOpacity(1.0);
            });
            updateProgressBtn.setOnMouseExited(e -> ft.play());
        }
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
            if (statusLabel != null) statusLabel.setText("Error counting records: " + e.getMessage());
        }

        int pageCount = Math.max(5, (int) Math.ceil(totalRecords / 5.0));
        if (pagination != null) {
            pagination.setPageCount(pageCount);
            pagination.setMaxPageIndicatorCount(5);
            pagination.setPageFactory(this::createPaginationPage);
        }
        if (statusLabel != null) statusLabel.setText("Total service records: " + totalRecords + " (" + pageCount + " pages)");
    }

    private VBox createPaginationPage(int pageIndex) {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));
        vbox.setPrefHeight(380);
        vbox.setStyle("-fx-background-color: #34495e;");

        TableView<ServiceItem> table = new TableView<>();
        table.setPrefHeight(350);
        table.setPrefWidth(950);
        table.setStyle("-fx-background-color: #34495e;");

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

        TableColumn<ServiceItem, Double> costCol = new TableColumn<>("Cost (M)");
        costCol.setPrefWidth(120);
        costCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getCost()).asObject());

        TableColumn<ServiceItem, String> descCol = new TableColumn<>("Description");
        descCol.setPrefWidth(350);
        descCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDescription()));

        table.getColumns().addAll(idCol, dateCol, typeCol, costCol, descCol);

        int offset = pageIndex * 5;
        String sql = "SELECT service_id, service_date, service_type, description, cost FROM service_records ORDER BY service_date DESC LIMIT 5 OFFSET " + offset;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ServiceItem item = new ServiceItem(
                        rs.getInt("service_id"),
                        rs.getDate("service_date").toString(),
                        rs.getString("service_type"),
                        rs.getString("description") != null ? rs.getString("description") : "",
                        rs.getDouble("cost")
                );
                table.getItems().add(item);
            }
            int pageNum = pageIndex + 1;
            int itemCount = table.getItems().size();
            Platform.runLater(() -> {
                if (statusLabel != null) statusLabel.setText("Page " + pageNum + ": " + itemCount + " service records");
            });
        } catch (SQLException e) {
            Platform.runLater(() -> {
                if (statusLabel != null) statusLabel.setText("Error loading page: " + e.getMessage());
            });
        }

        vbox.getChildren().add(table);
        return vbox;
    }

    public void setCurrentUserId(int userId) {
        this.currentUserId = userId;
        loadQueries();
    }

    private void loadVehicleDropdowns() {
        if (vehicleCombo == null) return;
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
            if (statusLabel != null) statusLabel.setText("Error loading vehicles: " + e.getMessage());
        }
    }

    @FXML
    public void loadAllServiceRecords() {
        if (serviceHistoryTable == null) return;
        serviceHistoryTable.getItems().clear();
        String sql = "SELECT service_id, service_date, service_type, description, cost FROM service_records ORDER BY service_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ServiceItem item = new ServiceItem(
                        rs.getInt("service_id"),
                        rs.getDate("service_date").toString(),
                        rs.getString("service_type"),
                        rs.getString("description") != null ? rs.getString("description") : "",
                        rs.getDouble("cost")
                );
                serviceHistoryTable.getItems().add(item);
            }
            if (statusLabel != null) statusLabel.setText("Loaded " + serviceHistoryTable.getItems().size() + " service records");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void registerVehicle() {
        String reg = regField.getText();
        String make = makeField.getText();
        String model = modelField.getText();
        String yearText = yearField.getText();

        if (reg.isEmpty() || make.isEmpty() || model.isEmpty() || yearText.isEmpty()) {
            if (statusLabel != null) statusLabel.setText("Fill all required fields.");
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException e) {
            if (statusLabel != null) statusLabel.setText("Invalid year");
            return;
        }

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
            if (statusLabel != null) statusLabel.setText("Vehicle registered successfully!");
            clearVehicleForm();
            loadVehicleDropdowns();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void addService() {
        String selected = vehicleCombo.getValue();
        LocalDate serviceDate = serviceDatePicker.getValue();
        String serviceType = serviceTypeCombo.getValue();
        String costText = costField.getText();
        String description = descriptionArea.getText();

        if (selected == null) {
            if (statusLabel != null) statusLabel.setText("Select a vehicle.");
            return;
        }
        if (serviceDate == null) {
            if (statusLabel != null) statusLabel.setText("Select a date.");
            return;
        }
        if (serviceType == null) {
            if (statusLabel != null) statusLabel.setText("Select service type.");
            return;
        }
        if (costText.isEmpty()) {
            if (statusLabel != null) statusLabel.setText("Enter cost.");
            return;
        }

        double cost;
        try {
            cost = Double.parseDouble(costText);
        } catch (NumberFormatException e) {
            if (statusLabel != null) statusLabel.setText("Invalid cost");
            return;
        }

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
            if (statusLabel != null) statusLabel.setText("Service record added!");
            clearServiceForm();
            loadAllServiceRecords();
            refreshPagination();
            updateStatistics();
            loadCharts();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error: " + e.getMessage());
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
                ServiceItem item = new ServiceItem(
                        rs.getInt("service_id"),
                        rs.getDate("service_date").toString(),
                        rs.getString("service_type"),
                        rs.getString("description"),
                        rs.getDouble("cost")
                );
                serviceHistoryTable.getItems().add(item);
            }
            if (statusLabel != null) statusLabel.setText("Found " + serviceHistoryTable.getItems().size() + " records for this vehicle");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void loadQueries() {
        if (queriesTable == null) return;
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
                QueryItem item = new QueryItem(
                        rs.getInt("query_id"),
                        rs.getString("customer_name"),
                        rs.getString("vehicle_reg"),
                        rs.getDate("query_date").toString(),
                        rs.getString("query_text"),
                        rs.getString("response_text") != null ? rs.getString("response_text") : "No response yet"
                );
                queriesTable.getItems().add(item);
            }
            if (statusLabel != null) statusLabel.setText("Loaded " + queriesTable.getItems().size() + " customer queries");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error loading queries: " + e.getMessage());
        }
    }

    @FXML
    public void sendResponse() {
        QueryItem selected = queriesTable.getSelectionModel().getSelectedItem();
        String response = responseArea.getText();
        if (selected == null || response.isEmpty()) {
            if (statusLabel != null) statusLabel.setText("Select a query and enter response");
            return;
        }
        String sql = "UPDATE customer_queries SET response_text = ? WHERE query_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, response);
            pstmt.setInt(2, selected.getQueryId());
            pstmt.executeUpdate();
            if (statusLabel != null) statusLabel.setText("Response sent to customer!");
            responseArea.clear();
            loadQueries();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void clearVehicleForm() {
        if (regField != null) regField.clear();
        if (makeField != null) makeField.clear();
        if (modelField != null) modelField.clear();
        if (yearField != null) yearField.clear();
        if (ownerIdField != null) ownerIdField.clear();
        if (statusLabel != null) statusLabel.setText("Vehicle form cleared");
    }

    @FXML
    public void clearServiceForm() {
        if (vehicleCombo != null) vehicleCombo.setValue(null);
        if (serviceDatePicker != null) serviceDatePicker.setValue(null);
        if (serviceTypeCombo != null) serviceTypeCombo.setValue(null);
        if (costField != null) costField.clear();
        if (descriptionArea != null) descriptionArea.clear();
        if (statusLabel != null) statusLabel.setText("Service form cleared");
    }

    @FXML
    public void handleRefresh() {
        loadAllServiceRecords();
        loadQueries();
        refreshPagination();
        updateStatistics();
        loadCharts();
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
        alert.setContentText("Workshop Dashboard v2.0\n\nFeatures:\n" +
                "✓ Vehicle registration\n" +
                "✓ Add service records\n" +
                "✓ TableView for service history\n" +
                "✓ ScrollPane with log entries\n" +
                "✓ Pagination for service records (5 per page)\n" +
                "✓ Statistics Cards with Progress Bars\n" +
                "✓ Bar Chart: Services by Type\n" +
                "✓ Pie Chart: Revenue by Service Type (Maloti)\n" +
                "✓ Bar Chart: Monthly Revenue Trend (Maloti)\n" +
                "✓ DropShadow Effect on buttons\n" +
                "✓ FadeTransition Effect on refresh buttons");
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