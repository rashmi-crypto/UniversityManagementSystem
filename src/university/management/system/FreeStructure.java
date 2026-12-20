package university.management.system;

import university.management.system.db.AcademicUtils;
import university.management.system.db.UniversityRepository;
import university.management.system.ui.TableUtils;
import university.management.system.ui.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FreeStructure extends JFrame {
    private static final String[] HEADERS = {
            "Course", "Sem 1", "Sem 2", "Sem 3", "Sem 4", "Sem 5", "Sem 6", "Sem 7", "Sem 8"
    };

    private final UniversityRepository repo = UniversityRepository.getInstance();
    private final JTable table = new JTable();

    public FreeStructure() {
        UiTheme.setupDialogFrame(this, "Fee Structure", 1040, 540);
        setLayout(new BorderLayout());

        add(UiTheme.createHeaderPanel("Fee Structure", "Semester-wise tuition fee schedule for all courses (click Edit Fee to modify)"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER));

        JButton editBtn = UiTheme.primaryButton("Edit Selected Course Fee");
        JButton payBtn = UiTheme.successButton("Open Fee Form");
        JButton printBtn = UiTheme.neutralButton("Print");
        JButton backBtn = UiTheme.neutralButton("Back");

        toolbar.add(editBtn);
        toolbar.add(payBtn);
        toolbar.add(printBtn);
        toolbar.add(backBtn);

        TableUtils.styleTable(table);

        JPanel center = new JPanel(new BorderLayout());
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        editBtn.addActionListener(e -> editSelectedFee());
        payBtn.addActionListener(e -> new StudentFeeForm());
        printBtn.addActionListener(e -> {
            try {
                table.print(JTable.PrintMode.FIT_WIDTH);
            } catch (Exception ex) {
                UiTheme.showError(this, "Print failed: " + ex.getMessage());
            }
        });
        backBtn.addActionListener(e -> dispose());

        loadData();
        setVisible(true);
    }

    private void loadData() {
        List<Map<String, String>> raw = repo.getFeeStructure();
        List<Map<String, String>> formatted = new ArrayList<>();
        for (Map<String, String> r : raw) {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("course", r.getOrDefault("course", ""));
            for (String key : UniversityRepository.FEE_SEMESTER_KEYS) {
                String v = r.getOrDefault(key, "0").trim();
                row.put(key, v.isEmpty() || "0".equals(v) ? "-" : AcademicUtils.formatCurrency(v));
            }
            formatted.add(row);
        }
        table.setModel(TableUtils.buildModel(UniversityRepository.FEE_COLS, HEADERS, formatted));
    }

    private void editSelectedFee() {
        String course = TableUtils.getSelectedValue(table, 0);
        if (course == null || course.isEmpty()) {
            UiTheme.showWarning(this, "Please select a course row to edit its fees.");
            return;
        }
        JPanel panel = new JPanel(new GridLayout(8, 2, 10, 6));
        panel.setBorder(new EmptyBorder(6, 6, 6, 6));
        JTextField[] fields = new JTextField[8];
        for (int i = 0; i < 8; i++) {
            panel.add(UiTheme.formLabel("Semester " + (i + 1) + " (Rs.):"));
            fields[i] = UiTheme.textField();
            fields[i].setText(repo.getFeeAmount(course, UniversityRepository.FEE_SEMESTER_KEYS[i]));
            panel.add(fields[i]);
        }
        int res = JOptionPane.showConfirmDialog(this, panel, "Edit Fee — " + course,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("course", course);
            for (int i = 0; i < 8; i++) {
                String txt = fields[i].getText().trim().replaceAll("[,\\s]", "");
                if (txt.isEmpty()) {
                    txt = "0";
                }
                if (!txt.matches("\\d+")) {
                    UiTheme.showWarning(this, "Semester " + (i + 1) + " must be a non-negative integer.");
                    return;
                }
                row.put(UniversityRepository.FEE_SEMESTER_KEYS[i], txt);
            }
            repo.saveFeeRow(row);
            loadData();
            UiTheme.showInfo(this, "Fee structure updated for " + course + ".");
        }
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(FreeStructure::new);
    }
}
