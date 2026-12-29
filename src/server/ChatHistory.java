package server;

import common.Protocol;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Maintains a bounded in-memory history and coordinates history replay with
 * live broadcasts so a joining client cannot miss a message.
 */
public class ChatHistory {
    private static final int MAX_MESSAGES = 100;
    private static final List<String> USER_COLORS = List.of(
            "B03A2E", "CA6F1E", "7D3C98", "218C5B", "2874A6",
            "117A65", "A9326D", "8E5B3A", "717D2A", "566573");

    private final Object lock = new Object();
    private final ArrayDeque<String> messages = new ArrayDeque<>();
    private final Map<String, UserColor> assignedColors = new HashMap<>();

    private record UserColor(String displayName, String hexColor) { }

    /**
     * Replay old messages, register the joining client, and publish the join
     * notice atomically relative to all other broadcasts.
     */
    public boolean join(String displayName, java.net.Socket socket,
                        ClientHandler handler,
                        Map<String, java.net.Socket> usernames,
                        Map<java.net.Socket, ClientHandler> clients) {
        synchronized (lock) {
            String key = displayName.toLowerCase(Locale.ROOT);
            if (usernames.putIfAbsent(key, socket) != null) {
                return false;
            }

            UserColor userColor = new UserColor(displayName, allocateColor());
            assignedColors.put(key, userColor);

            for (UserColor assignment : assignedColors.values()) {
                handler.send(Protocol.colorAssignmentMessage(
                        assignment.displayName(), assignment.hexColor()));
            }

            handler.send("[SYSTEM] Showing latest " + messages.size()
                    + " message(s) from chat history.");
            for (String message : messages) {
                handler.send(message);
            }

            String assignmentMessage = Protocol.colorAssignmentMessage(
                    userColor.displayName(), userColor.hexColor());
            for (ClientHandler client : clients.values()) {
                client.send(assignmentMessage);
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
            String key = displayName.toLowerCase(Locale.ROOT);
            UserColor releasedColor = null;
            if (usernames.remove(key, socket)) {
                releasedColor = assignedColors.remove(key);
            }
            broadcastLocked("[" + ChatTime.now() + "] [SYSTEM] "
                    + displayName + " left the chat.", clients);
            if (releasedColor != null) {
                String releaseMessage =
                        Protocol.colorReleaseMessage(releasedColor.displayName());
                for (ClientHandler client : clients.values()) {
                    client.send(releaseMessage);
                }
            }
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

    private String allocateColor() {
        Set<String> inUse = new HashSet<>();
        for (UserColor assignment : assignedColors.values()) {
            inUse.add(assignment.hexColor());
        }

        for (String color : USER_COLORS) {
            if (!inUse.contains(color)) {
                return color;
            }
        }

        return USER_COLORS.get(assignedColors.size() % USER_COLORS.size());
    }
}
