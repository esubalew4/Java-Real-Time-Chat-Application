package server;

import java.io.IOException;
import java.net.Socket;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Tracks active sockets and display-name ownership. */
public class ClientRegistry {
    private final Map<Socket, ClientHandler> clients = new ConcurrentHashMap<>();
    private final Map<String, Socket> usernames = new ConcurrentHashMap<>();

    public boolean register(String displayName, Socket socket, ClientHandler handler) {
        String key = displayName.toLowerCase(Locale.ROOT);
        if (usernames.putIfAbsent(key, socket) != null) {
            return false;
        }
        clients.put(socket, handler);
        return true;
    }

    public boolean unregister(String displayName, Socket socket) {
        clients.remove(socket);
        return usernames.remove(displayName.toLowerCase(Locale.ROOT), socket);
    }

    public void sendToAll(String message) {
        for (ClientHandler client : clients.values()) {
            client.send(message);
        }
    }

    public void closeAll() {
        for (Socket socket : clients.keySet()) {
            try {
                socket.close();
            } catch (IOException ignored) {
                // Socket may already be closed.
            }
        }
    }
}
