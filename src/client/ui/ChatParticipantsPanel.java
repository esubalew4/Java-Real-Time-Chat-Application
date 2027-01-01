package client.ui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

/** Displays the server's current list of connected chat users. */
public class ChatParticipantsPanel extends JPanel {
    private final JLabel countLabel = new JLabel("0 online");
    private final JPanel usersList = new JPanel();

    public ChatParticipantsPanel() {
        super(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(0xE7ECF1)),
                new EmptyBorder(18, 12, 14, 12)));
            setPreferredSize(new Dimension(155, 0));

        JLabel title = new JLabel("People here");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(ChatTheme.INK);

        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        countLabel.setForeground(ChatTheme.MUTED);

        JPanel heading = new JPanel(new BorderLayout(0, 5));
        heading.setOpaque(false);
        heading.add(title, BorderLayout.NORTH);
        heading.add(countLabel, BorderLayout.SOUTH);
        add(heading, BorderLayout.NORTH);

        usersList.setOpaque(false);
        usersList.setLayout(new javax.swing.BoxLayout(usersList, javax.swing.BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(usersList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
        add(scrollPane, BorderLayout.CENTER);

        updateUsers(List.of());
    }

    public void updateUsers(List<String> usernames) {
        usersList.removeAll();
        countLabel.setText(usernames.size() + (usernames.size() == 1
                ? " person online" : " people online"));

        for (String username : usernames) {
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);
            row.setBorder(new EmptyBorder(5, 0, 5, 0));

            JLabel indicator = new JLabel("●", SwingConstants.CENTER);
            indicator.setFont(new Font("Segoe UI", Font.BOLD, 10));
            indicator.setForeground(ChatTheme.GREEN);
            JLabel name = new JLabel(username);
            name.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            name.setForeground(ChatTheme.INK);
            name.setToolTipText(username);
            row.add(indicator, BorderLayout.WEST);
            row.add(name, BorderLayout.CENTER);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            usersList.add(row);
        }

        usersList.revalidate();
        usersList.repaint();
    }
}