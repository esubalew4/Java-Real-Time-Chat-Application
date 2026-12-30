package client;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.util.function.Consumer;

/** Message input and send controls. */
public class ChatComposer extends JPanel {
    private final ChatComponents.PromptTextField messageField =
            new ChatComponents.PromptTextField("Write a message...");
    private final JButton sendButton =
            new ChatComponents.RoundedButton("Send");

    public ChatComposer(Consumer<String> onSend, Runnable onQuit) {
        super(new BorderLayout(12, 0));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xE8EDF2)),
                new EmptyBorder(14, 18, 14, 18)));
        add(messageField, BorderLayout.CENTER);
        add(sendButton, BorderLayout.EAST);

        setEnabled(false);
        sendButton.addActionListener(event -> send(onSend, onQuit));
        messageField.addActionListener(event -> send(onSend, onQuit));
    }

    private void send(Consumer<String> onSend, Runnable onQuit) {
        String message = messageField.getText().trim();
        if (message.isEmpty()) return;
        if ("/quit".equalsIgnoreCase(message)) {
            onQuit.run();
        } else {
            onSend.accept(message);
            messageField.setText("");
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (sendButton != null) sendButton.setEnabled(enabled);
        if (messageField != null) messageField.setEnabled(enabled);
    }

    public void requestInputFocus() {
        messageField.requestFocusInWindow();
    }
}
