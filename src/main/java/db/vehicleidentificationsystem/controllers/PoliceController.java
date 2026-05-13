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
import java.util.ResourceBundle;

public class PoliceController implements Initializable {

    // Search Vehicle
    @FXML private TextField searchRegField;
    @FXML private TableView<VehicleSearchItem> vehicleSearchTable;
    @FXML private TableColumn<VehicleSearchItem, Integer> colSearchVehicleId;
    @FXML private TableColumn<VehicleSearchItem, String> colSearchReg;
    @FXML private TableColumn<VehicleSearchItem, String> colSearchMake;
    @FXML private TableColumn<VehicleSearchItem, String> colSearchModel;
    @FXML private TableColumn<VehicleSearchItem, Integer> colSearchYear;
    @FXML private TableColumn<VehicleSearchItem, String> colSearchOwner;

    // Add Report with Vehicle Dropdown
    @FXML private ComboBox<String> reportVehicleCombo;
    @FXML private ComboBox<String> reportTypeCombo;
    @FXML private TextField officerNameField;
    @FXML private TextArea reportDescriptionArea;

    // Add Violation with Vehicle Dropdown
    @FXML private ComboBox<String> violationVehicleCombo;
    @FXML private TextField violationTypeField;
    @FXML private TextField fineAmountField;

    // Outstanding Violations
    @FXML private TableView<ViolationItem> violationsTable;
    @FXML private TableColumn<ViolationItem, Integer> colViolationId;
    @FXML private TableColumn<ViolationItem, Integer> colViolationVehicleId;
    @FXML private TableColumn<ViolationItem, String> colViolationDate;
    @FXML private TableColumn<ViolationItem, String> colViolationType;
    @FXML private TableColumn<ViolationItem, Double> colFineAmount;
    @FXML private TableColumn<ViolationItem, String> colViolationStatus;

    // Customer Queries
    @FXML private TableView<QueryItem> queriesTable;
    @FXML private TableColumn<QueryItem, Integer> colQueryId;
    @FXML private TableColumn<QueryItem, String> colQueryCustomer;
    @FXML private TableColumn<QueryItem, String> colQueryVehicle;
    @FXML private TableColumn<QueryItem, String> colQueryDate;
    @FXML private TableColumn<QueryItem, String> colQueryText;
    @FXML private TableColumn<QueryItem, String> colQueryResponse;
    @FXML private TextArea responseArea;

    // Statistics Labels
    @FXML private Label totalReportsLabel;
    @FXML private Label totalViolationsLabel;
    @FXML private Label totalFineAmountLabel;
    @FXML private Label unpaidViolationsLabel;
    @FXML private Label paidViolationsLabel;

    // Progress Bars
    @FXML private ProgressBar resolutionProgressBar;
    @FXML private ProgressBar fineCollectionProgressBar;

    // Charts
    @FXML private BarChart<String, Number> reportsByTypeChart;
    @FXML private PieChart violationsStatusPieChart;
    @FXML private BarChart<String, Number> monthlyViolationsChart;

    // System Info
    @FXML private ProgressBar progressBar;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private VBox reportsContainer;
    @FXML private Pagination pagination;
    @FXML private Label statusLabel;
    @FXML private Button refreshChartBtn;

    // Existing buttons for effects
    @FXML private Button searchBtn;
    @FXML private Button addReportBtn;
    @FXML private Button addViolationBtn;
    @FXML private Button markAsPaidBtn;
    @FXML private Button sendResponseBtn;
    @FXML private Button refreshQueriesBtn;
    @FXML private Button updateProgressBtn;

    private int currentUserId = -1;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Setup Search Vehicle columns
        colSearchVehicleId.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colSearchReg.setCellValueFactory(new PropertyValueFactory<>("registration"));
        colSearchMake.setCellValueFactory(new PropertyValueFactory<>("make"));
        colSearchModel.setCellValueFactory(new PropertyValueFactory<>("model"));
        colSearchYear.setCellValueFactory(new PropertyValueFactory<>("year"));
        colSearchOwner.setCellValueFactory(new PropertyValueFactory<>("owner"));

        // Setup Outstanding Violations columns
        colViolationId.setCellValueFactory(new PropertyValueFactory<>("violationId"));
        colViolationVehicleId.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colViolationDate.setCellValueFactory(new PropertyValueFactory<>("violationDate"));
        colViolationType.setCellValueFactory(new PropertyValueFactory<>("violationType"));
        colFineAmount.setCellValueFactory(new PropertyValueFactory<>("fineAmount"));
        colViolationStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Setup Customer Queries columns
        colQueryId.setCellValueFactory(new PropertyValueFactory<>("queryId"));
        colQueryCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colQueryVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colQueryDate.setCellValueFactory(new PropertyValueFactory<>("queryDate"));
        colQueryText.setCellValueFactory(new PropertyValueFactory<>("queryText"));
        colQueryResponse.setCellValueFactory(new PropertyValueFactory<>("responseText"));

        // Report Type dropdown
        reportTypeCombo.getItems().addAll("Accident", "Theft", "Stolen", "Recovered", "Suspicious");

        // Load vehicle dropdowns
        loadVehicleDropdowns();

        // Load real data into ScrollPane
        loadRealReportsIntoScrollPane();

        // Setup Pagination
        if (pagination != null) {
            pagination.setPageCount(5);
            pagination.setMaxPageIndicatorCount(5);
            pagination.setPageFactory(this::createPaginationPage);
        }

        // Apply Visual Effects to existing buttons
        applyDropShadowToButtons();
        applyFadeTransitionToButtons();

        // Load all data
        loadOutstandingViolations();
        loadQueries();

        // Load statistics and charts
        updateStatistics();
        loadCharts();
    }

    // ==================== UPDATE STATISTICS ====================
    private void updateStatistics() {
        new Thread(() -> {
            try {
                int totalReports = 0;
                int totalViolations = 0;
                double totalFineAmount = 0;
                int unpaidViolations = 0;
                int paidViolations = 0;

                // Get total reports
                String reportSql = "SELECT COUNT(*) as count FROM police_reports";
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(reportSql)) {
                    if (rs.next()) totalReports = rs.getInt("count");
                }

                // Get violations statistics
                String violationSql = "SELECT status, COUNT(*) as count, SUM(fine_amount) as total FROM violations GROUP BY status";
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(violationSql)) {
                    while (rs.next()) {
                        String status = rs.getString("status");
                        int count = rs.getInt("count");
                        double total = rs.getDouble("total");
                        totalViolations += count;
                        totalFineAmount += total;
                        if ("Unpaid".equals(status)) unpaidViolations = count;
                        else if ("Paid".equals(status)) paidViolations = count;
                    }
                }

                int finalTotalReports = totalReports;
                int finalTotalViolations = totalViolations;
                double finalTotalFineAmount = totalFineAmount;
                int finalUnpaidViolations = unpaidViolations;
                int finalPaidViolations = paidViolations;

                // Calculate progress percentages
                double resolutionProgress = (finalTotalViolations > 0) ? (double) finalPaidViolations / finalTotalViolations : 0;
                double fineCollectionProgress = (finalTotalFineAmount > 0) ?
                        (finalTotalFineAmount - getUnpaidFineAmount()) / finalTotalFineAmount : 0;

                double finalResolutionProgress = resolutionProgress;
                double finalFineCollectionProgress = fineCollectionProgress;

                Platform.runLater(() -> {
                    if (totalReportsLabel != null) totalReportsLabel.setText(String.valueOf(finalTotalReports));
                    if (totalViolationsLabel != null) totalViolationsLabel.setText(String.valueOf(finalTotalViolations));
                    if (totalFineAmountLabel != null) totalFineAmountLabel.setText(String.format("%,.0f M", finalTotalFineAmount));
                    if (unpaidViolationsLabel != null) unpaidViolationsLabel.setText(String.valueOf(finalUnpaidViolations));
                    if (paidViolationsLabel != null) paidViolationsLabel.setText(String.valueOf(finalPaidViolations));

                    if (resolutionProgressBar != null) resolutionProgressBar.setProgress(finalResolutionProgress);
                    if (fineCollectionProgressBar != null) fineCollectionProgressBar.setProgress(finalFineCollectionProgress);
                    if (progressBar != null) progressBar.setProgress(finalResolutionProgress);
                    if (progressIndicator != null) progressIndicator.setProgress(finalResolutionProgress);

                    if (statusLabel != null) {
                        statusLabel.setText(String.format("Resolution Rate: %.1f%% | Total Fines: %,.0f M",
                                finalResolutionProgress * 100, finalTotalFineAmount));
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

    private double getUnpaidFineAmount() {
        double unpaidAmount = 0;
        String sql = "SELECT SUM(fine_amount) as total FROM violations WHERE status = 'Unpaid'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) unpaidAmount = rs.getDouble("total");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return unpaidAmount;
    }

    // ==================== LOAD CHARTS ====================
    private void loadCharts() {
        loadReportsByTypeChart();
        loadViolationsStatusPieChart();
        loadMonthlyViolationsChart();
    }

    @FXML
    private void refreshCharts() {
        loadCharts();
        updateStatistics();
        if (statusLabel != null) statusLabel.setText("Charts and statistics refreshed!");
    }

    private void loadReportsByTypeChart() {
        if (reportsByTypeChart == null) return;

        reportsByTypeChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Number of Reports");

        String sql = "SELECT report_type, COUNT(*) as count FROM police_reports GROUP BY report_type ORDER BY count DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String type = rs.getString("report_type");
                series.getData().add(new XYChart.Data<>(type != null ? type : "Other", rs.getInt("count")));
            }

            if (series.getData().isEmpty()) {
                series.getData().add(new XYChart.Data<>("No Data", 0));
            }
        } catch (SQLException e) {
            series.getData().add(new XYChart.Data<>("Error", 0));
            e.printStackTrace();
        }

        reportsByTypeChart.getData().add(series);
        reportsByTypeChart.setTitle("Police Reports by Type");
    }

    private void loadViolationsStatusPieChart() {
        if (violationsStatusPieChart == null) return;

        violationsStatusPieChart.getData().clear();
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

        String sql = "SELECT status, COUNT(*) as count FROM violations GROUP BY status";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                pieChartData.add(new PieChart.Data(rs.getString("status") + " (" + rs.getInt("count") + ")", rs.getInt("count")));
            }

            if (pieChartData.isEmpty()) {
                pieChartData.add(new PieChart.Data("No Violations", 1));
            }
        } catch (SQLException e) {
            pieChartData.add(new PieChart.Data("Error", 1));
            e.printStackTrace();
        }

        violationsStatusPieChart.setData(pieChartData);
        violationsStatusPieChart.setTitle("Violations Status");
    }

    private void loadMonthlyViolationsChart() {
        if (monthlyViolationsChart == null) return;

        monthlyViolationsChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Violations per Month");

        String sql = "SELECT TO_CHAR(violation_date, 'Mon YYYY') as month, COUNT(*) as count " +
                "FROM violations WHERE violation_date IS NOT NULL " +
                "GROUP BY TO_CHAR(violation_date, 'Mon YYYY') " +
                "ORDER BY MIN(violation_date) DESC LIMIT 6";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(rs.getString("month"), rs.getInt("count")));
            }

            if (series.getData().isEmpty()) {
                series.getData().add(new XYChart.Data<>("No Data", 0));
            }
        } catch (SQLException e) {
            series.getData().add(new XYChart.Data<>("Error", 0));
            e.printStackTrace();
        }

        monthlyViolationsChart.getData().add(series);
        monthlyViolationsChart.setTitle("Monthly Violations Trend");
    }

    @FXML
    private void startProgress() {
        if (progressBar == null || progressIndicator == null) return;

        progressBar.setProgress(0.0);
        progressIndicator.setProgress(0.0);

        if (resolutionProgressBar != null) resolutionProgressBar.setProgress(0.0);
        if (fineCollectionProgressBar != null) fineCollectionProgressBar.setProgress(0.0);

        Thread thread = new Thread(() -> {
            try {
                int totalViolations = 0;
                int paidViolations = 0;
                double totalFineAmount = 0;
                double unpaidFineAmount = 0;

                String violationSql = "SELECT status, COUNT(*) as count, SUM(fine_amount) as total FROM violations GROUP BY status";
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(violationSql)) {
                    while (rs.next()) {
                        String status = rs.getString("status");
                        int count = rs.getInt("count");
                        double total = rs.getDouble("total");
                        totalViolations += count;
                        totalFineAmount += total;
                        if ("Paid".equals(status)) paidViolations = count;
                        else if ("Unpaid".equals(status)) unpaidFineAmount += total;
                    }
                }

                double targetResolution = (totalViolations > 0) ? (double) paidViolations / totalViolations : 0;
                double targetFineCollection = (totalFineAmount > 0) ? (totalFineAmount - unpaidFineAmount) / totalFineAmount : 0;

                double currentResolution = 0;
                double currentFineCollection = 0;

                while (currentResolution < targetResolution || currentFineCollection < targetFineCollection) {
                    currentResolution = Math.min(currentResolution + 0.03, targetResolution);
                    currentFineCollection = Math.min(currentFineCollection + 0.03, targetFineCollection);

                    double p1 = currentResolution;
                    double p2 = currentFineCollection;

                    Platform.runLater(() -> {
                        if (progressBar != null) progressBar.setProgress(p1);
                        if (progressIndicator != null) progressIndicator.setProgress(p1);
                        if (resolutionProgressBar != null) resolutionProgressBar.setProgress(p1);
                        if (fineCollectionProgressBar != null) fineCollectionProgressBar.setProgress(p2);
                        if (statusLabel != null) statusLabel.setText(String.format("Updating: Resolution %.0f%% | Fine Collection %.0f%%", p1 * 100, p2 * 100));
                    });

                    try { Thread.sleep(80); } catch (InterruptedException e) { break; }
                }

                Platform.runLater(() -> {
                    updateStatistics();
                    loadCharts();
                    loadRealReportsIntoScrollPane();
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

        if (addReportBtn != null) {
            DropShadow shadow = new DropShadow();
            shadow.setRadius(10);
            shadow.setOffsetX(4);
            shadow.setOffsetY(4);
            shadow.setColor(Color.rgb(0, 0, 0, 0.5));
            addReportBtn.setEffect(shadow);

            addReportBtn.setOnMouseEntered(e -> {
                DropShadow bigger = new DropShadow();
                bigger.setRadius(15);
                bigger.setOffsetX(6);
                bigger.setOffsetY(6);
                bigger.setColor(Color.rgb(0, 0, 0, 0.6));
                addReportBtn.setEffect(bigger);
            });
            addReportBtn.setOnMouseExited(e -> addReportBtn.setEffect(shadow));
        }

        if (addViolationBtn != null) {
            DropShadow shadow = new DropShadow();
            shadow.setRadius(10);
            shadow.setOffsetX(4);
            shadow.setOffsetY(4);
            shadow.setColor(Color.rgb(0, 0, 0, 0.5));
            addViolationBtn.setEffect(shadow);

            addViolationBtn.setOnMouseEntered(e -> {
                DropShadow bigger = new DropShadow();
                bigger.setRadius(15);
                bigger.setOffsetX(6);
                bigger.setOffsetY(6);
                bigger.setColor(Color.rgb(0, 0, 0, 0.6));
                addViolationBtn.setEffect(bigger);
            });
            addViolationBtn.setOnMouseExited(e -> addViolationBtn.setEffect(shadow));
        }

        if (markAsPaidBtn != null) {
            DropShadow shadow = new DropShadow();
            shadow.setRadius(10);
            shadow.setOffsetX(4);
            shadow.setOffsetY(4);
            shadow.setColor(Color.rgb(0, 0, 0, 0.5));
            markAsPaidBtn.setEffect(shadow);

            markAsPaidBtn.setOnMouseEntered(e -> {
                DropShadow bigger = new DropShadow();
                bigger.setRadius(15);
                bigger.setOffsetX(6);
                bigger.setOffsetY(6);
                bigger.setColor(Color.rgb(0, 0, 0, 0.6));
                markAsPaidBtn.setEffect(bigger);
            });
            markAsPaidBtn.setOnMouseExited(e -> markAsPaidBtn.setEffect(shadow));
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
    }

    // ==================== FADE TRANSITION ON EXISTING BUTTONS ====================
    private void applyFadeTransitionToButtons() {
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

    private void loadVehicleDropdowns() {
        reportVehicleCombo.getItems().clear();
        violationVehicleCombo.getItems().clear();

        String sql = "SELECT id, registration_number FROM vehicles ORDER BY registration_number";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String item = rs.getInt("id") + " - " + rs.getString("registration_number");
                reportVehicleCombo.getItems().add(item);
                violationVehicleCombo.getItems().add(item);
            }
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error loading vehicles: " + e.getMessage());
        }
    }

    private void loadRealReportsIntoScrollPane() {
        if (reportsContainer == null) return;
        reportsContainer.getChildren().clear();
        reportsContainer.setStyle("-fx-background-color: #34495e; -fx-padding: 10;");

        String sql = "SELECT report_id, report_date, report_type, description, officer_name FROM police_reports ORDER BY report_date DESC LIMIT 30";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            int count = 0;
            while (rs.next()) {
                count++;
                String reportText = count + ". Report #" + rs.getInt("report_id") +
                        " | Date: " + rs.getDate("report_date") +
                        " | Type: " + rs.getString("report_type") +
                        " | Officer: " + rs.getString("officer_name");
                Label reportLabel = new Label(reportText);
                reportLabel.setStyle("-fx-text-fill: #ecf0f1; -fx-padding: 5; -fx-wrap-text: true; -fx-font-size: 12px;");
                reportsContainer.getChildren().add(reportLabel);
            }
            if (count == 0) {
                for (int i = 1; i <= 25; i++) {
                    Label sampleLabel = new Label(i + ". Sample police report - Demo data");
                    sampleLabel.setStyle("-fx-text-fill: #bdc3c7; -fx-padding: 5;");
                    reportsContainer.getChildren().add(sampleLabel);
                }
            }
            if (statusLabel != null) statusLabel.setText("Loaded " + count + " police reports");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error loading reports: " + e.getMessage());
            for (int i = 1; i <= 25; i++) {
                Label errorLabel = new Label(i + ". Demo report - Database connection placeholder");
                errorLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-padding: 5;");
                reportsContainer.getChildren().add(errorLabel);
            }
        }
    }

    private VBox createPaginationPage(int pageIndex) {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));
        vbox.setPrefHeight(400);
        vbox.setPrefWidth(1000);
        vbox.setStyle("-fx-background-color: #34495e;");

        TableView<ViolationItem> table = new TableView<>();
        table.setPrefHeight(370);
        table.setPrefWidth(980);
        table.setStyle("-fx-background-color: #34495e;");

        TableColumn<ViolationItem, Integer> idCol = new TableColumn<>("Violation ID");
        idCol.setPrefWidth(100);
        idCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getViolationId()).asObject());

        TableColumn<ViolationItem, Integer> vehicleCol = new TableColumn<>("Vehicle ID");
        vehicleCol.setPrefWidth(100);
        vehicleCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getVehicleId()).asObject());

        TableColumn<ViolationItem, String> dateCol = new TableColumn<>("Date");
        dateCol.setPrefWidth(120);
        dateCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getViolationDate()));

        TableColumn<ViolationItem, String> typeCol = new TableColumn<>("Violation Type");
        typeCol.setPrefWidth(200);
        typeCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getViolationType()));

        TableColumn<ViolationItem, Double> fineCol = new TableColumn<>("Fine (M)");
        fineCol.setPrefWidth(120);
        fineCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getFineAmount()).asObject());

        TableColumn<ViolationItem, String> statusCol = new TableColumn<>("Status");
        statusCol.setPrefWidth(120);
        statusCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatus()));

        table.getColumns().addAll(idCol, vehicleCol, dateCol, typeCol, fineCol, statusCol);

        int offset = pageIndex * 5;
        String sql = "SELECT violation_id, vehicle_id, violation_date, violation_type, fine_amount, status FROM violations ORDER BY violation_date DESC LIMIT 5 OFFSET " + offset;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ViolationItem item = new ViolationItem(
                        rs.getInt("violation_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("violation_date").toString(),
                        rs.getString("violation_type"),
                        rs.getDouble("fine_amount"),
                        rs.getString("status")
                );
                table.getItems().add(item);
            }
            if (statusLabel != null) statusLabel.setText("Page " + (pageIndex + 1) + ": " + table.getItems().size() + " violations");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error loading page: " + e.getMessage());
        }

        vbox.getChildren().add(table);
        return vbox;
    }

    public void setCurrentUserId(int userId) {
        this.currentUserId = userId;
        loadQueries();
    }

    @FXML
    public void searchVehicle() {
        String reg = searchRegField.getText();
        if (reg.isEmpty()) {
            if (statusLabel != null) statusLabel.setText("Enter registration number.");
            return;
        }
        vehicleSearchTable.getItems().clear();
        String sql = "SELECT v.id, v.registration_number, v.make, v.model, v.year, u.username as owner " +
                "FROM vehicles v LEFT JOIN users u ON v.owner_id = u.id WHERE v.registration_number LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + reg + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                VehicleSearchItem item = new VehicleSearchItem(
                        rs.getInt("id"),
                        rs.getString("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getInt("year"),
                        rs.getString("owner") != null ? rs.getString("owner") : "No Owner"
                );
                vehicleSearchTable.getItems().add(item);
            }
            if (statusLabel != null) statusLabel.setText("Found " + vehicleSearchTable.getItems().size() + " vehicles.");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("DB error: " + e.getMessage());
        }
    }

    @FXML
    public void addReport() {
        String selected = reportVehicleCombo.getValue();
        String reportType = reportTypeCombo.getValue();
        String officer = officerNameField.getText();
        String desc = reportDescriptionArea.getText();

        if (selected == null || reportType == null || officer.isEmpty()) {
            if (statusLabel != null) statusLabel.setText("Fill all required fields.");
            return;
        }

        int vehicleId = Integer.parseInt(selected.split(" - ")[0]);
        String sql = "INSERT INTO police_reports (vehicle_id, report_date, report_type, description, officer_name) VALUES (?, CURRENT_DATE, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, vehicleId);
            pstmt.setString(2, reportType);
            pstmt.setString(3, desc);
            pstmt.setString(4, officer);
            pstmt.executeUpdate();
            if (statusLabel != null) statusLabel.setText("Report added successfully.");
            reportVehicleCombo.setValue(null);
            officerNameField.clear();
            reportDescriptionArea.clear();
            reportTypeCombo.setValue(null);
            loadRealReportsIntoScrollPane();
            updateStatistics();
            loadCharts();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void addViolation() {
        String selected = violationVehicleCombo.getValue();
        String type = violationTypeField.getText();
        String fineText = fineAmountField.getText();

        if (selected == null || type.isEmpty() || fineText.isEmpty()) {
            if (statusLabel != null) statusLabel.setText("Fill all fields.");
            return;
        }

        int vehicleId = Integer.parseInt(selected.split(" - ")[0]);
        double fine;
        try {
            fine = Double.parseDouble(fineText);
        } catch (NumberFormatException e) {
            if (statusLabel != null) statusLabel.setText("Invalid fine amount.");
            return;
        }

        String sql = "INSERT INTO violations (vehicle_id, violation_date, violation_type, fine_amount, status) VALUES (?, CURRENT_DATE, ?, ?, 'Unpaid')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, vehicleId);
            pstmt.setString(2, type);
            pstmt.setDouble(3, fine);
            pstmt.executeUpdate();
            if (statusLabel != null) statusLabel.setText("Violation added.");
            violationVehicleCombo.setValue(null);
            violationTypeField.clear();
            fineAmountField.clear();
            loadOutstandingViolations();
            if (pagination != null) pagination.setPageFactory(this::createPaginationPage);
            updateStatistics();
            loadCharts();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void loadOutstandingViolations() {
        violationsTable.getItems().clear();
        String sql = "SELECT violation_id, vehicle_id, violation_date, violation_type, fine_amount, status FROM violations WHERE status = 'Unpaid'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ViolationItem item = new ViolationItem(
                        rs.getInt("violation_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("violation_date").toString(),
                        rs.getString("violation_type"),
                        rs.getDouble("fine_amount"),
                        rs.getString("status")
                );
                violationsTable.getItems().add(item);
            }
            if (statusLabel != null) statusLabel.setText("Loaded " + violationsTable.getItems().size() + " outstanding violations.");
            updateStatistics();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("DB error: " + e.getMessage());
        }
    }

    @FXML
    public void markAsPaid() {
        ViolationItem selected = violationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            if (statusLabel != null) statusLabel.setText("Select a violation to mark as paid.");
            return;
        }
        String sql = "UPDATE violations SET status = 'Paid' WHERE violation_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, selected.getViolationId());
            pstmt.executeUpdate();
            if (statusLabel != null) statusLabel.setText("Violation #" + selected.getViolationId() + " marked as paid.");
            loadOutstandingViolations();
            if (pagination != null) pagination.setPageFactory(this::createPaginationPage);
            updateStatistics();
            loadCharts();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error: " + e.getMessage());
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
                "WHERE cq.target_role = 'POLICE' ORDER BY cq.query_date DESC";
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
            if (statusLabel != null) statusLabel.setText("Loaded " + queriesTable.getItems().size() + " customer queries.");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error loading queries: " + e.getMessage());
        }
    }

    @FXML
    public void sendResponse() {
        QueryItem selected = queriesTable.getSelectionModel().getSelectedItem();
        String response = responseArea.getText();
        if (selected == null || response.isEmpty()) {
            if (statusLabel != null) statusLabel.setText("Select a query and enter a response.");
            return;
        }
        String sql = "UPDATE customer_queries SET response_text = ? WHERE query_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, response);
            pstmt.setInt(2, selected.getQueryId());
            pstmt.executeUpdate();
            if (statusLabel != null) statusLabel.setText("Response sent to customer.");
            responseArea.clear();
            loadQueries();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void handleRefresh() {
        loadOutstandingViolations();
        loadQueries();
        loadRealReportsIntoScrollPane();
        if (pagination != null) pagination.setPageFactory(this::createPaginationPage);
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
        alert.setContentText("Police Dashboard v2.0\n\nFeatures:\n" +
                "✓ Vehicle dropdowns for reports and violations\n" +
                "✓ TableView for vehicles, violations, queries\n" +
                "✓ ScrollPane with real police reports\n" +
                "✓ Pagination for violations (5 per page)\n" +
                "✓ Statistics Cards with Progress Bars\n" +
                "✓ Bar Chart: Police Reports by Type\n" +
                "✓ Pie Chart: Violations Status Distribution\n" +
                "✓ Bar Chart: Monthly Violations Trend\n" +
                "✓ Currency: Maloti (M)\n" +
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
    public static class VehicleSearchItem {
        private final int vehicleId;
        private final String registration;
        private final String make;
        private final String model;
        private final int year;
        private final String owner;

        public VehicleSearchItem(int id, String reg, String make, String model, int year, String owner) {
            this.vehicleId = id;
            this.registration = reg;
            this.make = make;
            this.model = model;
            this.year = year;
            this.owner = owner;
        }
        public int getVehicleId() { return vehicleId; }
        public String getRegistration() { return registration; }
        public String getMake() { return make; }
        public String getModel() { return model; }
        public int getYear() { return year; }
        public String getOwner() { return owner; }
    }

    public static class ViolationItem {
        private final int violationId;
        private final int vehicleId;
        private final String violationDate;
        private final String violationType;
        private final double fineAmount;
        private final String status;

        public ViolationItem(int id, int vid, String date, String type, double fine, String status) {
            this.violationId = id;
            this.vehicleId = vid;
            this.violationDate = date;
            this.violationType = type;
            this.fineAmount = fine;
            this.status = status;
        }
        public int getViolationId() { return violationId; }
        public int getVehicleId() { return vehicleId; }
        public String getViolationDate() { return violationDate; }
        public String getViolationType() { return violationType; }
        public double getFineAmount() { return fineAmount; }
        public String getStatus() { return status; }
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