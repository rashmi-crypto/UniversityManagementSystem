package university.management.system;

import university.management.system.db.AcademicUtils;
import university.management.system.db.UniversityRepository;
import university.management.system.ui.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class updateStudent extends JFrame {
    private final UniversityRepository repo = UniversityRepository.getInstance();
    private final Runnable onUpdated;

    private final JComboBox<String> rollBox = new JComboBox<>();
    private final JLabel lblName = valueLabel();
    private final JLabel lblFather = valueLabel();
    private final JLabel lblRoll = valueLabel();
    private final JLabel lblDob = valueLabel();
    private final JLabel lblM10 = valueLabel();
    private final JLabel lblM12 = valueLabel();

    private final JTextField textAddress = UiTheme.textField();
    private final JTextField textPhone = UiTheme.textField();
    private final JTextField textEmail = UiTheme.textField();
    private final JTextField textAadhar = UiTheme.textField();
    private final JComboBox<String> courseBox = new JComboBox<>();
    private final JComboBox<String> branchBox = new JComboBox<>();
    private final JButton updateBtn;

    public updateStudent() {
        this(null, null);
    }

    public updateStudent(String initialRollNo) {
        this(initialRollNo, null);
    }

    public updateStudent(String initialRollNo, Runnable onUpdated) {
        this.onUpdated = onUpdated;
        UiTheme.setupDialogFrame(this, "Update Student Details", 820, 620);
        setLayout(new BorderLayout());

        add(UiTheme.createHeaderPanel("Update Student Details", "Modify contact information, Aadhar, course, or branch"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(18, 32, 18, 32));

        JPanel selector = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        selector.setOpaque(false);
        selector.add(UiTheme.formLabel("Select Roll Number:"));
        rollBox.setPreferredSize(new Dimension(220, 30));
        rollBox.setBackground(Color.WHITE);
        selector.add(rollBox);
        body.add(selector, BorderLayout.NORTH);

        List<String> courses = repo.getCourseNames();
        for (String c : courses) {
            courseBox.addItem(c);
        }
        courseBox.setEditable(true);
        courseBox.setBackground(Color.WHITE);

        branchBox.setEditable(true);
        branchBox.setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 10, 8, 10);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        addPair(form, g, 0, "Name", lblName, "Father's Name", lblFather);
        addPair(form, g, 1, "Roll Number", lblRoll, "Date of Birth", lblDob);
        addPair(form, g, 2, "Address *", textAddress, "Phone *", textPhone);
        addPair(form, g, 3, "Email *", textEmail, "Class X (%)", lblM10);
        addPair(form, g, 4, "Class XII (%)", lblM12, "Aadhar Number *", textAadhar);
        addPair(form, g, 5, "Course *", courseBox, "Branch *", branchBox);
        body.add(form, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        footer.setBackground(UiTheme.BG_LIGHT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER));
        updateBtn = UiTheme.primaryButton("Update Details");
        JButton cancelBtn = UiTheme.neutralButton("Cancel");
        updateBtn.addActionListener(e -> saveUpdate());
        cancelBtn.addActionListener(e -> dispose());
        footer.add(cancelBtn);
        footer.add(updateBtn);
        add(footer, BorderLayout.SOUTH);

        courseBox.addActionListener(e -> refreshBranches(null));
        rollBox.addActionListener(e -> loadSelectedStudent());

        List<String> rolls = repo.getStudentRollNumbers();
        for (String r : rolls) {
            rollBox.addItem(r);
        }

        if (rolls.isEmpty()) {
            updateBtn.setEnabled(false);
            UiTheme.showInfo(this, "No students found in the database yet.");
        } else if (initialRollNo != null && rolls.contains(initialRollNo)) {
            rollBox.setSelectedItem(initialRollNo);
        } else {
            rollBox.setSelectedIndex(0);
        }

        setVisible(true);
    }

    private static JLabel valueLabel() {
        JLabel l = new JLabel("-");
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        l.setForeground(UiTheme.TEXT_MUTED);
        return l;
    }

    private void addPair(JPanel panel, GridBagConstraints g, int row,
                         String l1, JComponent c1, String l2, JComponent c2) {
        g.gridy = row;
        g.gridx = 0; g.weightx = 0.0;
        panel.add(UiTheme.formLabel(l1), g);
        g.gridx = 1; g.weightx = 0.5;
        panel.add(c1, g);
        g.gridx = 2; g.weightx = 0.0;
        panel.add(UiTheme.formLabel(l2), g);
        g.gridx = 3; g.weightx = 0.5;
        panel.add(c2, g);
    }

    private void refreshBranches(String keepValue) {
        String course = courseBox.getSelectedItem() == null ? "" : courseBox.getSelectedItem().toString();
        branchBox.removeAllItems();
        for (String b : repo.getBranchesForCourse(course)) {
            branchBox.addItem(b);
        }
        if (keepValue != null && !keepValue.isEmpty()) {
            branchBox.setSelectedItem(keepValue);
        }
    }

    private void loadSelectedStudent() {
        String roll = (String) rollBox.getSelectedItem();
        if (roll == null) {
            return;
        }
        Map<String, String> s = repo.getStudentByRollNo(roll);
        if (s == null) {
            return;
        }
        lblName.setText(s.getOrDefault("name", ""));
        lblFather.setText(s.getOrDefault("fname", ""));
        lblRoll.setText(s.getOrDefault("rollno", ""));
        lblDob.setText(s.getOrDefault("dob", ""));
        lblM10.setText(s.getOrDefault("class_x", ""));
        lblM12.setText(s.getOrDefault("class_xii", ""));
        textAddress.setText(s.getOrDefault("address", ""));
        textPhone.setText(s.getOrDefault("phone", ""));
        textEmail.setText(s.getOrDefault("email", ""));
        textAadhar.setText(s.getOrDefault("aadhar", ""));

        String course = s.getOrDefault("course", "");
        String branch = s.getOrDefault("branch", "");
        courseBox.setSelectedItem(course);
        refreshBranches(branch);
    }

    private void saveUpdate() {
        String roll = lblRoll.getText().trim();
        String address = textAddress.getText().trim();
        String phone = textPhone.getText().trim();
        String email = textEmail.getText().trim();
        String aadhar = textAadhar.getText().trim();
        String course = courseBox.getSelectedItem() == null ? "" : courseBox.getSelectedItem().toString().trim();
        String branch = branchBox.getSelectedItem() == null ? "" : branchBox.getSelectedItem().toString().trim();

        if (address.isEmpty() || course.isEmpty() || branch.isEmpty()) {
            UiTheme.showWarning(this, "Address, Course, and Branch cannot be empty.");
            return;
        }
        if (!AcademicUtils.isValidPhone(phone)) {
            UiTheme.showWarning(this, "Please enter a valid 10–12 digit phone number.");
            return;
        }
        if (!AcademicUtils.isValidEmail(email)) {
            UiTheme.showWarning(this, "Please enter a valid email address.");
            return;
        }
        if (!AcademicUtils.isValidAadhar(aadhar)) {
            UiTheme.showWarning(this, "Aadhar number must be exactly 12 digits.");
            return;
        }

        try {
            boolean ok = repo.updateStudent(roll, address, phone, email, aadhar, course, branch);
            if (ok) {
                UiTheme.showInfo(this, "Student details updated successfully.");
                if (onUpdated != null) {
                    onUpdated.run();
                }
                dispose();
            } else {
                UiTheme.showError(this, "Could not find student record: " + roll);
            }
        } catch (Exception ex) {
            UiTheme.showError(this, "Update failed: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(updateStudent::new);
    }
}
