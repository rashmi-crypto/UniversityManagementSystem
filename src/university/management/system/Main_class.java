package university.management.system;

import university.management.system.db.AcademicUtils;
import university.management.system.db.UniversityRepository;
import university.management.system.ui.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Map;

public class main_class extends JFrame implements ActionListener {
    private final UniversityRepository repo = UniversityRepository.getInstance();
    private final String currentUser;

    private JLabel valStudents;
    private JLabel valTeachers;
    private JLabel valCourses;
    private JLabel valLeaves;
    private JLabel valFees;

    public main_class() {
        this("admin");
    }

    public main_class(String username) {
        this.currentUser = username == null || username.isEmpty() ? "admin" : username;

        setTitle("A.V Technical University — Management Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 680));
        setSize(1280, 760);
        setLocationRelativeTo(null);

        setJMenuBar(buildMenuBar());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG_LIGHT);

        // Header bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.PRIMARY);
        header.setBorder(new EmptyBorder(16, 28, 16, 28));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);
        JLabel title = new JLabel("A.V Technical University");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Signed in as " + currentUser + "  |  " + (repo.isMySqlMode() ? "MySQL Mode" : "Local Storage Mode"));
        sub.setFont(UiTheme.FONT_SMALL);
        sub.setForeground(new Color(219, 234, 254));
        titleBox.add(title);
        titleBox.add(sub);

        JButton refreshBtn = UiTheme.createButton("Refresh Stats", new Color(59, 130, 246), Color.WHITE);
        refreshBtn.addActionListener(e -> refreshStats());
        JButton logoutBtn = UiTheme.createButton("Logout", new Color(220, 38, 38), Color.WHITE);
        logoutBtn.addActionListener(e -> logout());

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightActions.setOpaque(false);
        rightActions.add(refreshBtn);
        rightActions.add(logoutBtn);

        header.add(titleBox, BorderLayout.WEST);
        header.add(rightActions, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // Main dashboard body
        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setBackground(UiTheme.BG_LIGHT);
        body.setBorder(new EmptyBorder(20, 28, 20, 28));

        // KPI Row
        JPanel kpiRow = new JPanel(new GridLayout(1, 5, 16, 0));
        kpiRow.setOpaque(false);

        valStudents = new JLabel("0");
        valTeachers = new JLabel("0");
        valCourses = new JLabel("0");
        valLeaves = new JLabel("0");
        valFees = new JLabel("Rs. 0");

        kpiRow.add(kpiCard("Total Students", valStudents, new Color(37, 99, 235)));
        kpiRow.add(kpiCard("Total Faculty", valTeachers, new Color(124, 58, 237)));
        kpiRow.add(kpiCard("Courses Offered", valCourses, new Color(16, 185, 129)));
        kpiRow.add(kpiCard("Pending Leaves", valLeaves, new Color(245, 158, 11)));
        kpiRow.add(kpiCard("Fees Collected", valFees, new Color(13, 148, 136)));
        body.add(kpiRow, BorderLayout.NORTH);

        // Center split: campus banner + quick actions grid
        JPanel center = new JPanel(new BorderLayout(20, 0));
        center.setOpaque(false);

        JPanel bannerCard = new JPanel(new BorderLayout());
        bannerCard.setBackground(Color.WHITE);
        bannerCard.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        ImageIcon campus = UiTheme.loadIcon("icon/third.jpg", 680, 420);
        if (campus != null) {
            JLabel img = new JLabel(campus);
            img.setHorizontalAlignment(SwingConstants.CENTER);
            bannerCard.add(img, BorderLayout.CENTER);
        } else {
            JLabel fallback = new JLabel("Welcome to A.V Technical University", SwingConstants.CENTER);
            fallback.setFont(UiTheme.FONT_TITLE);
            bannerCard.add(fallback, BorderLayout.CENTER);
        }
        JLabel bannerCaption = new JLabel("  Campus Portal — Select any module from Quick Actions or the top menu bar");
        bannerCaption.setFont(UiTheme.FONT_SMALL);
        bannerCaption.setForeground(UiTheme.TEXT_MUTED);
        bannerCaption.setBorder(new EmptyBorder(8, 12, 8, 12));
        bannerCard.add(bannerCaption, BorderLayout.SOUTH);

        JPanel quickPanel = new JPanel(new BorderLayout(0, 10));
        quickPanel.setBackground(Color.WHITE);
        quickPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(16, 16, 16, 16)
        ));
        quickPanel.setPreferredSize(new Dimension(380, 420));

        JLabel qaTitle = new JLabel("Quick Actions");
        qaTitle.setFont(UiTheme.FONT_SUBTITLE);
        qaTitle.setForeground(UiTheme.TEXT_DARK);
        quickPanel.add(qaTitle, BorderLayout.NORTH);

        JPanel qaGrid = new JPanel(new GridLayout(5, 2, 10, 10));
        qaGrid.setOpaque(false);
        qaGrid.add(quickButton("Add Student", "New Student Information"));
        qaGrid.add(quickButton("Add Faculty", "New Faculty Information"));
        qaGrid.add(quickButton("Student Directory", "View Student Details"));
        qaGrid.add(quickButton("Faculty Directory", "View Faculty Details"));
        qaGrid.add(quickButton("Mark Attendance", "Mark Attendance"));
        qaGrid.add(quickButton("View Attendance", "View Attendance"));
        qaGrid.add(quickButton("Enter Marks", "Enter Marks"));
        qaGrid.add(quickButton("Exam Results", "Examination Results"));
        qaGrid.add(quickButton("Pay Student Fee", "Student Fee Form"));
        qaGrid.add(quickButton("Fee History", "Fee Payment History"));
        quickPanel.add(qaGrid, BorderLayout.CENTER);

        center.add(bannerCard, BorderLayout.CENTER);
        center.add(quickPanel, BorderLayout.EAST);
        body.add(center, BorderLayout.CENTER);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                refreshStats();
            }
        });

        refreshStats();
        setVisible(true);
    }

    private JPanel kpiCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UiTheme.BORDER),
                        new EmptyBorder(14, 16, 14, 16)
                )
        ));

        JLabel title = new JLabel(label);
        title.setFont(UiTheme.FONT_SMALL);
        title.setForeground(UiTheme.TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(UiTheme.TEXT_DARK);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JButton quickButton(String label, String actionCommand) {
        JButton btn = new JButton(label);
        btn.setActionCommand(actionCommand);
        btn.setFont(UiTheme.FONT_LABEL);
        btn.setBackground(new Color(241, 245, 249));
        btn.setForeground(UiTheme.PRIMARY);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(8, 10, 8, 10)
        ));
        btn.addActionListener(this);
        return btn;
    }

    private JMenuBar buildMenuBar() {
        JMenuBar mb = new JMenuBar();
        mb.setBackground(Color.WHITE);

        JMenu newInfo = new JMenu("New Information");
        newInfo.add(menuItem("New Faculty Information"));
        newInfo.add(menuItem("New Student Information"));
        mb.add(newInfo);

        JMenu details = new JMenu("View Details");
        details.add(menuItem("View Faculty Details"));
        details.add(menuItem("View Student Details"));
        mb.add(details);

        JMenu updateInfo = new JMenu("Update Details");
        updateInfo.add(menuItem("Update Faculty Details"));
        updateInfo.add(menuItem("Update Student Details"));
        mb.add(updateInfo);

        JMenu leave = new JMenu("Apply Leave");
        leave.add(menuItem("Faculty Leave"));
        leave.add(menuItem("Student Leave"));
        mb.add(leave);

        JMenu leaveDetails = new JMenu("Leave Details");
        leaveDetails.add(menuItem("Faculty Leave Details"));
        leaveDetails.add(menuItem("Student Leave Details"));
        mb.add(leaveDetails);

        JMenu attendance = new JMenu("Attendance");
        attendance.add(menuItem("Mark Attendance"));
        attendance.add(menuItem("View Attendance"));
        mb.add(attendance);

        JMenu exam = new JMenu("Examination");
        exam.add(menuItem("Examination Results"));
        exam.add(menuItem("Enter Marks"));
        mb.add(exam);

        JMenu courses = new JMenu("Courses");
        courses.add(menuItem("Manage Courses"));
        mb.add(courses);

        JMenu fee = new JMenu("Fee Details");
        fee.add(menuItem("Fee Structure"));
        fee.add(menuItem("Student Fee Form"));
        fee.add(menuItem("Fee Payment History"));
        mb.add(fee);

        JMenu utility = new JMenu("Utility");
        utility.add(menuItem("Calculator"));
        utility.add(menuItem("Notepad"));
        mb.add(utility);

        JMenu about = new JMenu("About");
        about.add(menuItem("About"));
        mb.add(about);

        JMenu exit = new JMenu("Exit");
        exit.add(menuItem("Logout"));
        exit.add(menuItem("Exit"));
        mb.add(exit);

        return mb;
    }

    private JMenuItem menuItem(String text) {
        JMenuItem item = new JMenuItem(text);
        item.setBackground(Color.WHITE);
        item.addActionListener(this);
        return item;
    }

    private void refreshStats() {
        try {
            Map<String, Object> stats = repo.getDashboardStats();
            valStudents.setText(String.valueOf(stats.get("students")));
            valTeachers.setText(String.valueOf(stats.get("teachers")));
            valCourses.setText(String.valueOf(stats.get("courses")));
            valLeaves.setText(String.valueOf(stats.get("pendingLeaves")));
            valFees.setText(AcademicUtils.formatCurrency((Double) stats.get("totalFees")));
        } catch (Exception ex) {
            valStudents.setText("-");
            valTeachers.setText("-");
            valCourses.setText("-");
            valLeaves.setText("-");
            valFees.setText("-");
        }
    }

    private void logout() {
        if (UiTheme.confirm(this, "Are you sure you want to logout?", "Logout")) {
            dispose();
            new Login();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();
        switch (cmd) {
            case "Exit":
                if (UiTheme.confirm(this, "Exit the University Management System?", "Exit")) {
                    System.exit(0);
                }
                break;
            case "Logout":
                logout();
                break;
            case "Calculator":
                launchUtility("calc.exe", "Calculator");
                break;
            case "Notepad":
                launchUtility("notepad.exe", "Notepad");
                break;
            case "New Faculty Information":
                new AddFaculty();
                break;
            case "New Student Information":
                new AddStudent();
                break;
            case "View Faculty Details":
                new TeacherDetails();
                break;
            case "View Student Details":
                new StudentDetails();
                break;
            case "Faculty Leave":
                new TeacherLeave();
                break;
            case "Student Leave":
                new StudentLeave();
                break;
            case "Faculty Leave Details":
                new TeacherLeaveDetails();
                break;
            case "Student Leave Details":
                new StudentLeaveDetails();
                break;
            case "Update Faculty Details":
                new UpdateTeacher();
                break;
            case "Update Student Details":
                new updateStudent();
                break;
            case "Enter Marks":
                new EnterMarks();
                break;
            case "Examination Results":
                new ExaminationDetails();
                break;
            case "Fee Structure":
                new FreeStructure();
                break;
            case "Student Fee Form":
                new StudentFeeForm();
                break;
            case "Fee Payment History":
                new FeePaymentHistory();
                break;
            case "Mark Attendance":
                new StudentAttendance();
                break;
            case "View Attendance":
                new ViewAttendance();
                break;
            case "Manage Courses":
                new CourseManagement();
                break;
            case "About":
                new About();
                break;
            default:
                break;
        }
    }

    private void launchUtility(String executable, String label) {
        try {
            new ProcessBuilder(executable).start();
        } catch (Exception ex) {
            UiTheme.showError(this, "Could not open " + label + ": " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        UiTheme.applySystemLookAndFeel();
        SwingUtilities.invokeLater(main_class::new);
    }
}
