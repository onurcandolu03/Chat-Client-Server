package chatserver;

import java.io.*;
import java.net.Socket;
import java.util.function.Consumer;


 // Represents a single connected client.
 // Reads messages from that client and sends messages back.
 
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final BufferedReader reader;
    private final PrintWriter writer;
    private final Consumer<ClientHandler> onDisconnect;
    private final Consumer<String> onMessage;

    private String username;

    public ClientHandler(Socket socket,
                         Consumer<String> onMessage,
                         Consumer<ClientHandler> onDisconnect) throws IOException {
        this.socket = socket;
        this.onMessage = onMessage;
        this.onDisconnect = onDisconnect;

        this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.writer = new PrintWriter(socket.getOutputStream(), true);
    }

    public String getUsername() {
        return username;
    }

    public void send(String msg) {
        writer.println(msg);
    }

    @Override
    public void run() {
        try {
            // First line must be JOIN|username
            String first = reader.readLine();
            if (first != null && first.startsWith("JOIN|")) {
                username = first.split("\\|", 2)[1].trim();
                onMessage.accept("JOIN|" + username);
            } else {
                send("ERR|Invalid join format");
                close();
                return;
            }

            // Listen for messages until client disconnects
            String line;
            while ((line = reader.readLine()) != null) {
                onMessage.accept(line);
            }

        } catch (IOException ignored) {
            // Connection may drop unexpectedly
        } finally {
            onDisconnect.accept(this);
            close();
        }
    }

    private void close() {
        try { socket.close(); } catch (IOException ignored) {}
    }
}
