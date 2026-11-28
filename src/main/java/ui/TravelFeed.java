package ui; // Adjust package as per your project structure

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class TravelFeed extends Application { // Changed class name from MainApplication to TravelFeed
    @Override
    public void start(Stage stage) throws IOException {
        // Ensure the FXML file name here matches your FXML file (TravelFeed.fxml)
        FXMLLoader fxmlLoader = new FXMLLoader(TravelFeed.class.getResource("TravelFeed.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 700); // Set initial width and height

        // --- ADD THIS LINE TO LOAD THE CSS ---
        // Make sure "pinterest-style.css" is in the same resource directory as your FXML
        scene.getStylesheets().add(getClass().getResource("TravelFeed.css").toExternalForm());

        stage.setTitle("Travel Feed App");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(); // This launches the JavaFX application
    }
}