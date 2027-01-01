package client.ui;

import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.awt.Color;

/** Shared colors and text styles for the chat presentation. */
public final class ChatTheme {
    public static final Color PAGE_BACKGROUND = new Color(0xF3F6FA);
    public static final Color INK = new Color(0x192536);
    public static final Color MUTED = new Color(0x8290A2);
    public static final Color GREEN = new Color(0x19A974);

    private ChatTheme() { }

    public static SimpleAttributeSet style(Color color, boolean bold, int size) {
        SimpleAttributeSet attributes = new SimpleAttributeSet();
        StyleConstants.setForeground(attributes, color);
        StyleConstants.setBold(attributes, bold);
        StyleConstants.setFontFamily(attributes, "Segoe UI");
        StyleConstants.setFontSize(attributes, size);
        return attributes;
    }
}
