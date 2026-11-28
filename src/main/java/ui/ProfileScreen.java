package ui;

import ui.ProfileScreenController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ProfileScreen {
    public void start(Stage stage, String userEmail) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/ProfileScreen.fxml"));
            Parent root = loader.load();

            ProfileScreenController controller = loader.getController();
            controller.setUserEmail(userEmail, stage);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/ui/ProfileScreen.css").toExternalForm());

            stage.setTitle("Tourista - Profile");
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
