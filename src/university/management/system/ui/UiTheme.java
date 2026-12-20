package university.management.system.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.net.URL;

/**
 * Shared visual theme, typography, button styling, and UX helpers for the Swing UI.
 */
public final class UiTheme {
    public static final Color PRIMARY = new Color(30, 58, 138);       // Deep navy
    public static final Color PRIMARY_LIGHT = new Color(59, 130, 246); // Crisp blue
    public static final Color ACCENT = new Color(16, 185, 129);        // Emerald
    public static final Color WARNING = new Color(245, 158, 11);       // Amber
    public static final Color DANGER = new Color(220, 38, 38);         // Red
    public static final Color BG_LIGHT = new Color(244, 246, 250);     // Soft slate background
    public static final Color CARD_BG = Color.WHITE;
    public static final Color TEXT_DARK = new Color(17, 24, 39);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color ROW_ALT = new Color(248, 250, 252);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);

    private UiTheme() {
    }

    public static void applySystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("Button.font", FONT_LABEL);
    }

    public static JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(FONT_LABEL);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setBorder(new EmptyBorder(7, 16, 7, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton primaryButton(String text) {
        return createButton(text, PRIMARY, Color.WHITE);
    }

    public static JButton successButton(String text) {
        return createButton(text, ACCENT, Color.WHITE);
    }

    public static JButton dangerButton(String text) {
        return createButton(text, DANGER, Color.WHITE);
    }

    public static JButton neutralButton(String text) {
        JButton b = createButton(text, new Color(226, 232, 240), TEXT_DARK);
        return b;
    }

    public static JPanel createHeaderPanel(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_TITLE);
        titleLbl.setForeground(Color.WHITE);
        header.add(titleLbl, BorderLayout.NORTH);

        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel subLbl = new JLabel(subtitle);
            subLbl.setFont(FONT_SMALL);
            subLbl.setForeground(new Color(219, 234, 254));
            header.add(subLbl, BorderLayout.SOUTH);
        }
        return header;
    }

    public static JLabel formLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(TEXT_DARK);
        return l;
    }

    public static JTextField textField() {
        JTextField tf = new JTextField();
        tf.setFont(FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return tf;
    }

    public static ImageIcon loadIcon(String resourcePath, int width, int height) {
        URL url = ClassLoader.getSystemResource(resourcePath);
        if (url == null) {
            return null;
        }
        ImageIcon raw = new ImageIcon(url);
        if (width <= 0 || height <= 0) {
            return raw;
        }
        Image scaled = raw.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    public static void installEscapeClose(JFrame frame) {
        frame.getRootPane().registerKeyboardAction(
                e -> frame.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    public static void setupDialogFrame(JFrame frame, String title, int width, int height) {
        frame.setTitle(title);
        frame.setSize(width, height);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.getContentPane().setBackground(BG_LIGHT);
        installEscapeClose(frame);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Validation", JOptionPane.WARNING_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message, String title) {
        return JOptionPane.showConfirmDialog(
                parent, message, title, JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE
        ) == JOptionPane.YES_OPTION;
    }
}
