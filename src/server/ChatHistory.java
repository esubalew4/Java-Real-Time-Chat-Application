package server;

import java.util.ArrayDeque;
import java.util.Map;

/**
 * Maintains a bounded in-memory history and coordinates history replay with
 * live broadcasts so a joining client cannot miss a message.
 */
public class ChatHistory {
    private static final int MAX_MESSAGES = 100;

    private final Object lock = new Object();
    private final ArrayDeque<String> messages = new ArrayDeque<>();

    /**
     * Replay old messages, register the joining client, and publish the join
     * notice atomically relative to all other broadcasts.
     */
    public boolean join(String displayName, java.net.Socket socket,
                        ClientHandler handler,
                        Map<String, java.net.Socket> usernames,
                        Map<java.net.Socket, ClientHandler> clients) {
        synchronized (lock) {
            String key = displayName.toLowerCase();
            if (usernames.putIfAbsent(key, socket) != null) {
                return false;
            }

            handler.send("[SYSTEM] Showing latest " + messages.size()
                    + " message(s) from chat history.");
            for (String message : messages) {
                handler.send(message);
            }

            clients.put(socket, handler);
            broadcastLocked("[" + ChatTime.now() + "] [SYSTEM] "
                    + displayName + " joined the chat.", clients);
            return true;
        }
    }

    /** Removes a disconnected client and publishes its leave notice atomically. */
    public void leave(String displayName, java.net.Socket socket,
                      Map<String, java.net.Socket> usernames,
                      Map<java.net.Socket, ClientHandler> clients) {
        synchronized (lock) {
            clients.remove(socket);
            usernames.remove(displayName.toLowerCase(), socket);
            broadcastLocked("[" + ChatTime.now() + "] [SYSTEM] "
                    + displayName + " left the chat.", clients);
        }
    }

    /** Records and broadcasts one line while preserving a consistent order. */
    public void broadcast(String message, Map<java.net.Socket, ClientHandler> clients) {
        synchronized (lock) {
            broadcastLocked(message, clients);
        }
    }

    private void broadcastLocked(String message,
                                 Map<java.net.Socket, ClientHandler> clients) {
        if (messages.size() == MAX_MESSAGES) {
            messages.removeFirst();
        }
        messages.addLast(message);

        for (ClientHandler client : clients.values()) {
            client.send(message);
        }
    }
}
