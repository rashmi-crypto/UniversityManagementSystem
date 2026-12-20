package university.management.system;

import university.management.system.db.UniversityRepository;
import university.management.system.ui.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class About extends JFrame {
    public About() {
        UiTheme.setupDialogFrame(this, "About — University Management System", 680, 440);
        setLayout(new BorderLayout());

        add(UiTheme.createHeaderPanel("About University Management System", "Version 2.0 — Complete Edition"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JLabel univ = new JLabel("<html><b>A.V Technical University</b></html>");
        univ.setFont(new Font("Segoe UI", Font.BOLD, 22));
        univ.setForeground(UiTheme.PRIMARY);
        univ.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel("<html><br>Complete desktop portal for managing students, faculty, "
                + "attendance, leave approvals, examinations, marksheets, courses, and fee records.<br><br>"
                + "<b>Active Storage:</b> " + UniversityRepository.getInstance().getModeLabel() + "<br><br>"
                + "<b>Features:</b> Dual-mode storage (Local CSV &amp; MySQL 8+), salted password hashing, "
                + "printable marksheets, interactive calendar picker, and live dashboard analytics.<br><br>"
                + "<b>Original Project:</b> Techcoder A.V (techcoderav@gmail.com)</html>");
        desc.setFont(UiTheme.FONT_BODY);
        desc.setForeground(UiTheme.TEXT_DARK);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(univ);
        info.add(desc);
        body.add(info, BorderLayout.CENTER);

        ImageIcon icon = UiTheme.loadIcon("icon/about.png", 210, 150);
        if (icon != null) {
            JLabel img = new JLabel(icon);
            img.setVerticalAlignment(SwingConstants.TOP);
            body.add(img, BorderLayout.EAST);
        }

        add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(UiTheme.BG_LIGHT);
        footer.setBorder(new EmptyBorder(8, 16, 10, 16));
        JButton closeBtn = UiTheme.primaryButton("Close");
        closeBtn.addActionListener(e -> dispose());
        footer.add(closeBtn);
        add(footer, BorderLayout.SOUTH);

        setVisible(true);
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(About::new);
    }
}
