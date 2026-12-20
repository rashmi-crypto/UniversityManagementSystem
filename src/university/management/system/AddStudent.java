package university.management.system;

import university.management.system.db.AcademicUtils;
import university.management.system.db.UniversityRepository;
import university.management.system.ui.DatePicker;
import university.management.system.ui.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AddStudent extends JFrame {
    private final UniversityRepository repo = UniversityRepository.getInstance();
    private final Runnable onSaved;

    private final JTextField textName = UiTheme.textField();
    private final JTextField textFather = UiTheme.textField();
    private final JLabel lblRollNo = new JLabel();
    private final DatePicker dobPicker = new DatePicker(LocalDate.of(2005, 1, 1));
    private final JTextField textAddress = UiTheme.textField();
    private final JTextField textPhone = UiTheme.textField();
    private final JTextField textEmail = UiTheme.textField();
    private final JTextField textM10 = UiTheme.textField();
    private final JTextField textM12 = UiTheme.textField();
    private final JTextField textAadhar = UiTheme.textField();
    private final JComboBox<String> courseBox;
    private final JComboBox<String> branchBox;

    public AddStudent() {
        this(null);
    }

    public AddStudent(Runnable onSaved) {
        this.onSaved = onSaved;
        UiTheme.setupDialogFrame(this, "New Student Registration", 820, 620);
        setLayout(new BorderLayout());

        add(UiTheme.createHeaderPanel("New Student Details", "Register a new student record in the university directory"), BorderLayout.NORTH);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(24, 32, 24, 32));

        String generatedRoll = repo.generateUniqueRollNo();
        lblRollNo.setText(generatedRoll);
        lblRollNo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblRollNo.setForeground(UiTheme.PRIMARY);

        List<String> courses = repo.getCourseNames();
        courseBox = new JComboBox<>(courses.toArray(new String[0]));
        courseBox.setBackground(Color.WHITE);

        branchBox = new JComboBox<>();
        branchBox.setBackground(Color.WHITE);
        refreshBranches();
        courseBox.addActionListener(e -> refreshBranches());

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 10, 8, 10);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        addPair(card, g, 0, "Full Name *", textName, "Father's Name *", textFather);
        addPair(card, g, 1, "Roll Number (Auto)", lblRollNo, "Date of Birth *", dobPicker);
        addPair(card, g, 2, "Address *", textAddress, "Phone (10-12 digits) *", textPhone);
        addPair(card, g, 3, "Email Address *", textEmail, "Class X (%) *", textM10);
        addPair(card, g, 4, "Class XII (%) *", textM12, "Aadhar Number (12 digits) *", textAadhar);
        addPair(card, g, 5, "Course *", courseBox, "Branch *", branchBox);

        JScrollPane scroll = new JScrollPane(card);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        footer.setBackground(UiTheme.BG_LIGHT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER));

        JButton submitBtn = UiTheme.primaryButton("Save Student");
        JButton cancelBtn = UiTheme.neutralButton("Cancel");
        submitBtn.addActionListener(e -> save());
        cancelBtn.addActionListener(e -> dispose());

        footer.add(cancelBtn);
        footer.add(submitBtn);
        add(footer, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(submitBtn);
        setVisible(true);
    }

    private void refreshBranches() {
        branchBox.removeAllItems();
        String course = (String) courseBox.getSelectedItem();
        for (String b : repo.getBranchesForCourse(course)) {
            branchBox.addItem(b);
        }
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

    private void save() {
        String name = textName.getText().trim();
        String fname = textFather.getText().trim();
        String rollno = lblRollNo.getText().trim();
        String dob = dobPicker.getText();
        String address = textAddress.getText().trim();
        String phone = textPhone.getText().trim();
        String email = textEmail.getText().trim();
        String m10 = textM10.getText().trim();
        String m12 = textM12.getText().trim();
        String aadhar = textAadhar.getText().trim();
        String course = (String) courseBox.getSelectedItem();
        String branch = (String) branchBox.getSelectedItem();

        if (name.isEmpty() || fname.isEmpty() || dob.isEmpty() || address.isEmpty()) {
            UiTheme.showWarning(this, "Please fill all required fields (Name, Father's Name, DOB, Address).");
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
        if (!AcademicUtils.isValidPercentage(m10) || !AcademicUtils.isValidPercentage(m12)) {
            UiTheme.showWarning(this, "Class X and Class XII percentages must be numbers between 0 and 100.");
            return;
        }
        if (!AcademicUtils.isValidAadhar(aadhar)) {
            UiTheme.showWarning(this, "Aadhar number must be exactly 12 digits.");
            return;
        }

        Map<String, String> student = new LinkedHashMap<>();
        student.put("name", name);
        student.put("fname", fname);
        student.put("rollno", rollno);
        student.put("dob", dob);
        student.put("address", address);
        student.put("phone", phone);
        student.put("email", email);
        student.put("class_x", m10);
        student.put("class_xii", m12);
        student.put("aadhar", aadhar);
        student.put("course", course == null ? "" : course);
        student.put("branch", branch == null ? "" : branch);

        try {
            repo.addStudent(student);
            UiTheme.showInfo(this, "Student registered successfully!\nRoll Number: " + rollno);
            if (onSaved != null) {
                onSaved.run();
            }
            dispose();
        } catch (Exception ex) {
            UiTheme.showError(this, "Failed to save student: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(AddStudent::new);
    }
}
