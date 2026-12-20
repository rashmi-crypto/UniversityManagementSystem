package university.management.system;

import university.management.system.db.UniversityRepository;
import university.management.system.ui.TableUtils;
import university.management.system.ui.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StudentLeaveDetails extends JFrame {
    private static final String[] HEADERS = {"ID", "Roll No", "Date", "Duration", "Reason", "Status"};

    private final UniversityRepository repo = UniversityRepository.getInstance();
    private final JTextField searchField = UiTheme.textField();
    private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{"All", "Pending", "Approved", "Rejected"});
    private final JTable table = new JTable();

    public StudentLeaveDetails() {
        UiTheme.setupDialogFrame(this, "Student Leave Details", 980, 580);
        setLayout(new BorderLayout());

        add(UiTheme.createHeaderPanel("Student Leave Details", "Review, approve, reject, print, or delete student leave requests"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                new EmptyBorder(10, 16, 10, 16)
        ));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(UiTheme.formLabel("Roll No:"));
        searchField.setPreferredSize(new Dimension(150, 30));
        left.add(searchField);
        left.add(UiTheme.formLabel("Status:"));
        statusFilter.setBackground(Color.WHITE);
        left.add(statusFilter);
        JButton filterBtn = UiTheme.primaryButton("Filter");
        JButton resetBtn = UiTheme.neutralButton("Show All");
        left.add(filterBtn);
        left.add(resetBtn);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JButton approveBtn = UiTheme.successButton("Approve");
        JButton rejectBtn = UiTheme.createButton("Reject", UiTheme.WARNING, Color.WHITE);
        JButton deleteBtn = UiTheme.dangerButton("Delete");
        JButton printBtn = UiTheme.neutralButton("Print");
        JButton closeBtn = UiTheme.neutralButton("Close");
        right.add(approveBtn);
        right.add(rejectBtn);
        right.add(deleteBtn);
        right.add(printBtn);
        right.add(closeBtn);

        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        TableUtils.styleTable(table);

        JPanel center = new JPanel(new BorderLayout());
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        filterBtn.addActionListener(e -> loadData());
        searchField.addActionListener(e -> loadData());
        statusFilter.addActionListener(e -> loadData());
        resetBtn.addActionListener(e -> { searchField.setText(""); statusFilter.setSelectedIndex(0); loadData(); });
        approveBtn.addActionListener(e -> setStatus("Approved"));
        rejectBtn.addActionListener(e -> setStatus("Rejected"));
        deleteBtn.addActionListener(e -> deleteSelected());
        printBtn.addActionListener(e -> printTable());
        closeBtn.addActionListener(e -> dispose());

        loadData();
        setVisible(true);
    }

    private void loadData() {
        String q = searchField.getText().trim().toLowerCase();
        String status = (String) statusFilter.getSelectedItem();
        try {
            List<Map<String, String>> filtered = new ArrayList<>();
            for (Map<String, String> r : repo.getStudentLeaves()) {
                boolean matchRoll = q.isEmpty() || r.getOrDefault("rollno", "").toLowerCase().contains(q);
                boolean matchStatus = "All".equals(status) || status.equalsIgnoreCase(r.getOrDefault("status", "Pending"));
                if (matchRoll && matchStatus) {
                    filtered.add(r);
                }
            }
            table.setModel(TableUtils.buildModel(UniversityRepository.STUDENT_LEAVE_COLS, HEADERS, filtered));
        } catch (Exception ex) {
            UiTheme.showError(this, "Failed to load leaves: " + ex.getMessage());
        }
    }

    private void setStatus(String newStatus) {
        String id = TableUtils.getSelectedValue(table, 0);
        if (id == null || id.isEmpty()) {
            UiTheme.showWarning(this, "Please select a leave request first.");
            return;
        }
        try {
            repo.updateStudentLeaveStatus(id, newStatus);
            loadData();
        } catch (Exception ex) {
            UiTheme.showError(this, "Failed to update status: " + ex.getMessage());
        }
    }

    private void deleteSelected() {
        String id = TableUtils.getSelectedValue(table, 0);
        if (id == null || id.isEmpty()) {
            UiTheme.showWarning(this, "Please select a leave request to delete.");
            return;
        }
        if (UiTheme.confirm(this, "Delete leave request #" + id + "?", "Confirm Delete")) {
            try {
                repo.deleteStudentLeave(id);
                loadData();
            } catch (Exception ex) {
                UiTheme.showError(this, "Delete failed: " + ex.getMessage());
            }
        }
    }

    private void printTable() {
        try {
            table.print(JTable.PrintMode.FIT_WIDTH);
        } catch (Exception ex) {
            UiTheme.showError(this, "Print failed: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(StudentLeaveDetails::new);
    }
}
