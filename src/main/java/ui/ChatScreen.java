package ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.User;

public class ChatScreen extends Application {
    private static User currentUser;

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("ChatScreen.fxml"));
        Parent root = loader.load();

        ChatScreenController controller = loader.getController();
        controller.setCurrentUser(currentUser);

        primaryStage.setTitle("Chat Application");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }
}
