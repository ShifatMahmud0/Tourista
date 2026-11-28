package ui;

import db.DBConnection;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.User;

import java.sql.*;
import java.util.Timer;
import java.util.TimerTask;

public class ChatScreenController {
    @FXML private Label userLabel;
    @FXML private ListView<String> userListView;
    @FXML private VBox chatBox;
    @FXML private TextField messageField;
    @FXML private Button sendButton;
    @FXML private Button groupChatButton;
    @FXML private Button profileButton;
    @FXML private Button newsFeedButton;


    private User currentUser;
    private String selectedUserEmail = null;
    private int selectedUserId = -1;
    private Timer pollingTimer;
    private int lastMessageId = 0;
    private boolean isGroupChat = false;


    @FXML
    private void openProfile() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ProfileScreen.fxml"));
            Parent root = loader.load();

            ProfileScreenController controller = loader.getController();
            Stage stage = (Stage) profileButton.getScene().getWindow();
            controller.setUserEmail(currentUser.getEmail(), stage);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("ProfileScreen.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("User Profile");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private Button adminPanelButton;

    @FXML
    private void openAdminPanel() {
        if (!"admin".equalsIgnoreCase(currentUser.getRole())) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Access Denied");
            alert.setHeaderText(null);
            alert.setContentText("You do not have permission to access the Admin Panel.");
            alert.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/AdminPanel.fxml"));
            Parent root = loader.load();

            AdminPanelController controller = loader.getController();
            controller.setAdminUser(currentUser);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Admin Panel");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace(); // Shows the real issue
        }

    }



    public void setUserEmail(String email) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE email = ?");
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                User user = new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("role")
                );
                setCurrentUser(user); // Reuse your existing method to restore chat state
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    @FXML
    private void openNewsFeed() {
        if (currentUser == null) {
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Access Denied");
                alert.setHeaderText(null);
                alert.setContentText("Please log in to access the News Feed.");
                alert.showAndWait();
            });
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("TravelFeed.fxml"));
            Parent root = loader.load();

            TravelFeedController travelFeedController = loader.getController();
            travelFeedController.setConnectedUser(currentUser); // Pass the current user

            Stage stage = (Stage) newsFeedButton.getScene().getWindow(); // Get current stage
            Scene scene = new Scene(root);

            // Load the blue theme CSS for TravelFeed
            scene.getStylesheets().add(getClass().getResource("TravelFeed.css").toExternalForm());

            stage.setScene(scene);
            stage.setTitle("Travel Feed");

            // Handle window close request to shut down socket resources
            stage.setOnHidden(e -> travelFeedController.shutdown());

            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            // Optional: Show an error alert
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error Loading News Feed");
                alert.setHeaderText(null);
                alert.setContentText("Could not load the News Feed. Please try again. " + e.getMessage());
                alert.showAndWait();
            });
        }
    }


    public void setCurrentUser(User user) {
        this.currentUser = user;
        userLabel.setText(user.getName());
        loadUsers();
        setupListeners();
    }

    private void loadUsers() {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT name, email FROM users WHERE id != ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, currentUser.getId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String name = rs.getString("name");
                String email = rs.getString("email");
                userListView.getItems().add(name + " (" + email + ")");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupListeners() {
        userListView.setOnMouseClicked(event -> {
            System.out.println("User clicked: " + selectedUserEmail);

            String selected = userListView.getSelectionModel().getSelectedItem();
            if (selected != null && selected.contains("(")) {
                selectedUserEmail = selected.split("\\(")[1].replace(")", "").trim();
                fetchSelectedUserId();
                chatBox.getChildren().clear();
                lastMessageId = 0;

                loadMessages();
                restartPolling();
            }
        });

        groupChatButton.setOnAction(e -> {
            isGroupChat = true;
            selectedUserId = -1; // Reset 1-to-1 selection
            selectedUserEmail = null;
            chatBox.getChildren().clear();
            loadGroupMessages();
            restartGroupPolling();
        });


        sendButton.setOnAction(e -> sendMessage());
    }

    private void fetchSelectedUserId() {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("SELECT id FROM users WHERE email = ?");
            stmt.setString(1, selectedUserEmail);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                selectedUserId = rs.getInt("id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadMessages() {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT id, sender_id, message FROM private_messages WHERE " +
                            "((sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?)) " +
                            "AND id > ? ORDER BY timestamp ASC"
            );
            stmt.setInt(1, currentUser.getId());
            stmt.setInt(2, selectedUserId);
            stmt.setInt(3, selectedUserId);
            stmt.setInt(4, currentUser.getId());
            stmt.setInt(5, lastMessageId); // Only load newer messages

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int msgId = rs.getInt("id");
                int senderId = rs.getInt("sender_id");
                String message = rs.getString("message");

                addMessageToChatBox(message, senderId == currentUser.getId());

                if (msgId > lastMessageId) {
                    lastMessageId = msgId;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    private void sendMessage() {
        String msg = messageField.getText().trim();
        if (msg.isEmpty()) return;

        try (Connection conn = DBConnection.getConnection()) {
            if (isGroupChat) {
                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO group_messages (sender_id, message, timestamp) VALUES (?, ?, NOW())"
                );
                stmt.setInt(1, currentUser.getId());
                stmt.setString(2, msg);
                stmt.executeUpdate();
                addGroupMessageToChatBox(currentUser.getName(), msg);
            } else if (selectedUserId != -1) {
                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO private_messages (sender_id, receiver_id, message, timestamp) VALUES (?, ?, ?, NOW())"
                );
                stmt.setInt(1, currentUser.getId());
                stmt.setInt(2, selectedUserId);
                stmt.setString(3, msg);
                stmt.executeUpdate();
                addMessageToChatBox(msg, true);
            }
            messageField.clear();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void addMessageToChatBox(String msg, boolean sentByUser) {
        Label label = new Label(msg);
        label.setWrapText(true);
        label.setPadding(new Insets(8));
        label.setStyle("-fx-background-color: " + (sentByUser ? "#d1ffd6" : "#ffffff") + ";" +
                "-fx-background-radius: 10;" +
                "-fx-font-size: 14;");

        HBox hbox = new HBox(label);
        hbox.setPadding(new Insets(5));
        hbox.setAlignment(sentByUser ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        Platform.runLater(() -> chatBox.getChildren().add(hbox));
    }

    private void loadGroupMessages() {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT m.message, m.sender_id, u.name FROM group_messages m " +
                            "JOIN users u ON m.sender_id = u.id ORDER BY m.timestamp ASC"
            );
            ResultSet rs = stmt.executeQuery();

            chatBox.getChildren().clear();
            while (rs.next()) {
                String senderName = rs.getString("name");
                String message = rs.getString("message");
                addGroupMessageToChatBox(senderName, message);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addGroupMessageToChatBox(String senderName, String msg) {
        Label label = new Label(senderName + ": " + msg);
        label.setWrapText(true);
        label.setPadding(new Insets(8));
        label.setStyle("-fx-background-color: " +
                (senderName.equals(currentUser.getName()) ? "#d1ffd6" : "#e8e8e8") + ";" +
                "-fx-background-radius: 10;" +
                "-fx-font-size: 14;");


        HBox hbox = new HBox(label);
        hbox.setPadding(new Insets(5));
        hbox.setAlignment(senderName.equals(currentUser.getName()) ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        Platform.runLater(() -> chatBox.getChildren().add(hbox));
    }


    private void restartPolling() {
        if (pollingTimer != null) {
            pollingTimer.cancel();
        }

        pollingTimer = new Timer(true);
        pollingTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> loadMessages());
            }
        }, 0, 3000);
    }

    private void restartGroupPolling() {
        if (pollingTimer != null) {
            pollingTimer.cancel();
        }

        pollingTimer = new Timer(true);
        pollingTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> loadGroupMessages());
            }
        }, 0, 3000);
    }



}
