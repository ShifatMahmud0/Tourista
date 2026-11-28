import javafx.application.Application;
import javafx.stage.Stage;
import model.User;
import ui.LoginScreen;
import ui.ProfileScreen;
import ui.RegisterScreen;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        new LoginScreen().start(stage);
//        new RegisterScreen().start(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
