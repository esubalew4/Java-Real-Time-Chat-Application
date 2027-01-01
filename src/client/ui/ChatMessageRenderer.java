package client.ui;

import common.Protocol;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Renders the conversation as Telegram-inspired aligned message bubbles. */
public class ChatMessageRenderer {
    private static final int MAX_BUBBLE_WIDTH = 460;
    private static final int HORIZONTAL_PADDING = 12;
    private static final int VERTICAL_PADDING = 8;
    private static final Font MESSAGE_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font NAME_FONT = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font TIME_FONT = new Font("Segoe UI", Font.PLAIN, 10);

    private final JPanel messageList;
    private final String localUsername;
    private final Map<String, Color> nameColors = new HashMap<>();

    public ChatMessageRenderer(JPanel messageList, String localUsername) {
        this.messageList = messageList;
        this.localUsername = localUsername.toLowerCase(Locale.ROOT);
        messageList.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                invalidateLayoutTree(messageList);
                messageList.revalidate();
            }
        });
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

        ParsedMessage parsed = parse(message);
        if (parsed == null || parsed.sender().equals("[SYSTEM]")) {
            appendNotice(message);
        } else {
            appendChatMessage(parsed);
        }
        messageList.revalidate();
        messageList.repaint();
    }

    private void appendChatMessage(ParsedMessage message) {
        boolean self = message.sender().toLowerCase(Locale.ROOT).equals(localUsername);
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(3, 0, 3, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        BubblePanel bubble = createBubble(message, self);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        if (self) {
            constraints.anchor = GridBagConstraints.LINE_END;
            row.add(bubble, constraints);
        } else {
            JPanel incoming = new JPanel();
            incoming.setOpaque(false);
            incoming.setLayout(new BoxLayout(incoming, BoxLayout.Y_AXIS));
            incoming.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel sender = new JLabel(message.sender());
            sender.setFont(NAME_FONT);
            sender.setForeground(colorFor(message.sender()));
            sender.setAlignmentX(Component.LEFT_ALIGNMENT);
            incoming.add(sender);
            incoming.add(Box.createVerticalStrut(3));
            incoming.add(bubble);
            constraints.anchor = GridBagConstraints.LINE_START;
            row.add(incoming, constraints);
        }
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        messageList.add(row);
        messageList.add(Box.createVerticalStrut(2));
    }

    private BubblePanel createBubble(ParsedMessage message, boolean self) {
        Color bubbleColor = self ? new Color(0xDDF4D8) : Color.WHITE;
        BubblePanel bubble = new BubblePanel(bubbleColor);
        bubble.setLayout(new BorderLayout(0, 4));
        bubble.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE4EAF0), 1, true),
                new EmptyBorder(VERTICAL_PADDING, HORIZONTAL_PADDING,
                        VERTICAL_PADDING - 2, HORIZONTAL_PADDING)));

        JLabel body = new JLabel("<html>" + escapeHtml(message.text()) + "</html>");
        body.setFont(MESSAGE_FONT);
        body.setForeground(ChatTheme.INK);
        body.setHorizontalAlignment(SwingConstants.RIGHT);
        body.setVerticalAlignment(SwingConstants.TOP);
        body.setBorder(new EmptyBorder(0, 0, 0, 0));
        bubble.add(body, BorderLayout.CENTER);

        JLabel timestamp = new JLabel(message.timestamp());
        timestamp.setFont(TIME_FONT);
        timestamp.setForeground(ChatTheme.MUTED);
        timestamp.setHorizontalAlignment(SwingConstants.RIGHT);
        bubble.add(timestamp, BorderLayout.SOUTH);

        bubble.setAlignmentX(Component.LEFT_ALIGNMENT);
        bubble.setTextMetrics(messageList, message.text(), timestamp.getText(), body);
        return bubble;
    }

    private void appendNotice(String message) {
        String noticeText = message;
        String timestamp = null;

        if (message.startsWith("[")) {
            int marker = message.indexOf("] ");
            if (marker >= 0) {
                timestamp = message.substring(1, marker);
                noticeText = message.substring(marker + 2);
            }
        }

        if (noticeText.startsWith("[SYSTEM]")) {
            noticeText = noticeText.substring("[SYSTEM]".length()).trim();
        }

        JLabel notice = new JLabel(noticeText, SwingConstants.CENTER);
        notice.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        notice.setForeground(ChatTheme.MUTED);
        notice.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setBorder(new EmptyBorder(7, 0, 7, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(notice);

        if (timestamp != null) {
            JLabel timestampLabel = new JLabel(timestamp, SwingConstants.CENTER);
            timestampLabel.setFont(TIME_FONT);
            timestampLabel.setForeground(ChatTheme.MUTED);
            timestampLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            row.add(Box.createVerticalStrut(3));
            row.add(timestampLabel);
        }

        messageList.add(row);
    }

    private Color colorFor(String name) {
        return nameColors.getOrDefault(name.toLowerCase(Locale.ROOT), ChatTheme.INK);
    }

    private static ParsedMessage parse(String line) {
        if (!line.startsWith("[")) return null;
        int timeEnd = line.indexOf("] ");
        if (timeEnd < 0) return null;
        int senderStart = timeEnd + 2;
        int senderEnd = line.indexOf(": ", senderStart);
        if (senderEnd <= senderStart) return null;
        return new ParsedMessage(line.substring(1, timeEnd),
                line.substring(senderStart, senderEnd),
                line.substring(senderEnd + 2));
    }

    private static int estimateLines(String text, Font font, int width) {
        FontMetrics metrics = messageMetrics(font);
        int lines = 0;
        for (String paragraph : text.split("\\R", -1)) {
            int currentWidth = 0;
            lines++;
            for (String word : paragraph.split("\\s+")) {
                int wordWidth = metrics.stringWidth(word);
                if (currentWidth > 0
                        && currentWidth + metrics.stringWidth(" ") + wordWidth > width) {
                    lines++;
                    currentWidth = wordWidth;
                } else {
                    currentWidth += (currentWidth == 0 ? 0 : metrics.stringWidth(" "))
                            + wordWidth;
                }
            }
        }
        return Math.max(1, lines);
    }

    private static FontMetrics messageMetrics(Font font) {
        return new JLabel().getFontMetrics(font);
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;")
                .replace("\n", "<br>");
    }

    private record ParsedMessage(String timestamp, String sender, String text) { }

    private static final class BubblePanel extends JPanel {
        private final Color fillColor;
        private JPanel messageList;
        private String messageText = "";
        private String timestampText = "";
        private JLabel bodyLabel;

        private BubblePanel(Color fillColor) {
            this.fillColor = fillColor;
            setOpaque(false);
        }

        private void setTextMetrics(JPanel messageList, String messageText,
                                    String timestampText, JLabel bodyLabel) {
            this.messageList = messageList;
            this.messageText = messageText;
            this.timestampText = timestampText;
            this.bodyLabel = bodyLabel;
        }

        @Override
        public Dimension getPreferredSize() {
            if (bodyLabel == null) return super.getPreferredSize();

            int availableWidth = messageListWidth();
            int horizontalInsets = HORIZONTAL_PADDING * 2 + 2;
            int maxContentWidth = Math.max(40, availableWidth - horizontalInsets);
                int textWidth = naturalTextWidth(messageText, MESSAGE_FONT,
                    MAX_BUBBLE_WIDTH - horizontalInsets);
            FontMetrics timestampMetrics = getFontMetrics(TIME_FONT);
            textWidth = Math.max(textWidth,
                    Math.min(maxContentWidth, timestampMetrics.stringWidth(timestampText)));
            int contentWidth = Math.min(maxContentWidth, textWidth);
            int bodyHeight = Math.max(18,
                    estimateLines(messageText, MESSAGE_FONT, contentWidth) * 19);
            bodyLabel.setPreferredSize(new Dimension(contentWidth, bodyHeight));

            int preferredWidth = contentWidth + horizontalInsets;
            int preferredHeight = bodyHeight + getFontMetrics(TIME_FONT).getHeight()
                    + VERTICAL_PADDING * 2 + 6;
            return new Dimension(preferredWidth, preferredHeight);
        }

        @Override
        public Dimension getMaximumSize() {
            Dimension preferred = getPreferredSize();
            return new Dimension(preferred.width, Integer.MAX_VALUE);
        }

        @Override
        public Dimension getMinimumSize() {
            return new Dimension(80, getPreferredSize().height);
        }

        private int messageListWidth() {
            int listWidth = messageList.getWidth();
            return listWidth > 0 ? Math.max(100,
                    Math.min(MAX_BUBBLE_WIDTH, listWidth - 36))
                    : MAX_BUBBLE_WIDTH;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(fillColor);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static int naturalTextWidth(String text, Font font, int maxWidth) {
        FontMetrics metrics = messageMetrics(font);
        int widestLine = 0;
        for (String paragraph : text.split("\\R", -1)) {
            int lineWidth = 0;
            for (String word : paragraph.split("\\s+")) {
                int wordWidth = metrics.stringWidth(word);
                int candidateWidth = lineWidth == 0 ? wordWidth
                        : lineWidth + metrics.stringWidth(" ") + wordWidth;
                if (lineWidth > 0 && candidateWidth > maxWidth) {
                    widestLine = Math.max(widestLine, lineWidth);
                    lineWidth = wordWidth;
                } else {
                    lineWidth = candidateWidth;
                }
            }
            widestLine = Math.max(widestLine, Math.min(lineWidth, maxWidth));
        }
        return Math.max(40, widestLine);
    }

    private static void invalidateLayoutTree(Container container) {
        container.invalidate();
        for (Component child : container.getComponents()) {
            if (child instanceof Container nested) {
                invalidateLayoutTree(nested);
            }
        }
    }

}
