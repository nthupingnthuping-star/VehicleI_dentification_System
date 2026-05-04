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
    @FXML private Pagination pagination;
    @FXML private ProgressBar progressBar;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private Button shadowButton;
    @FXML private Button fadeButton;

    @FXML private Label statusLabel;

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

        // Load Vehicle dropdown for Add Policy
        loadVehicleDropdown();

        // Load Policy dropdown for Add Claim
        loadPolicyDropdown();

        // Load real data into ScrollPane
        loadRealUpdates();

        // Setup Pagination
        pagination.setPageCount(5);
        pagination.setMaxPageIndicatorCount(5);
        pagination.setPageFactory(this::createPaginationPage);

        // Setup FadeTransition
        setupFadeTransition();

        loadPolicies();
        loadClaims();
        loadQueries();
    }

    // ==================== DROPDOWNS ====================
    private void loadVehicleDropdown() {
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
                policyVehicleCombo.getItems().add("1 - ABC123 (Sample)");
                policyVehicleCombo.getItems().add("2 - XYZ789 (Sample)");
            }
        } catch (SQLException e) {
            statusLabel.setText("Error loading vehicles: " + e.getMessage());
        }
    }

    private void loadPolicyDropdown() {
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
            statusLabel.setText("Error loading policies: " + e.getMessage());
        }
    }

    // ==================== SCROLLPANE WITH REAL DATA ====================
    private void loadRealUpdates() {
        updatesContainer.getChildren().clear();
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
                updateLabel.setStyle("-fx-text-fill: #bdc3c7; -fx-padding: 5; -fx-wrap-text: true;");
                updatesContainer.getChildren().add(updateLabel);
            }
            if (count == 0) {
                for (int i = 1; i <= 25; i++) {
                    Label sampleLabel = new Label(i + ". Sample Insurance Update - Demo policy information");
                    sampleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-padding: 5;");
                    updatesContainer.getChildren().add(sampleLabel);
                }
            }
            statusLabel.setText("Loaded " + count + " policy updates");
        } catch (SQLException e) {
            statusLabel.setText("Error loading updates: " + e.getMessage());
            for (int i = 1; i <= 25; i++) {
                Label errorLabel = new Label(i + ". Demo record - Insurance update placeholder");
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
                    statusLabel.setText("Annual target: " + String.format("%.0f", p * 100) + "%");
                });
                try { Thread.sleep(50); } catch (InterruptedException e) {}
            }
            javafx.application.Platform.runLater(() -> statusLabel.setText("Target achieved!"));
        });
        thread.start();
    }

    // ==================== PAGINATION ====================
    private VBox createPaginationPage(int pageIndex) {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));
        vbox.setPrefHeight(320);

        TableView<PolicyItem> table = new TableView<>();
        table.setPrefHeight(300);
        table.setPrefWidth(950);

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
                        ""
                ));
            }
            statusLabel.setText("Page " + (pageIndex + 1) + ": " + table.getItems().size() + " policies");
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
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
        String selected = policyVehicleCombo.getValue();
        String insuranceCompany = insuranceCompanyField.getText();
        String policyNum = policyNumberField.getText();
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        String coverage = coverageArea.getText();

        if (selected == null || insuranceCompany.isEmpty() || policyNum.isEmpty() || start == null || end == null) {
            statusLabel.setText("Fill all required fields.");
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
            statusLabel.setText("Policy added successfully!");
            clearPolicyForm();
            loadPolicies();
            loadPolicyDropdown();
            loadRealUpdates();
            pagination.setPageFactory(this::createPaginationPage);
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void loadPolicies() {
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
            statusLabel.setText("Loaded " + policiesTable.getItems().size() + " policies.");
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    // ==================== ADD CLAIM ====================
    @FXML
    public void addClaim() {
        String selected = claimPolicyCombo.getValue();
        String amountText = claimAmountField.getText();
        String description = claimDescriptionArea != null ? claimDescriptionArea.getText() : "";

        if (selected == null || amountText.isEmpty()) {
            statusLabel.setText("Select a policy and enter claim amount.");
            return;
        }

        int policyId = Integer.parseInt(selected.split(" - ")[0]);
        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            statusLabel.setText("Invalid amount. Please enter a number.");
            return;
        }

        String sql = "INSERT INTO claims (policy_id, claim_date, claim_amount, status, description) VALUES (?, CURRENT_DATE, ?, 'Pending', ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, policyId);
            pstmt.setDouble(2, amount);
            pstmt.setString(3, description);
            pstmt.executeUpdate();
            statusLabel.setText("Claim added successfully!");
            clearClaimForm();
            loadClaims();
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void loadClaims() {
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
            statusLabel.setText("Loaded " + claimsTable.getItems().size() + " claims.");
        } catch (SQLException e) {
            statusLabel.setText("Error loading claims: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== CLAIM ACTIONS ====================
    @FXML
    public void approveClaim() {
        ClaimItem selected = claimsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Please select a claim to approve.");
            return;
        }

        if (!selected.getStatus().equals("Pending") && !selected.getStatus().equals("Pending")) {
            statusLabel.setText("Only pending claims can be approved.");
            return;
        }

        String sql = "UPDATE claims SET status = 'Approved' WHERE claim_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, selected.getClaimId());
            pstmt.executeUpdate();
            statusLabel.setText("Claim #" + selected.getClaimId() + " approved.");
            loadClaims();
        } catch (SQLException e) {
            statusLabel.setText("Error approving claim: " + e.getMessage());
        }
    }

    @FXML
    public void rejectClaim() {
        ClaimItem selected = claimsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Please select a claim to reject.");
            return;
        }

        if (!selected.getStatus().equals("Pending")) {
            statusLabel.setText("Only pending claims can be rejected.");
            return;
        }

        String sql = "UPDATE claims SET status = 'Rejected' WHERE claim_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, selected.getClaimId());
            pstmt.executeUpdate();
            statusLabel.setText("Claim #" + selected.getClaimId() + " rejected.");
            loadClaims();
        } catch (SQLException e) {
            statusLabel.setText("Error rejecting claim: " + e.getMessage());
        }
    }

    // ==================== CUSTOMER QUERIES ====================
    @FXML
    public void loadQueries() {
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
                        rs.getString("response_text") != null ? rs.getString("response_text") : "No response"
                ));
            }
            statusLabel.setText("Loaded " + queriesTable.getItems().size() + " queries.");
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void sendResponse() {
        QueryItem selected = queriesTable.getSelectionModel().getSelectedItem();
        String response = responseArea.getText();
        if (selected == null || response.isEmpty()) {
            statusLabel.setText("Select a query and enter a response.");
            return;
        }
        String sql = "UPDATE customer_queries SET response_text = ? WHERE query_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, response);
            pstmt.setInt(2, selected.getQueryId());
            pstmt.executeUpdate();
            statusLabel.setText("Response sent.");
            responseArea.clear();
            loadQueries();
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    // ==================== CLEAR FORMS ====================
    @FXML
    public void clearPolicyForm() {
        policyVehicleCombo.setValue(null);
        insuranceCompanyField.clear();
        policyNumberField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        coverageArea.clear();
        statusLabel.setText("Policy form cleared.");
    }

    @FXML
    public void clearClaimForm() {
        claimPolicyCombo.setValue(null);
        claimAmountField.clear();
        if (claimDescriptionArea != null) claimDescriptionArea.clear();
        statusLabel.setText("Claim form cleared.");
    }

    // ==================== MENU HANDLERS ====================
    @FXML private void handleLogout() { navigateToLogin(); }
    @FXML private void handleExit() { ((Stage) statusLabel.getScene().getWindow()).close(); }
    @FXML private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Vehicle Identification System");
        alert.setContentText("Insurance Dashboard v1.0\n\nFeatures:\n- Vehicle dropdown for policies\n- Policy dropdown for claims\n- Approve/Reject claim buttons\n- ScrollPane with policy updates\n- Pagination\n- Progress indicators\n- DropShadow & FadeTransition");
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
    public static class PolicyItem {
        private final int policyId;
        private final int vehicleId;
        private final String insuranceCompany;
        private final String policyNumber;
        private final String startDate;
        private final String endDate;
        private final String vehicleReg;
        public PolicyItem(int id, int vid, String company, String polNum, String start, String end, String reg) {
            this.policyId = id; this.vehicleId = vid; this.insuranceCompany = company;
            this.policyNumber = polNum; this.startDate = start; this.endDate = end; this.vehicleReg = reg;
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
            this.claimId = id; this.policyId = pid; this.description = desc;
            this.claimDate = date; this.claimAmount = amt; this.status = stat;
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
            this.queryId = id; this.customerName = cust; this.vehicleReg = veh;
            this.queryDate = date; this.queryText = text; this.responseText = resp;
        }
        public int getQueryId() { return queryId; }
        public String getCustomerName() { return customerName; }
        public String getVehicleReg() { return vehicleReg; }
        public String getQueryDate() { return queryDate; }
        public String getQueryText() { return queryText; }
        public String getResponseText() { return responseText; }
    }
}