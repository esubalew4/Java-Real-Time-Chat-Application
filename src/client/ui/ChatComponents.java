package client.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

/** Custom Swing controls used by the chat window. */
public final class ChatComponents {
    private ChatComponents() { }

    public static class PromptTextField extends JTextField {
        private final String prompt;

        public PromptTextField(String prompt) {
            this.prompt = prompt;
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setForeground(ChatTheme.INK);
            setCaretColor(ChatTheme.INK);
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
                g.setColor(ChatTheme.MUTED);
                Insets insets = getInsets();
                g.setFont(getFont());
                g.drawString(prompt, insets.left, getHeight() / 2
                        + g.getFontMetrics().getAscent() / 2 - 1);
                g.dispose();
            }
        }
    }

    public static class RoundedButton extends JButton {
        private final Color baseColor;

        public RoundedButton(String text) {
            this(text, ChatTheme.GREEN);
        }

        public RoundedButton(String text, Color baseColor) {
            super(text);
            this.baseColor = baseColor;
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
                Color background = !isEnabled() ? new Color(0xC9C9C9)
                    : getModel().isPressed() ? baseColor.darker()
                    : getModel().isRollover() ? baseColor.brighter() : baseColor;
            g.setColor(background);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    public static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int radius;

        public RoundedBorder(Color color, int radius) {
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
