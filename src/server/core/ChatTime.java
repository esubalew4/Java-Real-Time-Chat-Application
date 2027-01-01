package server.core;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Centralized timestamp formatting for server-generated chat messages. */
public final class ChatTime {
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ChatTime() { }

    public static String now() {
        return LocalDateTime.now().format(FORMAT);
    }
}
