package server.core;

import java.util.ArrayDeque;
import java.util.List;

/**
 * Maintains the bounded in-memory list of chat messages.
 */
public class ChatHistory {
    private static final int MAX_MESSAGES = 100;
    private final ArrayDeque<String> messages = new ArrayDeque<>();

    public void add(String message) {
        if (messages.size() == MAX_MESSAGES) {
            messages.removeFirst();
        }
        messages.addLast(message);
    }

    public int size() {
        return messages.size();
    }

    public List<String> snapshot() {
        return List.copyOf(messages);
    }
}
