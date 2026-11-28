package ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LoginScreen extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("LoginScreen.fxml")); // ✅ FIXED
            Parent root = loader.load();

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("LoginScreen.css").toExternalForm());

            primaryStage.setTitle("Tourista - Login");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("❌ Failed to load LoginScreen.fxml");
        }

        System.out.println(getClass().getResource("LoginScreen.fxml")); // Should NOT print null
    }

    public static void main(String[] args) {
        launch(args);
    }
}
