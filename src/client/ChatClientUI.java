package client;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Color;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Swing window composition. Network and rendering details live in helpers. */
public class ChatClientUI extends JFrame {
    private final JTextPane chatArea = new JTextPane();
    private final ChatHeader header = new ChatHeader();
    private final ChatComposer composer =
            new ChatComposer(this::sendMessage, this::quit);
    private final ChatMessageRenderer renderer = new ChatMessageRenderer(chatArea);
    private final ServerConnection connection;

    public ChatClientUI(String host, int port, String displayName) {
        super("Company LAN Chat - " + displayName);
        connection = new ServerConnection(this::appendMessage, this::appendStatus);

        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(560, 420));
        setSize(760, 560);
        setLocationByPlatform(true);
        getContentPane().setBackground(ChatTheme.PAGE_BACKGROUND);
        setLayout(new BorderLayout(0, 0));

        configureChatArea();
        JScrollPane conversation = createConversationPane();
        add(header, BorderLayout.NORTH);
        add(conversation, BorderLayout.CENTER);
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
        chatArea.setEditable(false);
        chatArea.setBackground(Color.WHITE);
        chatArea.setForeground(ChatTheme.INK);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chatArea.setBorder(new EmptyBorder(18, 20, 18, 20));
        chatArea.setSelectionColor(new Color(0xDCEFE7));
    }

    private JScrollPane createConversationPane() {
        JScrollPane conversation = new JScrollPane(chatArea);
        conversation.setBorder(BorderFactory.createEmptyBorder());
        conversation.getViewport().setBackground(Color.WHITE);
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
        SwingUtilities.invokeLater(() -> renderer.append(message));
    }

    private void appendStatus(String status) {
        SwingUtilities.invokeLater(() -> {
            boolean active = connection.isConnected();
            header.setStatus(status, active);
            renderer.append("[CLIENT] " + status);
            composer.setEnabled(active);
            if (active) composer.requestInputFocus();
        });
    }
}
