package chatclient;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientChatController {

    @FXML private TextField messageField;
    @FXML private Button sendButton;
    @FXML private TextArea chatArea;
    @FXML private ListView<String> userList;

    private Socket socket;
    private PrintWriter writer;
    private BufferedReader reader;

    private String userName;

    public void connectToServer(String host, int port, String userName) {
        this.userName = userName;

        try {
            socket = new Socket(host, port);
            chatArea.appendText("Connected to server.\n");

            writer = new PrintWriter(socket.getOutputStream(), true);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            writer.println("JOIN|" + userName);

            Thread listener = new Thread(this::listen);
            listener.setDaemon(true);
            listener.start();

        } catch (IOException e) {
            chatArea.appendText("Connection failed: " + e.getMessage() + "\n");
        }
    }

    @FXML
    private void handleEnterKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ENTER)
            sendMessage();
    }

    private void listen() {
        try {
            String msg;

            while ((msg = reader.readLine()) != null) {

                String finalMsg = msg;

                Platform.runLater(() -> {

                    // duplicate username rejected
                    if (finalMsg.startsWith("ERR|USERNAME_TAKEN")) {
                        chatArea.appendText("Username already taken.\n");
                        safeClose();
                        Platform.exit();
                        return;
                    }

                    // user list update
                    if (finalMsg.startsWith("@users ")) {
                        updateUserList(finalMsg.substring(7));
                        return;
                    }

                    // private message
                    if (finalMsg.startsWith("PM|")) {
                        String[] parts = finalMsg.split("\\|", 4);
                        if (parts.length == 4) {
                            String sender = parts[1];
                            String target = parts[2];
                            String text = parts[3];

                            if (target.equals(userName)) {
                                chatArea.appendText("[PM from " + sender + "]: " + text + "\n");
                            }
                        }
                        return;
                    }

                    // public message
                    if (finalMsg.startsWith("MSG|")) {
                        String[] parts = finalMsg.split("\\|", 3);
                        if (parts.length == 3) {
                            chatArea.appendText(parts[1] + ": " + parts[2] + "\n");
                        }
                        return;
                    }

                    // fallback - server notices
                    chatArea.appendText(finalMsg + "\n");

                });
            }

        } catch (IOException ignored) {
            Platform.runLater(() ->
                    chatArea.appendText("Disconnected from server.\n")
            );
        }
    }


    private void updateUserList(String list) {
        userList.getItems().clear();

        if (list.trim().isEmpty()) return;

        String[] arr = list.split(",");
        for (String u : arr) {
            if (!u.trim().isEmpty())
                userList.getItems().add(u.trim());
        }
    }

    @FXML
    private void sendMessage() {
        if (writer == null) return;

        String msg = messageField.getText().trim();
        if (msg.isEmpty()) return;

        String target = userList.getSelectionModel().getSelectedItem();

        if (target != null && !target.equals(userName)) {
            writer.println("PM|" + userName + "|" + target + "|" + msg);
            chatArea.appendText("[PM to " + target + "]: " + msg + "\n");
        } else {
            writer.println("MSG|" + userName + "|" + msg);
        }

        messageField.clear();
    }

    public void disconnect() {
        try {
            if (writer != null)
                writer.println("LEFT|" + userName);
        } catch (Exception ignored) {}

        safeClose();
    }

    private void safeClose() {
        try { if (reader != null) reader.close(); } catch (Exception ignored) {}
        try { if (writer != null) writer.close(); } catch (Exception ignored) {}
        try { if (socket != null) socket.close(); } catch (Exception ignored) {}
    }
}
