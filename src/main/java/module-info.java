module db.vehicleidentificationsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens db.vehicleidentificationsystem to javafx.fxml;
    opens db.vehicleidentificationsystem.controllers to javafx.fxml;
    opens db.vehicleidentificationsystem.models to javafx.base;

    exports db.vehicleidentificationsystem;
    exports db.vehicleidentificationsystem.controllers;
    exports db.vehicleidentificationsystem.models;
    exports db.vehicleidentificationsystem.dao;
    exports db.vehicleidentificationsystem.database;
}