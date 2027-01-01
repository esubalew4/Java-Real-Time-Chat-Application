package server.core;

import common.Protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

/** Reads commands from one connected client and handles its lifecycle. */
public class ClientHandler implements Runnable {
    private final Socket socket;
    private final ChatRoom room;

    private PrintWriter writer;
    private String displayName;

    public ClientHandler(Socket socket, ChatRoom room) {
        this.socket = socket;
        this.room = room;
    }

    /** Synchronized because multiple server threads may broadcast to this socket. */
    public synchronized void send(String message) {
        if (writer != null) {
            writer.println(message);
            if (writer.checkError()) {
                closeSocket();
            }
        }
    }

    @Override
    public void run() {
        boolean joined = false;

        try (BufferedReader input = new BufferedReader(new InputStreamReader(
                     socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter output = new PrintWriter(socket.getOutputStream(), true,
                     StandardCharsets.UTF_8)) {
            writer = output;

            String joinCommand = input.readLine();
            if (joinCommand == null || !joinCommand.startsWith(Protocol.JOIN)) {
                send("[SYSTEM] Invalid join request.");
                return;
            }

            String requestedName = Protocol.clean(
                    joinCommand.substring(Protocol.JOIN.length())).trim();

            if (requestedName.isEmpty() || requestedName.length() > 24) {
                send("[SYSTEM] Display name must contain 1-24 characters.");
                return;
            }

            if (!room.join(requestedName, socket, this)) {
                send("[SYSTEM] Display name already in use. Reconnect with another name.");
                return;
            }

            displayName = requestedName;
            joined = true;

            String command;
            while ((command = input.readLine()) != null) {
                if (Protocol.QUIT.equals(command)) {
                    break;
                }

                if (command.startsWith(Protocol.MESSAGE)) {
                    String text = Protocol.clean(
                            command.substring(Protocol.MESSAGE.length())).trim();
                    if (!text.isEmpty()) {
                        room.broadcast(displayName, text);
                    }
                }
            }
        } catch (SocketException e) {
            System.out.println("Socket disconnected: " + safeName());
        } catch (IOException e) {
            System.out.println("I/O disconnect for " + safeName()
                    + ": " + e.getMessage());
        } finally {
            if (joined) {
                removeClient();
            } else {
                closeSocket();
            }
        }
    }

    private void removeClient() {
        room.leave(displayName, socket);
        closeSocket();
    }

    private String safeName() {
        return displayName == null ? "unregistered client" : displayName;
    }

    private void closeSocket() {
        try {
            socket.close();
        } catch (IOException ignored) {
            // Socket may already be closed.
        }
    }
}
