package university.management.system.db;

import university.management.system.Conn;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Unified data access layer supporting:
 * - Zero-dependency local UTF-8 CSV storage (default: db.mode=local)
 * - MySQL 8+ via parameterized PreparedStatements (db.mode=mysql)
 */
public final class UniversityRepository {

    public static final String[] LOGIN_COLS = {"username", "password", "role"};
    public static final String[] STUDENT_COLS = {"name", "fname", "rollno", "dob", "address", "phone", "email", "class_x", "class_xii", "aadhar", "course", "branch"};
    public static final String[] TEACHER_COLS = {"name", "fname", "empId", "dob", "address", "phone", "email", "class_x", "class_xii", "aadhar", "education", "department"};
    public static final String[] STUDENT_LEAVE_COLS = {"id", "rollno", "date", "duration", "reason", "status"};
    public static final String[] TEACHER_LEAVE_COLS = {"id", "empId", "date", "duration", "reason", "status"};
    public static final String[] SUBJECT_COLS = {"rollno", "semester", "subj1", "subj2", "subj3", "subj4", "subj5"};
    public static final String[] MARKS_COLS = {"rollno", "semester", "mrk1", "mrk2", "mrk3", "mrk4", "mrk5"};
    public static final String[] FEE_COLS = {"course", "semester1", "semester2", "semester3", "semester4", "semester5", "semester6", "semester7", "semester8"};
    public static final String[] FEE_PAYMENT_COLS = {"receipt_id", "rollno", "course", "branch", "semester", "total", "payment_date"};
    public static final String[] COURSE_COLS = {"course", "branches", "duration_years", "description"};
    public static final String[] ATTENDANCE_COLS = {"date", "rollno", "name", "course", "branch", "status"};

    public static final String[] SEMESTERS = {
            "1st Semester", "2nd Semester", "3rd Semester", "4th Semester",
            "5th Semester", "6th Semester", "7th Semester", "8th Semester"
    };

    public static final String[] FEE_SEMESTER_KEYS = {
            "semester1", "semester2", "semester3", "semester4",
            "semester5", "semester6", "semester7", "semester8"
    };

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final UniversityRepository INSTANCE = new UniversityRepository();

    private final boolean mysqlMode;
    private final Path dataDir;
    private final Random random = new Random();

    private UniversityRepository() {
        this.mysqlMode = AppConfig.isMySqlMode();
        this.dataDir = Paths.get(AppConfig.getDataDir());
        if (!mysqlMode) {
            seedIfNeeded();
        }
    }

    public static UniversityRepository getInstance() {
        return INSTANCE;
    }

    public boolean isMySqlMode() {
        return mysqlMode;
    }

    public String getModeLabel() {
        return mysqlMode ? "MySQL (" + AppConfig.getJdbcUrl() + ")" : "Local Storage (" + dataDir.toAbsolutePath() + ")";
    }

    // ==================== AUTH ====================

    public boolean authenticate(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null) {
            return false;
        }
        String u = username.trim();
        if (mysqlMode) {
            String sql = "SELECT password FROM login WHERE username = ?";
            try (Connection c = Conn.openConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, u);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return PasswordUtil.verify(password, rs.getString("password"));
                    }
                    return false;
                }
            } catch (SQLException e) {
                throw new RuntimeException("Database login failed: " + e.getMessage(), e);
            }
        }
        synchronized (this) {
            for (Map<String, String> row : readTable("login")) {
                if (u.equals(row.get("username"))) {
                    return PasswordUtil.verify(password, row.get("password"));
                }
            }
            return false;
        }
    }

    // ==================== ID GENERATION ====================

    public String generateUniqueRollNo() {
        Set<String> existing = new LinkedHashSet<>(getStudentRollNumbers());
        for (int i = 0; i < 1000; i++) {
            String id = "1409" + (1000 + random.nextInt(9000));
            if (!existing.contains(id)) {
                return id;
            }
        }
        return "1409" + (System.currentTimeMillis() % 100000L);
    }

    public String generateUniqueEmpId() {
        Set<String> existing = new LinkedHashSet<>(getTeacherEmpIds());
        for (int i = 0; i < 1000; i++) {
            String id = "101" + (1000 + random.nextInt(9000));
            if (!existing.contains(id)) {
                return id;
            }
        }
        return "101" + (System.currentTimeMillis() % 100000L);
    }

    private String generateReceiptId() {
        return "RCP" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                + "-" + (1000 + random.nextInt(9000));
    }

    // ==================== STUDENTS ====================

    public List<Map<String, String>> getAllStudents() {
        if (mysqlMode) {
            return queryMySql("SELECT " + joinCols(STUDENT_COLS) + " FROM student ORDER BY rollno");
        }
        synchronized (this) {
            return readTable("student");
        }
    }

    public List<String> getStudentRollNumbers() {
        List<String> ids = new ArrayList<>();
        for (Map<String, String> row : getAllStudents()) {
            ids.add(row.getOrDefault("rollno", ""));
        }
        return ids;
    }

    public Map<String, String> getStudentByRollNo(String rollno) {
        if (rollno == null || rollno.trim().isEmpty()) {
            return null;
        }
        if (mysqlMode) {
            List<Map<String, String>> list = queryMySql(
                    "SELECT " + joinCols(STUDENT_COLS) + " FROM student WHERE rollno = ?",
                    rollno.trim()
            );
            return list.isEmpty() ? null : list.get(0);
        }
        synchronized (this) {
            for (Map<String, String> row : readTable("student")) {
                if (rollno.trim().equals(row.get("rollno"))) {
                    return row;
                }
            }
            return null;
        }
    }

    public void addStudent(Map<String, String> student) {
        if (mysqlMode) {
            String sql = "INSERT INTO student (" + joinCols(STUDENT_COLS) + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
            execMySql(sql, valuesFor(STUDENT_COLS, student));
            return;
        }
        synchronized (this) {
            List<Map<String, String>> rows = readTable("student");
            String roll = student.getOrDefault("rollno", "");
            for (Map<String, String> r : rows) {
                if (roll.equals(r.get("rollno"))) {
                    throw new IllegalArgumentException("Student roll number already exists: " + roll);
                }
            }
            rows.add(normalize(STUDENT_COLS, student));
            writeTable("student", STUDENT_COLS, rows);
        }
    }

    public boolean updateStudent(String rollno, String address, String phone, String email,
                                 String aadhar, String course, String branch) {
        if (mysqlMode) {
            String sql = "UPDATE student SET address=?, phone=?, email=?, aadhar=?, course=?, branch=? WHERE rollno=?";
            return execMySql(sql, address, phone, email, aadhar, course, branch, rollno) > 0;
        }
        synchronized (this) {
            List<Map<String, String>> rows = readTable("student");
            boolean updated = false;
            for (Map<String, String> r : rows) {
                if (rollno.equals(r.get("rollno"))) {
                    r.put("address", address);
                    r.put("phone", phone);
                    r.put("email", email);
                    r.put("aadhar", aadhar);
                    r.put("course", course);
                    r.put("branch", branch);
                    updated = true;
                    break;
                }
            }
            if (updated) {
                writeTable("student", STUDENT_COLS, rows);
            }
            return updated;
        }
    }

    public boolean deleteStudent(String rollno) {
        if (mysqlMode) {
            execMySql("DELETE FROM studentleave WHERE rollno=?", rollno);
            execMySql("DELETE FROM marks WHERE rollno=?", rollno);
            execMySql("DELETE FROM subject WHERE rollno=?", rollno);
            execMySql("DELETE FROM attendance WHERE rollno=?", rollno);
            execMySql("DELETE FROM feecollege WHERE rollno=?", rollno);
            return execMySql("DELETE FROM student WHERE rollno=?", rollno) > 0;
        }
        synchronized (this) {
            boolean removed = deleteWhere("student", STUDENT_COLS, "rollno", rollno);
            if (removed) {
                deleteWhere("student_leave", STUDENT_LEAVE_COLS, "rollno", rollno);
                deleteWhere("marks", MARKS_COLS, "rollno", rollno);
                deleteWhere("subject", SUBJECT_COLS, "rollno", rollno);
                deleteWhere("attendance", ATTENDANCE_COLS, "rollno", rollno);
                deleteWhere("fee_college", FEE_PAYMENT_COLS, "rollno", rollno);
            }
            return removed;
        }
    }

    // ==================== TEACHERS ====================

    public List<Map<String, String>> getAllTeachers() {
        if (mysqlMode) {
            return queryMySql("SELECT " + joinCols(TEACHER_COLS) + " FROM teacher ORDER BY empId");
        }
        synchronized (this) {
            return readTable("teacher");
        }
    }

    public List<String> getTeacherEmpIds() {
        List<String> ids = new ArrayList<>();
        for (Map<String, String> row : getAllTeachers()) {
            ids.add(row.getOrDefault("empId", ""));
        }
        return ids;
    }

    public Map<String, String> getTeacherByEmpId(String empId) {
        if (empId == null || empId.trim().isEmpty()) {
            return null;
        }
        if (mysqlMode) {
            List<Map<String, String>> list = queryMySql(
                    "SELECT " + joinCols(TEACHER_COLS) + " FROM teacher WHERE empId = ?",
                    empId.trim()
            );
            return list.isEmpty() ? null : list.get(0);
        }
        synchronized (this) {
            for (Map<String, String> row : readTable("teacher")) {
                if (empId.trim().equals(row.get("empId"))) {
                    return row;
                }
            }
            return null;
        }
    }

    public void addTeacher(Map<String, String> teacher) {
        if (mysqlMode) {
            String sql = "INSERT INTO teacher (" + joinCols(TEACHER_COLS) + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
            execMySql(sql, valuesFor(TEACHER_COLS, teacher));
            return;
        }
        synchronized (this) {
            List<Map<String, String>> rows = readTable("teacher");
            String empId = teacher.getOrDefault("empId", "");
            for (Map<String, String> r : rows) {
                if (empId.equals(r.get("empId"))) {
                    throw new IllegalArgumentException("Employee ID already exists: " + empId);
                }
            }
            rows.add(normalize(TEACHER_COLS, teacher));
            writeTable("teacher", TEACHER_COLS, rows);
        }
    }

    public boolean updateTeacher(String empId, String address, String phone, String email,
                                 String aadhar, String education, String department) {
        if (mysqlMode) {
            String sql = "UPDATE teacher SET address=?, phone=?, email=?, aadhar=?, education=?, department=? WHERE empId=?";
            return execMySql(sql, address, phone, email, aadhar, education, department, empId) > 0;
        }
        synchronized (this) {
            List<Map<String, String>> rows = readTable("teacher");
            boolean updated = false;
            for (Map<String, String> r : rows) {
                if (empId.equals(r.get("empId"))) {
                    r.put("address", address);
                    r.put("phone", phone);
                    r.put("email", email);
                    r.put("aadhar", aadhar);
                    r.put("education", education);
                    r.put("department", department);
                    updated = true;
                    break;
                }
            }
            if (updated) {
                writeTable("teacher", TEACHER_COLS, rows);
            }
            return updated;
        }
    }

    public boolean deleteTeacher(String empId) {
        if (mysqlMode) {
            execMySql("DELETE FROM teacherleave WHERE empId=?", empId);
            return execMySql("DELETE FROM teacher WHERE empId=?", empId) > 0;
        }
        synchronized (this) {
            boolean removed = deleteWhere("teacher", TEACHER_COLS, "empId", empId);
            if (removed) {
                deleteWhere("teacher_leave", TEACHER_LEAVE_COLS, "empId", empId);
            }
            return removed;
        }
    }

    // ==================== LEAVES ====================

    public List<Map<String, String>> getStudentLeaves() {
        if (mysqlMode) {
            return queryMySql("SELECT " + joinCols(STUDENT_LEAVE_COLS) + " FROM studentleave ORDER BY id DESC");
        }
        synchronized (this) {
            return readTable("student_leave");
        }
    }

    public void addStudentLeave(String rollno, String date, String duration, String reason) {
        if (mysqlMode) {
            execMySql("INSERT INTO studentleave (rollno, date, duration, reason, status) VALUES (?,?,?,?,?)",
                    rollno, date, duration, reason, "Pending");
            return;
        }
        synchronized (this) {
            List<Map<String, String>> rows = readTable("student_leave");
            rows.add(mapOf(STUDENT_LEAVE_COLS,
                    nextId(rows), rollno, date, duration, reason == null ? "" : reason, "Pending"));
            writeTable("student_leave", STUDENT_LEAVE_COLS, rows);
        }
    }

    public void updateStudentLeaveStatus(String id, String status) {
        if (mysqlMode) {
            execMySql("UPDATE studentleave SET status=? WHERE id=?", status, id);
            return;
        }
        synchronized (this) {
            List<Map<String, String>> rows = readTable("student_leave");
            for (Map<String, String> r : rows) {
                if (id.equals(r.get("id"))) {
                    r.put("status", status);
                    break;
                }
            }
            writeTable("student_leave", STUDENT_LEAVE_COLS, rows);
        }
    }

    public void deleteStudentLeave(String id) {
        if (mysqlMode) {
            execMySql("DELETE FROM studentleave WHERE id=?", id);
            return;
        }
        synchronized (this) {
            deleteWhere("student_leave", STUDENT_LEAVE_COLS, "id", id);
        }
    }

    public List<Map<String, String>> getTeacherLeaves() {
        if (mysqlMode) {
            return queryMySql("SELECT " + joinCols(TEACHER_LEAVE_COLS) + " FROM teacherleave ORDER BY id DESC");
        }
        synchronized (this) {
            return readTable("teacher_leave");
        }
    }

    public void addTeacherLeave(String empId, String date, String duration, String reason) {
        if (mysqlMode) {
            execMySql("INSERT INTO teacherleave (empId, date, duration, reason, status) VALUES (?,?,?,?,?)",
                    empId, date, duration, reason, "Pending");
            return;
        }
        synchronized (this) {
            List<Map<String, String>> rows = readTable("teacher_leave");
            rows.add(mapOf(TEACHER_LEAVE_COLS,
                    nextId(rows), empId, date, duration, reason == null ? "" : reason, "Pending"));
            writeTable("teacher_leave", TEACHER_LEAVE_COLS, rows);
        }
    }

    public void updateTeacherLeaveStatus(String id, String status) {
        if (mysqlMode) {
            execMySql("UPDATE teacherleave SET status=? WHERE id=?", status, id);
            return;
        }
        synchronized (this) {
            List<Map<String, String>> rows = readTable("teacher_leave");
            for (Map<String, String> r : rows) {
                if (id.equals(r.get("id"))) {
                    r.put("status", status);
                    break;
                }
            }
            writeTable("teacher_leave", TEACHER_LEAVE_COLS, rows);
        }
    }

    public void deleteTeacherLeave(String id) {
        if (mysqlMode) {
            execMySql("DELETE FROM teacherleave WHERE id=?", id);
            return;
        }
        synchronized (this) {
            deleteWhere("teacher_leave", TEACHER_LEAVE_COLS, "id", id);
        }
    }

    // ==================== SUBJECTS & MARKS ====================

    public boolean hasMarks(String rollno, String semester) {
        return getMarksRecord(rollno, semester) != null;
    }

    public Map<String, String> getSubjectRecord(String rollno, String semester) {
        if (mysqlMode) {
            List<Map<String, String>> list = queryMySql(
                    "SELECT " + joinCols(SUBJECT_COLS) + " FROM subject WHERE rollno=? AND semester=?",
                    rollno, semester
            );
            return list.isEmpty() ? null : list.get(0);
        }
        synchronized (this) {
            for (Map<String, String> r : readTable("subject")) {
                if (rollno.equals(r.get("rollno")) && semester.equals(r.get("semester"))) {
                    return r;
                }
            }
            return null;
        }
    }

    public Map<String, String> getMarksRecord(String rollno, String semester) {
        if (mysqlMode) {
            List<Map<String, String>> list = queryMySql(
                    "SELECT " + joinCols(MARKS_COLS) + " FROM marks WHERE rollno=? AND semester=?",
                    rollno, semester
            );
            return list.isEmpty() ? null : list.get(0);
        }
        synchronized (this) {
            for (Map<String, String> r : readTable("marks")) {
                if (rollno.equals(r.get("rollno")) && semester.equals(r.get("semester"))) {
                    return r;
                }
            }
            return null;
        }
    }

    public List<String> getSemestersForStudent(String rollno) {
        Set<String> sems = new LinkedHashSet<>();
        if (mysqlMode) {
            for (Map<String, String> r : queryMySql("SELECT semester FROM marks WHERE rollno=? ORDER BY semester", rollno)) {
                sems.add(r.get("semester"));
            }
        } else {
            synchronized (this) {
                for (Map<String, String> r : readTable("marks")) {
                    if (rollno.equals(r.get("rollno"))) {
                        sems.add(r.get("semester"));
                    }
                }
            }
        }
        return new ArrayList<>(sems);
    }

    public void saveMarks(String rollno, String semester, String[] subjects, String[] marks) {
        if (mysqlMode) {
            if (getSubjectRecord(rollno, semester) != null) {
                execMySql("UPDATE subject SET subj1=?, subj2=?, subj3=?, subj4=?, subj5=? WHERE rollno=? AND semester=?",
                        subjects[0], subjects[1], subjects[2], subjects[3], subjects[4], rollno, semester);
            } else {
                execMySql("INSERT INTO subject (" + joinCols(SUBJECT_COLS) + ") VALUES (?,?,?,?,?,?,?)",
                        rollno, semester, subjects[0], subjects[1], subjects[2], subjects[3], subjects[4]);
            }
            if (getMarksRecord(rollno, semester) != null) {
                execMySql("UPDATE marks SET mrk1=?, mrk2=?, mrk3=?, mrk4=?, mrk5=? WHERE rollno=? AND semester=?",
                        marks[0], marks[1], marks[2], marks[3], marks[4], rollno, semester);
            } else {
                execMySql("INSERT INTO marks (" + joinCols(MARKS_COLS) + ") VALUES (?,?,?,?,?,?,?)",
                        rollno, semester, marks[0], marks[1], marks[2], marks[3], marks[4]);
            }
            return;
        }
        synchronized (this) {
            upsertRollSem("subject", SUBJECT_COLS,
                    mapOf(SUBJECT_COLS, rollno, semester, subjects[0], subjects[1], subjects[2], subjects[3], subjects[4]));
            upsertRollSem("marks", MARKS_COLS,
                    mapOf(MARKS_COLS, rollno, semester, marks[0], marks[1], marks[2], marks[3], marks[4]));
        }
    }

    private void upsertRollSem(String table, String[] cols, Map<String, String> record) {
        List<Map<String, String>> rows = readTable(table);
        String roll = record.get("rollno");
        String sem = record.get("semester");
        boolean replaced = false;
        for (int i = 0; i < rows.size(); i++) {
            Map<String, String> r = rows.get(i);
            if (roll.equals(r.get("rollno")) && sem.equals(r.get("semester"))) {
                rows.set(i, record);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            rows.add(record);
        }
        writeTable(table, cols, rows);
    }

    // ==================== COURSES ====================

    public List<Map<String, String>> getAllCourses() {
        if (mysqlMode) {
            return queryMySql("SELECT " + joinCols(COURSE_COLS) + " FROM courses ORDER BY course");
        }
        synchronized (this) {
            return readTable("courses");
        }
    }

    public List<String> getCourseNames() {
        List<String> names = new ArrayList<>();
        for (Map<String, String> r : getAllCourses()) {
            names.add(r.getOrDefault("course", ""));
        }
        return names;
    }

    public List<String> getBranchesForCourse(String courseName) {
        for (Map<String, String> r : getAllCourses()) {
            if (courseName != null && courseName.equalsIgnoreCase(r.get("course"))) {
                String raw = r.getOrDefault("branches", "");
                List<String> branches = new ArrayList<>();
                for (String b : raw.split(";")) {
                    if (!b.trim().isEmpty()) {
                        branches.add(b.trim());
                    }
                }
                if (!branches.isEmpty()) {
                    return branches;
                }
            }
        }
        return Arrays.asList("Computer Science", "Electronics", "Mechanical", "Civil", "IT");
    }

    public List<String> getAllDistinctBranches() {
        Set<String> branches = new LinkedHashSet<>();
        for (Map<String, String> r : getAllCourses()) {
            for (String b : r.getOrDefault("branches", "").split(";")) {
                if (!b.trim().isEmpty()) {
                    branches.add(b.trim());
                }
            }
        }
        if (branches.isEmpty()) {
            branches.addAll(Arrays.asList("Computer Science", "Electronics", "Mechanical", "Civil", "IT"));
        }
        return new ArrayList<>(branches);
    }

    public void saveCourse(String course, String branches, String durationYears, String description) {
        if (mysqlMode) {
            List<Map<String, String>> existing = queryMySql("SELECT course FROM courses WHERE course=?", course);
            if (!existing.isEmpty()) {
                execMySql("UPDATE courses SET branches=?, duration_years=?, description=? WHERE course=?",
                        branches, durationYears, description, course);
            } else {
                execMySql("INSERT INTO courses (" + joinCols(COURSE_COLS) + ") VALUES (?,?,?,?)",
                        course, branches, durationYears, description);
            }
            return;
        }
        synchronized (this) {
            List<Map<String, String>> rows = readTable("courses");
            boolean found = false;
            for (Map<String, String> r : rows) {
                if (course.equalsIgnoreCase(r.get("course"))) {
                    r.put("course", course);
                    r.put("branches", branches);
                    r.put("duration_years", durationYears);
                    r.put("description", description);
                    found = true;
                    break;
                }
            }
            if (!found) {
                rows.add(mapOf(COURSE_COLS, course, branches, durationYears, description));
            }
            writeTable("courses", COURSE_COLS, rows);
        }
    }

    public boolean deleteCourse(String course) {
        if (mysqlMode) {
            return execMySql("DELETE FROM courses WHERE course=?", course) > 0;
        }
        synchronized (this) {
            return deleteWhere("courses", COURSE_COLS, "course", course);
        }
    }

    // ==================== FEE STRUCTURE & PAYMENTS ====================

    public List<Map<String, String>> getFeeStructure() {
        if (mysqlMode) {
            return queryMySql("SELECT " + joinCols(FEE_COLS) + " FROM fee ORDER BY course");
        }
        synchronized (this) {
            return readTable("fee");
        }
    }

    public String getFeeAmount(String course, String semesterKey) {
        if (course == null || semesterKey == null) {
            return "";
        }
        for (Map<String, String> r : getFeeStructure()) {
            if (course.equalsIgnoreCase(r.get("course"))) {
                return r.getOrDefault(semesterKey, "");
            }
        }
        return "";
    }

    public void saveFeeRow(Map<String, String> feeRow) {
        String course = feeRow.getOrDefault("course", "");
        if (mysqlMode) {
            List<Map<String, String>> existing = queryMySql("SELECT course FROM fee WHERE course=?", course);
            if (!existing.isEmpty()) {
                execMySql("UPDATE fee SET semester1=?,semester2=?,semester3=?,semester4=?,semester5=?,semester6=?,semester7=?,semester8=? WHERE course=?",
                        feeRow.get("semester1"), feeRow.get("semester2"), feeRow.get("semester3"), feeRow.get("semester4"),
                        feeRow.get("semester5"), feeRow.get("semester6"), feeRow.get("semester7"), feeRow.get("semester8"), course);
            } else {
                execMySql("INSERT INTO fee (" + joinCols(FEE_COLS) + ") VALUES (?,?,?,?,?,?,?,?,?)",
                        valuesFor(FEE_COLS, feeRow));
            }
            return;
        }
        synchronized (this) {
            List<Map<String, String>> rows = readTable("fee");
            boolean found = false;
            for (int i = 0; i < rows.size(); i++) {
                if (course.equalsIgnoreCase(rows.get(i).get("course"))) {
                    rows.set(i, normalize(FEE_COLS, feeRow));
                    found = true;
                    break;
                }
            }
            if (!found) {
                rows.add(normalize(FEE_COLS, feeRow));
            }
            writeTable("fee", FEE_COLS, rows);
        }
    }

    public List<Map<String, String>> getFeePayments() {
        if (mysqlMode) {
            return queryMySql("SELECT " + joinCols(FEE_PAYMENT_COLS) + " FROM feecollege ORDER BY payment_date DESC, receipt_id DESC");
        }
        synchronized (this) {
            List<Map<String, String>> rows = readTable("fee_college");
            Collections.reverse(rows);
            return rows;
        }
    }

    public boolean hasPaidFee(String rollno, String semester) {
        for (Map<String, String> r : getFeePayments()) {
            if (rollno.equals(r.get("rollno")) && semester.equalsIgnoreCase(r.get("semester"))) {
                return true;
            }
        }
        return false;
    }

    public String addFeePayment(String rollno, String course, String branch, String semester, String total) {
        String receiptId = generateReceiptId();
        String today = LocalDate.now().format(DATE_FMT);
        if (mysqlMode) {
            execMySql("INSERT INTO feecollege (" + joinCols(FEE_PAYMENT_COLS) + ") VALUES (?,?,?,?,?,?,?)",
                    receiptId, rollno, course, branch, semester, total, today);
            return receiptId;
        }
        synchronized (this) {
            List<Map<String, String>> rows = readTable("fee_college");
            rows.add(mapOf(FEE_PAYMENT_COLS, receiptId, rollno, course, branch, semester, total, today));
            writeTable("fee_college", FEE_PAYMENT_COLS, rows);
            return receiptId;
        }
    }

    public boolean deleteFeePayment(String receiptId) {
        if (mysqlMode) {
            return execMySql("DELETE FROM feecollege WHERE receipt_id=?", receiptId) > 0;
        }
        synchronized (this) {
            return deleteWhere("fee_college", FEE_PAYMENT_COLS, "receipt_id", receiptId);
        }
    }

    // ==================== ATTENDANCE ====================

    public List<Map<String, String>> getAttendanceRecords() {
        if (mysqlMode) {
            return queryMySql("SELECT " + joinCols(ATTENDANCE_COLS) + " FROM attendance ORDER BY date DESC, rollno");
        }
        synchronized (this) {
            List<Map<String, String>> rows = readTable("attendance");
            Collections.reverse(rows);
            return rows;
        }
    }

    public void saveAttendanceBatch(String date, List<Map<String, String>> entries) {
        if (mysqlMode) {
            for (Map<String, String> entry : entries) {
                String roll = entry.get("rollno");
                execMySql("DELETE FROM attendance WHERE date=? AND rollno=?", date, roll);
                execMySql("INSERT INTO attendance (" + joinCols(ATTENDANCE_COLS) + ") VALUES (?,?,?,?,?,?)",
                        date, roll, entry.get("name"), entry.get("course"), entry.get("branch"), entry.get("status"));
            }
            return;
        }
        synchronized (this) {
            List<Map<String, String>> rows = readTable("attendance");
            for (Map<String, String> entry : entries) {
                String roll = entry.get("rollno");
                rows.removeIf(r -> date.equals(r.get("date")) && roll.equals(r.get("rollno")));
                rows.add(mapOf(ATTENDANCE_COLS, date, roll, entry.get("name"),
                        entry.get("course"), entry.get("branch"), entry.get("status")));
            }
            writeTable("attendance", ATTENDANCE_COLS, rows);
        }
    }

    // ==================== DASHBOARD STATS ====================

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        int students = getAllStudents().size();
        int teachers = getAllTeachers().size();
        int courses = getAllCourses().size();

        int pendingLeaves = 0;
        for (Map<String, String> l : getStudentLeaves()) {
            if ("Pending".equalsIgnoreCase(l.getOrDefault("status", "Pending"))) {
                pendingLeaves++;
            }
        }
        for (Map<String, String> l : getTeacherLeaves()) {
            if ("Pending".equalsIgnoreCase(l.getOrDefault("status", "Pending"))) {
                pendingLeaves++;
            }
        }

        double totalFees = 0.0;
        for (Map<String, String> p : getFeePayments()) {
            try {
                totalFees += Double.parseDouble(p.getOrDefault("total", "0").replaceAll("[^0-9.]", ""));
            } catch (NumberFormatException ignored) {
            }
        }

        stats.put("students", students);
        stats.put("teachers", teachers);
        stats.put("courses", courses);
        stats.put("pendingLeaves", pendingLeaves);
        stats.put("totalFees", totalFees);
        return stats;
    }

    // ==================== SEEDING ====================

    private void seedIfNeeded() {
        try {
            Files.createDirectories(dataDir);
        } catch (Exception e) {
            throw new RuntimeException("Could not create data directory: " + dataDir, e);
        }

        if (!Files.exists(tableFile("login"))) {
            List<Map<String, String>> logins = new ArrayList<>();
            logins.add(mapOf(LOGIN_COLS, "admin", PasswordUtil.hash("admin"), "Administrator"));
            logins.add(mapOf(LOGIN_COLS, "staff", PasswordUtil.hash("staff123"), "Staff"));
            writeTable("login", LOGIN_COLS, logins);
        }

        if (!Files.exists(tableFile("courses"))) {
            List<Map<String, String>> courses = new ArrayList<>();
            courses.add(mapOf(COURSE_COLS, "B.Tech", "Computer Science;Electronics;Mechanical;Civil;IT", "4", "Bachelor of Technology"));
            courses.add(mapOf(COURSE_COLS, "BBA", "Finance;Marketing;HR;General", "3", "Bachelor of Business Administration"));
            courses.add(mapOf(COURSE_COLS, "BCA", "Computer Applications;Data Science;Cloud Computing", "3", "Bachelor of Computer Applications"));
            courses.add(mapOf(COURSE_COLS, "BSc", "Computer Science;Physics;Mathematics;Chemistry", "3", "Bachelor of Science"));
            courses.add(mapOf(COURSE_COLS, "MSc", "Computer Science;Physics;Mathematics;Data Analytics", "2", "Master of Science"));
            courses.add(mapOf(COURSE_COLS, "MBA", "Finance;Marketing;HR;Operations;IT", "2", "Master of Business Administration"));
            courses.add(mapOf(COURSE_COLS, "MCA", "Software Engineering;AI & ML;Cybersecurity", "2", "Master of Computer Applications"));
            courses.add(mapOf(COURSE_COLS, "MCom", "Accounting;Finance;Taxation", "2", "Master of Commerce"));
            courses.add(mapOf(COURSE_COLS, "MA", "English;Economics;History", "2", "Master of Arts"));
            courses.add(mapOf(COURSE_COLS, "BA", "English;Economics;Political Science;Psychology", "3", "Bachelor of Arts"));
            writeTable("courses", COURSE_COLS, courses);
        }

        if (!Files.exists(tableFile("fee"))) {
            List<Map<String, String>> fees = new ArrayList<>();
            fees.add(mapOf(FEE_COLS, "B.Tech", "48000", "45000", "45000", "45000", "48000", "48000", "50000", "50000"));
            fees.add(mapOf(FEE_COLS, "BBA", "32000", "30000", "30000", "30000", "32000", "32000", "0", "0"));
            fees.add(mapOf(FEE_COLS, "BCA", "35000", "33000", "33000", "33000", "35000", "35000", "0", "0"));
            fees.add(mapOf(FEE_COLS, "BSc", "22000", "20000", "20000", "20000", "22000", "22000", "0", "0"));
            fees.add(mapOf(FEE_COLS, "MSc", "28000", "26000", "26000", "28000", "0", "0", "0", "0"));
            fees.add(mapOf(FEE_COLS, "MBA", "65000", "62000", "62000", "65000", "0", "0", "0", "0"));
            fees.add(mapOf(FEE_COLS, "MCA", "45000", "42000", "42000", "45000", "0", "0", "0", "0"));
            fees.add(mapOf(FEE_COLS, "MCom", "20000", "19000", "19000", "20000", "0", "0", "0", "0"));
            fees.add(mapOf(FEE_COLS, "MA", "18000", "17000", "17000", "18000", "0", "0", "0", "0"));
            fees.add(mapOf(FEE_COLS, "BA", "15000", "14000", "14000", "14000", "15000", "15000", "0", "0"));
            writeTable("fee", FEE_COLS, fees);
        }

        if (!Files.exists(tableFile("student"))) {
            List<Map<String, String>> students = new ArrayList<>();
            students.add(mapOf(STUDENT_COLS, "Aarav Sharma", "Rajesh Sharma", "14091021", "14 May 2004", "42 MG Road, Pune", "9876543210", "aarav.sharma@jisuniversity.ac.in", "92.4", "89.8", "452189741201", "B.Tech", "Computer Science"));
            students.add(mapOf(STUDENT_COLS, "Priya Patel", "Suresh Patel", "14091022", "02 Nov 2004", "18 Satellite Rd, Ahmedabad", "9823456710", "priya.patel@jisuniversity.ac.in", "94.0", "91.2", "562189741202", "B.Tech", "Electronics"));
            students.add(mapOf(STUDENT_COLS, "Rohan Verma", "Anil Verma", "14091023", "21 Feb 2005", "7 Civil Lines, Jaipur", "9712345608", "rohan.verma@jisuniversity.ac.in", "86.5", "84.0", "672189741203", "BCA", "Data Science"));
            students.add(mapOf(STUDENT_COLS, "Ananya Iyer", "Karthik Iyer", "14091024", "09 Aug 2003", "29 Adyar, Chennai", "9845012345", "ananya.iyer@jisuniversity.ac.in", "95.2", "93.6", "782189741204", "MBA", "Finance"));
            students.add(mapOf(STUDENT_COLS, "Kabir Singh", "Harpreet Singh", "14091025", "17 Jan 2004", "105 Model Town, Ludhiana", "9811223344", "kabir.singh@jisuniversity.ac.in", "88.0", "85.5", "892189741205", "BBA", "Marketing"));
            writeTable("student", STUDENT_COLS, students);
        }

        if (!Files.exists(tableFile("teacher"))) {
            List<Map<String, String>> teachers = new ArrayList<>();
            teachers.add(mapOf(TEACHER_COLS, "Dr. Meera Nair", "Gopal Nair", "1012041", "12 Mar 1982", "14 Indiranagar, Bengaluru", "9880011223", "meera.nair@jisuniversity.ac.in", "94.5", "93.0", "234156789001", "M.Tech", "Computer Science"));
            teachers.add(mapOf(TEACHER_COLS, "Prof. Vikram Rao", "Narayan Rao", "1012042", "27 Sep 1979", "8 Banjara Hills, Hyderabad", "9700112233", "vikram.rao@jisuniversity.ac.in", "90.0", "88.5", "234156789002", "Ph.D", "Electronics"));
            teachers.add(mapOf(TEACHER_COLS, "Prof. Sneha Kulkarni", "Mahesh Kulkarni", "1012043", "05 Jul 1985", "55 Kothrud, Pune", "9822334455", "sneha.k@jisuniversity.ac.in", "91.8", "90.4", "234156789003", "MBA", "Finance"));
            teachers.add(mapOf(TEACHER_COLS, "Prof. Arjun Mehta", "Deepak Mehta", "1012044", "19 Dec 1980", "22 Navrangpura, Ahmedabad", "9898776655", "arjun.mehta@jisuniversity.ac.in", "89.2", "87.9", "234156789004", "M.Tech", "Mechanical"));
            writeTable("teacher", TEACHER_COLS, teachers);
        }

        if (!Files.exists(tableFile("subject"))) {
            List<Map<String, String>> subjects = new ArrayList<>();
            subjects.add(mapOf(SUBJECT_COLS, "14091021", "1st Semester", "Data Structures", "Discrete Maths", "Digital Logic", "Java Programming", "Operating Systems"));
            subjects.add(mapOf(SUBJECT_COLS, "14091021", "2nd Semester", "Algorithms", "DBMS", "Computer Networks", "Software Engineering", "Web Technologies"));
            subjects.add(mapOf(SUBJECT_COLS, "14091022", "1st Semester", "Circuit Theory", "Signals & Systems", "Analog Electronics", "Engineering Maths", "C Programming"));
            writeTable("subject", SUBJECT_COLS, subjects);
        }

        if (!Files.exists(tableFile("marks"))) {
            List<Map<String, String>> marks = new ArrayList<>();
            marks.add(mapOf(MARKS_COLS, "14091021", "1st Semester", "88", "82", "79", "91", "85"));
            marks.add(mapOf(MARKS_COLS, "14091021", "2nd Semester", "90", "86", "84", "88", "92"));
            marks.add(mapOf(MARKS_COLS, "14091022", "1st Semester", "78", "85", "81", "89", "76"));
            writeTable("marks", MARKS_COLS, marks);
        }

        if (!Files.exists(tableFile("student_leave"))) {
            List<Map<String, String>> leaves = new ArrayList<>();
            leaves.add(mapOf(STUDENT_LEAVE_COLS, "1", "14091021", LocalDate.now().minusDays(2).format(DATE_FMT), "Full Day", "Medical appointment", "Approved"));
            leaves.add(mapOf(STUDENT_LEAVE_COLS, "2", "14091023", LocalDate.now().plusDays(1).format(DATE_FMT), "Half Day", "Family function", "Pending"));
            writeTable("student_leave", STUDENT_LEAVE_COLS, leaves);
        }

        if (!Files.exists(tableFile("teacher_leave"))) {
            List<Map<String, String>> leaves = new ArrayList<>();
            leaves.add(mapOf(TEACHER_LEAVE_COLS, "1", "1012042", LocalDate.now().plusDays(2).format(DATE_FMT), "Full Day", "Academic conference", "Pending"));
            writeTable("teacher_leave", TEACHER_LEAVE_COLS, leaves);
        }

        if (!Files.exists(tableFile("fee_college"))) {
            List<Map<String, String>> payments = new ArrayList<>();
            payments.add(mapOf(FEE_PAYMENT_COLS, "RCP20261110-1001", "14091021", "B.Tech", "Computer Science", "semester1", "48000", "10 Nov 2026"));
            payments.add(mapOf(FEE_PAYMENT_COLS, "RCP20261115-1002", "14091022", "B.Tech", "Electronics", "semester1", "48000", "15 Nov 2026"));
            payments.add(mapOf(FEE_PAYMENT_COLS, "RCP20261201-1003", "14091024", "MBA", "Finance", "semester1", "65000", "01 Dec 2026"));
            writeTable("fee_college", FEE_PAYMENT_COLS, payments);
        }

        if (!Files.exists(tableFile("attendance"))) {
            String today = LocalDate.now().format(DATE_FMT);
            List<Map<String, String>> att = new ArrayList<>();
            att.add(mapOf(ATTENDANCE_COLS, today, "14091021", "Aarav Sharma", "B.Tech", "Computer Science", "Present"));
            att.add(mapOf(ATTENDANCE_COLS, today, "14091022", "Priya Patel", "B.Tech", "Electronics", "Present"));
            att.add(mapOf(ATTENDANCE_COLS, today, "14091023", "Rohan Verma", "BCA", "Data Science", "Absent"));
            att.add(mapOf(ATTENDANCE_COLS, today, "14091024", "Ananya Iyer", "MBA", "Finance", "Present"));
            att.add(mapOf(ATTENDANCE_COLS, today, "14091025", "Kabir Singh", "BBA", "Marketing", "Late"));
            writeTable("attendance", ATTENDANCE_COLS, att);
        }
    }

    // ==================== LOW-LEVEL HELPERS ====================

    private Path tableFile(String name) {
        return dataDir.resolve(name + ".csv");
    }

    private List<Map<String, String>> readTable(String name) {
        return CsvStore.read(tableFile(name));
    }

    private void writeTable(String name, String[] cols, List<Map<String, String>> rows) {
        CsvStore.write(tableFile(name), cols, rows);
    }

    private boolean deleteWhere(String table, String[] cols, String keyCol, String keyVal) {
        List<Map<String, String>> rows = readTable(table);
        boolean removed = rows.removeIf(r -> keyVal.equals(r.get(keyCol)));
        if (removed) {
            writeTable(table, cols, rows);
        }
        return removed;
    }

    private String nextId(List<Map<String, String>> rows) {
        int max = 0;
        for (Map<String, String> r : rows) {
            try {
                int id = Integer.parseInt(r.getOrDefault("id", "0"));
                if (id > max) {
                    max = id;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return String.valueOf(max + 1);
    }

    private static Map<String, String> mapOf(String[] cols, String... values) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < cols.length; i++) {
            map.put(cols[i], i < values.length && values[i] != null ? values[i] : "");
        }
        return map;
    }

    private static Map<String, String> normalize(String[] cols, Map<String, String> input) {
        Map<String, String> map = new LinkedHashMap<>();
        for (String c : cols) {
            map.put(c, input.getOrDefault(c, ""));
        }
        return map;
    }

    private static Object[] valuesFor(String[] cols, Map<String, String> input) {
        Object[] out = new Object[cols.length];
        for (int i = 0; i < cols.length; i++) {
            out[i] = input.getOrDefault(cols[i], "");
        }
        return out;
    }

    private static String joinCols(String[] cols) {
        return String.join(", ", cols);
    }

    private List<Map<String, String>> queryMySql(String sql, Object... params) {
        List<Map<String, String>> rows = new ArrayList<>();
        try (Connection c = Conn.openConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int count = meta.getColumnCount();
                while (rs.next()) {
                    Map<String, String> row = new LinkedHashMap<>();
                    for (int i = 1; i <= count; i++) {
                        String val = rs.getString(i);
                        row.put(meta.getColumnLabel(i), val == null ? "" : val);
                    }
                    rows.add(row);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("MySQL query error: " + e.getMessage(), e);
        }
        return rows;
    }

    private int execMySql(String sql, Object... params) {
        try (Connection c = Conn.openConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("MySQL update error: " + e.getMessage(), e);
        }
    }

    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setString(i + 1, params[i] == null ? "" : String.valueOf(params[i]));
        }
    }
}
