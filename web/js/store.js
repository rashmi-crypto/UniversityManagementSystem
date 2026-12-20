/* JIS University — Client-side Persistent Store (localStorage) */
(function () {
  const DB_KEY = "jis_ums_data_v1";
  const SESSION_KEY = "jis_ums_session_v1";

  const SEMESTERS = [
    "1st Semester", "2nd Semester", "3rd Semester", "4th Semester",
    "5th Semester", "6th Semester", "7th Semester", "8th Semester"
  ];
  const FEE_KEYS = [
    "semester1", "semester2", "semester3", "semester4",
    "semester5", "semester6", "semester7", "semester8"
  ];

  function formatSemesterLabel(key) {
    const match = /^semester(\d+)$/i.exec(String(key || ""));
    return match ? `Semester ${match[1]}` : String(key || "");
  }

  function todayFormatted() {
    return new Date().toISOString().slice(0, 10);
  }

  function formatDisplayDate(iso) {
    if (!iso) return "";
    const parts = iso.split("-");
    if (parts.length !== 3) return iso;
    const months = ["Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"];
    const m = parseInt(parts[1], 10) - 1;
    return `${parts[2]} ${months[m] || parts[1]} ${parts[0]}`;
  }

  function seedData() {
    const today = todayFormatted();
    return {
      users: [
        { username: "admin", password: hashSimple("admin"), role: "Administrator" },
        { username: "staff", password: hashSimple("staff123"), role: "Staff" }
      ],
      courses: [
        { course: "B.Tech", branches: "Computer Science;Electronics;Mechanical;Civil;IT", duration_years: "4", description: "Bachelor of Technology" },
        { course: "BBA", branches: "Finance;Marketing;HR;General", duration_years: "3", description: "Bachelor of Business Administration" },
        { course: "BCA", branches: "Computer Applications;Data Science;Cloud Computing", duration_years: "3", description: "Bachelor of Computer Applications" },
        { course: "BSc", branches: "Computer Science;Physics;Mathematics;Chemistry", duration_years: "3", description: "Bachelor of Science" },
        { course: "MSc", branches: "Computer Science;Physics;Mathematics;Data Analytics", duration_years: "2", description: "Master of Science" },
        { course: "MBA", branches: "Finance;Marketing;HR;Operations;IT", duration_years: "2", description: "Master of Business Administration" },
        { course: "MCA", branches: "Software Engineering;AI & ML;Cybersecurity", duration_years: "2", description: "Master of Computer Applications" },
        { course: "MCom", branches: "Accounting;Finance;Taxation", duration_years: "2", description: "Master of Commerce" },
        { course: "MA", branches: "English;Economics;History", duration_years: "2", description: "Master of Arts" },
        { course: "BA", branches: "English;Economics;Political Science;Psychology", duration_years: "3", description: "Bachelor of Arts" }
      ],
      fees: [
        { course: "B.Tech", semester1: "48000", semester2: "45000", semester3: "45000", semester4: "45000", semester5: "48000", semester6: "48000", semester7: "50000", semester8: "50000" },
        { course: "BBA", semester1: "32000", semester2: "30000", semester3: "30000", semester4: "30000", semester5: "32000", semester6: "32000", semester7: "0", semester8: "0" },
        { course: "BCA", semester1: "35000", semester2: "33000", semester3: "33000", semester4: "33000", semester5: "35000", semester6: "35000", semester7: "0", semester8: "0" },
        { course: "BSc", semester1: "22000", semester2: "20000", semester3: "20000", semester4: "20000", semester5: "22000", semester6: "22000", semester7: "0", semester8: "0" },
        { course: "MSc", semester1: "28000", semester2: "26000", semester3: "26000", semester4: "28000", semester5: "0", semester6: "0", semester7: "0", semester8: "0" },
        { course: "MBA", semester1: "65000", semester2: "62000", semester3: "62000", semester4: "65000", semester5: "0", semester6: "0", semester7: "0", semester8: "0" },
        { course: "MCA", semester1: "45000", semester2: "42000", semester3: "42000", semester4: "45000", semester5: "0", semester6: "0", semester7: "0", semester8: "0" },
        { course: "MCom", semester1: "20000", semester2: "19000", semester3: "19000", semester4: "20000", semester5: "0", semester6: "0", semester7: "0", semester8: "0" },
        { course: "MA", semester1: "18000", semester2: "17000", semester3: "17000", semester4: "18000", semester5: "0", semester6: "0", semester7: "0", semester8: "0" },
        { course: "BA", semester1: "15000", semester2: "14000", semester3: "14000", semester4: "14000", semester5: "15000", semester6: "15000", semester7: "0", semester8: "0" }
      ],
      students: [
        { name: "Aarav Sharma", fname: "Rajesh Sharma", rollno: "14091021", dob: "2004-05-14", address: "42 MG Road, Pune", phone: "9876543210", email: "aarav.sharma@jisuniversity.ac.in", class_x: "92.4", class_xii: "89.8", aadhar: "452189741201", course: "B.Tech", branch: "Computer Science" },
        { name: "Priya Patel", fname: "Suresh Patel", rollno: "14091022", dob: "2004-11-02", address: "18 Satellite Rd, Ahmedabad", phone: "9823456710", email: "priya.patel@jisuniversity.ac.in", class_x: "94.0", class_xii: "91.2", aadhar: "562189741202", course: "B.Tech", branch: "Electronics" },
        { name: "Rohan Verma", fname: "Anil Verma", rollno: "14091023", dob: "2005-02-21", address: "7 Civil Lines, Jaipur", phone: "9712345608", email: "rohan.verma@jisuniversity.ac.in", class_x: "86.5", class_xii: "84.0", aadhar: "672189741203", course: "BCA", branch: "Data Science" },
        { name: "Ananya Iyer", fname: "Karthik Iyer", rollno: "14091024", dob: "2003-08-09", address: "29 Adyar, Chennai", phone: "9845012345", email: "ananya.iyer@jisuniversity.ac.in", class_x: "95.2", class_xii: "93.6", aadhar: "782189741204", course: "MBA", branch: "Finance" },
        { name: "Kabir Singh", fname: "Harpreet Singh", rollno: "14091025", dob: "2004-01-17", address: "105 Model Town, Ludhiana", phone: "9811223344", email: "kabir.singh@jisuniversity.ac.in", class_x: "88.0", class_xii: "85.5", aadhar: "892189741205", course: "BBA", branch: "Marketing" }
      ],
      teachers: [
        { name: "Dr. Meera Nair", fname: "Gopal Nair", empId: "1012041", dob: "1982-03-12", address: "14 Indiranagar, Bengaluru", phone: "9880011223", email: "meera.nair@jisuniversity.ac.in", class_x: "94.5", class_xii: "93.0", aadhar: "234156789001", education: "M.Tech", department: "Computer Science" },
        { name: "Prof. Vikram Rao", fname: "Narayan Rao", empId: "1012042", dob: "1979-09-27", address: "8 Banjara Hills, Hyderabad", phone: "9700112233", email: "vikram.rao@jisuniversity.ac.in", class_x: "90.0", class_xii: "88.5", aadhar: "234156789002", education: "Ph.D", department: "Electronics" },
        { name: "Prof. Sneha Kulkarni", fname: "Mahesh Kulkarni", empId: "1012043", dob: "1985-07-05", address: "55 Kothrud, Pune", phone: "9822334455", email: "sneha.k@jisuniversity.ac.in", class_x: "91.8", class_xii: "90.4", aadhar: "234156789003", education: "MBA", department: "Finance" },
        { name: "Prof. Arjun Mehta", fname: "Deepak Mehta", empId: "1012044", dob: "1980-12-19", address: "22 Navrangpura, Ahmedabad", phone: "9898776655", email: "arjun.mehta@jisuniversity.ac.in", class_x: "89.2", class_xii: "87.9", aadhar: "234156789004", education: "M.Tech", department: "Mechanical" }
      ],
      marks: [
        { rollno: "14091021", semester: "1st Semester", subjects: ["Data Structures", "Discrete Maths", "Digital Logic", "Java Programming", "Operating Systems"], scores: [88, 82, 79, 91, 85] },
        { rollno: "14091021", semester: "2nd Semester", subjects: ["Algorithms", "DBMS", "Computer Networks", "Software Engineering", "Web Technologies"], scores: [90, 86, 84, 88, 92] },
        { rollno: "14091022", semester: "1st Semester", subjects: ["Circuit Theory", "Signals & Systems", "Analog Electronics", "Engineering Maths", "C Programming"], scores: [78, 85, 81, 89, 76] }
      ],
      studentLeaves: [
        { id: 1, rollno: "14091021", date: "2026-12-18", duration: "Full Day", reason: "Medical appointment", status: "Approved" },
        { id: 2, rollno: "14091023", date: "2026-12-21", duration: "Half Day", reason: "Family function", status: "Pending" }
      ],
      teacherLeaves: [
        { id: 1, empId: "1012042", date: "2026-12-22", duration: "Full Day", reason: "Academic conference", status: "Pending" }
      ],
      feePayments: [
        { receipt_id: "RCP20261110-1001", rollno: "14091021", course: "B.Tech", branch: "Computer Science", semester: "semester1", total: 48000, payment_date: "2026-11-10" },
        { receipt_id: "RCP20261115-1002", rollno: "14091022", course: "B.Tech", branch: "Electronics", semester: "semester1", total: 48000, payment_date: "2026-11-15" },
        { receipt_id: "RCP20261201-1003", rollno: "14091024", course: "MBA", branch: "Finance", semester: "semester1", total: 65000, payment_date: "2026-12-01" }
      ],
      attendance: [
        { date: today, rollno: "14091021", name: "Aarav Sharma", course: "B.Tech", branch: "Computer Science", status: "Present" },
        { date: today, rollno: "14091022", name: "Priya Patel", course: "B.Tech", branch: "Electronics", status: "Present" },
        { date: today, rollno: "14091023", name: "Rohan Verma", course: "BCA", branch: "Data Science", status: "Absent" },
        { date: today, rollno: "14091024", name: "Ananya Iyer", course: "MBA", branch: "Finance", status: "Present" },
        { date: today, rollno: "14091025", name: "Kabir Singh", course: "BBA", branch: "Marketing", status: "Late" }
      ]
    };
  }

  function hashSimple(str) {
    let h1 = 0xdeadbeef ^ str.length;
    let h2 = 0x41c6ce57 ^ str.length;
    for (let i = 0; i < str.length; i++) {
      const ch = str.charCodeAt(i);
      h1 = Math.imul(h1 ^ ch, 2654435761);
      h2 = Math.imul(h2 ^ ch, 1597334677);
    }
    h1 = Math.imul(h1 ^ (h1 >>> 16), 2246822507) ^ Math.imul(h2 ^ (h2 >>> 13), 3266489909);
    h2 = Math.imul(h2 ^ (h2 >>> 16), 2246822507) ^ Math.imul(h1 ^ (h1 >>> 13), 3266489909);
    return "h1$" + (4294967296 * (2097151 & h2) + (h1 >>> 0)).toString(36);
  }

  function load() {
    try {
      const raw = localStorage.getItem(DB_KEY);
      if (raw) return JSON.parse(raw);
    } catch (_) {}
    const fresh = seedData();
    save(fresh);
    return fresh;
  }

  function save(db) {
    localStorage.setItem(DB_KEY, JSON.stringify(db));
  }

  let db = load();

  window.UMSStore = {
    SEMESTERS,
    FEE_KEYS,
    todayFormatted,
    formatDisplayDate,
    formatSemesterLabel,

    getSession() {
      try {
        const raw = localStorage.getItem(SESSION_KEY);
        return raw ? JSON.parse(raw) : null;
      } catch (_) {
        return null;
      }
    },

    login(username, password) {
      const u = (username || "").trim();
      const user = db.users.find((x) => x.username === u);
      if (!user) return null;
      if (user.password !== hashSimple(password)) return null;
      const session = { username: user.username, role: user.role };
      localStorage.setItem(SESSION_KEY, JSON.stringify(session));
      return session;
    },

    logout() {
      localStorage.removeItem(SESSION_KEY);
    },

    // Students
    getStudents() { return db.students; },
    getStudent(rollno) { return db.students.find((s) => s.rollno === rollno) || null; },
    generateRollNo() {
      const set = new Set(db.students.map((s) => s.rollno));
      let id;
      do { id = "1409" + Math.floor(1000 + Math.random() * 9000); } while (set.has(id));
      return id;
    },
    addStudent(s) { db.students.push(s); save(db); },
    updateStudent(rollno, patch) {
      const idx = db.students.findIndex((s) => s.rollno === rollno);
      if (idx === -1) return false;
      db.students[idx] = { ...db.students[idx], ...patch, rollno };
      save(db);
      return true;
    },
    deleteStudent(rollno) {
      db.students = db.students.filter((s) => s.rollno !== rollno);
      db.marks = db.marks.filter((m) => m.rollno !== rollno);
      db.studentLeaves = db.studentLeaves.filter((l) => l.rollno !== rollno);
      db.attendance = db.attendance.filter((a) => a.rollno !== rollno);
      db.feePayments = db.feePayments.filter((p) => p.rollno !== rollno);
      save(db);
    },

    // Teachers
    getTeachers() { return db.teachers; },
    getTeacher(empId) { return db.teachers.find((t) => t.empId === empId) || null; },
    generateEmpId() {
      const set = new Set(db.teachers.map((t) => t.empId));
      let id;
      do { id = "101" + Math.floor(1000 + Math.random() * 9000); } while (set.has(id));
      return id;
    },
    addTeacher(t) { db.teachers.push(t); save(db); },
    updateTeacher(empId, patch) {
      const idx = db.teachers.findIndex((t) => t.empId === empId);
      if (idx === -1) return false;
      db.teachers[idx] = { ...db.teachers[idx], ...patch, empId };
      save(db);
      return true;
    },
    deleteTeacher(empId) {
      db.teachers = db.teachers.filter((t) => t.empId !== empId);
      db.teacherLeaves = db.teacherLeaves.filter((l) => l.empId !== empId);
      save(db);
    },

    // Courses
    getCourses() { return db.courses; },
    getBranchesFor(courseName) {
      const c = db.courses.find((x) => x.course.toLowerCase() === (courseName || "").toLowerCase());
      if (!c) return ["Computer Science", "Electronics", "Mechanical", "Civil", "IT"];
      return c.branches.split(";").map((b) => b.trim()).filter(Boolean);
    },
    getAllBranches() {
      const set = new Set();
      db.courses.forEach((c) => c.branches.split(";").map((b) => b.trim()).filter(Boolean).forEach((b) => set.add(b)));
      return Array.from(set);
    },
    saveCourse(entry, isEdit) {
      if (isEdit) {
        const idx = db.courses.findIndex((c) => c.course.toLowerCase() === entry.course.toLowerCase());
        if (idx >= 0) db.courses[idx] = entry;
      } else {
        if (db.courses.some((c) => c.course.toLowerCase() === entry.course.toLowerCase())) {
          throw new Error(`Course "${entry.course}" already exists.`);
        }
        db.courses.push(entry);
        if (!db.fees.some((f) => f.course.toLowerCase() === entry.course.toLowerCase())) {
          db.fees.push({ course: entry.course, semester1: "0", semester2: "0", semester3: "0", semester4: "0", semester5: "0", semester6: "0", semester7: "0", semester8: "0" });
        }
      }
      save(db);
    },
    deleteCourse(courseName) {
      db.courses = db.courses.filter((c) => c.course !== courseName);
      save(db);
    },

    // Leaves
    getStudentLeaves() { return [...db.studentLeaves].sort((a, b) => b.id - a.id); },
    addStudentLeave(entry) {
      const id = db.studentLeaves.reduce((m, x) => Math.max(m, x.id), 0) + 1;
      db.studentLeaves.push({ id, ...entry, status: "Pending" });
      save(db);
    },
    setStudentLeaveStatus(id, status) {
      const item = db.studentLeaves.find((x) => x.id === Number(id));
      if (item) { item.status = status; save(db); }
    },
    deleteStudentLeave(id) {
      db.studentLeaves = db.studentLeaves.filter((x) => x.id !== Number(id));
      save(db);
    },

    getTeacherLeaves() { return [...db.teacherLeaves].sort((a, b) => b.id - a.id); },
    addTeacherLeave(entry) {
      const id = db.teacherLeaves.reduce((m, x) => Math.max(m, x.id), 0) + 1;
      db.teacherLeaves.push({ id, ...entry, status: "Pending" });
      save(db);
    },
    setTeacherLeaveStatus(id, status) {
      const item = db.teacherLeaves.find((x) => x.id === Number(id));
      if (item) { item.status = status; save(db); }
    },
    deleteTeacherLeave(id) {
      db.teacherLeaves = db.teacherLeaves.filter((x) => x.id !== Number(id));
      save(db);
    },

    // Marks
    getMarksRecord(rollno, semester) {
      return db.marks.find((m) => m.rollno === rollno && m.semester === semester) || null;
    },
    getSemestersFor(rollno) {
      return db.marks.filter((m) => m.rollno === rollno).map((m) => m.semester);
    },
    saveMarks(rollno, semester, subjects, scores) {
      const idx = db.marks.findIndex((m) => m.rollno === rollno && m.semester === semester);
      const rec = { rollno, semester, subjects, scores };
      if (idx >= 0) db.marks[idx] = rec; else db.marks.push(rec);
      save(db);
    },

    // Fees
    getFees() { return db.fees; },
    getFeeAmount(course, semKey) {
      const row = db.fees.find((f) => f.course.toLowerCase() === (course || "").toLowerCase());
      return row ? Number(row[semKey] || 0) : 0;
    },
    saveFeeRow(course, values) {
      const idx = db.fees.findIndex((f) => f.course.toLowerCase() === course.toLowerCase());
      const row = { course, ...values };
      if (idx >= 0) db.fees[idx] = row; else db.fees.push(row);
      save(db);
    },
    getPayments() { return [...db.feePayments].reverse(); },
    hasPaid(rollno, semester) {
      return db.feePayments.some((p) => p.rollno === rollno && p.semester === semester);
    },
    addPayment(rollno, course, branch, semester, total) {
      const dateIso = todayFormatted();
      const receipt_id = "RCP" + dateIso.replaceAll("-", "") + "-" + Math.floor(1000 + Math.random() * 9000);
      const payment = { receipt_id, rollno, course, branch, semester, total: Number(total), payment_date: dateIso };
      db.feePayments.push(payment);
      save(db);
      return payment;
    },
    deletePayment(receiptId) {
      db.feePayments = db.feePayments.filter((p) => p.receipt_id !== receiptId);
      save(db);
    },

    // Attendance
    getAttendance() { return [...db.attendance].sort((a, b) => b.date.localeCompare(a.date)); },
    saveAttendanceBatch(date, entries) {
      const rolls = new Set(entries.map((e) => e.rollno));
      db.attendance = db.attendance.filter((a) => !(a.date === date && rolls.has(a.rollno)));
      entries.forEach((e) => db.attendance.push({ date, ...e }));
      save(db);
    },

    // Stats
    getStats() {
      const pendingLeaves =
        db.studentLeaves.filter((l) => l.status === "Pending").length +
        db.teacherLeaves.filter((l) => l.status === "Pending").length;
      const totalFees = db.feePayments.reduce((sum, p) => sum + Number(p.total || 0), 0);
      const attTotal = db.attendance.length;
      const attPresent = db.attendance.filter((a) => a.status === "Present" || a.status === "Late").length;
      const attRate = attTotal ? ((attPresent * 100) / attTotal).toFixed(1) : "0.0";
      return {
        students: db.students.length,
        teachers: db.teachers.length,
        courses: db.courses.length,
        pendingLeaves,
        totalFees,
        attRate
      };
    },

    // Backup / Reset
    exportJson() {
      return JSON.stringify(db, null, 2);
    },
    importJson(raw) {
      const parsed = JSON.parse(raw);
      const requiredArrays = [
        "users", "courses", "fees", "students", "teachers",
        "marks", "studentLeaves", "teacherLeaves", "feePayments", "attendance"
      ];
      if (!parsed || typeof parsed !== "object" || !requiredArrays.every((k) => Array.isArray(parsed[k]))) {
        throw new Error("Invalid backup file format (missing required collections).");
      }
      db = parsed;
      save(db);
    },
    resetDemo() {
      db = seedData();
      save(db);
    }
  };
})();
