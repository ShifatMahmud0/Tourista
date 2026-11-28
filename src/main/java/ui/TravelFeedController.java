package ui;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import model.User;
import model.TravelPost;
import com.google.gson.Gson;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TravelFeedController {
    @FXML private TilePane postsTilePane;
    @FXML private TextField captionTextField;

    private User currentUser;
    private File selectedImageFile;

    private Socket socket;
    private DataInputStream dataIn;
    private DataOutputStream dataOut;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private Gson gson = new Gson();

    public void setConnectedUser(User user) {
        this.currentUser = user;
        connectToServer();
    }

    private void connectToServer() {
        try {
            socket = new Socket("localhost", 8081);
            dataIn = new DataInputStream(socket.getInputStream());
            dataOut = new DataOutputStream(socket.getOutputStream());

            System.out.println("DEBUG: Connected. Requesting all posts.");
            dataOut.writeUTF("REQUEST_ALL_POSTS");
            dataOut.flush();

            executor.submit(this::listenForPosts);
        } catch (IOException e) {
            showError("Could not connect to server: " + e.getMessage());
        }
    }

    private void listenForPosts() {
        try {
            while (true) {
                String serverMessage = dataIn.readUTF();
                System.out.println("📩 Received JSON: " + serverMessage);

                TravelPost receivedPost = gson.fromJson(serverMessage, TravelPost.class);
                addPostToFeed(receivedPost);
            }
        } catch (IOException e) {
            System.err.println("❌ Listen error: " + e.getMessage());
            closeSocketResources();
        }
    }

    @FXML
    private void handleChooseImage() {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        selectedImageFile = fc.showOpenDialog(postsTilePane.getScene().getWindow());
    }

    @FXML
    private void handleAddPost() {
        String caption = captionTextField.getText().trim();
        if (currentUser == null || (caption.isEmpty() && selectedImageFile == null)) return;

        try {
            byte[] imgBytes = null;
            String tempName = selectedImageFile != null ? selectedImageFile.getName() : "";

            if (selectedImageFile != null) {
                imgBytes = Files.readAllBytes(selectedImageFile.toPath());
            }

            TravelPost newPost = new TravelPost(currentUser.getId(), caption, tempName);
            dataOut.writeUTF("POST_UPLOAD:" + gson.toJson(newPost));
            dataOut.flush();

            if (imgBytes != null) {
                dataOut.writeInt(imgBytes.length);
                dataOut.write(imgBytes);
            } else {
                dataOut.writeInt(0);
            }
            dataOut.flush();

            captionTextField.clear();
            selectedImageFile = null;

        } catch (IOException e) {
            showError("Send failed: " + e.getMessage());
        }
    }

    private void addPostToFeed(TravelPost p) {
        VBox box = new VBox(10); // spacing between elements
        box.setPrefWidth(300);   // fits 3 columns in a 1000px window (with hgap)
        box.getStyleClass().add("post-card");

        Label userLabel = new Label(p.getUserName());
        userLabel.getStyleClass().add("user-label");

        ImageView imageView = new ImageView();
        imageView.setFitWidth(280);
        imageView.setFitHeight(180);
        imageView.setPreserveRatio(true);
        imageView.getStyleClass().add("image-view");

        if (!p.getImageUrl().isEmpty()) {
            Image img = loadImageFromServer(p.getImageUrl());
            imageView.setImage(img);
        } else {
            imageView.setImage(new Image(getClass().getResourceAsStream("/images/default.png")));
        }

        Label captionLabel = new Label(p.getCaption());
        captionLabel.setWrapText(true);
        captionLabel.getStyleClass().add("caption-label");

        box.getChildren().addAll(userLabel, imageView, captionLabel);

        Platform.runLater(() -> postsTilePane.getChildren().add(0, box));
    }


    private Image loadImageFromServer(String imageName) {
        try (Socket imageSocket = new Socket("localhost", 8081);
             DataOutputStream imageOut = new DataOutputStream(imageSocket.getOutputStream());
             DataInputStream imageIn = new DataInputStream(imageSocket.getInputStream())) {

            imageOut.writeUTF("REQUEST_IMAGE:" + imageName);
            imageOut.flush();

            int size = imageIn.readInt();
            System.out.println("Image size returned: " + size);

            if (size > 0) {
                byte[] imageBytes = new byte[size];
                imageIn.readFully(imageBytes);
                return new Image(new ByteArrayInputStream(imageBytes));
            } else {
                System.err.println("Bad image data or not found");
            }
        } catch (IOException e) {
            System.err.println("Error loading image: " + e.getMessage());
        }
        return new Image(getClass().getResourceAsStream("/images/default.png"));
    }


    private void showError(String msg) {
        Platform.runLater(() -> new Alert(Alert.AlertType.ERROR, msg).showAndWait());
    }

    private void closeSocketResources() {
        executor.shutdownNow();
        try {
            if (dataIn != null) dataIn.close();
            if (dataOut != null) dataOut.close();
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
    }

    public void shutdown() {
        closeSocketResources();
    }
}
