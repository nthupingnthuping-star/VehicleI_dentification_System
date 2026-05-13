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
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import db.vehicleidentificationsystem.database.DatabaseConnection;

import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class InsuranceController implements Initializable {

    // Add Policy fields
    @FXML private ComboBox<String> policyVehicleCombo;
    @FXML private TextField insuranceCompanyField;
    @FXML private TextField policyNumberField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TextArea coverageArea;
    @FXML private TextField premiumAmountField;  // Added premium amount field

    // Active Policies Table
    @FXML private TableView<PolicyItem> policiesTable;
    @FXML private TableColumn<PolicyItem, Integer> colPolicyId;
    @FXML private TableColumn<PolicyItem, Integer> colPolicyVehicleId;
    @FXML private TableColumn<PolicyItem, String> colPolicyVehicleReg;
    @FXML private TableColumn<PolicyItem, String> colInsuranceCompany;
    @FXML private TableColumn<PolicyItem, String> colPolicyNumber;
    @FXML private TableColumn<PolicyItem, String> colStartDate;
    @FXML private TableColumn<PolicyItem, String> colEndDate;
    @FXML private TableColumn<PolicyItem, Double> colPremiumAmount;  // Added premium column

    // Add Claim fields
    @FXML private ComboBox<String> claimPolicyCombo;
    @FXML private TextField claimAmountField;
    @FXML private TextArea claimDescriptionArea;

    // Claims Table
    @FXML private TableView<ClaimItem> claimsTable;
    @FXML private TableColumn<ClaimItem, Integer> colClaimId;
    @FXML private TableColumn<ClaimItem, Integer> colClaimPolicyId;
    @FXML private TableColumn<ClaimItem, String> colClaimDescription;
    @FXML private TableColumn<ClaimItem, String> colClaimDate;
    @FXML private TableColumn<ClaimItem, Double> colClaimAmount;
    @FXML private TableColumn<ClaimItem, String> colClaimStatus;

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
    @FXML private Label totalPoliciesLabel;
    @FXML private Label activePoliciesLabel;
    @FXML private Label totalPremiumLabel;
    @FXML private Label pendingClaimsLabel;
    @FXML private Label approvedClaimsLabel;
    @FXML private Label rejectedClaimsLabel;

    // Progress Bars
    @FXML private ProgressBar policiesProgressBar;
    @FXML private ProgressBar claimsProgressBar;
    @FXML private ProgressBar premiumProgressBar;

    // Charts
    @FXML private BarChart<String, Number> policiesByCompanyChart;
    @FXML private PieChart claimsStatusPieChart;
    @FXML private BarChart<String, Number> monthlyPremiumChart;

    // Dashboard Info Tab
    @FXML private VBox updatesContainer;
    @FXML private ScrollPane scrollPane;
    @FXML private Pagination pagination;
    @FXML private Label statusLabel;
    @FXML private Button refreshChartBtn;

    // Existing buttons for effects
    @FXML private Button addPolicyBtn;
    @FXML private Button refreshPoliciesBtn;
    @FXML private Button addClaimBtn;
    @FXML private Button refreshClaimsBtn;
    @FXML private Button approveBtn;
    @FXML private Button rejectBtn;
    @FXML private Button sendResponseBtn;
    @FXML private Button refreshQueriesBtn;
    @FXML private Button updateProgressBtn;

    private int currentUserId = -1;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Setup Policies Table columns
        colPolicyId.setCellValueFactory(new PropertyValueFactory<>("policyId"));
        colPolicyVehicleId.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colPolicyVehicleReg.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colInsuranceCompany.setCellValueFactory(new PropertyValueFactory<>("insuranceCompany"));
        colPolicyNumber.setCellValueFactory(new PropertyValueFactory<>("policyNumber"));
        colStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        colEndDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        colPremiumAmount.setCellValueFactory(new PropertyValueFactory<>("premiumAmount"));

        // Setup Claims Table columns
        colClaimId.setCellValueFactory(new PropertyValueFactory<>("claimId"));
        colClaimPolicyId.setCellValueFactory(new PropertyValueFactory<>("policyId"));
        colClaimDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colClaimDate.setCellValueFactory(new PropertyValueFactory<>("claimDate"));
        colClaimAmount.setCellValueFactory(new PropertyValueFactory<>("claimAmount"));
        colClaimStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Setup Customer Queries columns
        colQueryId.setCellValueFactory(new PropertyValueFactory<>("queryId"));
        colQueryCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colQueryVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colQueryDate.setCellValueFactory(new PropertyValueFactory<>("queryDate"));
        colQueryText.setCellValueFactory(new PropertyValueFactory<>("queryText"));
        colQueryResponse.setCellValueFactory(new PropertyValueFactory<>("responseText"));

        // Load dropdowns
        loadVehicleDropdown();
        loadPolicyDropdown();

        // Load real data into ScrollPane
        loadRealUpdates();

        // Setup Pagination
        if (pagination != null) {
            pagination.setPageCount(5);
            pagination.setMaxPageIndicatorCount(5);
            pagination.setPageFactory(this::createPaginationPage);
        }

        // Apply Visual Effects to existing buttons
        applyDropShadowToButtons();
        applyFadeTransitionToButtons();

        // Load all data and statistics
        loadPolicies();
        loadClaims();
        loadQueries();
        updateStatistics();
        loadCharts();
    }

    // ==================== UPDATE STATISTICS ====================
    private void updateStatistics() {
        new Thread(() -> {
            try {
                int totalPolicies = 0;
                int activePolicies = 0;
                double totalPremium = 0;
                int pendingClaims = 0;
                int approvedClaims = 0;
                int rejectedClaims = 0;

                // Get policy statistics
                String policySql = "SELECT COUNT(*) as total, " +
                        "SUM(CASE WHEN end_date >= CURRENT_DATE THEN 1 ELSE 0 END) as active, " +
                        "COALESCE(SUM(premium_amount), 0) as premium " +
                        "FROM insurance_policies";
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(policySql)) {
                    if (rs.next()) {
                        totalPolicies = rs.getInt("total");
                        activePolicies = rs.getInt("active");
                        totalPremium = rs.getDouble("premium");
                    }
                }

                // Get claims statistics
                String claimSql = "SELECT status, COUNT(*) as count FROM claims GROUP BY status";
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(claimSql)) {
                    while (rs.next()) {
                        String status = rs.getString("status");
                        int count = rs.getInt("count");
                        if ("Pending".equals(status)) pendingClaims = count;
                        else if ("Approved".equals(status)) approvedClaims = count;
                        else if ("Rejected".equals(status)) rejectedClaims = count;
                    }
                }

                int finalTotalPolicies = totalPolicies;
                int finalActivePolicies = activePolicies;
                double finalTotalPremium = totalPremium;
                int finalPendingClaims = pendingClaims;
                int finalApprovedClaims = approvedClaims;
                int finalRejectedClaims = rejectedClaims;

                // Calculate progress percentages (target: 100 policies, 1,000,000 Maloti premium)
                double policyProgress = Math.min(finalTotalPolicies / 100.0, 1.0);
                double premiumProgress = Math.min(finalTotalPremium / 1000000.0, 1.0);
                double claimProgress = (finalPendingClaims + finalApprovedClaims + finalRejectedClaims) > 0 ?
                        (finalApprovedClaims + finalRejectedClaims) / (double)(finalPendingClaims + finalApprovedClaims + finalRejectedClaims) : 0;

                double finalPolicyProgress = policyProgress;
                double finalPremiumProgress = premiumProgress;
                double finalClaimProgress = claimProgress;

                Platform.runLater(() -> {
                    if (totalPoliciesLabel != null) totalPoliciesLabel.setText(String.valueOf(finalTotalPolicies));
                    if (activePoliciesLabel != null) activePoliciesLabel.setText(String.valueOf(finalActivePolicies));
                    if (totalPremiumLabel != null) totalPremiumLabel.setText(String.format("%,.0f M", finalTotalPremium));
                    if (pendingClaimsLabel != null) pendingClaimsLabel.setText(String.valueOf(finalPendingClaims));
                    if (approvedClaimsLabel != null) approvedClaimsLabel.setText(String.valueOf(finalApprovedClaims));
                    if (rejectedClaimsLabel != null) rejectedClaimsLabel.setText(String.valueOf(finalRejectedClaims));

                    if (policiesProgressBar != null) policiesProgressBar.setProgress(finalPolicyProgress);
                    if (premiumProgressBar != null) premiumProgressBar.setProgress(finalPremiumProgress);
                    if (claimsProgressBar != null) claimsProgressBar.setProgress(finalClaimProgress);

                    if (statusLabel != null) {
                        statusLabel.setText(String.format("Total Policies: %d | Active: %d | Premium: %,.0f M",
                                finalTotalPolicies, finalActivePolicies, finalTotalPremium));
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

    @FXML
    private void startProgress() {
        if (policiesProgressBar == null || premiumProgressBar == null) return;

        policiesProgressBar.setProgress(0.0);
        premiumProgressBar.setProgress(0.0);
        claimsProgressBar.setProgress(0.0);

        Thread thread = new Thread(() -> {
            try {
                int totalPolicies = 0;
                double totalPremium = 0;
                int pendingClaims = 0;
                int approvedClaims = 0;
                int rejectedClaims = 0;

                String policySql = "SELECT COUNT(*) as total, COALESCE(SUM(premium_amount), 0) as premium FROM insurance_policies";
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(policySql)) {
                    if (rs.next()) {
                        totalPolicies = rs.getInt("total");
                        totalPremium = rs.getDouble("premium");
                    }
                }

                String claimSql = "SELECT status, COUNT(*) as count FROM claims GROUP BY status";
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(claimSql)) {
                    while (rs.next()) {
                        String status = rs.getString("status");
                        int count = rs.getInt("count");
                        if ("Pending".equals(status)) pendingClaims = count;
                        else if ("Approved".equals(status)) approvedClaims = count;
                        else if ("Rejected".equals(status)) rejectedClaims = count;
                    }
                }

                double targetPolicy = Math.min(totalPolicies / 100.0, 1.0);
                double targetPremium = Math.min(totalPremium / 1000000.0, 1.0);
                double targetClaim = (pendingClaims + approvedClaims + rejectedClaims) > 0 ?
                        (approvedClaims + rejectedClaims) / (double)(pendingClaims + approvedClaims + rejectedClaims) : 0;

                double currentPolicy = 0;
                double currentPremium = 0;
                double currentClaim = 0;

                while (currentPolicy < targetPolicy || currentPremium < targetPremium || currentClaim < targetClaim) {
                    currentPolicy = Math.min(currentPolicy + 0.03, targetPolicy);
                    currentPremium = Math.min(currentPremium + 0.03, targetPremium);
                    currentClaim = Math.min(currentClaim + 0.03, targetClaim);

                    double p1 = currentPolicy;
                    double p2 = currentPremium;
                    double p3 = currentClaim;

                    Platform.runLater(() -> {
                        if (policiesProgressBar != null) policiesProgressBar.setProgress(p1);
                        if (premiumProgressBar != null) premiumProgressBar.setProgress(p2);
                        if (claimsProgressBar != null) claimsProgressBar.setProgress(p3);
                        if (statusLabel != null) statusLabel.setText(String.format("Target: Policies %.0f%% | Premium %.0f%% | Claims %.0f%%", p1 * 100, p2 * 100, p3 * 100));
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

    // ==================== LOAD CHARTS ====================
    private void loadCharts() {
        loadPoliciesByCompanyChart();
        loadClaimsStatusPieChart();
        loadMonthlyPremiumChart();
    }

    @FXML
    private void refreshCharts() {
        loadCharts();
        updateStatistics();
        if (statusLabel != null) statusLabel.setText("Charts and statistics refreshed!");
    }

    private void loadPoliciesByCompanyChart() {
        if (policiesByCompanyChart == null) return;

        policiesByCompanyChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Number of Policies");

        String sql = "SELECT insurance_company, COUNT(*) as count FROM insurance_policies " +
                "GROUP BY insurance_company ORDER BY count DESC LIMIT 5";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String company = rs.getString("insurance_company");
                if (company != null && company.length() > 15) {
                    company = company.substring(0, 12) + "...";
                }
                series.getData().add(new XYChart.Data<>(company != null ? company : "Other", rs.getInt("count")));
            }

            if (series.getData().isEmpty()) {
                series.getData().add(new XYChart.Data<>("No Data", 0));
            }
        } catch (SQLException e) {
            series.getData().add(new XYChart.Data<>("Error", 0));
            e.printStackTrace();
        }

        policiesByCompanyChart.getData().add(series);
        policiesByCompanyChart.setTitle("Policies by Insurance Company");
    }

    private void loadClaimsStatusPieChart() {
        if (claimsStatusPieChart == null) return;

        claimsStatusPieChart.getData().clear();
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

        String sql = "SELECT status, COUNT(*) as count FROM claims GROUP BY status";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                pieChartData.add(new PieChart.Data(rs.getString("status") + " (" + rs.getInt("count") + ")", rs.getInt("count")));
            }

            if (pieChartData.isEmpty()) {
                pieChartData.add(new PieChart.Data("No Claims", 1));
            }
        } catch (SQLException e) {
            pieChartData.add(new PieChart.Data("Error", 1));
            e.printStackTrace();
        }

        claimsStatusPieChart.setData(pieChartData);
        claimsStatusPieChart.setTitle("Claims Status Distribution");
    }

    private void loadMonthlyPremiumChart() {
        if (monthlyPremiumChart == null) return;

        monthlyPremiumChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Premium Amount (M)");

        String sql = "SELECT TO_CHAR(created_at, 'Mon YYYY') as month, COALESCE(SUM(premium_amount), 0) as total " +
                "FROM insurance_policies WHERE created_at IS NOT NULL " +
                "GROUP BY TO_CHAR(created_at, 'Mon YYYY') " +
                "ORDER BY MIN(created_at) DESC LIMIT 6";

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

        monthlyPremiumChart.getData().add(series);
        monthlyPremiumChart.setTitle("Monthly Premium Collections (Maloti)");
    }

    // ==================== DROP SHADOW EFFECT ON EXISTING BUTTONS ====================
    private void applyDropShadowToButtons() {
        if (addPolicyBtn != null) {
            DropShadow shadow = new DropShadow();
            shadow.setRadius(10);
            shadow.setOffsetX(4);
            shadow.setOffsetY(4);
            shadow.setColor(Color.rgb(0, 0, 0, 0.5));
            addPolicyBtn.setEffect(shadow);

            addPolicyBtn.setOnMouseEntered(e -> {
                DropShadow bigger = new DropShadow();
                bigger.setRadius(15);
                bigger.setOffsetX(6);
                bigger.setOffsetY(6);
                bigger.setColor(Color.rgb(0, 0, 0, 0.6));
                addPolicyBtn.setEffect(bigger);
            });
            addPolicyBtn.setOnMouseExited(e -> addPolicyBtn.setEffect(shadow));
        }

        if (approveBtn != null) {
            DropShadow shadow = new DropShadow();
            shadow.setRadius(10);
            shadow.setOffsetX(4);
            shadow.setOffsetY(4);
            shadow.setColor(Color.rgb(0, 0, 0, 0.5));
            approveBtn.setEffect(shadow);

            approveBtn.setOnMouseEntered(e -> {
                DropShadow bigger = new DropShadow();
                bigger.setRadius(15);
                bigger.setOffsetX(6);
                bigger.setOffsetY(6);
                bigger.setColor(Color.rgb(0, 0, 0, 0.6));
                approveBtn.setEffect(bigger);
            });
            approveBtn.setOnMouseExited(e -> approveBtn.setEffect(shadow));
        }

        if (rejectBtn != null) {
            DropShadow shadow = new DropShadow();
            shadow.setRadius(10);
            shadow.setOffsetX(4);
            shadow.setOffsetY(4);
            shadow.setColor(Color.rgb(0, 0, 0, 0.5));
            rejectBtn.setEffect(shadow);

            rejectBtn.setOnMouseEntered(e -> {
                DropShadow bigger = new DropShadow();
                bigger.setRadius(15);
                bigger.setOffsetX(6);
                bigger.setOffsetY(6);
                bigger.setColor(Color.rgb(0, 0, 0, 0.6));
                rejectBtn.setEffect(bigger);
            });
            rejectBtn.setOnMouseExited(e -> rejectBtn.setEffect(shadow));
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
        if (refreshPoliciesBtn != null) {
            FadeTransition ft = new FadeTransition(Duration.seconds(1.2), refreshPoliciesBtn);
            ft.setFromValue(1.0);
            ft.setToValue(0.4);
            ft.setCycleCount(FadeTransition.INDEFINITE);
            ft.setAutoReverse(true);
            ft.play();

            refreshPoliciesBtn.setOnMouseEntered(e -> {
                ft.pause();
                refreshPoliciesBtn.setOpacity(1.0);
            });
            refreshPoliciesBtn.setOnMouseExited(e -> ft.play());
        }

        if (refreshClaimsBtn != null) {
            FadeTransition ft = new FadeTransition(Duration.seconds(1.2), refreshClaimsBtn);
            ft.setFromValue(1.0);
            ft.setToValue(0.4);
            ft.setCycleCount(FadeTransition.INDEFINITE);
            ft.setAutoReverse(true);
            ft.play();

            refreshClaimsBtn.setOnMouseEntered(e -> {
                ft.pause();
                refreshClaimsBtn.setOpacity(1.0);
            });
            refreshClaimsBtn.setOnMouseExited(e -> ft.play());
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

    // ==================== DROPDOWNS ====================
    private void loadVehicleDropdown() {
        if (policyVehicleCombo == null) return;
        policyVehicleCombo.getItems().clear();
        String sql = "SELECT id, registration_number FROM vehicles ORDER BY registration_number";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String item = rs.getInt("id") + " - " + rs.getString("registration_number");
                policyVehicleCombo.getItems().add(item);
            }
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error loading vehicles: " + e.getMessage());
        }
    }

    private void loadPolicyDropdown() {
        if (claimPolicyCombo == null) return;
        claimPolicyCombo.getItems().clear();
        String sql = "SELECT policy_id, policy_number FROM insurance_policies ORDER BY policy_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String item = rs.getInt("policy_id") + " - " + rs.getString("policy_number");
                claimPolicyCombo.getItems().add(item);
            }
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error loading policies: " + e.getMessage());
        }
    }

    // ==================== SCROLLPANE WITH VISIBLE TEXT ====================
    private void loadRealUpdates() {
        if (updatesContainer == null) return;
        updatesContainer.getChildren().clear();
        updatesContainer.setStyle("-fx-background-color: #34495e; -fx-padding: 10;");

        String sql = "SELECT policy_id, insurance_company, policy_number, start_date, end_date, COALESCE(premium_amount, 0) as premium FROM insurance_policies ORDER BY start_date DESC LIMIT 30";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            int count = 0;
            while (rs.next()) {
                count++;
                double premium = rs.getDouble("premium");
                String updateText = count + ". Policy #" + rs.getInt("policy_id") +
                        " | Company: " + rs.getString("insurance_company") +
                        " | Policy: " + rs.getString("policy_number") +
                        " | Premium: " + String.format("%,.0f", premium) + " M" +
                        " | Valid: " + rs.getDate("start_date") + " to " + rs.getDate("end_date");
                Label updateLabel = new Label(updateText);
                updateLabel.setStyle("-fx-text-fill: #ecf0f1; -fx-padding: 5; -fx-wrap-text: true; -fx-font-size: 12px;");
                updatesContainer.getChildren().add(updateLabel);
            }
            if (count == 0) {
                for (int i = 1; i <= 25; i++) {
                    Label sampleLabel = new Label(i + ". Sample Insurance Policy - Demo policy information");
                    sampleLabel.setStyle("-fx-text-fill: #bdc3c7; -fx-padding: 5;");
                    updatesContainer.getChildren().add(sampleLabel);
                }
            }
            if (statusLabel != null) statusLabel.setText("Loaded " + count + " policy updates");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error loading updates: " + e.getMessage());
            for (int i = 1; i <= 25; i++) {
                Label errorLabel = new Label(i + ". Demo record - Insurance update placeholder");
                errorLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-padding: 5;");
                updatesContainer.getChildren().add(errorLabel);
            }
        }
    }

    // ==================== PAGINATION ====================
    private VBox createPaginationPage(int pageIndex) {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));
        vbox.setPrefHeight(320);
        vbox.setStyle("-fx-background-color: #34495e;");

        TableView<PolicyItem> table = new TableView<>();
        table.setPrefHeight(300);
        table.setPrefWidth(950);
        table.setStyle("-fx-background-color: #34495e;");

        TableColumn<PolicyItem, Integer> idCol = new TableColumn<>("Policy ID");
        idCol.setPrefWidth(80);
        idCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getPolicyId()).asObject());

        TableColumn<PolicyItem, Integer> vehicleCol = new TableColumn<>("Vehicle ID");
        vehicleCol.setPrefWidth(80);
        vehicleCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getVehicleId()).asObject());

        TableColumn<PolicyItem, String> companyCol = new TableColumn<>("Insurance Company");
        companyCol.setPrefWidth(150);
        companyCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getInsuranceCompany()));

        TableColumn<PolicyItem, String> policyNumCol = new TableColumn<>("Policy Number");
        policyNumCol.setPrefWidth(150);
        policyNumCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getPolicyNumber()));

        TableColumn<PolicyItem, String> startCol = new TableColumn<>("Start Date");
        startCol.setPrefWidth(100);
        startCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStartDate()));

        TableColumn<PolicyItem, String> endCol = new TableColumn<>("End Date");
        endCol.setPrefWidth(100);
        endCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getEndDate()));

        table.getColumns().addAll(idCol, vehicleCol, companyCol, policyNumCol, startCol, endCol);

        int offset = pageIndex * 5;
        String sql = "SELECT policy_id, vehicle_id, insurance_company, policy_number, start_date, end_date FROM insurance_policies ORDER BY policy_id DESC LIMIT 5 OFFSET " + offset;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                table.getItems().add(new PolicyItem(
                        rs.getInt("policy_id"),
                        rs.getInt("vehicle_id"),
                        rs.getString("insurance_company"),
                        rs.getString("policy_number"),
                        rs.getDate("start_date").toString(),
                        rs.getDate("end_date").toString(),
                        "",
                        0.0
                ));
            }
            int pageNum = pageIndex + 1;
            int itemCount = table.getItems().size();
            Platform.runLater(() -> {
                if (statusLabel != null) statusLabel.setText("Page " + pageNum + ": " + itemCount + " policies");
            });
        } catch (SQLException e) {
            Platform.runLater(() -> {
                if (statusLabel != null) statusLabel.setText("Error: " + e.getMessage());
            });
        }

        vbox.getChildren().add(table);
        return vbox;
    }

    public void setCurrentUserId(int userId) {
        this.currentUserId = userId;
        loadQueries();
    }

    // ==================== ADD POLICY ====================
    @FXML
    public void addPolicy() {
        String selected = policyVehicleCombo != null ? policyVehicleCombo.getValue() : null;
        String insuranceCompany = insuranceCompanyField != null ? insuranceCompanyField.getText() : "";
        String policyNum = policyNumberField != null ? policyNumberField.getText() : "";
        LocalDate start = startDatePicker != null ? startDatePicker.getValue() : null;
        LocalDate end = endDatePicker != null ? endDatePicker.getValue() : null;
        String coverage = coverageArea != null ? coverageArea.getText() : "";

        // Get premium amount from the new field
        double premiumAmount = 0;
        if (premiumAmountField != null && !premiumAmountField.getText().isEmpty()) {
            try {
                premiumAmount = Double.parseDouble(premiumAmountField.getText());
            } catch (NumberFormatException e) {
                if (statusLabel != null) statusLabel.setText("Invalid premium amount. Using 0.");
            }
        }

        if (selected == null || insuranceCompany.isEmpty() || policyNum.isEmpty() || start == null || end == null) {
            if (statusLabel != null) statusLabel.setText("Please fill all required fields.");
            return;
        }

        int vehicleId = Integer.parseInt(selected.split(" - ")[0]);
        String sql = "INSERT INTO insurance_policies (vehicle_id, insurance_company, policy_number, start_date, end_date, coverage_details, premium_amount, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, vehicleId);
            pstmt.setString(2, insuranceCompany);
            pstmt.setString(3, policyNum);
            pstmt.setDate(4, Date.valueOf(start));
            pstmt.setDate(5, Date.valueOf(end));
            pstmt.setString(6, coverage);
            pstmt.setDouble(7, premiumAmount);
            pstmt.executeUpdate();
            if (statusLabel != null) statusLabel.setText("Policy added successfully with premium: " + String.format("%,.0f", premiumAmount) + " M");
            clearPolicyForm();
            loadPolicies();
            loadPolicyDropdown();
            loadRealUpdates();
            updateStatistics();
            loadCharts();
            if (pagination != null) pagination.setPageFactory(this::createPaginationPage);
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Database error: " + e.getMessage());
        }
    }

    @FXML
    public void loadPolicies() {
        if (policiesTable == null) return;
        policiesTable.getItems().clear();
        String sql = "SELECT p.policy_id, p.vehicle_id, v.registration_number as vehicle_reg, p.insurance_company, p.policy_number, p.start_date, p.end_date, COALESCE(p.premium_amount, 0) as premium_amount " +
                "FROM insurance_policies p LEFT JOIN vehicles v ON p.vehicle_id = v.id ORDER BY p.policy_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                policiesTable.getItems().add(new PolicyItem(
                        rs.getInt("policy_id"),
                        rs.getInt("vehicle_id"),
                        rs.getString("insurance_company"),
                        rs.getString("policy_number"),
                        rs.getDate("start_date").toString(),
                        rs.getDate("end_date").toString(),
                        rs.getString("vehicle_reg") != null ? rs.getString("vehicle_reg") : "N/A",
                        rs.getDouble("premium_amount")
                ));
            }
            int policyCount = policiesTable.getItems().size();
            if (statusLabel != null) statusLabel.setText("Loaded " + policyCount + " policies.");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error loading policies: " + e.getMessage());
        }
    }

    // ==================== ADD CLAIM ====================
    @FXML
    public void addClaim() {
        String selected = claimPolicyCombo != null ? claimPolicyCombo.getValue() : null;
        String amountText = claimAmountField != null ? claimAmountField.getText() : "";
        String description = claimDescriptionArea != null ? claimDescriptionArea.getText() : "";

        if (selected == null || amountText.isEmpty()) {
            if (statusLabel != null) statusLabel.setText("Please select a policy and enter claim amount.");
            return;
        }

        int policyId = Integer.parseInt(selected.split(" - ")[0]);
        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            if (statusLabel != null) statusLabel.setText("Invalid amount. Please enter a valid number.");
            return;
        }

        String sql = "INSERT INTO claims (policy_id, claim_date, claim_amount, status, description) VALUES (?, CURRENT_DATE, ?, 'Pending', ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, policyId);
            pstmt.setDouble(2, amount);
            pstmt.setString(3, description);
            pstmt.executeUpdate();
            if (statusLabel != null) statusLabel.setText("Claim added successfully!");
            clearClaimForm();
            loadClaims();
            updateStatistics();
            loadCharts();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void loadClaims() {
        if (claimsTable == null) return;
        claimsTable.getItems().clear();
        String sql = "SELECT claim_id, policy_id, claim_date, claim_amount, status, description FROM claims ORDER BY claim_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                claimsTable.getItems().add(new ClaimItem(
                        rs.getInt("claim_id"),
                        rs.getInt("policy_id"),
                        rs.getString("description") != null ? rs.getString("description") : "",
                        rs.getDate("claim_date").toString(),
                        rs.getDouble("claim_amount"),
                        rs.getString("status")
                ));
            }
            int claimCount = claimsTable.getItems().size();
            if (statusLabel != null) statusLabel.setText("Loaded " + claimCount + " claims.");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error loading claims: " + e.getMessage());
        }
    }

    // ==================== CLAIM ACTIONS ====================
    @FXML
    public void approveClaim() {
        ClaimItem selected = claimsTable != null ? claimsTable.getSelectionModel().getSelectedItem() : null;
        if (selected == null) {
            if (statusLabel != null) statusLabel.setText("Please select a claim to approve.");
            return;
        }

        if (!selected.getStatus().equals("Pending")) {
            if (statusLabel != null) statusLabel.setText("Only pending claims can be approved.");
            return;
        }

        String sql = "UPDATE claims SET status = 'Approved' WHERE claim_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, selected.getClaimId());
            pstmt.executeUpdate();
            if (statusLabel != null) statusLabel.setText("Claim #" + selected.getClaimId() + " approved.");
            loadClaims();
            updateStatistics();
            loadCharts();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error approving claim: " + e.getMessage());
        }
    }

    @FXML
    public void rejectClaim() {
        ClaimItem selected = claimsTable != null ? claimsTable.getSelectionModel().getSelectedItem() : null;
        if (selected == null) {
            if (statusLabel != null) statusLabel.setText("Please select a claim to reject.");
            return;
        }

        if (!selected.getStatus().equals("Pending")) {
            if (statusLabel != null) statusLabel.setText("Only pending claims can be rejected.");
            return;
        }

        String sql = "UPDATE claims SET status = 'Rejected' WHERE claim_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, selected.getClaimId());
            pstmt.executeUpdate();
            if (statusLabel != null) statusLabel.setText("Claim #" + selected.getClaimId() + " rejected.");
            loadClaims();
            updateStatistics();
            loadCharts();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error rejecting claim: " + e.getMessage());
        }
    }

    // ==================== CUSTOMER QUERIES ====================
    @FXML
    public void loadQueries() {
        if (queriesTable == null) return;
        queriesTable.getItems().clear();
        String sql = "SELECT cq.query_id, u.username AS customer_name, v.registration_number AS vehicle_reg, " +
                "cq.query_date, cq.query_text, cq.response_text " +
                "FROM customer_queries cq " +
                "JOIN users u ON cq.customer_id = u.id " +
                "JOIN vehicles v ON cq.vehicle_id = v.id " +
                "WHERE cq.target_role = 'INSURANCE' ORDER BY cq.query_date DESC";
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
                        rs.getString("response_text") != null ? rs.getString("response_text") : "Awaiting response"
                ));
            }
            int queryCount = queriesTable.getItems().size();
            if (statusLabel != null) statusLabel.setText("Loaded " + queryCount + " customer queries.");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error loading queries: " + e.getMessage());
        }
    }

    @FXML
    public void sendResponse() {
        QueryItem selected = queriesTable != null ? queriesTable.getSelectionModel().getSelectedItem() : null;
        String response = responseArea != null ? responseArea.getText() : "";
        if (selected == null || response.isEmpty()) {
            if (statusLabel != null) statusLabel.setText("Please select a query and enter a response.");
            return;
        }
        String sql = "UPDATE customer_queries SET response_text = ? WHERE query_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, response);
            pstmt.setInt(2, selected.getQueryId());
            pstmt.executeUpdate();
            if (statusLabel != null) statusLabel.setText("Response sent to customer.");
            if (responseArea != null) responseArea.clear();
            loadQueries();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error: " + e.getMessage());
        }
    }

    // ==================== CLEAR FORMS ====================
    @FXML
    public void clearPolicyForm() {
        if (policyVehicleCombo != null) policyVehicleCombo.setValue(null);
        if (insuranceCompanyField != null) insuranceCompanyField.clear();
        if (policyNumberField != null) policyNumberField.clear();
        if (premiumAmountField != null) premiumAmountField.clear();
        if (startDatePicker != null) startDatePicker.setValue(null);
        if (endDatePicker != null) endDatePicker.setValue(null);
        if (coverageArea != null) coverageArea.clear();
        if (statusLabel != null) statusLabel.setText("Policy form cleared. Ready for new entry.");
    }

    @FXML
    public void clearClaimForm() {
        if (claimPolicyCombo != null) claimPolicyCombo.setValue(null);
        if (claimAmountField != null) claimAmountField.clear();
        if (claimDescriptionArea != null) claimDescriptionArea.clear();
        if (statusLabel != null) statusLabel.setText("Claim form cleared. Ready for new claim.");
    }

    // ==================== REFRESH ====================
    @FXML
    public void handleRefresh() {
        loadPolicies();
        loadClaims();
        loadQueries();
        loadRealUpdates();
        updateStatistics();
        loadCharts();
        if (pagination != null) pagination.setPageFactory(this::createPaginationPage);
        if (statusLabel != null) statusLabel.setText("All data refreshed successfully!");
    }

    // ==================== MENU HANDLERS ====================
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
        alert.setContentText("Insurance Dashboard\n\n" +
                "Features:\n" +
                "✓ Add Insurance Policies\n" +
                "✓ Manage Claims (Approve/Reject)\n" +
                "✓ Respond to Customer Queries\n" +
                "✓ ScrollPane with Policy Updates (25+ items)\n" +
                "✓ Pagination (5 records per page)\n" +
                "✓ Statistics Cards with Progress Bars\n" +
                "✓ Bar Chart: Policies by Insurance Company\n" +
                "✓ Pie Chart: Claims Status Distribution\n" +
                "✓ Bar Chart: Monthly Premium Collections (Maloti)\n" +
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

    // ==================== INNER CLASSES ====================
    public static class PolicyItem {
        private final int policyId;
        private final int vehicleId;
        private final String insuranceCompany;
        private final String policyNumber;
        private final String startDate;
        private final String endDate;
        private final String vehicleReg;
        private final double premiumAmount;

        public PolicyItem(int id, int vid, String company, String polNum, String start, String end, String reg, double premium) {
            this.policyId = id;
            this.vehicleId = vid;
            this.insuranceCompany = company;
            this.policyNumber = polNum;
            this.startDate = start;
            this.endDate = end;
            this.vehicleReg = reg;
            this.premiumAmount = premium;
        }
        public int getPolicyId() { return policyId; }
        public int getVehicleId() { return vehicleId; }
        public String getInsuranceCompany() { return insuranceCompany; }
        public String getPolicyNumber() { return policyNumber; }
        public String getStartDate() { return startDate; }
        public String getEndDate() { return endDate; }
        public String getVehicleReg() { return vehicleReg; }
        public double getPremiumAmount() { return premiumAmount; }
    }

    public static class ClaimItem {
        private final int claimId;
        private final int policyId;
        private final String description;
        private final String claimDate;
        private final double claimAmount;
        private final String status;

        public ClaimItem(int id, int pid, String desc, String date, double amt, String stat) {
            this.claimId = id;
            this.policyId = pid;
            this.description = desc;
            this.claimDate = date;
            this.claimAmount = amt;
            this.status = stat;
        }
        public int getClaimId() { return claimId; }
        public int getPolicyId() { return policyId; }
        public String getDescription() { return description; }
        public String getClaimDate() { return claimDate; }
        public double getClaimAmount() { return claimAmount; }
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