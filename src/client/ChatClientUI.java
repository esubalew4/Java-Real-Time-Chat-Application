package client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Swing presentation layer. It does not perform blocking socket operations. */
public class ChatClientUI extends JFrame {
    private final JTextArea chatArea = new JTextArea();
    private final JTextField messageField = new JTextField();
    private final JButton sendButton = new JButton("Send");
    private final ServerConnection connection;

    public ChatClientUI(String host, int port, String displayName) {
        super("Company LAN Chat - " + displayName);
        connection = new ServerConnection(this::appendMessage, this::appendStatus);

        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setSize(650, 460);
        setLocationByPlatform(true);

        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        bottom.add(messageField, BorderLayout.CENTER);
        bottom.add(sendButton, BorderLayout.EAST);

        add(new JScrollPane(chatArea), BorderLayout.CENTER);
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
            chatArea.append(message + System.lineSeparator());
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }

    private void appendStatus(String status) {
        SwingUtilities.invokeLater(() -> {
            chatArea.append("[CLIENT] " + status + System.lineSeparator());
            boolean active = connection.isConnected();
            sendButton.setEnabled(active);
            messageField.setEnabled(active);
            if (active) messageField.requestFocusInWindow();
        });
    }
}
