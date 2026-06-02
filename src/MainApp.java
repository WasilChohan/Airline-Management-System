import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load the FXML file for the login screen.
        Parent root = FXMLLoader.load(getClass().getResource("/views/LoginView.fxml"));

        Scene scene = new Scene(root, 520, 320);
        primaryStage.setTitle("Airline Management System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
