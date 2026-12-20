package university.management.system;

import university.management.system.db.UniversityRepository;
import university.management.system.ui.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Login extends JFrame implements ActionListener {
    private final JTextField textFieldName;
    private final JPasswordField passwordField;
    private final JCheckBox showPassword;
    private final JButton loginButton;
    private final JButton cancelButton;
    private final UniversityRepository repo = UniversityRepository.getInstance();

    public Login() {
        setTitle("Login — University Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(660, 360);
        setLocationRelativeTo(null);

        JLayeredPane layered = new JLayeredPane();
        layered.setPreferredSize(new Dimension(660, 360));

        ImageIcon bgIcon = UiTheme.loadIcon("icon/loginback.png", 660, 360);
        if (bgIcon != null) {
            JLabel bg = new JLabel(bgIcon);
            bg.setBounds(0, 0, 660, 360);
            layered.add(bg, JLayeredPane.DEFAULT_LAYER);
        } else {
            JPanel fallbackBg = new JPanel();
            fallbackBg.setBackground(UiTheme.BG_LIGHT);
            fallbackBg.setBounds(0, 0, 660, 360);
            layered.add(fallbackBg, JLayeredPane.DEFAULT_LAYER);
        }

        // Semi-transparent white form card for crisp readability
        JPanel card = new JPanel(null);
        card.setBackground(new Color(255, 255, 255, 238));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER, 1),
                new EmptyBorder(10, 10, 10, 10)
        ));
        card.setBounds(28, 28, 360, 290);

        JLabel title = new JLabel("Welcome Back");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(UiTheme.PRIMARY);
        title.setBounds(24, 16, 260, 30);
        card.add(title);

        JLabel subtitle = new JLabel("Sign in to A.V Technical University Portal");
        subtitle.setFont(UiTheme.FONT_SMALL);
        subtitle.setForeground(UiTheme.TEXT_MUTED);
        subtitle.setBounds(24, 46, 300, 18);
        card.add(subtitle);

        JLabel labelName = UiTheme.formLabel("Username");
        labelName.setBounds(24, 80, 120, 20);
        card.add(labelName);

        textFieldName = UiTheme.textField();
        textFieldName.setBounds(24, 102, 310, 32);
        card.add(textFieldName);

        JLabel labelPass = UiTheme.formLabel("Password");
        labelPass.setBounds(24, 144, 120, 20);
        card.add(labelPass);

        passwordField = new JPasswordField();
        passwordField.setFont(UiTheme.FONT_BODY);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(5, 8, 5, 8)
        ));
        passwordField.setBounds(24, 166, 310, 32);
        card.add(passwordField);

        showPassword = new JCheckBox("Show password");
        showPassword.setOpaque(false);
        showPassword.setFont(UiTheme.FONT_SMALL);
        showPassword.setForeground(UiTheme.TEXT_MUTED);
        showPassword.setBounds(24, 200, 140, 22);
        showPassword.addActionListener(e -> passwordField.setEchoChar(showPassword.isSelected() ? (char) 0 : '•'));
        card.add(showPassword);

        loginButton = UiTheme.primaryButton("Login");
        loginButton.setBounds(24, 228, 148, 34);
        loginButton.addActionListener(this);
        card.add(loginButton);

        cancelButton = UiTheme.neutralButton("Exit");
        cancelButton.setBounds(186, 228, 148, 34);
        cancelButton.addActionListener(this);
        card.add(cancelButton);

        if (!repo.isMySqlMode()) {
            JLabel hint = new JLabel("Local mode default: admin / admin");
            hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            hint.setForeground(UiTheme.TEXT_MUTED);
            hint.setBounds(24, 266, 300, 18);
            card.add(hint);
        }

        layered.add(card, JLayeredPane.PALETTE_LAYER);

        ImageIcon sideIcon = UiTheme.loadIcon("icon/second.png", 190, 190);
        if (sideIcon != null) {
            JLabel img = new JLabel(sideIcon);
            img.setBounds(430, 78, 190, 190);
            layered.add(img, JLayeredPane.PALETTE_LAYER);
        }

        setContentPane(layered);
        getRootPane().setDefaultButton(loginButton);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            String username = textFieldName.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                UiTheme.showWarning(this, "Please enter both username and password.");
                return;
            }

            try {
                if (repo.authenticate(username, password)) {
                    dispose();
                    new main_class(username);
                } else {
                    UiTheme.showError(this, "Invalid username or password.");
                    passwordField.setText("");
                    passwordField.requestFocusInWindow();
                }
            } catch (Exception ex) {
                UiTheme.showError(this, "Login error: " + ex.getMessage());
            }
        } else {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(Login::new);
    }
}
