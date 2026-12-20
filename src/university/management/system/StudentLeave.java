package university.management.system;

import university.management.system.db.UniversityRepository;
import university.management.system.ui.DatePicker;
import university.management.system.ui.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class StudentLeave extends JFrame {
    private final UniversityRepository repo = UniversityRepository.getInstance();
    private final JComboBox<String> rollBox = new JComboBox<>();
    private final JLabel nameLabel = new JLabel("-");
    private final DatePicker datePicker = new DatePicker(LocalDate.now());
    private final JComboBox<String> durationBox = new JComboBox<>(new String[]{"Full Day", "Half Day"});
    private final JTextArea reasonArea = new JTextArea(4, 20);

    public StudentLeave() {
        UiTheme.setupDialogFrame(this, "Apply Leave (Student)", 520, 480);
        setLayout(new BorderLayout());

        add(UiTheme.createHeaderPanel("Apply Leave — Student", "Submit a student leave request for review"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 28, 20, 28));

        rollBox.setBackground(Color.WHITE);
        durationBox.setBackground(Color.WHITE);
        reasonArea.setFont(UiTheme.FONT_BODY);
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        reasonArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(6, 8, 6, 8)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        addRow(form, g, 0, "Roll Number *", rollBox);
        addRow(form, g, 1, "Student Name", nameLabel);
        addRow(form, g, 2, "Date *", datePicker);
        addRow(form, g, 3, "Duration *", durationBox);
        addRow(form, g, 4, "Reason", new JScrollPane(reasonArea));

        add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(UiTheme.BG_LIGHT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER));

        JButton submitBtn = UiTheme.primaryButton("Submit Leave");
        JButton cancelBtn = UiTheme.neutralButton("Cancel");
        submitBtn.addActionListener(e -> submit());
        cancelBtn.addActionListener(e -> dispose());
        footer.add(cancelBtn);
        footer.add(submitBtn);
        add(footer, BorderLayout.SOUTH);

        rollBox.addActionListener(e -> updateStudentName());
        List<String> rolls = repo.getStudentRollNumbers();
        for (String r : rolls) {
            rollBox.addItem(r);
        }
        if (rolls.isEmpty()) {
            submitBtn.setEnabled(false);
            UiTheme.showInfo(this, "No students found. Add a student first.");
        }

        setVisible(true);
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String label, JComponent comp) {
        g.gridy = row;
        g.gridx = 0; g.weightx = 0.0;
        p.add(UiTheme.formLabel(label), g);
        g.gridx = 1; g.weightx = 1.0;
        p.add(comp, g);
    }

    private void updateStudentName() {
        String roll = (String) rollBox.getSelectedItem();
        if (roll == null) {
            nameLabel.setText("-");
            return;
        }
        Map<String, String> s = repo.getStudentByRollNo(roll);
        nameLabel.setText(s != null ? s.getOrDefault("name", "-") : "-");
    }

    private void submit() {
        String roll = (String) rollBox.getSelectedItem();
        String date = datePicker.getText();
        String duration = (String) durationBox.getSelectedItem();
        String reason = reasonArea.getText().trim();

        if (roll == null || roll.isEmpty()) {
            UiTheme.showWarning(this, "Please select a roll number.");
            return;
        }
        if (date.isEmpty()) {
            UiTheme.showWarning(this, "Please select a leave date.");
            return;
        }

        try {
            repo.addStudentLeave(roll, date, duration, reason);
            UiTheme.showInfo(this, "Leave request submitted (Status: Pending).");
            dispose();
        } catch (Exception ex) {
            UiTheme.showError(this, "Failed to submit leave: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(StudentLeave::new);
    }
}
