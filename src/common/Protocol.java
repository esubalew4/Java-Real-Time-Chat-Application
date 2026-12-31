package common;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.ArrayList;
import java.util.List;

/**
 * Shared line-based protocol used by the chat server and clients.
 * All messages are UTF-8 text, one command per line.
 */
public final class Protocol {
    private Protocol() { }

    public static final String JOIN = "JOIN|";
    public static final String MESSAGE = "MSG|";
    public static final String QUIT = "QUIT";
    public static final String COLOR_ASSIGNMENT = "COLOR|";
    public static final String COLOR_RELEASE = "COLOR-RELEASE|";
    public static final String USERS = "USERS|";

    public static String usersMessage(List<String> usernames) {
        StringBuilder message = new StringBuilder(USERS);
        for (String username : usernames) {
            if (message.length() > USERS.length()) {
                message.append(',');
            }
            message.append(encodeUsername(username));
        }
        return message.toString();
    }

    public static List<String> parseUsersMessage(String message) {
        if (message == null || !message.startsWith(USERS)) {
            throw new IllegalArgumentException("Not a users message.");
        }

        String payload = message.substring(USERS.length());
        if (payload.isEmpty()) {
            return List.of();
        }

        List<String> usernames = new ArrayList<>();
        try {
            for (String encodedUsername : payload.split(",", -1)) {
                usernames.add(decodeUsername(encodedUsername));
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Malformed users message.", e);
        }
        return List.copyOf(usernames);
    }

    public static String colorAssignmentMessage(String username, String hexColor) {
        if (username == null || username.isEmpty() || !isHexColor(hexColor)) {
            throw new IllegalArgumentException("A username and six-digit hex color are required.");
        }

        return COLOR_ASSIGNMENT + encodeUsername(username) + "|" + hexColor;
    }

    public static String colorReleaseMessage(String username) {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("A username is required.");
        }
        return COLOR_RELEASE + encodeUsername(username);
    }

    public static ColorAssignment parseColorAssignment(String message) {
        if (message == null || !message.startsWith(COLOR_ASSIGNMENT)) {
            throw new IllegalArgumentException("Not a color assignment message.");
        }

        String payload = message.substring(COLOR_ASSIGNMENT.length());
        int separator = payload.indexOf('|');
        if (separator <= 0 || separator == payload.length() - 1) {
            throw new IllegalArgumentException("Malformed color assignment message.");
        }

        try {
            String username = decodeUsername(payload.substring(0, separator));
            String hexColor = payload.substring(separator + 1);
            if (!isHexColor(hexColor)) {
                throw new IllegalArgumentException("Malformed color assignment message.");
            }
            return new ColorAssignment(username, hexColor);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Malformed color assignment message.", e);
        }
    }

    public static String parseColorReleaseMessage(String message) {
        if (message == null || !message.startsWith(COLOR_RELEASE)) {
            throw new IllegalArgumentException("Not a color release message.");
        }
        try {
            return decodeUsername(message.substring(COLOR_RELEASE.length()));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Malformed color release message.", e);
        }
    }

    private static String encodeUsername(String username) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(username.getBytes(StandardCharsets.UTF_8));
    }

    private static String decodeUsername(String encodedUsername) {
        String username = new String(Base64.getUrlDecoder().decode(encodedUsername),
                StandardCharsets.UTF_8);
        if (username.isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        return username;
    }

    private static boolean isHexColor(String value) {
        return value != null && value.matches("[0-9A-Fa-f]{6}");
    }

    public record ColorAssignment(String username, String hexColor) { }

    public static String clean(String value) {
        return value.replace('\t', ' ')
                    .replace('\r', ' ')
                    .replace('\n', ' ');
    }
}
