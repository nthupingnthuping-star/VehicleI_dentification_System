package db.vehicleidentificationsystem;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.paint.Color;

public class HelloController {

    @FXML
    private Label welcomeText;

    @FXML
    private Label messageLabel;

    @FXML
    private TextField nameField;

    @FXML
    private Button helloButton;

    @FXML
    protected void onHelloButtonClick() {
        String name = nameField.getText();
        if (name == null || name.isEmpty()) {
            welcomeText.setText("Welcome to JavaFX Application!");
            messageLabel.setText("Please enter your name above");
            messageLabel.setTextFill(Color.ORANGE);
        } else {
            welcomeText.setText("Welcome " + name + "!");
            messageLabel.setText("Vehicle Identification System Ready");
            messageLabel.setTextFill(Color.GREEN);
        }
    }

    @FXML
    protected void onClearClick() {
        nameField.clear();
        welcomeText.setText("Welcome to JavaFX Application!");
        messageLabel.setText("");
    }
}