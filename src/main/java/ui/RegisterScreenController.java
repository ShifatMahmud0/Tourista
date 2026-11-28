package ui;

import db.DBConnection;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.stage.Stage;


public class RegisterScreenController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextArea interestsArea;
    @FXML private Label statusLabel;

    @FXML
    private void handleRegisterAction() {
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO users (name, email, password, interests) VALUES (?, ?, ?, ?)");
            stmt.setString(1, nameField.getText());
            stmt.setString(2, emailField.getText());
            stmt.setString(3, passwordField.getText());
            stmt.setString(4, interestsArea.getText());
            stmt.executeUpdate();

            statusLabel.setText("✅ Registration successful!");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("❌ Registration failed.");
        }
    }
    public void handleLoginButton(ActionEvent event) {
        try {
            ui.LoginScreen loginScreen = new ui.LoginScreen();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            loginScreen.start(stage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
