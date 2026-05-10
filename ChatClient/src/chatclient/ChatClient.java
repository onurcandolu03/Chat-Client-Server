package chatclient;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;


 // Main entry point for the Chat Client application.
 // Loads the login window (client_login.fxml).
 
public class ChatClient extends Application {

    @Override
    public void start(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/client_login.fxml")
            );

            Scene scene = new Scene(loader.load());
            stage.setTitle("Chat Client Login");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();

        } catch (Exception e) {
            System.out.println("Failed to load interface: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
