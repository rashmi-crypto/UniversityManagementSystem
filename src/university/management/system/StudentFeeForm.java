package university.management.system;

import university.management.system.db.AcademicUtils;
import university.management.system.db.UniversityRepository;
import university.management.system.ui.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class StudentFeeForm extends JFrame {
    private final UniversityRepository repo = UniversityRepository.getInstance();

    private final JComboBox<String> rollBox = new JComboBox<>();
    private final JLabel lblName = new JLabel("-");
    private final JLabel lblFather = new JLabel("-");
    private final JComboBox<String> courseBox = new JComboBox<>();
    private final JComboBox<String> branchBox = new JComboBox<>();
    private final JComboBox<String> semesterBox = new JComboBox<>(UniversityRepository.FEE_SEMESTER_KEYS);
    private final JLabel lblAmount = new JLabel("Rs. 0");
    private String rawAmount = "";
    private boolean updatingSelection = false;

    public StudentFeeForm() {
        UiTheme.setupDialogFrame(this, "Student Fee Payment", 860, 520);
        setLayout(new BorderLayout());

        add(UiTheme.createHeaderPanel("Student Fee Form", "Calculate semester fee and generate payment receipt"), BorderLayout.NORTH);

        JPanel main = new JPanel(new BorderLayout(24, 0));
        main.setBackground(Color.WHITE);
        main.setBorder(new EmptyBorder(22, 28, 22, 28));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        rollBox.setBackground(Color.WHITE);
        courseBox.setBackground(Color.WHITE);
        branchBox.setBackground(Color.WHITE);
        semesterBox.setBackground(Color.WHITE);
        lblAmount.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblAmount.setForeground(UiTheme.PRIMARY);

        for (String c : repo.getCourseNames()) {
            courseBox.addItem(c);
        }

        addRow(form, g, 0, "Select Roll Number:", rollBox);
        addRow(form, g, 1, "Student Name:", lblName);
        addRow(form, g, 2, "Father's Name:", lblFather);
        addRow(form, g, 3, "Course:", courseBox);
        addRow(form, g, 4, "Branch:", branchBox);
        addRow(form, g, 5, "Semester:", semesterBox);
        addRow(form, g, 6, "Total Payable:", lblAmount);

        main.add(form, BorderLayout.CENTER);

        ImageIcon icon = UiTheme.loadIcon("icon/fee.png", 320, 210);
        if (icon != null) {
            JLabel img = new JLabel(icon);
            img.setVerticalAlignment(SwingConstants.CENTER);
            main.add(img, BorderLayout.EAST);
        }

        add(main, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(UiTheme.BG_LIGHT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER));

        JButton calcBtn = UiTheme.neutralButton("Check Fee");
        JButton historyBtn = UiTheme.neutralButton("Payment History");
        JButton payBtn = UiTheme.successButton("Pay Fee");
        JButton backBtn = UiTheme.neutralButton("Back");

        calcBtn.addActionListener(e -> updateFeeAmount());
        historyBtn.addActionListener(e -> new FeePaymentHistory());
        payBtn.addActionListener(e -> submitPayment());
        backBtn.addActionListener(e -> dispose());

        footer.add(historyBtn);
        footer.add(calcBtn);
        footer.add(backBtn);
        footer.add(payBtn);
        add(footer, BorderLayout.SOUTH);

        rollBox.addActionListener(e -> onStudentChanged());
        courseBox.addActionListener(e -> {
            if (!updatingSelection) {
                refreshBranches(null);
                updateFeeAmount();
            }
        });
        semesterBox.addActionListener(e -> updateFeeAmount());

        List<String> rolls = repo.getStudentRollNumbers();
        for (String r : rolls) {
            rollBox.addItem(r);
        }
        if (rolls.isEmpty()) {
            payBtn.setEnabled(false);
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

    private void refreshBranches(String preferBranch) {
        String course = (String) courseBox.getSelectedItem();
        branchBox.removeAllItems();
        for (String b : repo.getBranchesForCourse(course)) {
            branchBox.addItem(b);
        }
        if (preferBranch != null && !preferBranch.isEmpty()) {
            branchBox.setSelectedItem(preferBranch);
            if (!preferBranch.equals(branchBox.getSelectedItem())) {
                branchBox.addItem(preferBranch);
                branchBox.setSelectedItem(preferBranch);
            }
        }
    }

    private void onStudentChanged() {
        String roll = (String) rollBox.getSelectedItem();
        if (roll == null) {
            return;
        }
        Map<String, String> s = repo.getStudentByRollNo(roll);
        if (s == null) {
            return;
        }
        updatingSelection = true;
        try {
            lblName.setText(s.getOrDefault("name", "-"));
            lblFather.setText(s.getOrDefault("fname", "-"));
            String course = s.getOrDefault("course", "");
            String branch = s.getOrDefault("branch", "");
            courseBox.setSelectedItem(course);
            refreshBranches(branch);
        } finally {
            updatingSelection = false;
        }
        updateFeeAmount();
    }

    private void updateFeeAmount() {
        String course = (String) courseBox.getSelectedItem();
        String sem = (String) semesterBox.getSelectedItem();
        if (course == null || sem == null) {
            rawAmount = "";
            lblAmount.setText("N/A");
            return;
        }
        String amt = repo.getFeeAmount(course, sem);
        if (amt == null || amt.trim().isEmpty() || "0".equals(amt.trim())) {
            rawAmount = "";
            lblAmount.setText("Not applicable");
            lblAmount.setForeground(UiTheme.TEXT_MUTED);
        } else {
            rawAmount = amt.trim();
            lblAmount.setText(AcademicUtils.formatCurrency(rawAmount));
            lblAmount.setForeground(UiTheme.PRIMARY);
        }
    }

    private void submitPayment() {
        String roll = (String) rollBox.getSelectedItem();
        String course = (String) courseBox.getSelectedItem();
        String branch = (String) branchBox.getSelectedItem();
        String sem = (String) semesterBox.getSelectedItem();

        if (roll == null || course == null || sem == null) {
            UiTheme.showWarning(this, "Please select student, course, and semester.");
            return;
        }
        if (rawAmount.isEmpty() || "0".equals(rawAmount)) {
            UiTheme.showWarning(this, "No fee amount configured for " + course + " (" + sem + ").");
            return;
        }
        if (repo.hasPaidFee(roll, sem)) {
            UiTheme.showWarning(this, "Fee for " + roll + " (" + sem + ") has already been paid.");
            return;
        }

        if (!UiTheme.confirm(this,
                "Confirm fee payment of " + AcademicUtils.formatCurrency(rawAmount)
                        + " for " + lblName.getText() + " (" + roll + ") — " + sem + "?",
                "Confirm Fee Payment")) {
            return;
        }

        try {
            String receiptId = repo.addFeePayment(roll, course, branch == null ? "" : branch, sem, rawAmount);
            UiTheme.showInfo(this,
                    "Fee Payment Successful!\n\n"
                            + "Receipt ID: " + receiptId + "\n"
                            + "Student: " + lblName.getText() + " (" + roll + ")\n"
                            + "Course: " + course + " — " + branch + "\n"
                            + "Semester: " + sem + "\n"
                            + "Amount Paid: " + AcademicUtils.formatCurrency(rawAmount));
            dispose();
        } catch (Exception ex) {
            UiTheme.showError(this, "Payment failed: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(StudentFeeForm::new);
    }
}
