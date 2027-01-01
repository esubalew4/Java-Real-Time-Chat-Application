package client.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

/** Header panel and connection status label. */
public class ChatHeader extends JPanel {
    private final JLabel connectionLabel = new JLabel("Connecting...");
        private final JButton leaveButton = new ChatComponents.RoundedButton(
            "Leave chat", new Color(0xD93025));

    public ChatHeader(String displayName, Runnable onLeave) {
        super(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE8EDF2)),
                new EmptyBorder(16, 20, 16, 20)));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titlePanel.setOpaque(false);
        JLabel title = new JLabel("Team chat");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(ChatTheme.INK);
        JLabel name = new JLabel(displayName);
        name.setFont(new Font("Segoe UI", Font.BOLD, 19));
        name.setForeground(ChatTheme.GREEN);
        titlePanel.add(title);
        titlePanel.add(name);

        connectionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        connectionLabel.setForeground(ChatTheme.MUTED);
        connectionLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        leaveButton.setEnabled(false);
        leaveButton.addActionListener(event -> onLeave.run());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(connectionLabel);
        actions.add(leaveButton);

        add(titlePanel, BorderLayout.WEST);
        add(actions, BorderLayout.EAST);
    }

    public void setStatus(String status, boolean connected) {
        connectionLabel.setText(status);
        connectionLabel.setForeground(connected ? ChatTheme.GREEN : ChatTheme.MUTED);
        leaveButton.setEnabled(connected);
    }
}
