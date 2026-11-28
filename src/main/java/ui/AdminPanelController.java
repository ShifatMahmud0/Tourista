package ui;

import db.DBConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import model.User;
import model.TravelPost;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminPanelController {

    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, Integer> userIdCol;
    @FXML private TableColumn<User, String> nameCol;
    @FXML private TableColumn<User, String> emailCol;
    @FXML private TableColumn<User, String> roleCol;
    @FXML private Button deleteUserButton;

    @FXML private TableView<TravelPost> postTable;
    @FXML private TableColumn<TravelPost, Integer> postIdCol;
    @FXML private TableColumn<TravelPost, String> captionCol;
    @FXML private TableColumn<TravelPost, String> timestampCol;
    @FXML private Button deletePostButton;

    private ObservableList<User> users = FXCollections.observableArrayList();
    private ObservableList<TravelPost> posts = FXCollections.observableArrayList();
    private User adminUser;

    @FXML
    public void initialize() {
        setupUserTable();
        setupPostTable();
        loadUsers();
        loadPosts();
    }

    private void setupUserTable() {
        userIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));

        userTable.setItems(users);
    }

    private void setupPostTable() {
        postIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        captionCol.setCellValueFactory(new PropertyValueFactory<>("caption"));
        timestampCol.setCellValueFactory(new PropertyValueFactory<>("timestamp"));

        postTable.setItems(posts);
    }

    private void loadUsers() {
        users.clear();
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("SELECT id, name, email, role FROM users");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                users.add(new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("role")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadPosts() {
        posts.clear();
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT p.id, p.caption, p.timestamp, u.name FROM travel_posts p " +
                            "JOIN users u ON p.user_id = u.id");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                posts.add(new TravelPost(
                        rs.getInt("id"),
                        rs.getString("caption"),
                        rs.getString("timestamp")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDeleteUser() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("DELETE FROM users WHERE id = ?");
            stmt.setInt(1, selected.getId());
            stmt.executeUpdate();
            loadUsers();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDeletePost() {
        TravelPost selected = postTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("DELETE FROM travel_posts WHERE id = ?");
            stmt.setInt(1, selected.getId());
            stmt.executeUpdate();
            loadPosts();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setAdminUser(User adminUser) {
        if (!adminUser.getRole().equalsIgnoreCase("admin")) {
            throw new SecurityException("Access denied");
        }
        this.adminUser = adminUser;
        loadUsers();
        loadPosts();
    }


    public void handleRefresh(ActionEvent actionEvent) {
    }

    public void handleDemote(ActionEvent actionEvent) {
    }

    public void handlePromote(ActionEvent actionEvent) {
    }

    public void handleBackAction(ActionEvent actionEvent) {
    }
}
