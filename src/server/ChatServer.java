package server;

import common.Protocol;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Accepts TCP connections and starts one handler task for each client. */
public class ChatServer {
    public static final int DEFAULT_PORT = 5555;

    private final Map<Socket, ClientHandler> clients = new ConcurrentHashMap<>();
    private final Map<String, Socket> usernames = new ConcurrentHashMap<>();
    private final ChatHistory history = new ChatHistory();
    private final ExecutorService clientPool = Executors.newCachedThreadPool();

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        new ChatServer().start(port);
    }

    public void start(int port) {
        System.out.println("Starting company chat server on port " + port);
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server ready. Waiting for clients...");
            while (!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                socket.setKeepAlive(true);
                System.out.println("Connection accepted from " + socket.getRemoteSocketAddress());
                clientPool.execute(new ClientHandler(
                        socket, clients, usernames, history, this::broadcast));
            }
        } catch (IOException e) {
            System.err.println("Server stopped: " + e.getMessage());
        } finally {
            clientPool.shutdownNow();
            clients.keySet().forEach(socket -> {
                try { socket.close(); } catch (IOException ignored) { }
            });
        }
    }

    /** Sends a message to all active clients and records it in chat history. */
    private void broadcast(String message) {
        history.broadcast(message, clients);
        System.out.println(message);
    }
}
