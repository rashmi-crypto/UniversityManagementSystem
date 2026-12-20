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

public class ViewAttendance extends JFrame {
    private static final String[] HEADERS = {"Date", "Roll No", "Student Name", "Course", "Branch", "Status"};

    private final UniversityRepository repo = UniversityRepository.getInstance();
    private final JTextField searchField = UiTheme.textField();
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"All", "Present", "Absent", "Late"});
    private final JTable table = new JTable();
    private final JLabel summaryLabel = new JLabel();

    public ViewAttendance() {
        UiTheme.setupDialogFrame(this, "Attendance Records", 980, 560);
        setLayout(new BorderLayout());

        add(UiTheme.createHeaderPanel("Attendance Records", "Filter attendance logs and view Present / Absent / Late statistics"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                new EmptyBorder(10, 16, 10, 16)
        ));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(UiTheme.formLabel("Search (Roll No / Name / Date):"));
        searchField.setPreferredSize(new Dimension(200, 30));
        left.add(searchField);
        left.add(UiTheme.formLabel("Status:"));
        statusBox.setBackground(Color.WHITE);
        left.add(statusBox);
        JButton filterBtn = UiTheme.primaryButton("Filter");
        JButton resetBtn = UiTheme.neutralButton("Show All");
        left.add(filterBtn);
        left.add(resetBtn);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JButton markBtn = UiTheme.successButton("Mark Attendance");
        JButton printBtn = UiTheme.neutralButton("Print");
        JButton closeBtn = UiTheme.neutralButton("Close");
        right.add(markBtn);
        right.add(printBtn);
        right.add(closeBtn);

        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        TableUtils.styleTable(table);
        JPanel center = new JPanel(new BorderLayout());
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        footer.setBackground(UiTheme.BG_LIGHT);
        summaryLabel.setFont(UiTheme.FONT_LABEL);
        summaryLabel.setForeground(UiTheme.TEXT_DARK);
        footer.add(summaryLabel);
        add(footer, BorderLayout.SOUTH);

        filterBtn.addActionListener(e -> loadData());
        searchField.addActionListener(e -> loadData());
        statusBox.addActionListener(e -> loadData());
        resetBtn.addActionListener(e -> { searchField.setText(""); statusBox.setSelectedIndex(0); loadData(); });
        markBtn.addActionListener(e -> new StudentAttendance());
        printBtn.addActionListener(e -> {
            try {
                table.print(JTable.PrintMode.FIT_WIDTH);
            } catch (Exception ex) {
                UiTheme.showError(this, "Print failed: " + ex.getMessage());
            }
        });
        closeBtn.addActionListener(e -> dispose());

        loadData();
        setVisible(true);
    }

    private void loadData() {
        String q = searchField.getText().trim().toLowerCase();
        String status = (String) statusBox.getSelectedItem();

        List<Map<String, String>> filtered = new ArrayList<>();
        int present = 0, absent = 0, late = 0;

        for (Map<String, String> r : repo.getAttendanceRecords()) {
            boolean matchText = q.isEmpty()
                    || r.getOrDefault("rollno", "").toLowerCase().contains(q)
                    || r.getOrDefault("name", "").toLowerCase().contains(q)
                    || r.getOrDefault("date", "").toLowerCase().contains(q)
                    || r.getOrDefault("course", "").toLowerCase().contains(q);
            String st = r.getOrDefault("status", "");
            boolean matchStatus = "All".equals(status) || status.equalsIgnoreCase(st);

            if (matchText && matchStatus) {
                filtered.add(r);
                if ("Present".equalsIgnoreCase(st)) present++;
                else if ("Absent".equalsIgnoreCase(st)) absent++;
                else if ("Late".equalsIgnoreCase(st)) late++;
            }
        }
        table.setModel(TableUtils.buildModel(UniversityRepository.ATTENDANCE_COLS, HEADERS, filtered));
        int total = filtered.size();
        double rate = total == 0 ? 0.0 : ((present + late) * 100.0 / total);
        summaryLabel.setText(String.format("Total: %d   |   Present: %d   |   Late: %d   |   Absent: %d   |   Attendance Rate: %.1f%%",
                total, present, late, absent, rate));
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(ViewAttendance::new);
    }
}
