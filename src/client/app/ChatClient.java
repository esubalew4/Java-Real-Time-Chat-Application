package client.app;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Application entry point for the Swing chat client. */
public class ChatClient {
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 5555;
        String suppliedName = args.length > 2 ? args[2] : null;

        SwingUtilities.invokeLater(() -> {
            String name = suppliedName;
            if (name == null || name.isBlank()) {
                name = JOptionPane.showInputDialog(
                        null, "Enter your display name:",
                        "Connect to Company Chat", JOptionPane.QUESTION_MESSAGE);
            }
            if (name == null || name.isBlank()) return;

            new ChatClientUI(host, port, name.trim()).setVisible(true);
        });
    }
}
