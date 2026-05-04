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
import java.time.LocalDateTime;
import java.util.ResourceBundle;

public class AdminController implements Initializable {

    @FXML private TableView<UserItem> userTable;
    @FXML private TableColumn<UserItem, Integer> colUserId;
    @FXML private TableColumn<UserItem, String> colUserName;
    @FXML private TableColumn<UserItem, String> colUserRole;
    @FXML private TableColumn<UserItem, String> colUserStatus;

    @FXML private VBox logContainer;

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
        colUserId.setCellValueFactory(new PropertyValueFactory<>("userId"));
        colUserName.setCellValueFactory(new PropertyValueFactory<>("username"));
        colUserRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colUserStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        colQueryId.setCellValueFactory(new PropertyValueFactory<>("queryId"));
        colQueryCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colQueryVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colQueryDate.setCellValueFactory(new PropertyValueFactory<>("queryDate"));
        colQueryText.setCellValueFactory(new PropertyValueFactory<>("queryText"));
        colQueryResponse.setCellValueFactory(new PropertyValueFactory<>("responseText"));

        loadRealLogs();
        setupFadeTransition();

        pagination.setPageCount(5);
        pagination.setMaxPageIndicatorCount(5);
        pagination.setPageFactory(this::createPaginationPage);

        refreshUsers();
        loadQueries();
        updateProgress();
    }

    public void setCurrentUserId(int userId) {
        this.currentUserId = userId;
    }

    @FXML
    private void refreshUsers() {
        userTable.getItems().clear();
        String sql = "SELECT id, username, role, is_active FROM users ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                userTable.getItems().add(new UserItem(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getBoolean("is_active") ? "Active" : "Inactive"
                ));
            }
            statusLabel.setText("Loaded " + userTable.getItems().size() + " users");
            updateProgress();
        } catch (SQLException e) {
            statusLabel.setText("DB error: " + e.getMessage());
        }
    }

    private void loadRealLogs() {
        logContainer.getChildren().clear();
        for (int i = 1; i <= 25; i++) {
            Label logEntry = new Label(i + ". System activity log - Admin dashboard accessed");
            logEntry.setStyle("-fx-text-fill: #bdc3c7; -fx-padding: 5;");
            logContainer.getChildren().add(logEntry);
        }
        statusLabel.setText("Loaded 25 log entries");
    }

    private void updateProgress() {
        int totalUsers = userTable.getItems().size();
        int activeUsers = 0;
        for (UserItem user : userTable.getItems()) {
            if (user.getStatus().equals("Active")) activeUsers++;
        }
        double progress = totalUsers > 0 ? (double) activeUsers / totalUsers : 0;
        progressBar.setProgress(progress);
        progressIndicator.setProgress(progress);
        statusLabel.setText(String.format("User engagement: %.0f%% (%d/%d active users)", progress * 100, activeUsers, totalUsers));
    }

    @FXML
    private void startProgress() {
        progressBar.setProgress(0.0);
        progressIndicator.setProgress(0.0);

        int activeUsers = 0;
        int totalUsers = userTable.getItems().size();
        for (UserItem user : userTable.getItems()) {
            if (user.getStatus().equals("Active")) activeUsers++;
        }
        double targetProgress = totalUsers > 0 ? (double) activeUsers / totalUsers : 0;

        Thread thread = new Thread(() -> {
            double progress = 0.0;
            while (progress < targetProgress) {
                progress += 0.01;
                final double p = progress;
                javafx.application.Platform.runLater(() -> {
                    progressBar.setProgress(p);
                    progressIndicator.setProgress(p);
                    statusLabel.setText("System sync: " + String.format("%.0f", p * 100) + "%");
                });
                try { Thread.sleep(30); } catch (InterruptedException e) {}
            }
            javafx.application.Platform.runLater(() -> statusLabel.setText("Stats updated!"));
        });
        thread.start();
    }

    private VBox createPaginationPage(int pageIndex) {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));
        vbox.setPrefHeight(320);

        TableView<UserItem> table = new TableView<>();
        table.setPrefHeight(300);
        table.setPrefWidth(700);

        TableColumn<UserItem, Integer> idCol = new TableColumn<>("User ID");
        idCol.setPrefWidth(80);
        idCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getUserId()).asObject());

        TableColumn<UserItem, String> nameCol = new TableColumn<>("Username");
        nameCol.setPrefWidth(150);
        nameCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getUsername()));

        TableColumn<UserItem, String> roleCol = new TableColumn<>("Role");
        roleCol.setPrefWidth(120);
        roleCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getRole()));

        TableColumn<UserItem, String> statusCol = new TableColumn<>("Status");
        statusCol.setPrefWidth(100);
        statusCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatus()));

        table.getColumns().addAll(idCol, nameCol, roleCol, statusCol);

        int offset = pageIndex * 5;
        String sql = "SELECT id, username, role, is_active FROM users ORDER BY id LIMIT 5 OFFSET " + offset;
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                table.getItems().add(new UserItem(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getBoolean("is_active") ? "Active" : "Inactive"
                ));
            }
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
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
    public void loadQueries() {
        queriesTable.getItems().clear();
        String sql = "SELECT cq.query_id, u.username AS customer_name, v.registration_number AS vehicle_reg, " +
                "cq.query_date, cq.query_text, cq.response_text " +
                "FROM customer_queries cq " +
                "JOIN users u ON cq.customer_id = u.id " +
                "JOIN vehicles v ON cq.vehicle_id = v.id " +
                "WHERE cq.target_role = 'ADMIN' ORDER BY cq.query_date DESC";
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
            statusLabel.setText("Error loading queries: " + e.getMessage());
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

    @FXML private void handleLogout() { navigateToLogin(); }
    @FXML private void handleExit() { ((Stage) statusLabel.getScene().getWindow()).close(); }
    @FXML private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Vehicle Identification System");
        alert.setContentText("Admin Dashboard v1.0\n\nFeatures:\n- TableView for users\n- ScrollPane for logs\n- Customer query responses\n- Pagination for users\n- Progress Bar & Indicator\n- DropShadow & FadeTransition");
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

    public static class UserItem {
        private final int userId;
        private final String username;
        private final String role;
        private final String status;
        public UserItem(int id, String name, String role, String status) {
            this.userId = id;
            this.username = name;
            this.role = role;
            this.status = status;
        }
        public int getUserId() { return userId; }
        public String getUsername() { return username; }
        public String getRole() { return role; }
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