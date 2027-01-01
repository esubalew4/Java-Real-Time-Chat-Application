package client.app;

import client.net.ServerConnection;
import client.ui.ChatComposer;
import client.ui.ChatHeader;
import client.ui.ChatMessageRenderer;
import client.ui.ChatParticipantsPanel;
import client.ui.ChatTheme;
import common.Protocol;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

/** Swing window composition. Network and rendering details live in helpers. */
public class ChatClientUI extends JFrame {
    private final JPanel chatMessages = new JPanel();
    private final ChatHeader header;
    private final ChatParticipantsPanel participants = new ChatParticipantsPanel();
    private final ChatComposer composer =
            new ChatComposer(this::sendMessage, this::quit);
    private final ChatMessageRenderer renderer;
    private final ServerConnection connection;
    private JScrollPane conversationPane;

    public ChatClientUI(String host, int port, String displayName) {
        super("Company LAN Chat - " + displayName);
        header = new ChatHeader(displayName, this::quit);
        renderer = new ChatMessageRenderer(chatMessages, displayName);
        connection = new ServerConnection(this::appendMessage, this::appendStatus);

        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(520, 400));
        setSize(720, 520);
        setLocationByPlatform(true);
        getContentPane().setBackground(ChatTheme.PAGE_BACKGROUND);
        setLayout(new BorderLayout(0, 0));

        configureChatArea();
        conversationPane = createConversationPane();
        JPanel chatContent = new JPanel(new BorderLayout());
        chatContent.add(conversationPane, BorderLayout.CENTER);
        chatContent.add(participants, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        add(chatContent, BorderLayout.CENTER);
        add(composer, BorderLayout.SOUTH);

        composer.setEnabled(false);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                connection.disconnect();
                dispose();
            }
        });

        connection.connect(host, port, displayName);
    }

    private void configureChatArea() {
        chatMessages.setLayout(new javax.swing.BoxLayout(chatMessages,
                javax.swing.BoxLayout.Y_AXIS));
        chatMessages.setBackground(new Color(0xF4F7FA));
        chatMessages.setBorder(new EmptyBorder(14, 14, 14, 14));
    }

    private JScrollPane createConversationPane() {
        ConversationViewport content = new ConversationViewport();
        content.setBackground(new Color(0xF4F7FA));
        content.add(chatMessages, BorderLayout.SOUTH);
        JScrollPane conversation = new JScrollPane(content);
        conversation.setBorder(BorderFactory.createEmptyBorder());
        conversation.getViewport().setBackground(new Color(0xF4F7FA));
        conversation.getVerticalScrollBar().setUnitIncrement(16);
        conversation.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        return conversation;
    }

    private void sendMessage(String message) {
        connection.sendMessage(message);
    }

    private void quit() {
        connection.disconnect();
        dispose();
    }

    private void appendMessage(String message) {
        if (message.startsWith(Protocol.USERS)) {
            List<String> usernames = Protocol.parseUsersMessage(message);
            SwingUtilities.invokeLater(() -> participants.updateUsers(usernames));
            return;
        }
        SwingUtilities.invokeLater(() -> appendToConversation(message));
    }

    private void appendStatus(String status) {
        SwingUtilities.invokeLater(() -> {
            boolean active = connection.isConnected();
            header.setStatus(status, active);
            appendToConversation("[CLIENT] " + status);
            composer.setEnabled(active);
            if (active) composer.requestInputFocus();
        });
    }

    private void appendToConversation(String message) {
        renderer.append(message);
        SwingUtilities.invokeLater(() -> {
            if (conversationPane == null) return;
            conversationPane.getVerticalScrollBar().setValue(
                    conversationPane.getVerticalScrollBar().getMaximum());
        });
    }

    private static final class ConversationViewport extends JPanel implements Scrollable {
        private ConversationViewport() {
            super(new BorderLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return new Dimension(420, 360);
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation,
                                              int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation,
                                               int direction) {
            return Math.max(16, visibleRect.height - 16);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            Component parent = getParent();
            return parent != null && getPreferredSize().height < parent.getHeight();
        }
    }
}
