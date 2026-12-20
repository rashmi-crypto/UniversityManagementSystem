package university.management.system;

import university.management.system.db.UniversityRepository;
import university.management.system.ui.DatePicker;
import university.management.system.ui.TableUtils;
import university.management.system.ui.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StudentAttendance extends JFrame {
    private final UniversityRepository repo = UniversityRepository.getInstance();
    private final DatePicker datePicker = new DatePicker(LocalDate.now());
    private final JComboBox<String> courseFilter = new JComboBox<>();
    private final JTable table = new JTable();
    private DefaultTableModel model;

    public StudentAttendance() {
        UiTheme.setupDialogFrame(this, "Mark Student Attendance", 920, 560);
        setLayout(new BorderLayout());

        add(UiTheme.createHeaderPanel("Mark Student Attendance", "Choose a date, select Present / Absent / Late per student, then Save"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER));

        toolbar.add(UiTheme.formLabel("Date:"));
        datePicker.setPreferredSize(new Dimension(170, 30));
        toolbar.add(datePicker);

        toolbar.add(UiTheme.formLabel("Course:"));
        courseFilter.addItem("All Courses");
        for (String c : repo.getCourseNames()) {
            courseFilter.addItem(c);
        }
        courseFilter.setBackground(Color.WHITE);
        toolbar.add(courseFilter);

        JButton markAllPresent = UiTheme.neutralButton("Mark All Present");
        JButton markAllAbsent = UiTheme.neutralButton("Mark All Absent");
        toolbar.add(markAllPresent);
        toolbar.add(markAllAbsent);

        TableUtils.styleTable(table);
        JPanel center = new JPanel(new BorderLayout());
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(UiTheme.BG_LIGHT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER));

        JButton viewBtn = UiTheme.neutralButton("View Attendance Log");
        JButton saveBtn = UiTheme.primaryButton("Save Attendance");
        JButton cancelBtn = UiTheme.neutralButton("Close");
        footer.add(viewBtn);
        footer.add(cancelBtn);
        footer.add(saveBtn);
        add(footer, BorderLayout.SOUTH);

        courseFilter.addActionListener(e -> loadStudents());
        markAllPresent.addActionListener(e -> setAllStatus("Present"));
        markAllAbsent.addActionListener(e -> setAllStatus("Absent"));
        viewBtn.addActionListener(e -> new ViewAttendance());
        saveBtn.addActionListener(e -> saveAttendance());
        cancelBtn.addActionListener(e -> dispose());

        loadStudents();
        setVisible(true);
    }

    private void loadStudents() {
        String course = (String) courseFilter.getSelectedItem();
        model = new DefaultTableModel(new String[]{"Roll No", "Name", "Course", "Branch", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };

        for (Map<String, String> s : repo.getAllStudents()) {
            if ("All Courses".equals(course) || course == null || course.equalsIgnoreCase(s.getOrDefault("course", ""))) {
                model.addRow(new Object[]{
                        s.getOrDefault("rollno", ""),
                        s.getOrDefault("name", ""),
                        s.getOrDefault("course", ""),
                        s.getOrDefault("branch", ""),
                        "Present"
                });
            }
        }
        table.setModel(model);
        JComboBox<String> statusEditor = new JComboBox<>(new String[]{"Present", "Absent", "Late"});
        table.getColumnModel().getColumn(4).setCellEditor(new DefaultCellEditor(statusEditor));
    }

    private void setAllStatus(String status) {
        if (model == null) {
            return;
        }
        for (int i = 0; i < model.getRowCount(); i++) {
            model.setValueAt(status, i, 4);
        }
    }

    private void saveAttendance() {
        String date = datePicker.getText();
        if (date.isEmpty()) {
            UiTheme.showWarning(this, "Please select an attendance date.");
            return;
        }
        if (model == null || model.getRowCount() == 0) {
            UiTheme.showWarning(this, "No students listed to save attendance for.");
            return;
        }
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        List<Map<String, String>> entries = new ArrayList<>();
        for (int i = 0; i < model.getRowCount(); i++) {
            Map<String, String> entry = new LinkedHashMap<>();
            entry.put("rollno", String.valueOf(model.getValueAt(i, 0)));
            entry.put("name", String.valueOf(model.getValueAt(i, 1)));
            entry.put("course", String.valueOf(model.getValueAt(i, 2)));
            entry.put("branch", String.valueOf(model.getValueAt(i, 3)));
            entry.put("status", String.valueOf(model.getValueAt(i, 4)));
            entries.add(entry);
        }
        try {
            repo.saveAttendanceBatch(date, entries);
            UiTheme.showInfo(this, "Attendance saved for " + entries.size() + " student(s) on " + date + ".");
            dispose();
        } catch (Exception ex) {
            UiTheme.showError(this, "Failed to save attendance: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(StudentAttendance::new);
    }
}
