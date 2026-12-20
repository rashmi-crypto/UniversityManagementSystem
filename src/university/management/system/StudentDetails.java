package university.management.system;

import university.management.system.db.UniversityRepository;
import university.management.system.ui.TableUtils;
import university.management.system.ui.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StudentDetails extends JFrame {
    private static final String[] HEADERS = {
            "Name", "Father Name", "Roll No", "DOB", "Address", "Phone",
            "Email", "Class X (%)", "Class XII (%)", "Aadhar", "Course", "Branch"
    };

    private final UniversityRepository repo = UniversityRepository.getInstance();
    private final JTextField searchField = UiTheme.textField();
    private final JTable table = new JTable();
    private final JLabel countLabel = new JLabel();

    public StudentDetails() {
        UiTheme.setupDialogFrame(this, "Student Directory", 1120, 620);
        setLayout(new BorderLayout());

        add(UiTheme.createHeaderPanel("Student Details", "Search, view, print, add, update, or delete student records"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                new EmptyBorder(10, 16, 10, 16)
        ));

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBox.setOpaque(false);
        searchBox.add(UiTheme.formLabel("Search (Roll No / Name / Course):"));
        searchField.setPreferredSize(new Dimension(220, 30));
        searchBox.add(searchField);
        JButton searchBtn = UiTheme.primaryButton("Search");
        JButton allBtn = UiTheme.neutralButton("Show All");
        searchBox.add(searchBtn);
        searchBox.add(allBtn);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton addBtn = UiTheme.successButton("Add");
        JButton updateBtn = UiTheme.primaryButton("Update");
        JButton deleteBtn = UiTheme.dangerButton("Delete");
        JButton printBtn = UiTheme.neutralButton("Print");
        JButton closeBtn = UiTheme.neutralButton("Close");
        actions.add(addBtn);
        actions.add(updateBtn);
        actions.add(deleteBtn);
        actions.add(printBtn);
        actions.add(closeBtn);

        toolbar.add(searchBox, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);

        TableUtils.styleTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openUpdate();
                }
            }
        });

        JPanel center = new JPanel(new BorderLayout());
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        footer.setBackground(UiTheme.BG_LIGHT);
        countLabel.setFont(UiTheme.FONT_SMALL);
        countLabel.setForeground(UiTheme.TEXT_MUTED);
        footer.add(countLabel);
        add(footer, BorderLayout.SOUTH);

        searchBtn.addActionListener(e -> loadData(searchField.getText().trim()));
        searchField.addActionListener(e -> loadData(searchField.getText().trim()));
        allBtn.addActionListener(e -> { searchField.setText(""); loadData(""); });
        addBtn.addActionListener(e -> new AddStudent(() -> loadData(searchField.getText().trim())));
        updateBtn.addActionListener(e -> openUpdate());
        deleteBtn.addActionListener(e -> deleteSelected());
        printBtn.addActionListener(e -> printTable());
        closeBtn.addActionListener(e -> dispose());

        loadData("");
        setVisible(true);
    }

    private void loadData(String query) {
        try {
            List<Map<String, String>> all = repo.getAllStudents();
            List<Map<String, String>> filtered = new ArrayList<>();
            String q = query == null ? "" : query.toLowerCase();
            for (Map<String, String> r : all) {
                if (q.isEmpty()
                        || r.getOrDefault("rollno", "").toLowerCase().contains(q)
                        || r.getOrDefault("name", "").toLowerCase().contains(q)
                        || r.getOrDefault("course", "").toLowerCase().contains(q)
                        || r.getOrDefault("branch", "").toLowerCase().contains(q)) {
                    filtered.add(r);
                }
            }
            table.setModel(TableUtils.buildModel(UniversityRepository.STUDENT_COLS, HEADERS, filtered));
            countLabel.setText("Showing " + filtered.size() + " of " + all.size() + " student(s). Double-click a row to edit.");
        } catch (Exception ex) {
            UiTheme.showError(this, "Failed to load students: " + ex.getMessage());
        }
    }

    private void openUpdate() {
        String rollno = TableUtils.getSelectedValue(table, 2);
        new updateStudent(rollno, () -> loadData(searchField.getText().trim()));
    }

    private void deleteSelected() {
        String rollno = TableUtils.getSelectedValue(table, 2);
        String name = TableUtils.getSelectedValue(table, 0);
        if (rollno == null || rollno.isEmpty()) {
            UiTheme.showWarning(this, "Please select a student row to delete.");
            return;
        }
        if (UiTheme.confirm(this,
                "Delete student " + name + " (" + rollno + ") and their related marks, leaves, attendance, and fee records?",
                "Confirm Delete")) {
            try {
                repo.deleteStudent(rollno);
                loadData(searchField.getText().trim());
                UiTheme.showInfo(this, "Student record deleted.");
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
        SwingUtilities.invokeLater(StudentDetails::new);
    }
}
