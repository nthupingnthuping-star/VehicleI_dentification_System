package db.vehicleidentificationsystem.controllers;

import javafx.animation.FadeTransition;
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

    // System Info
    @FXML private ProgressBar progressBar;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private VBox reportsContainer;
    @FXML private Pagination pagination;
    @FXML private Label statusLabel;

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

        // Setup Pagination - removed deprecated CONSTRAINED_RESIZE_POLICY
        pagination.setPageCount(5);
        pagination.setMaxPageIndicatorCount(5);
        pagination.setPageFactory(this::createPaginationPage);

        // Apply Visual Effects to existing buttons
        applyDropShadowToButtons();
        applyFadeTransitionToButtons();

        loadOutstandingViolations();
        loadQueries();
        updateProgress();
    }

    // ==================== DROP SHADOW EFFECT ON EXISTING BUTTONS ====================
    private void applyDropShadowToButtons() {
        // DropShadow on Search button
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

        // DropShadow on Add Report button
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

        // DropShadow on Add Violation button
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

        // DropShadow on Mark as Paid button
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

        // DropShadow on Send Response button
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
        // FadeTransition on Refresh Queries button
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

        // FadeTransition on Update Progress button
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
            if (reportVehicleCombo.getItems().isEmpty()) {
                reportVehicleCombo.getItems().add("1 - ABC123 (Demo)");
                reportVehicleCombo.getItems().add("2 - XYZ789 (Demo)");
                violationVehicleCombo.getItems().add("1 - ABC123 (Demo)");
                violationVehicleCombo.getItems().add("2 - XYZ789 (Demo)");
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

        TableColumn<ViolationItem, Double> fineCol = new TableColumn<>("Fine (KES)");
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

    private void updateProgress() {
        int violationCount = 0;
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM violations WHERE status = 'Unpaid'")) {
            if (rs.next()) violationCount = rs.getInt(1);
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error loading progress: " + e.getMessage());
        }

        double progress = Math.min(violationCount / 20.0, 1.0);
        double finalProgress = progress;
        int finalCount = violationCount;
        javafx.application.Platform.runLater(() -> {
            if (progressBar != null) progressBar.setProgress(finalProgress);
            if (progressIndicator != null) progressIndicator.setProgress(finalProgress);
            if (statusLabel != null) statusLabel.setText(String.format("Crime resolution: %.0f%% (%d outstanding violations)", finalProgress * 100, finalCount));
        });
    }

    @FXML
    private void startProgress() {
        if (progressBar == null || progressIndicator == null) return;

        progressBar.setProgress(0.0);
        progressIndicator.setProgress(0.0);

        Thread thread = new Thread(() -> {
            double progress = 0.0;
            while (progress < 1.0) {
                progress += 0.02;
                double p = progress;
                javafx.application.Platform.runLater(() -> {
                    if (progressBar != null) progressBar.setProgress(p);
                    if (progressIndicator != null) progressIndicator.setProgress(p);
                    if (statusLabel != null) statusLabel.setText("Loading statistics: " + String.format("%.0f", p * 100) + "%");
                });
                try { Thread.sleep(80); } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            javafx.application.Platform.runLater(() -> {
                if (statusLabel != null) statusLabel.setText("Statistics updated!");
                updateProgress();
                loadRealReportsIntoScrollPane();
            });
        });
        thread.start();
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
            pagination.setPageFactory(this::createPaginationPage);
            updateProgress();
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
            updateProgress();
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
            pagination.setPageFactory(this::createPaginationPage);
            updateProgress();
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
        pagination.setPageFactory(this::createPaginationPage);
        updateProgress();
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
        alert.setContentText("Police Dashboard v2.0\n\nFeatures:\n✓ Vehicle dropdowns for reports and violations\n✓ TableView for vehicles, violations, queries\n✓ ScrollPane with real police reports\n✓ Pagination for violations (5 per page)\n✓ Progress Bar & Progress Indicator\n✓ DropShadow Effect on: Search, Add Report, Add Violation, Mark as Paid, Send Response\n✓ FadeTransition Effect on: Refresh Queries, Update Progress");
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