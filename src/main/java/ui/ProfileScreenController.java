package ui;

import db.DBConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.scene.control.Button;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ProfileScreenController {

    @FXML
    private Label nameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label interestsLabel;

    @FXML
    private Label roleLabel;

    @FXML
    private Button backButton;

    private Stage stage;
    private String userEmail;

    public void setUserEmail(String email, Stage stage) {
        this.stage = stage;
        this.userEmail = email;

        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT name, email, interests, role FROM users WHERE email = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, email);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                nameLabel.setText("Name: " + rs.getString("name"));
                emailLabel.setText("Email: " + rs.getString("email"));
                interestsLabel.setText("Interests: " + rs.getString("interests"));
                roleLabel.setText("Role: " + rs.getString("role"));
            } else {
                nameLabel.setText("Name: Unknown");
                emailLabel.setText("Email: Not Found");
                interestsLabel.setText("Interests: N/A");
                roleLabel.setText("Role: N/A");
            }

        } catch (Exception e) {
            nameLabel.setText("Error loading profile.");
            emailLabel.setText("");
            interestsLabel.setText("");
            roleLabel.setText("");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() {
        try {
            // Optionally close any resources or background tasks here
            if (stage != null) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("LoginScreen.fxml"));
                Parent root = loader.load();

                Scene scene = new Scene(root);
                scene.getStylesheets().add(getClass().getResource("LoginScreen.css").toExternalForm());

                stage.setScene(scene);
                stage.setTitle("Login");
                stage.show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void handleBackButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ChatScreen.fxml"));
            Parent root = loader.load();

            // Pass the logged-in user email back
            ChatScreenController chatController = loader.getController();
            chatController.setUserEmail(userEmail); // You need to implement this

            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Chat");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Navigation Error");
        alert.setHeaderText("Could not go back to Chat Screen");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
