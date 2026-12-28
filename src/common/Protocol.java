package common;

/**
 * Shared line-based protocol used by the chat server and clients.
 * All messages are UTF-8 text, one command per line.
 */
public final class Protocol {
    private Protocol() { }

    public static final String JOIN = "JOIN|";
    public static final String MESSAGE = "MSG|";
    public static final String QUIT = "QUIT";

    public static String clean(String value) {
        return value.replace('\t', ' ')
                    .replace('\r', ' ')
                    .replace('\n', ' ');
    }
}
