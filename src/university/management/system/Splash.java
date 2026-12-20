package university.management.system;

import university.management.system.ui.UiTheme;

import javax.swing.*;
import java.awt.*;

public class Splash extends JFrame {
    public Splash() {
        setTitle("University Management System");
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createLineBorder(UiTheme.PRIMARY, 2));

        ImageIcon icon = UiTheme.loadIcon("icon/first.png", 900, 520);
        JLabel img = icon != null ? new JLabel(icon) : new JLabel("A.V Technical University", SwingConstants.CENTER);
        content.add(img, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(10, 6));
        footer.setBackground(UiTheme.PRIMARY);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 18, 12, 18));

        JLabel title = new JLabel("A.V Technical University — Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JProgressBar progress = new JProgressBar(0, 100);
        progress.setStringPainted(false);
        progress.setForeground(UiTheme.ACCENT);
        progress.setBackground(new Color(59, 130, 246));
        progress.setPreferredSize(new Dimension(220, 8));
        progress.setBorderPainted(false);

        footer.add(title, BorderLayout.WEST);
        footer.add(progress, BorderLayout.EAST);
        content.add(footer, BorderLayout.SOUTH);

        setContentPane(content);
        setSize(900, 570);
        setLocationRelativeTo(null);
        setVisible(true);

        Timer timer = new Timer(18, null);
        final int[] value = {0};
        timer.addActionListener(e -> {
            value[0] += 2;
            progress.setValue(Math.min(100, value[0]));
            if (value[0] >= 100) {
                timer.stop();
                dispose();
                new Login();
            }
        });
        timer.start();
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(Splash::new);
    }
}
