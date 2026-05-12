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

    // Active Policies Table
    @FXML private TableView<PolicyItem> policiesTable;
    @FXML private TableColumn<PolicyItem, Integer> colPolicyId;
    @FXML private TableColumn<PolicyItem, Integer> colPolicyVehicleId;
    @FXML private TableColumn<PolicyItem, String> colPolicyVehicleReg;
    @FXML private TableColumn<PolicyItem, String> colInsuranceCompany;
    @FXML private TableColumn<PolicyItem, String> colPolicyNumber;
    @FXML private TableColumn<PolicyItem, String> colStartDate;
    @FXML private TableColumn<PolicyItem, String> colEndDate;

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

    // Dashboard Info Tab
    @FXML private VBox updatesContainer;
    @FXML private ScrollPane scrollPane;
    @FXML private Pagination pagination;
    @FXML private ProgressBar progressBar;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private Label progressLabel;
    @FXML private Label statusLabel;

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

        // Load all data
        loadPolicies();
        loadClaims();
        loadQueries();
    }

    // ==================== DROP SHADOW EFFECT ON EXISTING BUTTONS ====================
    private void applyDropShadowToButtons() {
        // DropShadow on Add Policy button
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

        // DropShadow on Approve button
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

        // DropShadow on Reject button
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
        // FadeTransition on Refresh Policies button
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

        // FadeTransition on Refresh Claims button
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
            if (policyVehicleCombo.getItems().isEmpty()) {
                policyVehicleCombo.getItems().add("1 - ABC123 (Demo)");
                policyVehicleCombo.getItems().add("2 - XYZ789 (Demo)");
            }
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("❌ Error loading vehicles: " + e.getMessage());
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
            if (statusLabel != null) statusLabel.setText("❌ Error loading policies: " + e.getMessage());
        }
    }

    // ==================== SCROLLPANE WITH VISIBLE TEXT ====================
    private void loadRealUpdates() {
        if (updatesContainer == null) return;
        updatesContainer.getChildren().clear();
        updatesContainer.setStyle("-fx-background-color: #34495e; -fx-padding: 10;");

        String sql = "SELECT policy_id, insurance_company, policy_number, start_date, end_date FROM insurance_policies ORDER BY start_date DESC LIMIT 30";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            int count = 0;
            while (rs.next()) {
                count++;
                String updateText = count + ". Policy #" + rs.getInt("policy_id") +
                        " | Company: " + rs.getString("insurance_company") +
                        " | Policy: " + rs.getString("policy_number") +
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
            if (statusLabel != null) statusLabel.setText("✅ Loaded " + count + " policy updates");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("❌ Error loading updates: " + e.getMessage());
            for (int i = 1; i <= 25; i++) {
                Label errorLabel = new Label(i + ". Demo record - Insurance update placeholder");
                errorLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-padding: 5;");
                updatesContainer.getChildren().add(errorLabel);
            }
        }
    }

    // ==================== PROGRESS INDICATORS ====================
    @FXML
    private void startProgress() {
        if (progressBar == null || progressIndicator == null) return;
        progressBar.setProgress(0.0);
        progressIndicator.setProgress(0.0);
        Thread thread = new Thread(() -> {
            double progress = 0.0;
            while (progress < 1.0) {
                progress += 0.01;
                final double p = progress;
                javafx.application.Platform.runLater(() -> {
                    if (progressBar != null) progressBar.setProgress(p);
                    if (progressIndicator != null) progressIndicator.setProgress(p);
                    if (progressLabel != null) progressLabel.setText("Progress: " + String.format("%.0f", p * 100) + "%");
                    if (statusLabel != null) statusLabel.setText("📊 Progress: " + String.format("%.0f", p * 100) + "%");
                });
                try { Thread.sleep(50); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
            javafx.application.Platform.runLater(() -> {
                if (progressLabel != null) progressLabel.setText("✅ Target achieved!");
                if (statusLabel != null) statusLabel.setText("🎯 Annual target achieved!");
            });
        });
        thread.start();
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
        idCol.setStyle("-fx-text-fill: white;");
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
                        ""
                ));
            }
            if (statusLabel != null) statusLabel.setText("📄 Page " + (pageIndex + 1) + ": " + table.getItems().size() + " policies");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("❌ Error: " + e.getMessage());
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

        if (selected == null || insuranceCompany.isEmpty() || policyNum.isEmpty() || start == null || end == null) {
            if (statusLabel != null) statusLabel.setText("❌ Please fill all required fields.");
            return;
        }

        int vehicleId = Integer.parseInt(selected.split(" - ")[0]);
        String sql = "INSERT INTO insurance_policies (vehicle_id, insurance_company, policy_number, start_date, end_date, coverage_details) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, vehicleId);
            pstmt.setString(2, insuranceCompany);
            pstmt.setString(3, policyNum);
            pstmt.setDate(4, Date.valueOf(start));
            pstmt.setDate(5, Date.valueOf(end));
            pstmt.setString(6, coverage);
            pstmt.executeUpdate();
            if (statusLabel != null) statusLabel.setText("✅ Policy added successfully!");
            clearPolicyForm();
            loadPolicies();
            loadPolicyDropdown();
            loadRealUpdates();
            if (pagination != null) pagination.setPageFactory(this::createPaginationPage);
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("❌ Database error: " + e.getMessage());
        }
    }

    @FXML
    public void loadPolicies() {
        if (policiesTable == null) return;
        policiesTable.getItems().clear();
        String sql = "SELECT p.policy_id, p.vehicle_id, v.registration_number as vehicle_reg, p.insurance_company, p.policy_number, p.start_date, p.end_date " +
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
                        rs.getString("vehicle_reg") != null ? rs.getString("vehicle_reg") : "N/A"
                ));
            }
            if (statusLabel != null) statusLabel.setText("✅ Loaded " + policiesTable.getItems().size() + " policies.");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("❌ Error loading policies: " + e.getMessage());
        }
    }

    // ==================== ADD CLAIM ====================
    @FXML
    public void addClaim() {
        String selected = claimPolicyCombo != null ? claimPolicyCombo.getValue() : null;
        String amountText = claimAmountField != null ? claimAmountField.getText() : "";
        String description = claimDescriptionArea != null ? claimDescriptionArea.getText() : "";

        if (selected == null || amountText.isEmpty()) {
            if (statusLabel != null) statusLabel.setText("❌ Please select a policy and enter claim amount.");
            return;
        }

        int policyId = Integer.parseInt(selected.split(" - ")[0]);
        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            if (statusLabel != null) statusLabel.setText("❌ Invalid amount. Please enter a valid number.");
            return;
        }

        String sql = "INSERT INTO claims (policy_id, claim_date, claim_amount, status, description) VALUES (?, CURRENT_DATE, ?, 'Pending', ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, policyId);
            pstmt.setDouble(2, amount);
            pstmt.setString(3, description);
            pstmt.executeUpdate();
            if (statusLabel != null) statusLabel.setText("✅ Claim added successfully!");
            clearClaimForm();
            loadClaims();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("❌ Error: " + e.getMessage());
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
            if (statusLabel != null) statusLabel.setText("✅ Loaded " + claimsTable.getItems().size() + " claims.");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("❌ Error loading claims: " + e.getMessage());
        }
    }

    // ==================== CLAIM ACTIONS ====================
    @FXML
    public void approveClaim() {
        ClaimItem selected = claimsTable != null ? claimsTable.getSelectionModel().getSelectedItem() : null;
        if (selected == null) {
            if (statusLabel != null) statusLabel.setText("❌ Please select a claim to approve.");
            return;
        }

        if (!selected.getStatus().equals("Pending")) {
            if (statusLabel != null) statusLabel.setText("❌ Only pending claims can be approved.");
            return;
        }

        String sql = "UPDATE claims SET status = 'Approved' WHERE claim_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, selected.getClaimId());
            pstmt.executeUpdate();
            if (statusLabel != null) statusLabel.setText("✅ Claim #" + selected.getClaimId() + " approved.");
            loadClaims();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("❌ Error approving claim: " + e.getMessage());
        }
    }

    @FXML
    public void rejectClaim() {
        ClaimItem selected = claimsTable != null ? claimsTable.getSelectionModel().getSelectedItem() : null;
        if (selected == null) {
            if (statusLabel != null) statusLabel.setText("❌ Please select a claim to reject.");
            return;
        }

        if (!selected.getStatus().equals("Pending")) {
            if (statusLabel != null) statusLabel.setText("❌ Only pending claims can be rejected.");
            return;
        }

        String sql = "UPDATE claims SET status = 'Rejected' WHERE claim_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, selected.getClaimId());
            pstmt.executeUpdate();
            if (statusLabel != null) statusLabel.setText("⚠️ Claim #" + selected.getClaimId() + " rejected.");
            loadClaims();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("❌ Error rejecting claim: " + e.getMessage());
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
                        rs.getString("response_text") != null ? rs.getString("response_text") : "⏳ Awaiting response"
                ));
            }
            if (statusLabel != null) statusLabel.setText("✅ Loaded " + queriesTable.getItems().size() + " customer queries.");
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("❌ Error loading queries: " + e.getMessage());
        }
    }

    @FXML
    public void sendResponse() {
        QueryItem selected = queriesTable != null ? queriesTable.getSelectionModel().getSelectedItem() : null;
        String response = responseArea != null ? responseArea.getText() : "";
        if (selected == null || response.isEmpty()) {
            if (statusLabel != null) statusLabel.setText("❌ Please select a query and enter a response.");
            return;
        }
        String sql = "UPDATE customer_queries SET response_text = ? WHERE query_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, response);
            pstmt.setInt(2, selected.getQueryId());
            pstmt.executeUpdate();
            if (statusLabel != null) statusLabel.setText("✅ Response sent to customer.");
            if (responseArea != null) responseArea.clear();
            loadQueries();
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("❌ Error: " + e.getMessage());
        }
    }

    // ==================== CLEAR FORMS ====================
    @FXML
    public void clearPolicyForm() {
        if (policyVehicleCombo != null) policyVehicleCombo.setValue(null);
        if (insuranceCompanyField != null) insuranceCompanyField.clear();
        if (policyNumberField != null) policyNumberField.clear();
        if (startDatePicker != null) startDatePicker.setValue(null);
        if (endDatePicker != null) endDatePicker.setValue(null);
        if (coverageArea != null) coverageArea.clear();
        if (statusLabel != null) statusLabel.setText("📝 Policy form cleared. Ready for new entry.");
    }

    @FXML
    public void clearClaimForm() {
        if (claimPolicyCombo != null) claimPolicyCombo.setValue(null);
        if (claimAmountField != null) claimAmountField.clear();
        if (claimDescriptionArea != null) claimDescriptionArea.clear();
        if (statusLabel != null) statusLabel.setText("📝 Claim form cleared. Ready for new claim.");
    }

    // ==================== REFRESH ====================
    @FXML
    public void handleRefresh() {
        loadPolicies();
        loadClaims();
        loadQueries();
        loadRealUpdates();
        if (pagination != null) pagination.setPageFactory(this::createPaginationPage);
        if (statusLabel != null) statusLabel.setText("🔄 All data refreshed successfully!");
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
                "✓ Progress Bar & Indicator\n" +
                "✓ DropShadow Effect: Add Policy, Approve, Reject, Send Response\n" +
                "✓ FadeTransition Effect: Refresh buttons");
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

        public PolicyItem(int id, int vid, String company, String polNum, String start, String end, String reg) {
            this.policyId = id;
            this.vehicleId = vid;
            this.insuranceCompany = company;
            this.policyNumber = polNum;
            this.startDate = start;
            this.endDate = end;
            this.vehicleReg = reg;
        }
        public int getPolicyId() { return policyId; }
        public int getVehicleId() { return vehicleId; }
        public String getInsuranceCompany() { return insuranceCompany; }
        public String getPolicyNumber() { return policyNumber; }
        public String getStartDate() { return startDate; }
        public String getEndDate() { return endDate; }
        public String getVehicleReg() { return vehicleReg; }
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