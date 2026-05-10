package chatclient;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;


//Handles login validation and launching the chat window.
 
public class ClientLoginController {

    @FXML private TextField hostField;
    @FXML private TextField portField;
    @FXML private TextField nameField;
    @FXML private Button okButton;
    @FXML private Button cancelButton;

    @FXML
    private void handleOK() {

        String host = hostField.getText().trim();
        String portText = portField.getText().trim();
        String userName = nameField.getText().trim();

        // **Validation**
        if (host.isEmpty()) {
            showError("Host cannot be empty.");
            return;
        }

        if (portText.isEmpty()) {
            showError("Port cannot be empty.");
            return;
        }

        int port;
        try {
            port = Integer.parseInt(portText);
            if (port < 1 || port > 65535) {
                showError("Port must be between 1 and 65535.");
                return;
            }
        } catch (NumberFormatException e) {
            showError("Port must be a number.");
            return;
        }

        if (userName.isEmpty()) {
            showError("User name cannot be empty.");
            return;
        }

        try {
            // Load chat interface
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/client_chat.fxml")
            );
            Parent root = loader.load();

            // Get controller & connect
            ClientChatController chatController = loader.getController();
            chatController.connectToServer(host, port, userName);

           // Open chat window
            Stage stage = new Stage();
            stage.setTitle("Chat Window");
            stage.setScene(new Scene(root));

            // Ensure disconnect() is called when chat window closes
            stage.setOnCloseRequest(event -> chatController.disconnect());

            stage.show();


            // Close login window
            Stage currentStage = (Stage) okButton.getScene().getWindow();
            currentStage.close();

        } catch (Exception e) {
            showError("Failed to open chat window:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Input Error");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
