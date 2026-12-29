package client;

import common.Protocol;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Swing presentation layer. It does not perform blocking socket operations. */
public class ChatClientUI extends JFrame {
    private static final Color PAGE_BACKGROUND = new Color(0xF3F6FA);
    private static final Color INK = new Color(0x192536);
    private static final Color MUTED = new Color(0x8290A2);
    private static final Color GREEN = new Color(0x19A974);

    private final JTextPane chatArea = new JTextPane();
    private final PromptTextField messageField = new PromptTextField("Write a message...");
    private final JButton sendButton = new RoundedButton("Send");
    private final JLabel connectionLabel = new JLabel("Connecting...");
    private final Map<String, Color> nameColors = new HashMap<>();
    private final ServerConnection connection;

    public ChatClientUI(String host, int port, String displayName) {
        super("Company LAN Chat - " + displayName);
        connection = new ServerConnection(this::appendMessage, this::appendStatus);

        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(560, 420));
        setSize(760, 560);
        setLocationByPlatform(true);
        getContentPane().setBackground(PAGE_BACKGROUND);
        setLayout(new BorderLayout(0, 0));

        chatArea.setEditable(false);
        chatArea.setBackground(Color.WHITE);
        chatArea.setForeground(INK);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chatArea.setBorder(new EmptyBorder(18, 20, 18, 20));
        chatArea.setSelectionColor(new Color(0xDCEFE7));

        JPanel header = createHeader();
        JScrollPane conversation = new JScrollPane(chatArea);
        conversation.setBorder(BorderFactory.createEmptyBorder());
        conversation.getViewport().setBackground(Color.WHITE);
        conversation.getVerticalScrollBar().setUnitIncrement(16);
        conversation.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));

        JPanel bottom = new JPanel(new BorderLayout(12, 0));
        bottom.setBackground(Color.WHITE);
        bottom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xE8EDF2)),
                new EmptyBorder(14, 18, 14, 18)));
        bottom.add(messageField, BorderLayout.CENTER);
        bottom.add(sendButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        add(conversation, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        sendButton.setEnabled(false);
        messageField.setEnabled(false);
        sendButton.addActionListener(event -> sendMessage());
        messageField.addActionListener(event -> sendMessage());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                connection.disconnect();
                dispose();
            }
        });

        connection.connect(host, port, displayName);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE8EDF2)),
                new EmptyBorder(16, 20, 16, 20)));

        JLabel title = new JLabel("Team chat");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(INK);

        connectionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        connectionLabel.setForeground(MUTED);
        connectionLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        header.add(title, BorderLayout.WEST);
        header.add(connectionLabel, BorderLayout.EAST);
        return header;
    }

    private void sendMessage() {
        String message = messageField.getText().trim();
        if (message.isEmpty()) return;

        if ("/quit".equalsIgnoreCase(message)) {
            connection.disconnect();
            dispose();
            return;
        }

        connection.sendMessage(message);
        messageField.setText("");
    }

    private void appendMessage(String message) {
        SwingUtilities.invokeLater(() -> {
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
                appendText(document, System.lineSeparator(), style(INK, false, 14));
                chatArea.setCaretPosition(document.getLength());
                return;
            }

            int timeEnd = message.indexOf("] ");
            int senderStart = timeEnd + 2;
            int senderEnd = timeEnd < 0 ? -1 : message.indexOf(": ", senderStart);

            if (timeEnd >= 0 && senderEnd > senderStart) {
                appendText(document, message.substring(0, timeEnd + 1), style(MUTED, false, 11));
                appendText(document, " ", style(MUTED, false, 11));

                String sender = message.substring(senderStart, senderEnd);
                if ("[SYSTEM]".equals(sender)) {
                    appendText(document, sender + ": ", style(MUTED, true, 13));
                } else {
                    appendText(document, sender, style(colorFor(sender), true, 14));
                    appendText(document, ": ", style(INK, true, 14));
                }
                appendText(document, message.substring(senderEnd + 2), style(INK, false, 14));
            } else {
                appendText(document, message, style(MUTED, false, 13));
            }

            appendText(document, System.lineSeparator(), style(INK, false, 14));
            chatArea.setCaretPosition(document.getLength());
        });
    }

    private boolean appendPresenceNotice(String message, StyledDocument document) {
        String systemMarker = "] [SYSTEM] ";
        int markerIndex = message.indexOf(systemMarker);
        if (markerIndex < 0) return false;

        String remainder = message.substring(markerIndex + systemMarker.length());
        String suffix = remainder.endsWith(" joined the chat.")
                ? " joined the chat."
                : remainder.endsWith(" left the chat.") ? " left the chat." : null;
        if (suffix == null || remainder.length() <= suffix.length()) return false;

        String username = remainder.substring(0, remainder.length() - suffix.length());
        appendText(document, message.substring(0, markerIndex + 1), style(MUTED, false, 11));
        appendText(document, " [SYSTEM] ", style(MUTED, true, 13));
        appendText(document, username, style(colorFor(username), true, 13));
        appendText(document, suffix, style(MUTED, false, 13));
        return true;
    }

    private Color colorFor(String name) {
        return nameColors.getOrDefault(name.toLowerCase(Locale.ROOT), INK);
    }

    private static SimpleAttributeSet style(Color color, boolean bold, int size) {
        SimpleAttributeSet attributes = new SimpleAttributeSet();
        StyleConstants.setForeground(attributes, color);
        StyleConstants.setBold(attributes, bold);
        StyleConstants.setFontFamily(attributes, "Segoe UI");
        StyleConstants.setFontSize(attributes, size);
        return attributes;
    }

    private static void appendText(StyledDocument document, String text,
                                   SimpleAttributeSet attributes) {
        try {
            document.insertString(document.getLength(), text, attributes);
        } catch (BadLocationException e) {
            throw new IllegalStateException("Unable to append chat message.", e);
        }
    }

    private void appendStatus(String status) {
        SwingUtilities.invokeLater(() -> {
            connectionLabel.setText(status);
            connectionLabel.setForeground(connection.isConnected() ? GREEN : MUTED);
            appendMessage("[CLIENT] " + status);
            boolean active = connection.isConnected();
            sendButton.setEnabled(active);
            messageField.setEnabled(active);
            if (active) messageField.requestFocusInWindow();
        });
    }

    private static class PromptTextField extends JTextField {
        private final String prompt;

        PromptTextField(String prompt) {
            this.prompt = prompt;
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setForeground(INK);
            setCaretColor(INK);
            setOpaque(false);
            setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(new Color(0xDCE3EA), 16),
                    new EmptyBorder(9, 13, 9, 13)));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setColor(MUTED);
                Insets insets = getInsets();
                g.setFont(getFont());
                g.drawString(prompt, insets.left, getHeight() / 2
                        + g.getFontMetrics().getAscent() / 2 - 1);
                g.dispose();
            }
        }
    }

    private static class RoundedButton extends JButton {
        RoundedButton(String text) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorder(new EmptyBorder(10, 20, 10, 20));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            Color background = !isEnabled() ? new Color(0xA9CDBD)
                    : getModel().isPressed() ? new Color(0x12865C)
                    : getModel().isRollover() ? new Color(0x148D63) : GREEN;
            g.setColor(background);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class RoundedBorder extends javax.swing.border.AbstractBorder {
        private final Color color;
        private final int radius;

        RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public Insets getBorderInsets(Component component) {
            return new Insets(3, 5, 3, 5);
        }

        @Override
        public Insets getBorderInsets(Component component, Insets insets) {
            insets.set(3, 5, 3, 5);
            return insets;
        }

        @Override
        public void paintBorder(Component component, Graphics graphics,
                                int x, int y, int width, int height) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color);
            g.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g.dispose();
        }
    }
}
