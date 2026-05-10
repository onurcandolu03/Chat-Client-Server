package chatserver;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;

public class ServerController {

    @FXML private TextField portField;
    @FXML private Button startButton;
    @FXML private TextArea logArea;

    private ServerSocket serverSocket;
    private boolean serverRunning = false;

    // username -> writer
    private final HashMap<String, PrintWriter> clients = new HashMap<>();

    @FXML
    private void initialize() {
        log("Interface loaded. Ready to start the server.");
    }

    @FXML
    private void startServer() {
        if (serverRunning) {
            log("Server is already running.");
            return;
        }

        try {
            int port = Integer.parseInt(portField.getText().trim());
            serverSocket = new ServerSocket(port);
            serverRunning = true;

            log("Server started on port: " + port);

            Thread listener = new Thread(this::waitForClients);
            listener.setDaemon(true);
            listener.start();

        } catch (Exception e) {
            log("Failed to start server: " + e.getMessage());
        }
    }

    private void waitForClients() {
        try {
            while (serverRunning) {
                Socket socket = serverSocket.accept();
                log("Client connected: " + socket.getInetAddress());
                new Thread(() -> handleClient(socket)).start();
            }
        } catch (IOException e) {
            log("Error while listening for clients: " + e.getMessage());
        }
    }

    private void handleClient(Socket socket) {
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);

            // First message must be JOIN
            String first = reader.readLine();
            if (first == null || !first.startsWith("JOIN|")) {
                writer.println("ERR|INVALID");
                socket.close();
                return;
            }

            String username = first.substring(5).trim();

            // Duplicate username check
            if (clients.containsKey(username)) {
                writer.println("ERR|USERNAME_TAKEN");
                socket.close();
                log("Rejected duplicate username: " + username);
                return;
            }

            // Register user
            clients.put(username, writer);

            log(username + " joined.");
            broadcast("SERVER|" + username + " joined the chat.");
            broadcastUserList();

            // Handle all messages
            String msg;
            while ((msg = reader.readLine()) != null) {

                // LEFT protocol
                if (msg.startsWith("LEFT|")) {
                    String leftUser = msg.substring(5).trim();

                    // Ignore fake LEFT messages
                    if (!clients.containsKey(leftUser))
                        continue;

                    clients.remove(leftUser);
                    broadcast("SERVER|" + leftUser + " left the chat.");
                    broadcastUserList();
                    break;
                }

                // PM|sender|receiver|text
                if (msg.startsWith("PM|")) {
                    String[] parts = msg.split("\\|", 4);
                    if (parts.length == 4) {
                        String sender = parts[1];
                        String target = parts[2];
                        String text = parts[3];

                        PrintWriter targetWriter = clients.get(target);
                        if (targetWriter != null) {
                            targetWriter.println("PM|" + sender + "|" + target + "|" + text);
                        }

                        // Log
                        log("PM from " + sender + " to " + target + ": " + text);
                    }
                    continue;
                }

                // MSG|sender|text
                if (msg.startsWith("MSG|")) {
                    broadcast(msg);
                    log("PUBLIC: " + msg);
                    continue;
                }
            }

        } catch (IOException ignored) {
        } finally {
            try { socket.close(); } catch (Exception ignored) {}
        }
    }

    private void broadcast(String msg) {
        for (PrintWriter w : clients.values()) {
            w.println(msg);
        }
    }

    private void broadcastUserList() {
        StringBuilder sb = new StringBuilder("@users ");
        for (String user : clients.keySet()) sb.append(user).append(",");
        broadcast(sb.toString());
    }

    private void log(String msg) {
        logArea.appendText(msg + "\n");
    }
}
