package client.net;

import common.Protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/** Owns the TCP connection; all blocking network reads happen on its reader thread. */
public class ServerConnection {
    private final Consumer<String> onMessage;
    private final Consumer<String> onStatus;
    private volatile Socket socket;
    private volatile PrintWriter output;
    private volatile boolean connected;

    public ServerConnection(Consumer<String> onMessage, Consumer<String> onStatus) {
        this.onMessage = onMessage;
        this.onStatus = onStatus;
    }

    public void connect(String host, int port, String displayName) {
        Thread readerThread = new Thread(() -> {
            try {
                Socket newSocket = new Socket(host, port);
                socket = newSocket;

                PrintWriter writer = new PrintWriter(newSocket.getOutputStream(), true,
                        StandardCharsets.UTF_8);
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        newSocket.getInputStream(), StandardCharsets.UTF_8));

                output = writer;
                writer.println(Protocol.JOIN + Protocol.clean(displayName));
                connected = true;
                onStatus.accept("Connected to " + host + ":" + port);

                String line;
                while ((line = reader.readLine()) != null) {
                    onMessage.accept(line);
                }
            } catch (IOException e) {
                onStatus.accept("Connection error: " + e.getMessage());
            } finally {
                connected = false;
                closeSocket();
                onStatus.accept("Disconnected from server.");
            }
        }, "chat-server-reader");

        readerThread.setDaemon(true);
        readerThread.start();
    }

    public void sendMessage(String message) {
        PrintWriter writer = output;
        if (!connected || writer == null || message == null || message.isBlank()) return;
        writer.println(Protocol.MESSAGE + Protocol.clean(message));
        if (writer.checkError()) {
            onStatus.accept("Message could not be sent; connection may be lost.");
        }
    }

    public void disconnect() {
        PrintWriter writer = output;
        if (connected && writer != null) {
            writer.println(Protocol.QUIT);
            writer.flush();
        }
        connected = false;
        closeSocket();
    }

    public boolean isConnected() {
        return connected;
    }

    private void closeSocket() {
        try {
            Socket current = socket;
            if (current != null) current.close();
        } catch (IOException ignored) { }
    }
}
