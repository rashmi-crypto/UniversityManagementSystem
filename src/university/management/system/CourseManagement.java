package university.management.system;

import university.management.system.db.UniversityRepository;
import university.management.system.ui.TableUtils;
import university.management.system.ui.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class CourseManagement extends JFrame {
    private static final String[] HEADERS = {"Course", "Branches (semicolon-separated)", "Duration (Years)", "Description"};

    private final UniversityRepository repo = UniversityRepository.getInstance();
    private final JTable table = new JTable();

    public CourseManagement() {
        UiTheme.setupDialogFrame(this, "Course Management", 920, 520);
        setLayout(new BorderLayout());

        add(UiTheme.createHeaderPanel("Courses & Branches", "Manage university programs used across Student Registration and Fee Forms"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER));

        JButton addBtn = UiTheme.successButton("Add Course");
        JButton editBtn = UiTheme.primaryButton("Edit Selected");
        JButton deleteBtn = UiTheme.dangerButton("Delete");
        JButton closeBtn = UiTheme.neutralButton("Close");
        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        toolbar.add(closeBtn);

        TableUtils.styleTable(table);
        JPanel center = new JPanel(new BorderLayout());
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        addBtn.addActionListener(e -> openEditor(null, "", "3", ""));
        editBtn.addActionListener(e -> editSelected());
        deleteBtn.addActionListener(e -> deleteSelected());
        closeBtn.addActionListener(e -> dispose());

        loadData();
        setVisible(true);
    }

    private void loadData() {
        table.setModel(TableUtils.buildModel(UniversityRepository.COURSE_COLS, HEADERS, repo.getAllCourses()));
    }

    private void editSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            UiTheme.showWarning(this, "Please select a course to edit.");
            return;
        }
        int row = table.convertRowIndexToModel(viewRow);
        String course = String.valueOf(table.getModel().getValueAt(row, 0));
        String branches = String.valueOf(table.getModel().getValueAt(row, 1));
        String duration = String.valueOf(table.getModel().getValueAt(row, 2));
        String desc = String.valueOf(table.getModel().getValueAt(row, 3));
        openEditor(course, branches, duration, desc);
    }

    private void openEditor(String existingCourse, String branchesVal, String durationVal, String descVal) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        JTextField courseField = UiTheme.textField();
        courseField.setPreferredSize(new Dimension(260, 30));
        courseField.setText(existingCourse == null ? "" : existingCourse);
        courseField.setEditable(existingCourse == null);

        JTextField branchesField = UiTheme.textField();
        branchesField.setText(branchesVal);

        JTextField durationField = UiTheme.textField();
        durationField.setText(durationVal);

        JTextField descField = UiTheme.textField();
        descField.setText(descVal);

        g.gridx = 0; g.gridy = 0; panel.add(UiTheme.formLabel("Course Name *:"), g);
        g.gridx = 1; panel.add(courseField, g);
        g.gridx = 0; g.gridy = 1; panel.add(UiTheme.formLabel("Branches (; separated) *:"), g);
        g.gridx = 1; panel.add(branchesField, g);
        g.gridx = 0; g.gridy = 2; panel.add(UiTheme.formLabel("Duration (Years) *:"), g);
        g.gridx = 1; panel.add(durationField, g);
        g.gridx = 0; g.gridy = 3; panel.add(UiTheme.formLabel("Description:"), g);
        g.gridx = 1; panel.add(descField, g);

        int res = JOptionPane.showConfirmDialog(this, panel,
                existingCourse == null ? "Add Course" : "Edit Course — " + existingCourse,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            String course = courseField.getText().trim();
            String branches = branchesField.getText().trim();
            String duration = durationField.getText().trim();
            String desc = descField.getText().trim();

            if (course.isEmpty() || branches.isEmpty() || duration.isEmpty()) {
                UiTheme.showWarning(this, "Course Name, Branches, and Duration are required.");
                return;
            }
            if (!duration.matches("\\d+")) {
                UiTheme.showWarning(this, "Duration must be a whole number of years.");
                return;
            }

            repo.saveCourse(course, branches, duration, desc);
            if (repo.getFeeAmount(course, "semester1").isEmpty()) {
                Map<String, String> feeRow = new LinkedHashMap<>();
                feeRow.put("course", course);
                for (String key : UniversityRepository.FEE_SEMESTER_KEYS) {
                    feeRow.put(key, "0");
                }
                repo.saveFeeRow(feeRow);
            }
            loadData();
            UiTheme.showInfo(this, "Course saved successfully.");
        }
    }

    private void deleteSelected() {
        String course = TableUtils.getSelectedValue(table, 0);
        if (course == null || course.isEmpty()) {
            UiTheme.showWarning(this, "Please select a course to delete.");
            return;
        }
        if (UiTheme.confirm(this, "Delete course \"" + course + "\"?", "Confirm Delete")) {
            repo.deleteCourse(course);
            loadData();
        }
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(CourseManagement::new);
    }
}
