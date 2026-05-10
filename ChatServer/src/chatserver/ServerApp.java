package chatserver;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

 // Main entry point of the server-side JavaFX application.
 // Loads the FXML layout and displays the server window.
 
public class ServerApp extends Application {

    @Override
    public void start(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/server_main.fxml")
            );

            Scene scene = new Scene(loader.load(), 430, 420);

            stage.setTitle("Chat Server Panel");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();

        } catch (Exception ex) {
            System.out.println("Failed to initialize interface: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
