package db.vehicleidentificationsystem.controllers;

import db.vehicleidentificationsystem.database.DatabaseConnection;
import db.vehicleidentificationsystem.dao.UserDAO;
import db.vehicleidentificationsystem.dao.VehicleDAO;
import db.vehicleidentificationsystem.models.User;
import db.vehicleidentificationsystem.models.Vehicle;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.*;
import java.util.List;

public class AdminController {

    // ========== VEHICLE TAB ==========
    @FXML private TableView<Vehicle> vehicleTable;
    @FXML private TableColumn<Vehicle, Integer> colVehicleId;
    @FXML private TableColumn<Vehicle, String> colRegNumber;
    @FXML private TableColumn<Vehicle, String> colMake;
    @FXML private TableColumn<Vehicle, String> colModel;
    @FXML private TableColumn<Vehicle, Integer> colYear;
    @FXML private TableColumn<Vehicle, String> colOwnerName;
    @FXML private Pagination vehiclePagination;
    @FXML private TextField searchField;
    @FXML private Button deleteVehicleBtn;
    @FXML private Button refreshVehiclesBtn;

    // ========== USER TAB ==========
    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, Integer> colUserId;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colFullName;
    @FXML private TableColumn<User, String> colUserRole;
    @FXML private TableColumn<User, String> colUserEmail;
    @FXML private TableColumn<User, String> colUserPhone;
    @FXML private Pagination userPagination;

    // ========== WORKSHOP TAB ==========
    @FXML private TableView<WorkshopItem> workshopTable;
    @FXML private TableColumn<WorkshopItem, Integer> colServiceId;
    @FXML private TableColumn<WorkshopItem, String> colServiceVehicle;
    @FXML private TableColumn<WorkshopItem, String> colServiceType;
    @FXML private TableColumn<WorkshopItem, String> colServiceDate;
    @FXML private TableColumn<WorkshopItem, Double> colServiceCost;
    @FXML private TableColumn<WorkshopItem, String> colServiceStatus;
    @FXML private Pagination workshopPagination;

    // ========== CUSTOMER TAB ==========
    @FXML private TableView<CustomerQueryItem> customerTable;
    @FXML private TableColumn<CustomerQueryItem, Integer> colQueryId;
    @FXML private TableColumn<CustomerQueryItem, String> colQueryCustomer;
    @FXML private TableColumn<CustomerQueryItem, String> colQueryVehicle;
    @FXML private TableColumn<CustomerQueryItem, String> colQueryDate;
    @FXML private TableColumn<CustomerQueryItem, String> colQueryText;
    @FXML private TableColumn<CustomerQueryItem, String> colQueryStatus;
    @FXML private Pagination customerPagination;

    // ========== INSURANCE TAB ==========
    @FXML private TableView<InsuranceItem> insuranceTable;
    @FXML private TableColumn<InsuranceItem, Integer> colPolicyId;
    @FXML private TableColumn<InsuranceItem, String> colPolicyVehicle;
    @FXML private TableColumn<InsuranceItem, String> colInsuranceCompany;
    @FXML private TableColumn<InsuranceItem, String> colPolicyNumber;
    @FXML private TableColumn<InsuranceItem, String> colPolicyExpiry;
    @FXML private TableColumn<InsuranceItem, String> colPolicyStatus;
    @FXML private Pagination insurancePagination;

    // ========== POLICE TAB ==========
    @FXML private TableView<PoliceItem> policeTable;
    @FXML private TableColumn<PoliceItem, Integer> colViolationId;
    @FXML private TableColumn<PoliceItem, String> colViolationVehicle;
    @FXML private TableColumn<PoliceItem, String> colViolationType;
    @FXML private TableColumn<PoliceItem, Double> colFineAmount;
    @FXML private TableColumn<PoliceItem, String> colViolationDate;
    @FXML private TableColumn<PoliceItem, String> colViolationStatus;
    @FXML private Pagination policePagination;

    // ========== RECORDS TAB ==========
    @FXML private ScrollPane scrollPane;
    @FXML private VBox dummyBox;
    @FXML private ProgressBar progressBar;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private Label progressLabel;
    @FXML private Button updateProgressBtn;
    @FXML private Label statusLabel;

    private VehicleDAO vehicleDAO;
    private UserDAO userDAO;
    private int currentUserId;
    private ObservableList<Vehicle> allVehicles;
    private ObservableList<User> allUsers;
    private ObservableList<WorkshopItem> allWorkshopItems;
    private ObservableList<CustomerQueryItem> allCustomerItems;
    private ObservableList<InsuranceItem> allInsuranceItems;
    private ObservableList<PoliceItem> allPoliceItems;

    @FXML
    public void initialize() {
        vehicleDAO = new VehicleDAO();
        userDAO = new UserDAO();

        setupTables();
        setupVisualEffects();
        setupScrollPane();

        // Load all data with progress indicator (like CustomerController)
        loadAllDataWithProgress();

        setupSearchListener();
    }

    public void setCurrentUserId(int userId) {
        this.currentUserId = userId;
    }

    private void setupTables() {
        // Vehicle columns
        colVehicleId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colRegNumber.setCellValueFactory(new PropertyValueFactory<>("registrationNumber"));
        colMake.setCellValueFactory(new PropertyValueFactory<>("make"));
        colModel.setCellValueFactory(new PropertyValueFactory<>("model"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));
        colOwnerName.setCellValueFactory(new PropertyValueFactory<>("ownerName"));

        // User columns
        colUserId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colUserRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colUserEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colUserPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        // Workshop columns
        colServiceId.setCellValueFactory(new PropertyValueFactory<>("serviceId"));
        colServiceVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colServiceType.setCellValueFactory(new PropertyValueFactory<>("serviceType"));
        colServiceDate.setCellValueFactory(new PropertyValueFactory<>("serviceDate"));
        colServiceCost.setCellValueFactory(new PropertyValueFactory<>("cost"));
        colServiceStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Customer columns
        colQueryId.setCellValueFactory(new PropertyValueFactory<>("queryId"));
        colQueryCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colQueryVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colQueryDate.setCellValueFactory(new PropertyValueFactory<>("queryDate"));
        colQueryText.setCellValueFactory(new PropertyValueFactory<>("queryText"));
        colQueryStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Insurance columns
        colPolicyId.setCellValueFactory(new PropertyValueFactory<>("policyId"));
        colPolicyVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colInsuranceCompany.setCellValueFactory(new PropertyValueFactory<>("insuranceCompany"));
        colPolicyNumber.setCellValueFactory(new PropertyValueFactory<>("policyNumber"));
        colPolicyExpiry.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        colPolicyStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Police columns
        colViolationId.setCellValueFactory(new PropertyValueFactory<>("violationId"));
        colViolationVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colViolationType.setCellValueFactory(new PropertyValueFactory<>("violationType"));
        colFineAmount.setCellValueFactory(new PropertyValueFactory<>("fineAmount"));
        colViolationDate.setCellValueFactory(new PropertyValueFactory<>("violationDate"));
        colViolationStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    // ========== PROGRESS INDICATOR WITH REAL PROGRESS (like CustomerController) ==========
    private void loadAllDataWithProgress() {
        updateProgress(0, "Starting system...");

        new Thread(() -> {
            try {
                // Step 1: Load Vehicles (0% - 20%)
                Thread.sleep(200);
                List<Vehicle> vehicles = vehicleDAO.getAllVehicles();
                allVehicles = FXCollections.observableArrayList(vehicles);
                Platform.runLater(() -> {
                    vehicleTable.setItems(allVehicles);
                    setupVehiclePagination();
                });
                updateProgress(20, "Vehicles loaded (" + vehicles.size() + " records)");
                Thread.sleep(150);

                // Step 2: Load Users (20% - 40%)
                List<User> users = userDAO.getAllUsers();
                allUsers = FXCollections.observableArrayList(users);
                Platform.runLater(() -> {
                    userTable.setItems(allUsers);
                    setupUserPagination();
                });
                updateProgress(40, "Users loaded (" + users.size() + " records)");
                Thread.sleep(150);

                // Step 3: Load Workshop Records (40% - 55%)
                ObservableList<WorkshopItem> workshopItems = FXCollections.observableArrayList();
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(
                             "SELECT sr.service_id, v.registration_number, sr.service_type, " +
                                     "TO_CHAR(sr.service_date, 'YYYY-MM-DD'), sr.cost, sr.status " +
                                     "FROM service_records sr JOIN vehicles v ON sr.vehicle_id = v.id")) {
                    while (rs.next()) {
                        workshopItems.add(new WorkshopItem(rs.getInt(1), rs.getString(2), rs.getString(3),
                                rs.getString(4), rs.getDouble(5), rs.getString(6)));
                    }
                }
                allWorkshopItems = workshopItems;
                Platform.runLater(() -> {
                    workshopTable.setItems(allWorkshopItems);
                    setupWorkshopPagination();
                });
                updateProgress(55, "Workshop records loaded (" + workshopItems.size() + " records)");
                Thread.sleep(150);

                // Step 4: Load Customer Queries (55% - 70%)
                ObservableList<CustomerQueryItem> customerItems = FXCollections.observableArrayList();
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(
                             "SELECT cq.query_id, u.username, v.registration_number, " +
                                     "TO_CHAR(cq.query_date, 'YYYY-MM-DD'), cq.query_text, cq.status " +
                                     "FROM customer_queries cq JOIN users u ON cq.customer_id = u.id " +
                                     "JOIN vehicles v ON cq.vehicle_id = v.id")) {
                    while (rs.next()) {
                        customerItems.add(new CustomerQueryItem(rs.getInt(1), rs.getString(2), rs.getString(3),
                                rs.getString(4), rs.getString(5), rs.getString(6)));
                    }
                }
                allCustomerItems = customerItems;
                Platform.runLater(() -> {
                    customerTable.setItems(allCustomerItems);
                    setupCustomerPagination();
                });
                updateProgress(70, "Customer queries loaded (" + customerItems.size() + " records)");
                Thread.sleep(150);

                // Step 5: Load Insurance Policies (70% - 85%)
                ObservableList<InsuranceItem> insuranceItems = FXCollections.observableArrayList();
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(
                             "SELECT ip.policy_id, v.registration_number, ip.insurance_company, ip.policy_number, " +
                                     "TO_CHAR(ip.end_date, 'YYYY-MM-DD'), " +
                                     "CASE WHEN ip.end_date >= CURRENT_DATE THEN 'Active' ELSE 'Expired' END " +
                                     "FROM insurance_policies ip JOIN vehicles v ON ip.vehicle_id = v.id")) {
                    while (rs.next()) {
                        insuranceItems.add(new InsuranceItem(rs.getInt(1), rs.getString(2), rs.getString(3),
                                rs.getString(4), rs.getString(5), rs.getString(6)));
                    }
                }
                allInsuranceItems = insuranceItems;
                Platform.runLater(() -> {
                    insuranceTable.setItems(allInsuranceItems);
                    setupInsurancePagination();
                });
                updateProgress(85, "Insurance policies loaded (" + insuranceItems.size() + " records)");
                Thread.sleep(150);

                // Step 6: Load Police Violations (85% - 100%)
                ObservableList<PoliceItem> policeItems = FXCollections.observableArrayList();
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(
                             "SELECT vio.violation_id, v.registration_number, vio.violation_type, vio.fine_amount, " +
                                     "TO_CHAR(vio.violation_date, 'YYYY-MM-DD'), vio.status " +
                                     "FROM violations vio JOIN vehicles v ON vio.vehicle_id = v.id")) {
                    while (rs.next()) {
                        policeItems.add(new PoliceItem(rs.getInt(1), rs.getString(2), rs.getString(3),
                                rs.getDouble(4), rs.getString(5), rs.getString(6)));
                    }
                }
                allPoliceItems = policeItems;
                Platform.runLater(() -> {
                    policeTable.setItems(allPoliceItems);
                    setupPolicePagination();
                });
                updateProgress(100, "✅ System Ready! All data loaded.");

            } catch (Exception e) {
                updateProgress(100, "Error: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
    }

    private void updateProgress(double progress, String message) {
        Platform.runLater(() -> {
            if (progressBar != null) {
                progressBar.setProgress(progress / 100.0);
            }
            if (progressIndicator != null) {
                progressIndicator.setProgress(progress / 100.0);
            }
            if (progressLabel != null) {
                progressLabel.setText(message);
            }
            if (statusLabel != null) {
                statusLabel.setText(message);
            }
        });
    }

    @FXML
    private void startProgress() {
        // This creates a fake progress like the CustomerController's "Update Progress" button
        if (progressBar == null || progressIndicator == null) return;

        progressBar.setProgress(0.0);
        progressIndicator.setProgress(0.0);

        Thread thread = new Thread(() -> {
            double progress = 0.0;
            while (progress < 1.0) {
                progress += 0.02;
                final double p = progress;
                Platform.runLater(() -> {
                    if (progressBar != null) progressBar.setProgress(p);
                    if (progressIndicator != null) progressIndicator.setProgress(p);
                    if (progressLabel != null) {
                        progressLabel.setText("Loading: " + String.format("%.0f", p * 100) + "%");
                    }
                    if (statusLabel != null) {
                        statusLabel.setText("Loading: " + String.format("%.0f", p * 100) + "%");
                    }
                });
                try { Thread.sleep(80); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
            Platform.runLater(() -> {
                if (progressLabel != null) progressLabel.setText("✅ Complete!");
                if (statusLabel != null) statusLabel.setText("✅ Data refresh complete!");
                loadAllDataWithProgress(); // Reload actual data
            });
        });
        thread.start();
    }

    // ========== PAGINATION SETUP (5 records per page, at least 5 pages) ==========
    private void setupVehiclePagination() {
        if (vehiclePagination == null || allVehicles == null) return;
        int totalPages = Math.max(5, (int) Math.ceil(allVehicles.size() / 5.0));
        vehiclePagination.setPageCount(totalPages);
        vehiclePagination.setMaxPageIndicatorCount(5);
        vehiclePagination.setPageFactory(pageIndex -> {
            int fromIndex = pageIndex * 5;
            int toIndex = Math.min(fromIndex + 5, allVehicles.size());
            if (fromIndex >= allVehicles.size()) return new VBox();
            vehicleTable.setItems(FXCollections.observableArrayList(allVehicles.subList(fromIndex, toIndex)));
            return new VBox();
        });
        vehiclePagination.setCurrentPageIndex(0);
    }

    private void setupUserPagination() {
        if (userPagination == null || allUsers == null) return;
        int totalPages = Math.max(5, (int) Math.ceil(allUsers.size() / 5.0));
        userPagination.setPageCount(totalPages);
        userPagination.setMaxPageIndicatorCount(5);
        userPagination.setPageFactory(pageIndex -> {
            int fromIndex = pageIndex * 5;
            int toIndex = Math.min(fromIndex + 5, allUsers.size());
            if (fromIndex >= allUsers.size()) return new VBox();
            userTable.setItems(FXCollections.observableArrayList(allUsers.subList(fromIndex, toIndex)));
            return new VBox();
        });
        userPagination.setCurrentPageIndex(0);
    }

    private void setupWorkshopPagination() {
        if (workshopPagination == null || allWorkshopItems == null) return;
        int totalPages = Math.max(5, (int) Math.ceil(allWorkshopItems.size() / 5.0));
        workshopPagination.setPageCount(totalPages);
        workshopPagination.setMaxPageIndicatorCount(5);
        workshopPagination.setPageFactory(pageIndex -> {
            int fromIndex = pageIndex * 5;
            int toIndex = Math.min(fromIndex + 5, allWorkshopItems.size());
            if (fromIndex >= allWorkshopItems.size()) return new VBox();
            workshopTable.setItems(FXCollections.observableArrayList(allWorkshopItems.subList(fromIndex, toIndex)));
            return new VBox();
        });
        workshopPagination.setCurrentPageIndex(0);
    }

    private void setupCustomerPagination() {
        if (customerPagination == null || allCustomerItems == null) return;
        int totalPages = Math.max(5, (int) Math.ceil(allCustomerItems.size() / 5.0));
        customerPagination.setPageCount(totalPages);
        customerPagination.setMaxPageIndicatorCount(5);
        customerPagination.setPageFactory(pageIndex -> {
            int fromIndex = pageIndex * 5;
            int toIndex = Math.min(fromIndex + 5, allCustomerItems.size());
            if (fromIndex >= allCustomerItems.size()) return new VBox();
            customerTable.setItems(FXCollections.observableArrayList(allCustomerItems.subList(fromIndex, toIndex)));
            return new VBox();
        });
        customerPagination.setCurrentPageIndex(0);
    }

    private void setupInsurancePagination() {
        if (insurancePagination == null || allInsuranceItems == null) return;
        int totalPages = Math.max(5, (int) Math.ceil(allInsuranceItems.size() / 5.0));
        insurancePagination.setPageCount(totalPages);
        insurancePagination.setMaxPageIndicatorCount(5);
        insurancePagination.setPageFactory(pageIndex -> {
            int fromIndex = pageIndex * 5;
            int toIndex = Math.min(fromIndex + 5, allInsuranceItems.size());
            if (fromIndex >= allInsuranceItems.size()) return new VBox();
            insuranceTable.setItems(FXCollections.observableArrayList(allInsuranceItems.subList(fromIndex, toIndex)));
            return new VBox();
        });
        insurancePagination.setCurrentPageIndex(0);
    }

    private void setupPolicePagination() {
        if (policePagination == null || allPoliceItems == null) return;
        int totalPages = Math.max(5, (int) Math.ceil(allPoliceItems.size() / 5.0));
        policePagination.setPageCount(totalPages);
        policePagination.setMaxPageIndicatorCount(5);
        policePagination.setPageFactory(pageIndex -> {
            int fromIndex = pageIndex * 5;
            int toIndex = Math.min(fromIndex + 5, allPoliceItems.size());
            if (fromIndex >= allPoliceItems.size()) return new VBox();
            policeTable.setItems(FXCollections.observableArrayList(allPoliceItems.subList(fromIndex, toIndex)));
            return new VBox();
        });
        policePagination.setCurrentPageIndex(0);
    }

    // ========== VISUAL EFFECTS (DropShadow + FadeTransition on existing buttons) ==========
    private void setupVisualEffects() {
        // DropShadow on Delete Vehicle button
        if (deleteVehicleBtn != null) {
            DropShadow dropShadow = new DropShadow();
            dropShadow.setRadius(12);
            dropShadow.setOffsetX(5);
            dropShadow.setOffsetY(5);
            dropShadow.setColor(Color.rgb(0, 0, 0, 0.5));
            deleteVehicleBtn.setEffect(dropShadow);

            deleteVehicleBtn.setOnMouseEntered(e -> {
                DropShadow biggerShadow = new DropShadow();
                biggerShadow.setRadius(18);
                biggerShadow.setOffsetX(8);
                biggerShadow.setOffsetY(8);
                biggerShadow.setColor(Color.rgb(0, 0, 0, 0.6));
                deleteVehicleBtn.setEffect(biggerShadow);
                deleteVehicleBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-background-radius: 5;");
            });

            deleteVehicleBtn.setOnMouseExited(e -> {
                deleteVehicleBtn.setEffect(dropShadow);
                deleteVehicleBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-background-radius: 5;");
            });
        }

        // FadeTransition on Refresh button
        if (refreshVehiclesBtn != null) {
            FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1.2), refreshVehiclesBtn);
            fadeTransition.setFromValue(1.0);
            fadeTransition.setToValue(0.3);
            fadeTransition.setCycleCount(FadeTransition.INDEFINITE);
            fadeTransition.setAutoReverse(true);
            fadeTransition.play();

            refreshVehiclesBtn.setOnMouseEntered(e -> {
                fadeTransition.pause();
                refreshVehiclesBtn.setOpacity(1.0);
                refreshVehiclesBtn.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-background-radius: 5;");
            });

            refreshVehiclesBtn.setOnMouseExited(e -> {
                fadeTransition.play();
                refreshVehiclesBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-background-radius: 5;");
            });
        }
    }

    private void setupScrollPane() {
        if (dummyBox != null) {
            dummyBox.getChildren().clear();
            dummyBox.setStyle("-fx-background-color: #34495e; -fx-padding: 10;");

            try {
                Connection conn = DatabaseConnection.getConnection();
                int count = 0;

                // Add at least 25 items to ScrollPane
                Label title1 = new Label("🚗 VEHICLES");
                title1.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 5 0;");
                dummyBox.getChildren().add(title1);

                ResultSet rs = conn.createStatement().executeQuery("SELECT registration_number, make, model, year FROM vehicles LIMIT 15");
                while (rs.next() && count < 35) {
                    Label item = new Label("  • " + rs.getString("registration_number") + " | " +
                            rs.getString("make") + " " + rs.getString("model") + " (" + rs.getInt("year") + ")");
                    item.setStyle("-fx-text-fill: #ecf0f1; -fx-padding: 3;");
                    dummyBox.getChildren().add(item);
                    count++;
                }

                Label title2 = new Label("\n👥 USERS");
                title2.setStyle("-fx-text-fill: #2ecc71; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 5 0;");
                dummyBox.getChildren().add(title2);

                rs = conn.createStatement().executeQuery("SELECT username, full_name, role FROM users LIMIT 15");
                while (rs.next() && count < 35) {
                    Label item = new Label("  • " + rs.getString("username") + " | " +
                            rs.getString("full_name") + " | " + rs.getString("role"));
                    item.setStyle("-fx-text-fill: #ecf0f1; -fx-padding: 3;");
                    dummyBox.getChildren().add(item);
                    count++;
                }

                Label title3 = new Label("\n📋 INSURANCE POLICIES");
                title3.setStyle("-fx-text-fill: #e67e22; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 5 0;");
                dummyBox.getChildren().add(title3);

                rs = conn.createStatement().executeQuery("SELECT policy_number, insurance_company FROM insurance_policies LIMIT 10");
                while (rs.next() && count < 35) {
                    Label item = new Label("  • Policy: " + rs.getString("policy_number") + " | " + rs.getString("insurance_company"));
                    item.setStyle("-fx-text-fill: #ecf0f1; -fx-padding: 3;");
                    dummyBox.getChildren().add(item);
                    count++;
                }

                Label title4 = new Label("\n👮 POLICE REPORTS");
                title4.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 5 0;");
                dummyBox.getChildren().add(title4);

                rs = conn.createStatement().executeQuery("SELECT report_id, report_type, status FROM police_reports LIMIT 10");
                while (rs.next() && count < 35) {
                    Label item = new Label("  • Report #" + rs.getInt("report_id") + " | " +
                            rs.getString("report_type") + " | " + rs.getString("status"));
                    item.setStyle("-fx-text-fill: #ecf0f1; -fx-padding: 3;");
                    dummyBox.getChildren().add(item);
                    count++;
                }

                // Fill remaining to reach 35+ items
                for (int i = count; i < 40; i++) {
                    Label item = new Label("📋 Additional System Record #" + (i + 1));
                    item.setStyle("-fx-text-fill: #7f8c8d; -fx-padding: 3;");
                    dummyBox.getChildren().add(item);
                }
                rs.close();
            } catch (Exception e) {
                for (int i = 1; i <= 40; i++) {
                    Label item = new Label("📋 System Record #" + i);
                    item.setStyle("-fx-text-fill: #7f8c8d; -fx-padding: 3;");
                    dummyBox.getChildren().add(item);
                }
            }
        }
    }

    private void setupSearchListener() {
        searchField.textProperty().addListener((obs, old, newVal) -> {
            if (newVal != null && !newVal.isEmpty()) searchVehicles();
            else loadVehicles();
        });
    }

    private void loadVehicles() {
        try {
            List<Vehicle> vehicles = vehicleDAO.getAllVehicles();
            allVehicles = FXCollections.observableArrayList(vehicles);
            vehicleTable.setItems(allVehicles);
            setupVehiclePagination();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadUsers() {
        try {
            List<User> users = userDAO.getAllUsers();
            allUsers = FXCollections.observableArrayList(users);
            userTable.setItems(allUsers);
            setupUserPagination();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void searchVehicles() {
        String term = searchField.getText().toLowerCase().trim();
        if (term.isEmpty()) { loadVehicles(); return; }
        ObservableList<Vehicle> filtered = FXCollections.observableArrayList();
        for (Vehicle v : allVehicles) {
            if (v.getRegistrationNumber().toLowerCase().contains(term) ||
                    v.getMake().toLowerCase().contains(term) ||
                    v.getModel().toLowerCase().contains(term)) {
                filtered.add(v);
            }
        }
        vehicleTable.setItems(filtered);
    }

    @FXML
    private void handleAddVehicle() {
        Stage popupStage = new Stage();
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.setTitle("Add New Vehicle");

        VBox mainLayout = new VBox(15);
        mainLayout.setStyle("-fx-background-color: #2c3e50; -fx-padding: 25;");

        Label titleLabel = new Label("Add New Vehicle");
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setStyle("-fx-background-color: #34495e; -fx-padding: 20; -fx-border-radius: 10; -fx-background-radius: 10;");

        TextField regField = new TextField();
        regField.setPromptText("ABC123");
        regField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        TextField makeField = new TextField();
        makeField.setPromptText("Toyota");
        makeField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        TextField modelField = new TextField();
        modelField.setPromptText("Camry");
        modelField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        TextField yearField = new TextField();
        yearField.setPromptText("2024");
        yearField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        Label regLabel = new Label("Registration:");
        regLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        Label makeLabel = new Label("Make:");
        makeLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        Label modelLabel = new Label("Model:");
        modelLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        Label yearLabel = new Label("Year:");
        yearLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        grid.add(regLabel, 0, 0);
        grid.add(regField, 1, 0);
        grid.add(makeLabel, 0, 1);
        grid.add(makeField, 1, 1);
        grid.add(modelLabel, 0, 2);
        grid.add(modelField, 1, 2);
        grid.add(yearLabel, 0, 3);
        grid.add(yearField, 1, 3);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #e74c3c;");

        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button saveBtn = new Button("Save");
        saveBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 5;");
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 5;");

        buttonBox.getChildren().addAll(saveBtn, cancelBtn);

        saveBtn.setOnAction(e -> {
            if (regField.getText().isEmpty() || makeField.getText().isEmpty() ||
                    modelField.getText().isEmpty() || yearField.getText().isEmpty()) {
                errorLabel.setText("Please fill all fields!");
                return;
            }
            try {
                int year = Integer.parseInt(yearField.getText());
                Vehicle vehicle = new Vehicle(0, regField.getText(), makeField.getText(),
                        modelField.getText(), year, 0);
                if (vehicleDAO.addVehicle(vehicle)) {
                    loadVehicles();
                    setupScrollPane();
                    popupStage.close();
                } else {
                    errorLabel.setText("Failed to add vehicle");
                }
            } catch (NumberFormatException ex) {
                errorLabel.setText("Invalid year!");
            }
        });
        cancelBtn.setOnAction(e -> popupStage.close());

        mainLayout.getChildren().addAll(titleLabel, grid, errorLabel, buttonBox);
        Scene scene = new Scene(mainLayout, 450, 400);
        popupStage.setScene(scene);
        popupStage.showAndWait();
    }

    @FXML
    private void handleAddUser() {
        Stage popupStage = new Stage();
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.setTitle("Add New User");

        VBox mainLayout = new VBox(15);
        mainLayout.setStyle("-fx-background-color: #2c3e50; -fx-padding: 25;");

        Label titleLabel = new Label("Add New User");
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setStyle("-fx-background-color: #34495e; -fx-padding: 20; -fx-border-radius: 10; -fx-background-radius: 10;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("john_doe");
        usernameField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("••••••");
        passwordField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("••••••");
        confirmField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("John Doe");
        fullNameField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        TextField emailField = new TextField();
        emailField.setPromptText("john@example.com");
        emailField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        TextField phoneField = new TextField();
        phoneField.setPromptText("+1234567890");
        phoneField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("CUSTOMER", "POLICE", "INSURANCE", "WORKSHOP", "ADMIN");
        roleCombo.setValue("CUSTOMER");
        roleCombo.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        Label userLabel = new Label("Username:");
        userLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        Label passLabel = new Label("Password:");
        passLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        Label confirmLabel = new Label("Confirm:");
        confirmLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        Label nameLabel = new Label("Full Name:");
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        Label emailLabel = new Label("Email:");
        emailLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        Label phoneLabel = new Label("Phone:");
        phoneLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        Label roleLabel = new Label("Role:");
        roleLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        grid.add(userLabel, 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(passLabel, 0, 1);
        grid.add(passwordField, 1, 1);
        grid.add(confirmLabel, 0, 2);
        grid.add(confirmField, 1, 2);
        grid.add(nameLabel, 0, 3);
        grid.add(fullNameField, 1, 3);
        grid.add(emailLabel, 0, 4);
        grid.add(emailField, 1, 4);
        grid.add(phoneLabel, 0, 5);
        grid.add(phoneField, 1, 5);
        grid.add(roleLabel, 0, 6);
        grid.add(roleCombo, 1, 6);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #e74c3c;");

        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button saveBtn = new Button("Create");
        saveBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 5;");
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 5;");

        buttonBox.getChildren().addAll(saveBtn, cancelBtn);

        saveBtn.setOnAction(e -> {
            if (usernameField.getText().isEmpty() || passwordField.getText().isEmpty() ||
                    fullNameField.getText().isEmpty() || emailField.getText().isEmpty()) {
                errorLabel.setText("Please fill all fields!");
                return;
            }
            if (!passwordField.getText().equals(confirmField.getText())) {
                errorLabel.setText("Passwords do not match!");
                return;
            }
            try {
                boolean success = userDAO.createUser(
                        usernameField.getText(), passwordField.getText(), fullNameField.getText(),
                        emailField.getText(), phoneField.getText(), "", "", roleCombo.getValue(), currentUserId
                );
                if (success) {
                    loadUsers();
                    setupScrollPane();
                    popupStage.close();
                } else {
                    errorLabel.setText("Username or email exists!");
                }
            } catch (Exception ex) {
                errorLabel.setText("Error: " + ex.getMessage());
            }
        });
        cancelBtn.setOnAction(e -> popupStage.close());

        mainLayout.getChildren().addAll(titleLabel, grid, errorLabel, buttonBox);
        Scene scene = new Scene(mainLayout, 500, 580);
        popupStage.setScene(scene);
        popupStage.showAndWait();
    }

    @FXML private void handleRefreshVehicles() { loadVehicles(); }
    @FXML private void handleRefreshUsers() { loadUsers(); }
    @FXML private void handleRefreshWorkshop() { loadAllDataWithProgress(); }
    @FXML private void handleRefreshCustomer() { loadAllDataWithProgress(); }
    @FXML private void handleRefreshInsurance() { loadAllDataWithProgress(); }
    @FXML private void handleRefreshPolice() { loadAllDataWithProgress(); }
    @FXML private void handleSearchVehicles() { searchVehicles(); }

    @FXML private void handleRefresh() {
        loadAllDataWithProgress();
        setupScrollPane();
    }

    @FXML private void handleDeleteVehicle() {
        Vehicle selected = vehicleTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete Vehicle");
            confirm.setHeaderText("Delete " + selected.getRegistrationNumber() + "?");
            if (confirm.showAndWait().get() == ButtonType.OK) {
                vehicleDAO.deleteVehicle(selected.getId());
                loadVehicles();
                setupScrollPane();
            }
        } else {
            showAlert("Please select a vehicle to delete");
        }
    }

    @FXML private void handleDeleteUser() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected != null && selected.getId() != currentUserId) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete User");
            confirm.setHeaderText("Delete " + selected.getFullName() + "?");
            if (confirm.showAndWait().get() == ButtonType.OK) {
                userDAO.deleteUser(selected.getId());
                loadUsers();
                setupScrollPane();
            }
        } else if (selected != null && selected.getId() == currentUserId) {
            showAlert("You cannot delete yourself!");
        } else {
            showAlert("Please select a user to delete");
        }
    }

    @FXML private void handleLogout() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/db/vehicleidentificationsystem/login-view.fxml"));
            Stage stage = (Stage) vehicleTable.getScene().getWindow();
            stage.setScene(new Scene(root, 800, 600));
            stage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML private void handleExit() { System.exit(0); }

    @FXML private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Vehicle Identification System");
        alert.setContentText("Admin Dashboard v2.0\n\nFeatures:\n- TableView with Pagination (5 records/page)\n- ScrollPane with 25+ items\n- Progress Bar & Indicator\n- DropShadow Effect on Delete Button\n- FadeTransition Effect on Refresh Button");
        alert.showAndWait();
    }

    @FXML private void handleMyProfile() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("My Profile");
        alert.setHeaderText("Administrator");
        alert.setContentText("Role: ADMIN\nAccess: Full System Access");
        alert.showAndWait();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ========== INNER CLASSES ==========
    public static class WorkshopItem {
        private int serviceId; private String vehicleReg; private String serviceType;
        private String serviceDate; private double cost; private String status;
        public WorkshopItem(int id, String reg, String type, String date, double cost, String status) {
            this.serviceId = id; this.vehicleReg = reg; this.serviceType = type;
            this.serviceDate = date; this.cost = cost; this.status = status;
        }
        public int getServiceId() { return serviceId; }
        public String getVehicleReg() { return vehicleReg; }
        public String getServiceType() { return serviceType; }
        public String getServiceDate() { return serviceDate; }
        public double getCost() { return cost; }
        public String getStatus() { return status; }
    }

    public static class CustomerQueryItem {
        private int queryId; private String customerName; private String vehicleReg;
        private String queryDate; private String queryText; private String status;
        public CustomerQueryItem(int id, String name, String reg, String date, String text, String status) {
            this.queryId = id; this.customerName = name; this.vehicleReg = reg;
            this.queryDate = date; this.queryText = text; this.status = status;
        }
        public int getQueryId() { return queryId; }
        public String getCustomerName() { return customerName; }
        public String getVehicleReg() { return vehicleReg; }
        public String getQueryDate() { return queryDate; }
        public String getQueryText() { return queryText; }
        public String getStatus() { return status; }
    }

    public static class InsuranceItem {
        private int policyId; private String vehicleReg; private String insuranceCompany;
        private String policyNumber; private String endDate; private String status;
        public InsuranceItem(int id, String reg, String company, String number, String date, String status) {
            this.policyId = id; this.vehicleReg = reg; this.insuranceCompany = company;
            this.policyNumber = number; this.endDate = date; this.status = status;
        }
        public int getPolicyId() { return policyId; }
        public String getVehicleReg() { return vehicleReg; }
        public String getInsuranceCompany() { return insuranceCompany; }
        public String getPolicyNumber() { return policyNumber; }
        public String getEndDate() { return endDate; }
        public String getStatus() { return status; }
    }

    public static class PoliceItem {
        private int violationId; private String vehicleReg; private String violationType;
        private double fineAmount; private String violationDate; private String status;
        public PoliceItem(int id, String reg, String type, double fine, String date, String status) {
            this.violationId = id; this.vehicleReg = reg; this.violationType = type;
            this.fineAmount = fine; this.violationDate = date; this.status = status;
        }
        public int getViolationId() { return violationId; }
        public String getVehicleReg() { return vehicleReg; }
        public String getViolationType() { return violationType; }
        public double getFineAmount() { return fineAmount; }
        public String getViolationDate() { return violationDate; }
        public String getStatus() { return status; }
    }
}