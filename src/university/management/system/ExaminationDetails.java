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

public class ExaminationDetails extends JFrame {
    private static final String[] HEADERS = {
            "Name", "Father Name", "Roll No", "DOB", "Address", "Phone",
            "Email", "Class X (%)", "Class XII (%)", "Aadhar", "Course", "Branch"
    };

    private final UniversityRepository repo = UniversityRepository.getInstance();
    private final JTextField searchField = UiTheme.textField();
    private final JTable table = new JTable();

    public ExaminationDetails() {
        UiTheme.setupDialogFrame(this, "Examination Results", 1040, 560);
        setLayout(new BorderLayout());

        add(UiTheme.createHeaderPanel("Examination Results", "Select a student row or enter a Roll Number to view their marksheet"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER));

        toolbar.add(UiTheme.formLabel("Roll Number / Name:"));
        searchField.setPreferredSize(new Dimension(240, 32));
        toolbar.add(searchField);

        JButton filterBtn = UiTheme.neutralButton("Filter");
        JButton resultBtn = UiTheme.primaryButton("View Marksheet");
        JButton enterBtn = UiTheme.successButton("Enter Marks");
        JButton backBtn = UiTheme.neutralButton("Back");

        toolbar.add(filterBtn);
        toolbar.add(resultBtn);
        toolbar.add(enterBtn);
        toolbar.add(backBtn);

        TableUtils.styleTable(table);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                String roll = getRollFromSelectedRow();
                if (roll != null && !roll.isEmpty()) {
                    searchField.setText(roll);
                    if (e.getClickCount() == 2) {
                        openMarks(roll);
                    }
                }
            }
        });

        JPanel center = new JPanel(new BorderLayout());
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 6));
        footer.setBackground(UiTheme.BG_LIGHT);
        JLabel hint = new JLabel("Tip: Double-click any student row to open their marksheet immediately.");
        hint.setFont(UiTheme.FONT_SMALL);
        hint.setForeground(UiTheme.TEXT_MUTED);
        footer.add(hint);
        add(footer, BorderLayout.SOUTH);

        filterBtn.addActionListener(e -> loadData(searchField.getText().trim()));
        searchField.addActionListener(e -> loadData(searchField.getText().trim()));
        resultBtn.addActionListener(e -> openMarks(searchField.getText().trim()));
        enterBtn.addActionListener(e -> new EnterMarks());
        backBtn.addActionListener(e -> dispose());

        loadData("");
        setVisible(true);
    }

    private void loadData(String query) {
        try {
            List<Map<String, String>> filtered = new ArrayList<>();
            String q = query == null ? "" : query.toLowerCase();
            for (Map<String, String> r : repo.getAllStudents()) {
                if (q.isEmpty()
                        || r.getOrDefault("rollno", "").toLowerCase().contains(q)
                        || r.getOrDefault("name", "").toLowerCase().contains(q)
                        || r.getOrDefault("course", "").toLowerCase().contains(q)) {
                    filtered.add(r);
                }
            }
            table.setModel(TableUtils.buildModel(UniversityRepository.STUDENT_COLS, HEADERS, filtered));
        } catch (Exception ex) {
            UiTheme.showError(this, "Failed to load students: " + ex.getMessage());
        }
    }

    private String getRollFromSelectedRow() {
        for (int i = 0; i < UniversityRepository.STUDENT_COLS.length; i++) {
            if ("rollno".equals(UniversityRepository.STUDENT_COLS[i])) {
                return TableUtils.getSelectedValue(table, i);
            }
        }
        return null;
    }

    private void openMarks(String roll) {
        if (roll == null || roll.trim().isEmpty()) {
            UiTheme.showWarning(this, "Please select a student or enter a roll number.");
            return;
        }
        new Marks(roll.trim());
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(ExaminationDetails::new);
    }
}
