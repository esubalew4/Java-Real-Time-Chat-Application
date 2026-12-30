package client;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

/** Header panel and connection status label. */
public class ChatHeader extends JPanel {
    private final JLabel connectionLabel = new JLabel("Connecting...");

    public ChatHeader() {
        super(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE8EDF2)),
                new EmptyBorder(16, 20, 16, 20)));

        JLabel title = new JLabel("Team chat");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(ChatTheme.INK);

        connectionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        connectionLabel.setForeground(ChatTheme.MUTED);
        connectionLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        add(title, BorderLayout.WEST);
        add(connectionLabel, BorderLayout.EAST);
    }

    public void setStatus(String status, boolean connected) {
        connectionLabel.setText(status);
        connectionLabel.setForeground(connected ? ChatTheme.GREEN : ChatTheme.MUTED);
    }
}
