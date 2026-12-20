package university.management.system;

import university.management.system.db.AcademicUtils;
import university.management.system.db.UniversityRepository;
import university.management.system.ui.TableUtils;
import university.management.system.ui.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.Year;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Marks extends JFrame {
    private final UniversityRepository repo = UniversityRepository.getInstance();
    private final String rollno;

    private final JComboBox<String> semesterBox = new JComboBox<>();
    private final JTable table = new JTable();
    private final JLabel lblTotal = new JLabel("-");
    private final JLabel lblPercentage = new JLabel("-");
    private final JLabel lblGrade = new JLabel("-");
    private final JLabel lblStatus = new JLabel("-");

    public Marks(String rollno) {
        this.rollno = rollno == null ? "" : rollno.trim();
        UiTheme.setupDialogFrame(this, "Marksheet — " + this.rollno, 680, 580);
        setLayout(new BorderLayout());

        String session = "Result of Examination " + Year.now().getValue();
        add(UiTheme.createHeaderPanel("A.V Technical University", session), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(18, 24, 18, 24));

        Map<String, String> student = repo.getStudentByRollNo(this.rollno);
        JPanel meta = new JPanel(new GridLayout(3, 2, 10, 6));
        meta.setBackground(UiTheme.BG_LIGHT);
        meta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(12, 14, 12, 14)
        ));

        meta.add(metaItem("Roll Number: ", this.rollno));
        meta.add(metaItem("Name: ", student != null ? student.getOrDefault("name", "-") : "Not Found"));
        meta.add(metaItem("Course: ", student != null ? student.getOrDefault("course", "-") : "-"));
        meta.add(metaItem("Branch: ", student != null ? student.getOrDefault("branch", "-") : "-"));

        JPanel semRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        semRow.setOpaque(false);
        semRow.add(UiTheme.formLabel("Semester:"));
        semesterBox.setBackground(Color.WHITE);
        semRow.add(semesterBox);
        meta.add(semRow);
        meta.add(new JLabel(""));

        body.add(meta, BorderLayout.NORTH);

        TableUtils.styleTable(table);
        body.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel summary = new JPanel(new GridLayout(1, 4, 12, 0));
        summary.setBackground(UiTheme.BG_LIGHT);
        summary.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(12, 14, 12, 14)
        ));
        summary.add(summaryBox("Total Marks", lblTotal));
        summary.add(summaryBox("Percentage", lblPercentage));
        summary.add(summaryBox("Grade", lblGrade));
        summary.add(summaryBox("Result", lblStatus));
        body.add(summary, BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(UiTheme.BG_LIGHT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER));
        JButton printBtn = UiTheme.primaryButton("Print Marksheet");
        JButton closeBtn = UiTheme.neutralButton("Back");
        printBtn.addActionListener(e -> {
            try {
                table.print(JTable.PrintMode.FIT_WIDTH);
            } catch (Exception ex) {
                UiTheme.showError(this, "Print failed: " + ex.getMessage());
            }
        });
        closeBtn.addActionListener(e -> dispose());
        footer.add(printBtn);
        footer.add(closeBtn);
        add(footer, BorderLayout.SOUTH);

        semesterBox.addActionListener(e -> loadSemesterMarks());

        List<String> sems = repo.getSemestersForStudent(this.rollno);
        for (String s : sems) {
            semesterBox.addItem(s);
        }

        if (sems.isEmpty()) {
            table.setModel(TableUtils.buildModel(
                    new String[]{"subject", "marks", "max", "status"},
                    new String[]{"Subject", "Marks Obtained", "Max Marks", "Status"},
                    new ArrayList<>()
            ));
            lblStatus.setText("NO DATA");
            lblStatus.setForeground(UiTheme.TEXT_MUTED);
        } else {
            semesterBox.setSelectedIndex(0);
        }

        setVisible(true);
    }

    private JLabel metaItem(String key, String value) {
        JLabel l = new JLabel("<html><b>" + key + "</b>" + value + "</html>");
        l.setFont(UiTheme.FONT_BODY);
        l.setForeground(UiTheme.TEXT_DARK);
        return l;
    }

    private JPanel summaryBox(String title, JLabel value) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(UiTheme.FONT_SMALL);
        t.setForeground(UiTheme.TEXT_MUTED);
        value.setFont(new Font("Segoe UI", Font.BOLD, 16));
        p.add(t);
        p.add(value);
        return p;
    }

    private void loadSemesterMarks() {
        String sem = (String) semesterBox.getSelectedItem();
        if (sem == null) {
            return;
        }
        Map<String, String> subj = repo.getSubjectRecord(rollno, sem);
        Map<String, String> mrk = repo.getMarksRecord(rollno, sem);

        List<Map<String, String>> rows = new ArrayList<>();
        int total = 0;
        boolean anyFail = false;

        for (int i = 1; i <= 5; i++) {
            String sName = subj != null ? subj.getOrDefault("subj" + i, "Subject " + i) : "Subject " + i;
            String mStr = mrk != null ? mrk.getOrDefault("mrk" + i, "0") : "0";
            int val = 0;
            try {
                val = Integer.parseInt(mStr.trim());
            } catch (NumberFormatException ignored) {
            }
            total += val;
            boolean pass = val >= 35;
            if (!pass) {
                anyFail = true;
            }
            Map<String, String> row = new LinkedHashMap<>();
            row.put("subject", sName);
            row.put("marks", String.valueOf(val));
            row.put("max", "100");
            row.put("status", pass ? "PASS" : "FAIL");
            rows.add(row);
        }

        table.setModel(TableUtils.buildModel(
                new String[]{"subject", "marks", "max", "status"},
                new String[]{"Subject", "Marks Obtained", "Max Marks", "Status"},
                rows
        ));

        double pct = (total / 500.0) * 100.0;
        String grade = AcademicUtils.calculateGrade(pct, anyFail);
        lblTotal.setText(total + " / 500");
        lblPercentage.setText(String.format("%.1f%%", pct));
        lblGrade.setText(grade);
        lblStatus.setText(anyFail ? "FAIL" : "PASS");
        lblStatus.setForeground(anyFail ? UiTheme.DANGER : UiTheme.ACCENT);
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(() -> new Marks("14091021"));
    }
}
