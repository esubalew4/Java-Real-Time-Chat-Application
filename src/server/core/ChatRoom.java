package server.core;

import common.Protocol;

import java.net.Socket;

/** Coordinates chat history, active clients, and user colors for one room. */
public class ChatRoom {
    private final Object lock = new Object();
    private final ChatHistory history = new ChatHistory();
    private final ClientRegistry clients = new ClientRegistry();
    private final UserColorRegistry colors = new UserColorRegistry();

    public ChatRoom() { }

    public boolean join(String displayName, Socket socket, ClientHandler handler) {
        synchronized (lock) {
            if (!clients.register(displayName, socket, handler)) {
                return false;
            }

            UserColorRegistry.UserColor newColor = colors.allocate(displayName);
            for (UserColorRegistry.UserColor assignment : colors.snapshot()) {
                handler.send(Protocol.colorAssignmentMessage(
                        assignment.displayName(), assignment.hexColor()));
            }
            handler.send("[SYSTEM] Showing latest " + history.size()
                    + " message(s) from chat history.");
            history.snapshot().forEach(handler::send);

            clients.sendToAll(Protocol.colorAssignmentMessage(
                    newColor.displayName(), newColor.hexColor()));
                clients.sendToAll(Protocol.usersMessage(clients.displayNames()));
            broadcastLocked("[" + ChatTime.now() + "] [SYSTEM] "
                    + displayName + " joined the chat.");
            return true;
        }
    }

    public void leave(String displayName, Socket socket) {
        synchronized (lock) {
            if (!clients.unregister(displayName, socket)) {
                return;
            }
            broadcastLocked("[" + ChatTime.now() + "] [SYSTEM] "
                    + displayName + " left the chat.");
                clients.sendToAll(Protocol.usersMessage(clients.displayNames()));
            UserColorRegistry.UserColor released = colors.release(displayName);
            if (released != null) {
                clients.sendToAll(
                        Protocol.colorReleaseMessage(released.displayName()));
            }
        }
    }

    public void broadcast(String displayName, String text) {
        synchronized (lock) {
            broadcastLocked("[" + ChatTime.now() + "] "
                    + displayName + ": " + text);
        }
    }

    public void closeAll() {
        synchronized (lock) {
            clients.closeAll();
        }
    }

    private void broadcastLocked(String message) {
        history.add(message);
        clients.sendToAll(message);
        System.out.println(message);
    }
}
