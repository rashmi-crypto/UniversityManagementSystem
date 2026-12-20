package university.management.system;

import university.management.system.db.AcademicUtils;
import university.management.system.db.UniversityRepository;
import university.management.system.ui.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class EnterMarks extends JFrame {
    private final UniversityRepository repo = UniversityRepository.getInstance();

    private final JComboBox<String> rollBox = new JComboBox<>();
    private final JComboBox<String> semesterBox = new JComboBox<>(UniversityRepository.SEMESTERS);
    private final JLabel studentInfoLabel = new JLabel("-");
    private final JTextField[] subjects = new JTextField[5];
    private final JTextField[] marks = new JTextField[5];

    public EnterMarks() {
        UiTheme.setupDialogFrame(this, "Enter Examination Marks", 900, 560);
        setLayout(new BorderLayout());

        add(UiTheme.createHeaderPanel("Enter Marks of Student", "Record or update 5 subject marks (0–100) for any semester"), BorderLayout.NORTH);

        JPanel main = new JPanel(new BorderLayout(20, 0));
        main.setBackground(Color.WHITE);
        main.setBorder(new EmptyBorder(20, 28, 20, 28));

        JPanel formSide = new JPanel(new BorderLayout(0, 14));
        formSide.setOpaque(false);

        JPanel top = new JPanel(new GridBagLayout());
        top.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        rollBox.setBackground(Color.WHITE);
        semesterBox.setBackground(Color.WHITE);

        g.gridx = 0; g.gridy = 0; g.weightx = 0; top.add(UiTheme.formLabel("Roll Number:"), g);
        g.gridx = 1; g.weightx = 1; top.add(rollBox, g);
        g.gridx = 0; g.gridy = 1; g.weightx = 0; top.add(UiTheme.formLabel("Student:"), g);
        g.gridx = 1; g.weightx = 1; studentInfoLabel.setForeground(UiTheme.TEXT_MUTED); top.add(studentInfoLabel, g);
        g.gridx = 0; g.gridy = 2; g.weightx = 0; top.add(UiTheme.formLabel("Semester:"), g);
        g.gridx = 1; g.weightx = 1; top.add(semesterBox, g);

        formSide.add(top, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(6, 2, 12, 10));
        grid.setOpaque(false);
        grid.add(UiTheme.formLabel("Subject Name"));
        grid.add(UiTheme.formLabel("Marks Obtained (0–100)"));

        for (int i = 0; i < 5; i++) {
            subjects[i] = UiTheme.textField();
            marks[i] = UiTheme.textField();
            grid.add(subjects[i]);
            grid.add(marks[i]);
        }
        formSide.add(grid, BorderLayout.CENTER);
        main.add(formSide, BorderLayout.CENTER);

        ImageIcon icon = UiTheme.loadIcon("icon/exam.png", 280, 220);
        if (icon != null) {
            JLabel img = new JLabel(icon);
            img.setVerticalAlignment(SwingConstants.CENTER);
            main.add(img, BorderLayout.EAST);
        }

        add(main, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        footer.setBackground(UiTheme.BG_LIGHT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER));

        JButton submitBtn = UiTheme.primaryButton("Save Marks");
        JButton clearBtn = UiTheme.neutralButton("Clear");
        JButton cancelBtn = UiTheme.neutralButton("Cancel");

        submitBtn.addActionListener(e -> save());
        clearBtn.addActionListener(e -> clearFields());
        cancelBtn.addActionListener(e -> dispose());

        footer.add(clearBtn);
        footer.add(cancelBtn);
        footer.add(submitBtn);
        add(footer, BorderLayout.SOUTH);

        rollBox.addActionListener(e -> loadExisting());
        semesterBox.addActionListener(e -> loadExisting());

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

    private void clearFields() {
        for (int i = 0; i < 5; i++) {
            subjects[i].setText("");
            marks[i].setText("");
        }
    }

    private void loadExisting() {
        String roll = (String) rollBox.getSelectedItem();
        String sem = (String) semesterBox.getSelectedItem();
        if (roll == null || sem == null) {
            return;
        }
        Map<String, String> student = repo.getStudentByRollNo(roll);
        if (student != null) {
            studentInfoLabel.setText(student.getOrDefault("name", "") + " (" + student.getOrDefault("course", "") + ")");
        } else {
            studentInfoLabel.setText("-");
        }

        Map<String, String> subRec = repo.getSubjectRecord(roll, sem);
        Map<String, String> mrkRec = repo.getMarksRecord(roll, sem);
        for (int i = 0; i < 5; i++) {
            subjects[i].setText(subRec != null ? subRec.getOrDefault("subj" + (i + 1), "") : "");
            marks[i].setText(mrkRec != null ? mrkRec.getOrDefault("mrk" + (i + 1), "") : "");
        }
    }

    private void save() {
        String roll = (String) rollBox.getSelectedItem();
        String sem = (String) semesterBox.getSelectedItem();
        if (roll == null || sem == null) {
            UiTheme.showWarning(this, "Please select a student and semester.");
            return;
        }

        String[] subVals = new String[5];
        String[] mrkVals = new String[5];
        for (int i = 0; i < 5; i++) {
            String s = subjects[i].getText().trim();
            String m = marks[i].getText().trim();
            if (s.isEmpty() || m.isEmpty()) {
                UiTheme.showWarning(this, "Please enter both subject name and marks for row " + (i + 1) + ".");
                return;
            }
            Integer parsed = AcademicUtils.parseMark(m);
            if (parsed == null) {
                UiTheme.showWarning(this, "Marks for \"" + s + "\" must be a whole number between 0 and 100.");
                return;
            }
            subVals[i] = s;
            mrkVals[i] = String.valueOf(parsed);
        }

        if (repo.hasMarks(roll, sem)) {
            if (!UiTheme.confirm(this, "Marks already exist for " + roll + " (" + sem + "). Overwrite them?", "Overwrite Marks")) {
                return;
            }
        }

        try {
            repo.saveMarks(roll, sem, subVals, mrkVals);
            UiTheme.showInfo(this, "Marks saved successfully for " + roll + " — " + sem + ".");
            dispose();
        } catch (Exception ex) {
            UiTheme.showError(this, "Failed to save marks: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(EnterMarks::new);
    }
}
