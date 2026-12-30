package client;

import common.Protocol;

import javax.swing.JTextPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyledDocument;
import java.awt.Color;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Converts protocol and chat lines into styled Swing text. */
public class ChatMessageRenderer {
    private final JTextPane chatArea;
    private final Map<String, Color> nameColors = new HashMap<>();

    public ChatMessageRenderer(JTextPane chatArea) {
        this.chatArea = chatArea;
    }

    public void append(String message) {
        if (message.startsWith(Protocol.COLOR_ASSIGNMENT)) {
            Protocol.ColorAssignment assignment =
                    Protocol.parseColorAssignment(message);
            nameColors.put(assignment.username().toLowerCase(Locale.ROOT),
                    Color.decode("#" + assignment.hexColor()));
            return;
        }
        if (message.startsWith(Protocol.COLOR_RELEASE)) {
            String username = Protocol.parseColorReleaseMessage(message);
            nameColors.remove(username.toLowerCase(Locale.ROOT));
            return;
        }

        StyledDocument document = chatArea.getStyledDocument();
        if (appendPresenceNotice(message, document)) {
            appendText(document, System.lineSeparator(),
                    ChatTheme.style(ChatTheme.INK, false, 14));
        } else {
            appendRegularMessage(message, document);
        }
        chatArea.setCaretPosition(document.getLength());
    }

    private void appendRegularMessage(String message, StyledDocument document) {
        int timeEnd = message.indexOf("] ");
        int senderStart = timeEnd + 2;
        int senderEnd = timeEnd < 0 ? -1 : message.indexOf(": ", senderStart);

        if (timeEnd >= 0 && senderEnd > senderStart) {
            appendText(document, message.substring(0, timeEnd + 1),
                    ChatTheme.style(ChatTheme.MUTED, false, 11));
            appendText(document, " ", ChatTheme.style(ChatTheme.MUTED, false, 11));
            String sender = message.substring(senderStart, senderEnd);
            if ("[SYSTEM]".equals(sender)) {
                appendText(document, sender + ": ",
                        ChatTheme.style(ChatTheme.MUTED, true, 13));
            } else {
                appendText(document, sender,
                        ChatTheme.style(colorFor(sender), true, 14));
                appendText(document, ": ",
                        ChatTheme.style(ChatTheme.INK, true, 14));
            }
            appendText(document, message.substring(senderEnd + 2),
                    ChatTheme.style(ChatTheme.INK, false, 14));
        } else {
            appendText(document, message,
                    ChatTheme.style(ChatTheme.MUTED, false, 13));
        }
        appendText(document, System.lineSeparator(),
                ChatTheme.style(ChatTheme.INK, false, 14));
    }

    private boolean appendPresenceNotice(String message, StyledDocument document) {
        String marker = "] [SYSTEM] ";
        int markerIndex = message.indexOf(marker);
        if (markerIndex < 0) return false;

        String remainder = message.substring(markerIndex + marker.length());
        String suffix = remainder.endsWith(" joined the chat.")
                ? " joined the chat."
                : remainder.endsWith(" left the chat.") ? " left the chat." : null;
        if (suffix == null || remainder.length() <= suffix.length()) return false;

        String username = remainder.substring(0, remainder.length() - suffix.length());
        appendText(document, message.substring(0, markerIndex + 1),
                ChatTheme.style(ChatTheme.MUTED, false, 11));
        appendText(document, " [SYSTEM] ",
                ChatTheme.style(ChatTheme.MUTED, true, 13));
        appendText(document, username,
                ChatTheme.style(colorFor(username), true, 13));
        appendText(document, suffix,
                ChatTheme.style(ChatTheme.MUTED, false, 13));
        return true;
    }

    private Color colorFor(String name) {
        return nameColors.getOrDefault(
                name.toLowerCase(Locale.ROOT), ChatTheme.INK);
    }

    private static void appendText(StyledDocument document, String text,
                                   SimpleAttributeSet attributes) {
        try {
            document.insertString(document.getLength(), text, attributes);
        } catch (BadLocationException e) {
            throw new IllegalStateException("Unable to append chat message.", e);
        }
    }
}
