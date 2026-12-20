/* A.V Technical University — Complete Web Application */
(function () {
  const S = window.UMSStore;
  const UI = window.UMSUI;
  const { esc, currency, grade, statusBadge, toast, openModal, closeModal } = UI;

  const NAV = [
    { section: "Overview" },
    { id: "dashboard", icon: "&#9635;", label: "Dashboard", title: "Dashboard", sub: "Overview of university records and live analytics" },
    { section: "Directory" },
    { id: "students", icon: "&#127891;", label: "Students", title: "Student Directory", sub: "Register, search, update, delete, or export students" },
    { id: "faculty", icon: "&#128104;&#8205;&#127979;", label: "Faculty", title: "Faculty Directory", sub: "Manage teaching staff and department assignments" },
    { id: "courses", icon: "&#128218;", label: "Courses", title: "Courses & Branches", sub: "Manage degree programs synced with admissions & fees" },
    { section: "Operations" },
    { id: "attendance", icon: "&#9989;", label: "Attendance", title: "Attendance", sub: "Mark daily attendance and monitor student attendance rate" },
    { id: "leaves", icon: "&#128197;", label: "Leave Requests", title: "Leave Management", sub: "Submit, approve, reject, and review leave requests" },
    { id: "exams", icon: "&#128221;", label: "Examinations", title: "Examinations & Results", sub: "Enter semester marks and print official marksheets" },
    { section: "Finance" },
    { id: "fees", icon: "&#128179;", label: "Fee Management", title: "Fee Management", sub: "Fee structure, student fee payments, and receipt history" },
    { section: "System" },
    { id: "about", icon: "&#8505;", label: "About & Backup", title: "About & Data Backup", sub: "System details, JSON backup/restore, and reset demo data" }
  ];

  let currentView = "dashboard";
  const viewContainer = document.getElementById("view-container");
  const sidebarNav = document.getElementById("sidebar-nav");
  const sidebar = document.getElementById("sidebar");
  const sidebarBackdrop = document.getElementById("sidebar-backdrop");

  // ==================== AUTH ====================
  function showLogin() {
    document.getElementById("login-view").hidden = false;
    document.getElementById("app-view").hidden = true;
    document.getElementById("login-username").focus();
  }

  function showApp(session) {
    document.getElementById("login-view").hidden = true;
    document.getElementById("app-view").hidden = false;
    document.getElementById("user-name").textContent = session.username;
    document.getElementById("user-role").textContent = session.role;
    document.getElementById("user-avatar").textContent = (session.username || "A")[0].toUpperCase();
    renderNav();
    navigate("dashboard");
  }

  document.getElementById("toggle-password").addEventListener("change", (e) => {
    document.getElementById("login-password").type = e.target.checked ? "text" : "password";
  });

  document.getElementById("login-form").addEventListener("submit", (e) => {
    e.preventDefault();
    const u = document.getElementById("login-username").value.trim();
    const p = document.getElementById("login-password").value;
    const err = document.getElementById("login-error");
    if (!u || !p) {
      err.textContent = "Please enter both username and password.";
      err.hidden = false;
      return;
    }
    const session = S.login(u, p);
    if (!session) {
      err.textContent = "Invalid username or password. Try admin / admin.";
      err.hidden = false;
      return;
    }
    err.hidden = true;
    document.getElementById("login-password").value = "";
    showApp(session);
    toast(`Welcome back, ${session.username}!`);
  });

  document.getElementById("logout-btn").addEventListener("click", () => {
    if (confirm("Are you sure you want to logout?")) {
      S.logout();
      showLogin();
    }
  });

  document.getElementById("quick-add-student").addEventListener("click", () => openStudentModal(null));
  document.getElementById("quick-pay-fee").addEventListener("click", () => navigate("fees", "pay"));

  function closeMobileMenu() {
    sidebar.classList.remove("open");
    sidebarBackdrop.hidden = true;
  }
  document.getElementById("menu-toggle").addEventListener("click", () => {
    sidebar.classList.add("open");
    sidebarBackdrop.hidden = false;
  });
  sidebarBackdrop.addEventListener("click", closeMobileMenu);

  // ==================== NAV ====================
  function renderNav() {
    sidebarNav.innerHTML = NAV.map((item) => {
      if (item.section) return `<div class="nav-section">${esc(item.section)}</div>`;
      return `<button class="nav-item ${item.id === currentView ? "active" : ""}" data-view="${item.id}" type="button">
        <span class="nav-icon">${item.icon}</span><span>${esc(item.label)}</span>
      </button>`;
    }).join("");

    sidebarNav.querySelectorAll(".nav-item").forEach((btn) => {
      btn.addEventListener("click", () => {
        navigate(btn.dataset.view);
        closeMobileMenu();
      });
    });
  }

  function navigate(viewId, subTab) {
    currentView = viewId;
    const meta = NAV.find((n) => n.id === viewId) || NAV[1];
    document.getElementById("page-title").textContent = meta.title;
    document.getElementById("page-subtitle").textContent = meta.sub;
    sidebarNav.querySelectorAll(".nav-item").forEach((b) => {
      b.classList.toggle("active", b.dataset.view === viewId);
    });
    window.scrollTo({ top: 0 });
    switch (viewId) {
      case "dashboard": renderDashboard(); break;
      case "students": renderStudents(); break;
      case "faculty": renderFaculty(); break;
      case "courses": renderCourses(); break;
      case "attendance": renderAttendance(subTab); break;
      case "leaves": renderLeaves(subTab); break;
      case "exams": renderExams(subTab); break;
      case "fees": renderFees(subTab); break;
      case "about": renderAbout(); break;
      default: renderDashboard();
    }
  }

  // ==================== 1. DASHBOARD ====================
  function renderDashboard() {
    const st = S.getStats();
    const payments = S.getPayments().slice(0, 5);
    const pendingStudentLeaves = S.getStudentLeaves().filter((l) => l.status === "Pending");
    const pendingTeacherLeaves = S.getTeacherLeaves().filter((l) => l.status === "Pending");

    const courseCounts = {};
    S.getStudents().forEach((s) => { courseCounts[s.course] = (courseCounts[s.course] || 0) + 1; });
    const maxCount = Math.max(1, ...Object.values(courseCounts));
    const barsHtml = Object.entries(courseCounts).length
      ? Object.entries(courseCounts).map(([c, n]) => `
          <div class="bar-row">
            <div class="bar-label">${esc(c)}</div>
            <div class="bar-track"><div class="bar-fill" style="width:${(n / maxCount) * 100}%"></div></div>
            <div class="bar-count">${n}</div>
          </div>`).join("")
      : `<div class="empty-state">No students registered yet.</div>`;

    viewContainer.innerHTML = `
      <div class="kpi-grid">
        <div class="kpi-card blue"><div class="kpi-label">Total Students</div><div class="kpi-value">${st.students}</div><div class="kpi-sub">Active enrollments</div></div>
        <div class="kpi-card purple"><div class="kpi-label">Total Faculty</div><div class="kpi-value">${st.teachers}</div><div class="kpi-sub">Across departments</div></div>
        <div class="kpi-card green"><div class="kpi-label">Courses Offered</div><div class="kpi-value">${st.courses}</div><div class="kpi-sub">UG &amp; PG programs</div></div>
        <div class="kpi-card amber"><div class="kpi-label">Pending Leaves</div><div class="kpi-value">${st.pendingLeaves}</div><div class="kpi-sub">Awaiting approval</div></div>
        <div class="kpi-card teal"><div class="kpi-label">Fees Collected</div><div class="kpi-value">${esc(currency(st.totalFees))}</div><div class="kpi-sub">Attendance Rate: ${st.attRate}%</div></div>
      </div>

      <div class="dash-grid">
        <div class="card">
          <div class="campus-hero">
            <img src="assets/campus.jpg" alt="A.V Technical University Campus" />
            <div class="campus-hero-overlay">
              <h2>A.V Technical University Portal</h2>
              <p>Streamlined campus operations for admissions, attendance, leave approvals, exams, and fee receipts.</p>
              <div>
                <button class="btn btn-primary btn-sm" id="hero-students">Manage Students</button>
                <button class="btn btn-outline btn-sm" id="hero-exams" style="margin-left:6px;">View Marksheets</button>
              </div>
            </div>
          </div>
          <div class="card-body">
            <h3 style="margin:0 0 12px;font-size:14px;">Enrollment by Course</h3>
            ${barsHtml}
          </div>
        </div>

        <div class="card">
          <div class="card-header"><h3>Quick Actions</h3></div>
          <div class="card-body">
            <div class="quick-grid">
              <button class="quick-btn" data-qa="add-student">+ Add Student</button>
              <button class="quick-btn" data-qa="add-faculty">+ Add Faculty</button>
              <button class="quick-btn" data-qa="attendance">Mark Attendance</button>
              <button class="quick-btn" data-qa="leaves">Leave Approvals</button>
              <button class="quick-btn" data-qa="enter-marks">Enter Marks</button>
              <button class="quick-btn" data-qa="exams">Exam Results</button>
              <button class="quick-btn" data-qa="pay-fee">Pay Student Fee</button>
              <button class="quick-btn" data-qa="fee-history">Fee Receipts</button>
              <button class="quick-btn" data-qa="courses">Manage Courses</button>
              <button class="quick-btn" data-qa="backup">Backup / Export</button>
            </div>
          </div>
        </div>
      </div>

      <div class="dash-grid-equal">
        <div class="card">
          <div class="card-header">
            <h3>Recent Fee Payments</h3>
            <button class="btn btn-outline btn-sm" id="dash-see-fees">View All</button>
          </div>
          <div class="table-wrap">
            <table>
              <thead><tr><th>Receipt</th><th>Roll No</th><th>Course</th><th>Amount</th><th>Date</th></tr></thead>
              <tbody>
                ${payments.length ? payments.map((p) => `
                  <tr>
                    <td><code>${esc(p.receipt_id)}</code></td>
                    <td>${esc(p.rollno)}</td>
                    <td>${esc(p.course)}</td>
                    <td><strong>${esc(currency(p.total))}</strong></td>
                    <td>${esc(S.formatDisplayDate(p.payment_date))}</td>
                  </tr>`).join("") : `<tr><td colspan="5" class="empty-state">No fee payments yet.</td></tr>`}
              </tbody>
            </table>
          </div>
        </div>

        <div class="card">
          <div class="card-header">
            <h3>Pending Leave Requests</h3>
            <button class="btn btn-outline btn-sm" id="dash-see-leaves">Review All</button>
          </div>
          <div class="table-wrap">
            <table>
              <thead><tr><th>Type</th><th>ID</th><th>Date</th><th>Reason</th><th>Status</th></tr></thead>
              <tbody>
                ${[
                  ...pendingStudentLeaves.map((l) => ({ type: "Student", ref: l.rollno, date: l.date, reason: l.reason, status: l.status })),
                  ...pendingTeacherLeaves.map((l) => ({ type: "Faculty", ref: l.empId, date: l.date, reason: l.reason, status: l.status }))
                ].slice(0, 5).map((l) => `
                  <tr>
                    <td>${esc(l.type)}</td>
                    <td>${esc(l.ref)}</td>
                    <td>${esc(S.formatDisplayDate(l.date))}</td>
                    <td>${esc(l.reason || "-")}</td>
                    <td>${statusBadge(l.status)}</td>
                  </tr>`).join("") || `<tr><td colspan="5" class="empty-state">No pending leaves right now.</td></tr>`}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    `;

    document.getElementById("hero-students").onclick = () => navigate("students");
    document.getElementById("hero-exams").onclick = () => navigate("exams");
    document.getElementById("dash-see-fees").onclick = () => navigate("fees", "history");
    document.getElementById("dash-see-leaves").onclick = () => navigate("leaves");
    viewContainer.querySelectorAll("[data-qa]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const qa = btn.dataset.qa;
        if (qa === "add-student") openStudentModal(null);
        else if (qa === "add-faculty") openTeacherModal(null);
        else if (qa === "attendance") navigate("attendance", "mark");
        else if (qa === "leaves") navigate("leaves");
        else if (qa === "enter-marks") navigate("exams", "enter");
        else if (qa === "exams") navigate("exams", "results");
        else if (qa === "pay-fee") navigate("fees", "pay");
        else if (qa === "fee-history") navigate("fees", "history");
        else if (qa === "courses") navigate("courses");
        else if (qa === "backup") navigate("about");
      });
    });
  }

  // ==================== 2. STUDENTS ====================
  function renderStudents() {
    let query = "";
    viewContainer.innerHTML = `
      <div class="card">
        <div class="toolbar">
          <div class="toolbar-group">
            <input id="stu-search" class="search-input" type="search" placeholder="Search roll no, name, course, branch..." />
          </div>
          <div class="toolbar-group">
            <button id="stu-export" class="btn btn-outline btn-sm">Export CSV</button>
            <button id="stu-add" class="btn btn-primary btn-sm">+ Add Student</button>
          </div>
        </div>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Roll No</th><th>Name</th><th>Course</th><th>Branch</th><th>Phone</th><th>Email</th><th>Aadhar</th><th>Actions</th>
              </tr>
            </thead>
            <tbody id="stu-tbody"></tbody>
          </table>
        </div>
        <div class="table-footer"><span id="stu-count"></span></div>
      </div>
    `;

    function paint() {
      const q = query.toLowerCase();
      const all = S.getStudents();
      const rows = all.filter((s) =>
        !q || [s.rollno, s.name, s.course, s.branch, s.email, s.phone].some((v) => String(v).toLowerCase().includes(q))
      );
      document.getElementById("stu-tbody").innerHTML = rows.length ? rows.map((s) => `
        <tr>
          <td><code>${esc(s.rollno)}</code></td>
          <td><strong>${esc(s.name)}</strong><div style="font-size:11px;color:var(--muted)">Father: ${esc(s.fname)}</div></td>
          <td><span class="badge badge-blue">${esc(s.course)}</span></td>
          <td>${esc(s.branch)}</td>
          <td>${esc(s.phone)}</td>
          <td>${esc(s.email)}</td>
          <td>${esc(s.aadhar)}</td>
          <td class="actions-cell">
            <button class="btn btn-outline btn-sm" data-edit="${esc(s.rollno)}">Edit</button>
            <button class="btn btn-outline btn-sm" data-marks="${esc(s.rollno)}">Marks</button>
            <button class="btn btn-danger btn-sm" data-del="${esc(s.rollno)}">Delete</button>
          </td>
        </tr>`).join("") : `<tr><td colspan="8" class="empty-state">No students match your search.</td></tr>`;
      document.getElementById("stu-count").textContent = `Showing ${rows.length} of ${all.length} student(s)`;

      viewContainer.querySelectorAll("[data-edit]").forEach((b) => b.onclick = () => openStudentModal(b.dataset.edit));
      viewContainer.querySelectorAll("[data-marks]").forEach((b) => b.onclick = () => openMarksheetModal(b.dataset.marks));
      viewContainer.querySelectorAll("[data-del]").forEach((b) => b.onclick = () => {
        const s = S.getStudent(b.dataset.del);
        if (s && confirm(`Delete student ${s.name} (${s.rollno}) and related marks, leaves, attendance, and fees?`)) {
          S.deleteStudent(s.rollno);
          toast("Student deleted.");
          paint();
        }
      });
    }

    document.getElementById("stu-search").addEventListener("input", (e) => { query = e.target.value; paint(); });
    document.getElementById("stu-add").onclick = () => openStudentModal(null);
    document.getElementById("stu-export").onclick = () => {
      const headers = ["Roll No","Name","Father Name","DOB","Address","Phone","Email","Class X","Class XII","Aadhar","Course","Branch"];
      const rows = S.getStudents().map((s) => [s.rollno, s.name, s.fname, s.dob, s.address, s.phone, s.email, s.class_x, s.class_xii, s.aadhar, s.course, s.branch]);
      UI.exportCsv("students.csv", headers, rows);
    };
    paint();
  }

  function openStudentModal(rollno) {
    const existing = rollno ? S.getStudent(rollno) : null;
    const idVal = existing ? existing.rollno : S.generateRollNo();
    const courses = S.getCourses().map((c) => c.course);
    const selCourse = existing ? existing.course : (courses[0] || "B.Tech");
    const branches = S.getBranchesFor(selCourse);

    openModal({
      title: existing ? `Update Student — ${existing.rollno}` : "New Student Registration",
      bodyHtml: `
        <div id="m-err" class="form-error" hidden></div>
        <div class="form-grid">
          <div class="field"><label>Roll Number</label><input id="m-roll" value="${esc(idVal)}" readonly /></div>
          <div class="field"><label>Date of Birth *</label><input id="m-dob" type="date" value="${esc(existing ? existing.dob : "2005-01-01")}" ${existing ? "disabled" : ""} /></div>
          <div class="field"><label>Full Name *</label><input id="m-name" value="${esc(existing ? existing.name : "")}" ${existing ? "readonly" : ""} /></div>
          <div class="field"><label>Father's Name *</label><input id="m-fname" value="${esc(existing ? existing.fname : "")}" ${existing ? "readonly" : ""} /></div>
          <div class="field full"><label>Address *</label><input id="m-address" value="${esc(existing ? existing.address : "")}" /></div>
          <div class="field"><label>Phone (10–12 digits) *</label><input id="m-phone" value="${esc(existing ? existing.phone : "")}" /></div>
          <div class="field"><label>Email *</label><input id="m-email" type="email" value="${esc(existing ? existing.email : "")}" /></div>
          <div class="field"><label>Class X (%) *</label><input id="m-x" type="number" step="0.1" value="${esc(existing ? existing.class_x : "")}" ${existing ? "readonly" : ""} /></div>
          <div class="field"><label>Class XII (%) *</label><input id="m-xii" type="number" step="0.1" value="${esc(existing ? existing.class_xii : "")}" ${existing ? "readonly" : ""} /></div>
          <div class="field"><label>Aadhar Number (12 digits) *</label><input id="m-aadhar" maxlength="12" value="${esc(existing ? existing.aadhar : "")}" /></div>
          <div class="field"><label>Course *</label><select id="m-course">${courses.map((c) => `<option ${c === selCourse ? "selected" : ""}>${esc(c)}</option>`).join("")}</select></div>
          <div class="field full"><label>Branch *</label><select id="m-branch">${branches.map((b) => `<option ${existing && b === existing.branch ? "selected" : ""}>${esc(b)}</option>`).join("")}</select></div>
        </div>
      `,
      buttons: [
        { label: "Cancel", className: "btn-neutral", onClick: (close) => close() },
        {
          label: existing ? "Update Student" : "Save Student",
          className: "btn-primary",
          onClick: (close) => {
            const err = document.getElementById("m-err");
            const name = document.getElementById("m-name").value.trim();
            const fname = document.getElementById("m-fname").value.trim();
            const dob = document.getElementById("m-dob").value;
            const address = document.getElementById("m-address").value.trim();
            const phone = document.getElementById("m-phone").value.trim();
            const email = document.getElementById("m-email").value.trim();
            const x = document.getElementById("m-x").value.trim();
            const xii = document.getElementById("m-xii").value.trim();
            const aadhar = document.getElementById("m-aadhar").value.trim();
            const course = document.getElementById("m-course").value;
            const branch = document.getElementById("m-branch").value;

            const fail = (msg) => { err.textContent = msg; err.hidden = false; };
            if (!existing && (!name || !fname || !dob)) return fail("Name, Father's Name, and DOB are required.");
            if (!address) return fail("Address is required.");
            if (!UI.validatePhone(phone)) return fail("Enter a valid 10–12 digit phone number.");
            if (!UI.validateEmail(email)) return fail("Enter a valid email address.");
            if (!existing && (!UI.validatePct(x) || !UI.validatePct(xii))) return fail("Class X & XII percentages must be between 0 and 100.");
            if (!UI.validateAadhar(aadhar)) return fail("Aadhar number must be exactly 12 digits.");

            if (existing) {
              S.updateStudent(existing.rollno, { address, phone, email, aadhar, course, branch });
              toast("Student updated.");
            } else {
              S.addStudent({ rollno: idVal, name, fname, dob, address, phone, email, class_x: x, class_xii: xii, aadhar, course, branch });
              toast(`Student registered! Roll No: ${idVal}`);
            }
            close();
            if (currentView === "students" || currentView === "dashboard") navigate(currentView);
          }
        }
      ]
    });

    document.getElementById("m-course").addEventListener("change", (e) => {
      const bSel = document.getElementById("m-branch");
      bSel.innerHTML = S.getBranchesFor(e.target.value).map((b) => `<option>${esc(b)}</option>`).join("");
    });
  }

  // ==================== 3. FACULTY ====================
  function renderFaculty() {
    let query = "";
    viewContainer.innerHTML = `
      <div class="card">
        <div class="toolbar">
          <div class="toolbar-group">
            <input id="fac-search" class="search-input" type="search" placeholder="Search emp ID, name, dept, qualification..." />
          </div>
          <div class="toolbar-group">
            <button id="fac-export" class="btn btn-outline btn-sm">Export CSV</button>
            <button id="fac-add" class="btn btn-primary btn-sm">+ Add Faculty</button>
          </div>
        </div>
        <div class="table-wrap">
          <table>
            <thead>
              <tr><th>Emp ID</th><th>Name</th><th>Qualification</th><th>Department</th><th>Phone</th><th>Email</th><th>Aadhar</th><th>Actions</th></tr>
            </thead>
            <tbody id="fac-tbody"></tbody>
          </table>
        </div>
        <div class="table-footer"><span id="fac-count"></span></div>
      </div>
    `;

    function paint() {
      const q = query.toLowerCase();
      const all = S.getTeachers();
      const rows = all.filter((t) =>
        !q || [t.empId, t.name, t.department, t.education, t.email, t.phone].some((v) => String(v).toLowerCase().includes(q))
      );
      document.getElementById("fac-tbody").innerHTML = rows.length ? rows.map((t) => `
        <tr>
          <td><code>${esc(t.empId)}</code></td>
          <td><strong>${esc(t.name)}</strong><div style="font-size:11px;color:var(--muted)">Father: ${esc(t.fname)}</div></td>
          <td><span class="badge badge-blue">${esc(t.education)}</span></td>
          <td>${esc(t.department)}</td>
          <td>${esc(t.phone)}</td>
          <td>${esc(t.email)}</td>
          <td>${esc(t.aadhar)}</td>
          <td class="actions-cell">
            <button class="btn btn-outline btn-sm" data-edit="${esc(t.empId)}">Edit</button>
            <button class="btn btn-danger btn-sm" data-del="${esc(t.empId)}">Delete</button>
          </td>
        </tr>`).join("") : `<tr><td colspan="8" class="empty-state">No faculty match your search.</td></tr>`;
      document.getElementById("fac-count").textContent = `Showing ${rows.length} of ${all.length} faculty member(s)`;

      viewContainer.querySelectorAll("[data-edit]").forEach((b) => b.onclick = () => openTeacherModal(b.dataset.edit));
      viewContainer.querySelectorAll("[data-del]").forEach((b) => b.onclick = () => {
        const t = S.getTeacher(b.dataset.del);
        if (t && confirm(`Delete faculty member ${t.name} (${t.empId}) and their leave records?`)) {
          S.deleteTeacher(t.empId);
          toast("Faculty record deleted.");
          paint();
        }
      });
    }

    document.getElementById("fac-search").addEventListener("input", (e) => { query = e.target.value; paint(); });
    document.getElementById("fac-add").onclick = () => openTeacherModal(null);
    document.getElementById("fac-export").onclick = () => {
      const headers = ["Emp ID","Name","Father Name","DOB","Address","Phone","Email","Class X","Class XII","Aadhar","Qualification","Department"];
      const rows = S.getTeachers().map((t) => [t.empId, t.name, t.fname, t.dob, t.address, t.phone, t.email, t.class_x, t.class_xii, t.aadhar, t.education, t.department]);
      UI.exportCsv("faculty.csv", headers, rows);
    };
    paint();
  }

  function openTeacherModal(empId) {
    const existing = empId ? S.getTeacher(empId) : null;
    const idVal = existing ? existing.empId : S.generateEmpId();
    const quals = ["Ph.D", "M.Tech", "M.Sc", "MBA", "MCA", "M.Com", "MA", "B.Tech", "BBA", "BCA", "BSc", "BA"];
    const depts = S.getAllBranches();

    openModal({
      title: existing ? `Update Faculty — ${existing.empId}` : "New Faculty Registration",
      bodyHtml: `
        <div id="t-err" class="form-error" hidden></div>
        <div class="form-grid">
          <div class="field"><label>Employee ID</label><input value="${esc(idVal)}" readonly /></div>
          <div class="field"><label>Date of Birth *</label><input id="t-dob" type="date" value="${esc(existing ? existing.dob : "1986-01-01")}" ${existing ? "disabled" : ""} /></div>
          <div class="field"><label>Full Name *</label><input id="t-name" value="${esc(existing ? existing.name : "")}" ${existing ? "readonly" : ""} /></div>
          <div class="field"><label>Father's Name *</label><input id="t-fname" value="${esc(existing ? existing.fname : "")}" ${existing ? "readonly" : ""} /></div>
          <div class="field full"><label>Address *</label><input id="t-address" value="${esc(existing ? existing.address : "")}" /></div>
          <div class="field"><label>Phone (10–12 digits) *</label><input id="t-phone" value="${esc(existing ? existing.phone : "")}" /></div>
          <div class="field"><label>Email *</label><input id="t-email" type="email" value="${esc(existing ? existing.email : "")}" /></div>
          <div class="field"><label>Class X (%) *</label><input id="t-x" type="number" step="0.1" value="${esc(existing ? existing.class_x : "")}" ${existing ? "readonly" : ""} /></div>
          <div class="field"><label>Class XII (%) *</label><input id="t-xii" type="number" step="0.1" value="${esc(existing ? existing.class_xii : "")}" ${existing ? "readonly" : ""} /></div>
          <div class="field"><label>Aadhar Number (12 digits) *</label><input id="t-aadhar" maxlength="12" value="${esc(existing ? existing.aadhar : "")}" /></div>
          <div class="field"><label>Qualification *</label><select id="t-edu">${quals.map((q) => `<option ${existing && q === existing.education ? "selected" : ""}>${esc(q)}</option>`).join("")}</select></div>
          <div class="field full"><label>Department *</label><select id="t-dept">${depts.map((d) => `<option ${existing && d === existing.department ? "selected" : ""}>${esc(d)}</option>`).join("")}</select></div>
        </div>
      `,
      buttons: [
        { label: "Cancel", className: "btn-neutral", onClick: (close) => close() },
        {
          label: existing ? "Update Faculty" : "Save Faculty",
          className: "btn-primary",
          onClick: (close) => {
            const err = document.getElementById("t-err");
            const name = document.getElementById("t-name").value.trim();
            const fname = document.getElementById("t-fname").value.trim();
            const dob = document.getElementById("t-dob").value;
            const address = document.getElementById("t-address").value.trim();
            const phone = document.getElementById("t-phone").value.trim();
            const email = document.getElementById("t-email").value.trim();
            const x = document.getElementById("t-x").value.trim();
            const xii = document.getElementById("t-xii").value.trim();
            const aadhar = document.getElementById("t-aadhar").value.trim();
            const education = document.getElementById("t-edu").value;
            const department = document.getElementById("t-dept").value;

            const fail = (msg) => { err.textContent = msg; err.hidden = false; };
            if (!existing && (!name || !fname || !dob)) return fail("Name, Father's Name, and DOB are required.");
            if (!address) return fail("Address is required.");
            if (!UI.validatePhone(phone)) return fail("Enter a valid 10–12 digit phone number.");
            if (!UI.validateEmail(email)) return fail("Enter a valid email address.");
            if (!existing && (!UI.validatePct(x) || !UI.validatePct(xii))) return fail("Class X & XII percentages must be between 0 and 100.");
            if (!UI.validateAadhar(aadhar)) return fail("Aadhar number must be exactly 12 digits.");

            if (existing) {
              S.updateTeacher(existing.empId, { address, phone, email, aadhar, education, department });
              toast("Faculty updated.");
            } else {
              S.addTeacher({ empId: idVal, name, fname, dob, address, phone, email, class_x: x, class_xii: xii, aadhar, education, department });
              toast(`Faculty registered! Emp ID: ${idVal}`);
            }
            close();
            if (currentView === "faculty" || currentView === "dashboard") navigate(currentView);
          }
        }
      ]
    });
  }

  // ==================== 4. COURSES ====================
  function renderCourses() {
    const courses = S.getCourses();
    viewContainer.innerHTML = `
      <div class="card">
        <div class="toolbar">
          <div class="toolbar-group"><strong>${courses.length} Active Program(s)</strong></div>
          <div class="toolbar-group"><button id="crs-add" class="btn btn-primary btn-sm">+ Add Course</button></div>
        </div>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Course</th><th>Branches</th><th>Duration</th><th>Description</th><th>Actions</th></tr></thead>
            <tbody>
              ${courses.map((c) => `
                <tr>
                  <td><strong>${esc(c.course)}</strong></td>
                  <td>${c.branches.split(";").map((b) => `<span class="badge badge-blue" style="margin:2px;">${esc(b.trim())}</span>`).join("")}</td>
                  <td>${esc(c.duration_years)} yrs</td>
                  <td>${esc(c.description)}</td>
                  <td class="actions-cell">
                    <button class="btn btn-outline btn-sm" data-edit="${esc(c.course)}">Edit</button>
                    <button class="btn btn-danger btn-sm" data-del="${esc(c.course)}">Delete</button>
                  </td>
                </tr>`).join("")}
            </tbody>
          </table>
        </div>
      </div>
    `;
    document.getElementById("crs-add").onclick = () => openCourseModal(null);
    viewContainer.querySelectorAll("[data-edit]").forEach((b) => b.onclick = () => openCourseModal(courses.find((c) => c.course === b.dataset.edit)));
    viewContainer.querySelectorAll("[data-del]").forEach((b) => b.onclick = () => {
      const enrolled = S.getStudents().filter((s) => s.course === b.dataset.del).length;
      const msg = enrolled > 0
        ? `Delete course "${b.dataset.del}"? (${enrolled} student(s) are currently enrolled in it.)`
        : `Delete course "${b.dataset.del}"?`;
      if (confirm(msg)) {
        S.deleteCourse(b.dataset.del);
        toast("Course deleted.");
        renderCourses();
      }
    });
  }

  function openCourseModal(existing) {
    openModal({
      title: existing ? `Edit Course — ${existing.course}` : "Add New Course",
      maxWidth: "520px",
      bodyHtml: `
        <div id="c-err" class="form-error" hidden></div>
        <div class="field"><label>Course Code / Name *</label><input id="c-name" value="${esc(existing ? existing.course : "")}" ${existing ? "readonly" : ""} placeholder="e.g., B.Arch" /></div>
        <div class="field"><label>Branches (semicolon-separated) *</label><input id="c-branches" value="${esc(existing ? existing.branches : "")}" placeholder="Architecture;Urban Design" /></div>
        <div class="field"><label>Duration (Years) *</label><input id="c-years" type="number" min="1" max="8" value="${esc(existing ? existing.duration_years : "3")}" /></div>
        <div class="field"><label>Description</label><input id="c-desc" value="${esc(existing ? existing.description : "")}" placeholder="Full program title" /></div>
      `,
      buttons: [
        { label: "Cancel", className: "btn-neutral", onClick: (close) => close() },
        {
          label: "Save Course",
          className: "btn-primary",
          onClick: (close) => {
            const err = document.getElementById("c-err");
            const course = document.getElementById("c-name").value.trim();
            const branches = document.getElementById("c-branches").value.trim();
            const duration_years = document.getElementById("c-years").value.trim();
            const description = document.getElementById("c-desc").value.trim();
            if (!course || !branches || !/^\d+$/.test(duration_years)) {
              err.textContent = "Course name, branches, and numeric duration are required.";
              err.hidden = false;
              return;
            }
            try {
              S.saveCourse({ course, branches, duration_years, description }, !!existing);
              toast("Course saved.");
              close();
              renderCourses();
            } catch (ex) {
              err.textContent = ex.message;
              err.hidden = false;
            }
          }
        }
      ]
    });
  }

  // ==================== 5. ATTENDANCE ====================
  function renderAttendance(tab = "mark") {
    viewContainer.innerHTML = `
      <div class="tabs">
        <button class="tab-btn ${tab === "mark" ? "active" : ""}" data-tab="mark">Mark Attendance</button>
        <button class="tab-btn ${tab === "log" ? "active" : ""}" data-tab="log">Attendance Log</button>
      </div>
      <div id="att-content"></div>
    `;
    viewContainer.querySelectorAll("[data-tab]").forEach((b) => b.onclick = () => renderAttendance(b.dataset.tab));
    const host = document.getElementById("att-content");

    if (tab === "mark") {
      const courses = S.getCourses().map((c) => c.course);
      host.innerHTML = `
        <div class="card">
          <div class="toolbar">
            <div class="toolbar-group">
              <label><strong>Date:</strong> <input id="att-date" class="filter-select" type="date" value="${S.todayFormatted()}" /></label>
              <label><strong>Course:</strong> <select id="att-course" class="filter-select"><option value="">All Courses</option>${courses.map((c) => `<option>${esc(c)}</option>`).join("")}</select></label>
            </div>
            <div class="toolbar-group">
              <button id="att-all-p" class="btn btn-outline btn-sm">All Present</button>
              <button id="att-all-a" class="btn btn-outline btn-sm">All Absent</button>
              <button id="att-save" class="btn btn-primary btn-sm">Save Attendance</button>
            </div>
          </div>
          <div class="table-wrap">
            <table>
              <thead><tr><th>Roll No</th><th>Student Name</th><th>Course</th><th>Branch</th><th>Status</th></tr></thead>
              <tbody id="att-mark-body"></tbody>
            </table>
          </div>
        </div>
      `;

      function loadRows() {
        const course = document.getElementById("att-course").value;
        const list = S.getStudents().filter((s) => !course || s.course === course);
        document.getElementById("att-mark-body").innerHTML = list.length ? list.map((s) => `
          <tr data-roll="${esc(s.rollno)}" data-name="${esc(s.name)}" data-course="${esc(s.course)}" data-branch="${esc(s.branch)}">
            <td><code>${esc(s.rollno)}</code></td>
            <td><strong>${esc(s.name)}</strong></td>
            <td>${esc(s.course)}</td>
            <td>${esc(s.branch)}</td>
            <td>
              <select class="filter-select att-status">
                <option value="Present">Present</option>
                <option value="Absent">Absent</option>
                <option value="Late">Late</option>
              </select>
            </td>
          </tr>`).join("") : `<tr><td colspan="5" class="empty-state">No students for selected course.</td></tr>`;
      }
      loadRows();
      document.getElementById("att-course").onchange = loadRows;
      document.getElementById("att-all-p").onclick = () => host.querySelectorAll(".att-status").forEach((s) => s.value = "Present");
      document.getElementById("att-all-a").onclick = () => host.querySelectorAll(".att-status").forEach((s) => s.value = "Absent");
      document.getElementById("att-save").onclick = () => {
        const date = document.getElementById("att-date").value;
        if (!date) return toast("Select a date first.", "warning");
        const entries = Array.from(host.querySelectorAll("#att-mark-body tr[data-roll]")).map((tr) => ({
          rollno: tr.dataset.roll,
          name: tr.dataset.name,
          course: tr.dataset.course,
          branch: tr.dataset.branch,
          status: tr.querySelector(".att-status").value
        }));
        if (!entries.length) return toast("No students to mark.", "warning");
        S.saveAttendanceBatch(date, entries);
        toast(`Saved attendance for ${entries.length} student(s).`);
      };
    } else {
      host.innerHTML = `
        <div class="card">
          <div class="toolbar">
            <div class="toolbar-group">
              <input id="log-search" class="search-input" type="search" placeholder="Search roll no, name, date..." />
              <select id="log-status" class="filter-select"><option value="">All Status</option><option>Present</option><option>Late</option><option>Absent</option></select>
            </div>
          </div>
          <div class="table-wrap">
            <table>
              <thead><tr><th>Date</th><th>Roll No</th><th>Name</th><th>Course</th><th>Branch</th><th>Status</th></tr></thead>
              <tbody id="log-body"></tbody>
            </table>
          </div>
          <div class="table-footer"><span id="log-summary"></span></div>
        </div>
      `;
      function paintLog() {
        const q = document.getElementById("log-search").value.toLowerCase();
        const stFilter = document.getElementById("log-status").value;
        const rows = S.getAttendance().filter((a) =>
          (!q || [a.date, a.rollno, a.name, a.course].some((v) => String(v).toLowerCase().includes(q))) &&
          (!stFilter || a.status === stFilter)
        );
        const p = rows.filter((r) => r.status === "Present").length;
        const l = rows.filter((r) => r.status === "Late").length;
        const ab = rows.filter((r) => r.status === "Absent").length;
        const rate = rows.length ? (((p + l) * 100) / rows.length).toFixed(1) : "0.0";
        document.getElementById("log-body").innerHTML = rows.length ? rows.map((a) => `
          <tr>
            <td>${esc(S.formatDisplayDate(a.date))}</td>
            <td><code>${esc(a.rollno)}</code></td>
            <td>${esc(a.name)}</td>
            <td>${esc(a.course)}</td>
            <td>${esc(a.branch)}</td>
            <td>${statusBadge(a.status)}</td>
          </tr>`).join("") : `<tr><td colspan="6" class="empty-state">No attendance records found.</td></tr>`;
        document.getElementById("log-summary").textContent = `Total: ${rows.length} | Present: ${p} | Late: ${l} | Absent: ${ab} | Attendance Rate: ${rate}%`;
      }
      document.getElementById("log-search").oninput = paintLog;
      document.getElementById("log-status").onchange = paintLog;
      paintLog();
    }
  }

  // ==================== 6. LEAVES ====================
  function renderLeaves(tab = "student") {
    viewContainer.innerHTML = `
      <div class="tabs">
        <button class="tab-btn ${tab === "student" ? "active" : ""}" data-tab="student">Student Leaves</button>
        <button class="tab-btn ${tab === "faculty" ? "active" : ""}" data-tab="faculty">Faculty Leaves</button>
      </div>
      <div class="card">
        <div class="toolbar">
          <div class="toolbar-group">
            <select id="lv-filter" class="filter-select"><option value="">All Status</option><option>Pending</option><option>Approved</option><option>Rejected</option></select>
          </div>
          <div class="toolbar-group">
            <button id="lv-apply" class="btn btn-primary btn-sm">+ Apply ${tab === "student" ? "Student" : "Faculty"} Leave</button>
          </div>
        </div>
        <div class="table-wrap">
          <table>
            <thead><tr><th>#</th><th>${tab === "student" ? "Roll No" : "Emp ID"}</th><th>Name</th><th>Date</th><th>Duration</th><th>Reason</th><th>Status</th><th>Actions</th></tr></thead>
            <tbody id="lv-body"></tbody>
          </table>
        </div>
      </div>
    `;
    viewContainer.querySelectorAll("[data-tab]").forEach((b) => b.onclick = () => renderLeaves(b.dataset.tab));

    function paint() {
      const f = document.getElementById("lv-filter").value;
      const list = (tab === "student" ? S.getStudentLeaves() : S.getTeacherLeaves()).filter((x) => !f || x.status === f);
      document.getElementById("lv-body").innerHTML = list.length ? list.map((l) => {
        const ref = tab === "student" ? l.rollno : l.empId;
        const person = tab === "student" ? S.getStudent(ref) : S.getTeacher(ref);
        return `
          <tr>
            <td>${l.id}</td>
            <td><code>${esc(ref)}</code></td>
            <td>${esc(person ? person.name : "-")}</td>
            <td>${esc(S.formatDisplayDate(l.date))}</td>
            <td>${esc(l.duration)}</td>
            <td>${esc(l.reason || "-")}</td>
            <td>${statusBadge(l.status)}</td>
            <td class="actions-cell">
              <button class="btn btn-success btn-sm" data-app="${l.id}" ${l.status === "Approved" ? "disabled" : ""}>Approve</button>
              <button class="btn btn-warning btn-sm" data-rej="${l.id}" ${l.status === "Rejected" ? "disabled" : ""}>Reject</button>
              <button class="btn btn-danger btn-sm" data-del="${l.id}">Delete</button>
            </td>
          </tr>`;
      }).join("") : `<tr><td colspan="8" class="empty-state">No leave requests found.</td></tr>`;

      viewContainer.querySelectorAll("[data-app]").forEach((b) => b.onclick = () => {
        tab === "student" ? S.setStudentLeaveStatus(b.dataset.app, "Approved") : S.setTeacherLeaveStatus(b.dataset.app, "Approved");
        toast("Leave approved."); paint();
      });
      viewContainer.querySelectorAll("[data-rej]").forEach((b) => b.onclick = () => {
        tab === "student" ? S.setStudentLeaveStatus(b.dataset.rej, "Rejected") : S.setTeacherLeaveStatus(b.dataset.rej, "Rejected");
        toast("Leave rejected.", "warning"); paint();
      });
      viewContainer.querySelectorAll("[data-del]").forEach((b) => b.onclick = () => {
        if (!confirm("Delete this leave request?")) return;
        tab === "student" ? S.deleteStudentLeave(b.dataset.del) : S.deleteTeacherLeave(b.dataset.del);
        toast("Leave deleted."); paint();
      });
    }

    document.getElementById("lv-filter").onchange = paint;
    document.getElementById("lv-apply").onclick = () => openLeaveModal(tab);
    paint();
  }

  function openLeaveModal(tab) {
    const people = tab === "student"
      ? S.getStudents().map((s) => ({ id: s.rollno, label: `${s.rollno} — ${s.name}` }))
      : S.getTeachers().map((t) => ({ id: t.empId, label: `${t.empId} — ${t.name}` }));
    if (!people.length) return toast(`Add a ${tab} record first.`, "warning");

    openModal({
      title: `Apply ${tab === "student" ? "Student" : "Faculty"} Leave`,
      maxWidth: "480px",
      bodyHtml: `
        <div class="field"><label>${tab === "student" ? "Student" : "Faculty Member"} *</label>
          <select id="lv-ref">${people.map((p) => `<option value="${esc(p.id)}">${esc(p.label)}</option>`).join("")}</select>
        </div>
        <div class="field"><label>Date *</label><input id="lv-date" type="date" value="${S.todayFormatted()}" /></div>
        <div class="field"><label>Duration *</label><select id="lv-dur"><option>Full Day</option><option>Half Day</option></select></div>
        <div class="field"><label>Reason</label><textarea id="lv-reason" rows="3" placeholder="Brief reason for leave"></textarea></div>
      `,
      buttons: [
        { label: "Cancel", className: "btn-neutral", onClick: (close) => close() },
        {
          label: "Submit Leave",
          className: "btn-primary",
          onClick: (close) => {
            const ref = document.getElementById("lv-ref").value;
            const date = document.getElementById("lv-date").value;
            const duration = document.getElementById("lv-dur").value;
            const reason = document.getElementById("lv-reason").value.trim();
            if (!date) return toast("Please pick a date.", "warning");
            if (tab === "student") S.addStudentLeave({ rollno: ref, date, duration, reason });
            else S.addTeacherLeave({ empId: ref, date, duration, reason });
            toast("Leave submitted (Pending).");
            close();
            renderLeaves(tab);
          }
        }
      ]
    });
  }

  // ==================== 7. EXAMS & MARKSHEET ====================
  function renderExams(tab = "results") {
    viewContainer.innerHTML = `
      <div class="tabs">
        <button class="tab-btn ${tab === "results" ? "active" : ""}" data-tab="results">Examination Results</button>
        <button class="tab-btn ${tab === "enter" ? "active" : ""}" data-tab="enter">Enter / Update Marks</button>
      </div>
      <div id="ex-content"></div>
    `;
    viewContainer.querySelectorAll("[data-tab]").forEach((b) => b.onclick = () => renderExams(b.dataset.tab));
    const host = document.getElementById("ex-content");

    if (tab === "results") {
      const students = S.getStudents();
      host.innerHTML = `
        <div class="card">
          <div class="toolbar">
            <input id="ex-search" class="search-input" type="search" placeholder="Search roll no, name, or course..." />
            <button id="ex-enter-btn" class="btn btn-primary btn-sm">+ Enter Marks</button>
          </div>
          <div class="table-wrap">
            <table>
              <thead><tr><th>Roll No</th><th>Name</th><th>Course</th><th>Branch</th><th>Semesters Recorded</th><th>Action</th></tr></thead>
              <tbody id="ex-body"></tbody>
            </table>
          </div>
        </div>
      `;
      function paintResults() {
        const q = document.getElementById("ex-search").value.toLowerCase();
        const filtered = students.filter((s) => !q || [s.rollno, s.name, s.course, s.branch].some((v) => v.toLowerCase().includes(q)));
        document.getElementById("ex-body").innerHTML = filtered.length ? filtered.map((s) => {
          const sems = S.getSemestersFor(s.rollno);
          return `
            <tr>
              <td><code>${esc(s.rollno)}</code></td>
              <td><strong>${esc(s.name)}</strong></td>
              <td>${esc(s.course)}</td>
              <td>${esc(s.branch)}</td>
              <td>${sems.length ? sems.map((sm) => `<span class="badge badge-blue" style="margin:2px">${esc(sm)}</span>`).join("") : `<span style="color:var(--muted)">No marks</span>`}</td>
              <td><button class="btn btn-primary btn-sm" data-view-ms="${esc(s.rollno)}">View Marksheet</button></td>
            </tr>`;
        }).join("") : `<tr><td colspan="6" class="empty-state">No matching students.</td></tr>`;
        host.querySelectorAll("[data-view-ms]").forEach((b) => b.onclick = () => openMarksheetModal(b.dataset.viewMs));
      }
      document.getElementById("ex-search").oninput = paintResults;
      document.getElementById("ex-enter-btn").onclick = () => renderExams("enter");
      paintResults();
    } else {
      const students = S.getStudents();
      if (!students.length) {
        host.innerHTML = `<div class="card"><div class="card-body empty-state">Add students first before entering marks.</div></div>`;
        return;
      }
      host.innerHTML = `
        <div class="card"><div class="card-body split-card">
          <form id="marks-form">
            <div class="form-grid">
              <div class="field"><label>Roll Number *</label><select id="mk-roll">${students.map((s) => `<option value="${esc(s.rollno)}">${esc(s.rollno)} — ${esc(s.name)}</option>`).join("")}</select></div>
              <div class="field"><label>Semester *</label><select id="mk-sem">${S.SEMESTERS.map((sm) => `<option>${esc(sm)}</option>`).join("")}</select></div>
            </div>
            <div class="form-grid" style="margin-top:8px;">
              ${[0,1,2,3,4].map((i) => `
                <div class="field"><label>Subject ${i + 1} *</label><input id="mk-sub-${i}" placeholder="Subject name" /></div>
                <div class="field"><label>Marks (0–100) *</label><input id="mk-scr-${i}" type="number" min="0" max="100" placeholder="0–100" /></div>
              `).join("")}
            </div>
            <div style="display:flex;gap:8px;justify-content:flex-end;margin-top:12px;">
              <button type="button" id="mk-clear" class="btn btn-neutral">Clear</button>
              <button type="submit" class="btn btn-primary">Save Marks</button>
            </div>
          </form>
          <div class="split-illustration">
            <img src="assets/exam.png" alt="Exams" />
            <p style="font-size:12px;color:var(--muted);margin-top:10px;">Existing marks for the selected Roll No &amp; Semester load automatically so you can update them anytime.</p>
          </div>
        </div></div>
      `;

      function loadExisting() {
        const rec = S.getMarksRecord(document.getElementById("mk-roll").value, document.getElementById("mk-sem").value);
        for (let i = 0; i < 5; i++) {
          document.getElementById(`mk-sub-${i}`).value = rec ? rec.subjects[i] : "";
          document.getElementById(`mk-scr-${i}`).value = rec ? rec.scores[i] : "";
        }
      }
      document.getElementById("mk-roll").onchange = loadExisting;
      document.getElementById("mk-sem").onchange = loadExisting;
      document.getElementById("mk-clear").onclick = () => {
        for (let i = 0; i < 5; i++) {
          document.getElementById(`mk-sub-${i}`).value = "";
          document.getElementById(`mk-scr-${i}`).value = "";
        }
      };
      document.getElementById("marks-form").onsubmit = (e) => {
        e.preventDefault();
        const roll = document.getElementById("mk-roll").value;
        const sem = document.getElementById("mk-sem").value;
        const subjects = [], scores = [];
        for (let i = 0; i < 5; i++) {
          const s = document.getElementById(`mk-sub-${i}`).value.trim();
          const mRaw = document.getElementById(`mk-scr-${i}`).value.trim();
          const m = Number(mRaw);
          if (!s || mRaw === "" || Number.isNaN(m) || m < 0 || m > 100) {
            return toast(`Enter a subject name and valid marks (0–100) for row ${i + 1}.`, "warning");
          }
          subjects.push(s);
          scores.push(Math.round(m));
        }
        if (S.getMarksRecord(roll, sem) && !confirm(`Overwrite existing marks for ${roll} (${sem})?`)) return;
        S.saveMarks(roll, sem, subjects, scores);
        toast(`Marks saved for ${roll} — ${sem}.`);
      };
      loadExisting();
    }
  }

  function openMarksheetModal(rollno) {
    const s = S.getStudent(rollno);
    const sems = S.getSemestersFor(rollno);
    if (!sems.length) {
      toast(`No marks entered yet for ${rollno}.`, "warning");
      return;
    }

    function buildDoc(sem) {
      const rec = S.getMarksRecord(rollno, sem);
      let total = 0, anyFail = false;
      const rows = rec.subjects.map((subj, i) => {
        const sc = Number(rec.scores[i] || 0);
        total += sc;
        const pass = sc >= 35;
        if (!pass) anyFail = true;
        return `<tr><td>${esc(subj)}</td><td><strong>${sc}</strong></td><td>100</td><td>${statusBadge(pass ? "PASS" : "FAIL")}</td></tr>`;
      }).join("");
      const pct = (total / 500) * 100;
      const gr = grade(pct, anyFail);
      return `
        <div class="printable-doc">
          <div class="doc-header">
            <img src="assets/logo.png" alt="Logo" />
            <div>
              <h3>A.V Technical University</h3>
              <p>Official Statement of Marks — Examination ${new Date().getFullYear()}</p>
            </div>
          </div>
          <div class="doc-meta">
            <div><strong>Roll Number:</strong> ${esc(rollno)}</div>
            <div><strong>Student Name:</strong> ${esc(s ? s.name : "-")}</div>
            <div><strong>Course:</strong> ${esc(s ? s.course : "-")}</div>
            <div><strong>Branch:</strong> ${esc(s ? s.branch : "-")}</div>
            <div><strong>Semester:</strong> ${esc(sem)}</div>
            <div><strong>Father's Name:</strong> ${esc(s ? s.fname : "-")}</div>
          </div>
          <table>
            <thead><tr><th>Subject</th><th>Marks Obtained</th><th>Max Marks</th><th>Result</th></tr></thead>
            <tbody>${rows}</tbody>
          </table>
          <div class="summary-strip">
            <div class="summary-item"><label>Total Marks</label><strong>${total} / 500</strong></div>
            <div class="summary-item"><label>Percentage</label><strong>${pct.toFixed(1)}%</strong></div>
            <div class="summary-item"><label>Grade</label><strong>${gr}</strong></div>
            <div class="summary-item"><label>Status</label><strong>${statusBadge(anyFail ? "FAIL" : "PASS")}</strong></div>
          </div>
        </div>
      `;
    }

    openModal({
      title: `Marksheet — ${rollno}`,
      maxWidth: "740px",
      bodyHtml: `
        <div style="margin-bottom:12px;display:flex;align-items:center;gap:10px;">
          <label for="ms-sem"><strong>Semester:</strong></label>
          <select id="ms-sem" class="filter-select">${sems.map((sm) => `<option>${esc(sm)}</option>`).join("")}</select>
        </div>
        <div id="ms-doc">${buildDoc(sems[0])}</div>
      `,
      buttons: [
        { label: "Print Marksheet", className: "btn-primary", onClick: () => window.print() },
        { label: "Close", className: "btn-neutral", onClick: (close) => close() }
      ]
    });
    document.getElementById("ms-sem").onchange = (e) => {
      document.getElementById("ms-doc").innerHTML = buildDoc(e.target.value);
    };
  }

  // ==================== 8. FEES ====================
  function renderFees(tab = "structure") {
    viewContainer.innerHTML = `
      <div class="tabs">
        <button class="tab-btn ${tab === "structure" ? "active" : ""}" data-tab="structure">Fee Structure</button>
        <button class="tab-btn ${tab === "pay" ? "active" : ""}" data-tab="pay">Pay Student Fee</button>
        <button class="tab-btn ${tab === "history" ? "active" : ""}" data-tab="history">Payment History</button>
      </div>
      <div id="fee-content"></div>
    `;
    viewContainer.querySelectorAll("[data-tab]").forEach((b) => b.onclick = () => renderFees(b.dataset.tab));
    const host = document.getElementById("fee-content");

    if (tab === "structure") {
      const fees = S.getFees();
      host.innerHTML = `
        <div class="card">
          <div class="card-header"><h3>Semester-wise Fee Structure</h3></div>
          <div class="table-wrap">
            <table>
              <thead><tr><th>Course</th>${S.FEE_KEYS.map((_, i) => `<th>Sem ${i + 1}</th>`).join("")}<th>Action</th></tr></thead>
              <tbody>
                ${fees.map((f) => `
                  <tr>
                    <td><strong>${esc(f.course)}</strong></td>
                    ${S.FEE_KEYS.map((k) => `<td>${Number(f[k]) > 0 ? esc(currency(f[k])) : "-"}</td>`).join("")}
                    <td><button class="btn btn-outline btn-sm" data-edit-fee="${esc(f.course)}">Edit</button></td>
                  </tr>`).join("")}
              </tbody>
            </table>
          </div>
        </div>
      `;
      host.querySelectorAll("[data-edit-fee]").forEach((b) => b.onclick = () => openFeeEditModal(b.dataset.editFee));
    } else if (tab === "pay") {
      const students = S.getStudents();
      if (!students.length) {
        host.innerHTML = `<div class="card"><div class="card-body empty-state">Add students first before collecting fees.</div></div>`;
        return;
      }
      const courses = S.getCourses().map((c) => c.course);
      host.innerHTML = `
        <div class="card"><div class="card-body split-card">
          <form id="fee-pay-form">
            <div class="form-grid">
              <div class="field full"><label>Select Student *</label><select id="fp-roll">${students.map((s) => `<option value="${esc(s.rollno)}">${esc(s.rollno)} — ${esc(s.name)}</option>`).join("")}</select></div>
              <div class="field"><label>Course *</label><select id="fp-course">${courses.map((c) => `<option>${esc(c)}</option>`).join("")}</select></div>
              <div class="field"><label>Branch *</label><select id="fp-branch"></select></div>
              <div class="field"><label>Semester *</label><select id="fp-sem">${S.FEE_KEYS.map((k, i) => `<option value="${k}">Semester ${i + 1}</option>`).join("")}</select></div>
              <div class="field"><label>Total Payable</label><input id="fp-total" readonly style="font-weight:800;color:var(--primary);font-size:16px;" /></div>
            </div>
            <div id="fp-msg" style="margin:6px 0 12px;font-size:12px;"></div>
            <button id="fp-submit" type="submit" class="btn btn-success">Pay Fee &amp; Generate Receipt</button>
          </form>
          <div class="split-illustration">
            <img src="assets/fee.png" alt="Fee Payment" />
            <p style="font-size:12px;color:var(--muted);margin-top:10px;">Fee amount is calculated automatically from the selected Course &amp; Semester, with duplicate-payment protection.</p>
          </div>
        </div></div>
      `;

      function syncStudent() {
        const s = S.getStudent(document.getElementById("fp-roll").value);
        if (!s) return;
        const cSel = document.getElementById("fp-course");
        if (!Array.from(cSel.options).some((opt) => opt.value === s.course)) {
          const fallbackOpt = document.createElement("option");
          fallbackOpt.value = s.course;
          fallbackOpt.textContent = s.course;
          cSel.appendChild(fallbackOpt);
        }
        cSel.value = s.course;
        const bSel = document.getElementById("fp-branch");
        const branches = S.getBranchesFor(s.course);
        if (!branches.includes(s.branch)) branches.push(s.branch);
        bSel.innerHTML = branches.map((b) => `<option ${b === s.branch ? "selected" : ""}>${esc(b)}</option>`).join("");
        updateAmount();
      }
      function updateAmount() {
        const roll = document.getElementById("fp-roll").value;
        const course = document.getElementById("fp-course").value;
        const sem = document.getElementById("fp-sem").value;
        const amt = S.getFeeAmount(course, sem);
        const alreadyPaid = S.hasPaid(roll, sem);
        const msg = document.getElementById("fp-msg");
        document.getElementById("fp-total").value = amt > 0 ? currency(amt) : "Not applicable";
        const btn = document.getElementById("fp-submit");
        if (alreadyPaid) {
          msg.innerHTML = `<span class="badge badge-amber">Fee already paid for this semester.</span>`;
          btn.disabled = true;
        } else if (amt <= 0) {
          msg.innerHTML = `<span class="badge badge-red">No fee configured for this course/semester.</span>`;
          btn.disabled = true;
        } else {
          msg.innerHTML = `<span class="badge badge-green">Ready for payment.</span>`;
          btn.disabled = false;
        }
      }
      document.getElementById("fp-roll").onchange = syncStudent;
      document.getElementById("fp-course").onchange = (e) => {
        document.getElementById("fp-branch").innerHTML = S.getBranchesFor(e.target.value).map((b) => `<option>${esc(b)}</option>`).join("");
        updateAmount();
      };
      document.getElementById("fp-sem").onchange = updateAmount;
      document.getElementById("fee-pay-form").onsubmit = (e) => {
        e.preventDefault();
        const roll = document.getElementById("fp-roll").value;
        const course = document.getElementById("fp-course").value;
        const branch = document.getElementById("fp-branch").value;
        const sem = document.getElementById("fp-sem").value;
        const amt = S.getFeeAmount(course, sem);
        if (amt <= 0 || S.hasPaid(roll, sem)) return;
        const p = S.addPayment(roll, course, branch, sem, amt);
        toast(`Payment successful! Receipt: ${p.receipt_id}`);
        openReceiptModal(p);
        updateAmount();
      };
      syncStudent();
    } else {
      host.innerHTML = `
        <div class="card">
          <div class="toolbar">
            <input id="fh-search" class="search-input" type="search" placeholder="Search receipt ID, roll no, course..." />
            <button id="fh-export" class="btn btn-outline btn-sm">Export CSV</button>
          </div>
          <div class="table-wrap">
            <table>
              <thead><tr><th>Receipt ID</th><th>Roll No</th><th>Course</th><th>Branch</th><th>Semester</th><th>Amount</th><th>Date</th><th>Actions</th></tr></thead>
              <tbody id="fh-body"></tbody>
            </table>
          </div>
          <div class="table-footer"><span id="fh-total"></span></div>
        </div>
      `;
      function paintHistory() {
        const q = document.getElementById("fh-search").value.toLowerCase();
        const rows = S.getPayments().filter((p) => !q || [p.receipt_id, p.rollno, p.course, p.semester, S.formatSemesterLabel(p.semester)].some((v) => String(v).toLowerCase().includes(q)));
        const sum = rows.reduce((a, p) => a + Number(p.total || 0), 0);
        document.getElementById("fh-body").innerHTML = rows.length ? rows.map((p) => `
          <tr>
            <td><code>${esc(p.receipt_id)}</code></td>
            <td>${esc(p.rollno)}</td>
            <td>${esc(p.course)}</td>
            <td>${esc(p.branch)}</td>
            <td>${esc(S.formatSemesterLabel(p.semester))}</td>
            <td><strong>${esc(currency(p.total))}</strong></td>
            <td>${esc(S.formatDisplayDate(p.payment_date))}</td>
            <td class="actions-cell">
              <button class="btn btn-outline btn-sm" data-rcp="${esc(p.receipt_id)}">Receipt</button>
              <button class="btn btn-danger btn-sm" data-del="${esc(p.receipt_id)}">Delete</button>
            </td>
          </tr>`).join("") : `<tr><td colspan="8" class="empty-state">No fee receipts found.</td></tr>`;
        document.getElementById("fh-total").textContent = `Receipts: ${rows.length} | Total Collected: ${currency(sum)}`;
        host.querySelectorAll("[data-rcp]").forEach((b) => b.onclick = () => openReceiptModal(S.getPayments().find((p) => p.receipt_id === b.dataset.rcp)));
        host.querySelectorAll("[data-del]").forEach((b) => b.onclick = () => {
          if (confirm(`Delete receipt ${b.dataset.del}?`)) { S.deletePayment(b.dataset.del); toast("Receipt deleted."); paintHistory(); }
        });
      }
      document.getElementById("fh-search").oninput = paintHistory;
      document.getElementById("fh-export").onclick = () => {
        const headers = ["Receipt ID","Roll No","Course","Branch","Semester","Amount","Date"];
        const rows = S.getPayments().map((p) => [p.receipt_id, p.rollno, p.course, p.branch, p.semester, p.total, p.payment_date]);
        UI.exportCsv("fee-receipts.csv", headers, rows);
      };
      paintHistory();
    }
  }

  function openFeeEditModal(course) {
    openModal({
      title: `Edit Fee Structure — ${course}`,
      maxWidth: "540px",
      bodyHtml: `<div class="form-grid">${S.FEE_KEYS.map((k, i) => `
        <div class="field"><label>Semester ${i + 1} (Rs.)</label><input id="fe-${k}" type="number" min="0" value="${S.getFeeAmount(course, k)}" /></div>
      `).join("")}</div>`,
      buttons: [
        { label: "Cancel", className: "btn-neutral", onClick: (close) => close() },
        {
          label: "Save Fees",
          className: "btn-primary",
          onClick: (close) => {
            const values = {};
            S.FEE_KEYS.forEach((k) => { values[k] = String(Math.max(0, Number(document.getElementById(`fe-${k}`).value || 0))); });
            S.saveFeeRow(course, values);
            toast(`Fee structure updated for ${course}.`);
            close();
            renderFees("structure");
          }
        }
      ]
    });
  }

  function openReceiptModal(p) {
    if (!p) return;
    const s = S.getStudent(p.rollno);
    openModal({
      title: `Fee Receipt — ${p.receipt_id}`,
      maxWidth: "600px",
      bodyHtml: `
        <div class="printable-doc">
          <div class="doc-header">
            <img src="assets/logo.png" alt="Logo" />
            <div>
              <h3>A.V Technical University</h3>
              <p>Official Tuition Fee Payment Receipt</p>
            </div>
          </div>
          <div class="doc-meta">
            <div><strong>Receipt ID:</strong> ${esc(p.receipt_id)}</div>
            <div><strong>Payment Date:</strong> ${esc(S.formatDisplayDate(p.payment_date))}</div>
            <div><strong>Roll Number:</strong> ${esc(p.rollno)}</div>
            <div><strong>Student Name:</strong> ${esc(s ? s.name : "-")}</div>
            <div><strong>Course:</strong> ${esc(p.course)}</div>
            <div><strong>Branch:</strong> ${esc(p.branch)}</div>
            <div><strong>Semester:</strong> ${esc(S.formatSemesterLabel(p.semester))}</div>
            <div><strong>Status:</strong> ${statusBadge("Approved")}</div>
          </div>
          <div style="text-align:right;font-size:18px;font-weight:800;color:var(--primary);margin-top:12px;">
            Total Paid: ${esc(currency(p.total))}
          </div>
        </div>
      `,
      buttons: [
        { label: "Print Receipt", className: "btn-primary", onClick: () => window.print() },
        { label: "Close", className: "btn-neutral", onClick: (close) => close() }
      ]
    });
  }

  // ==================== 9. ABOUT & BACKUP ====================
  function renderAbout() {
    viewContainer.innerHTML = `
      <div class="card" style="margin-bottom:18px;"><div class="card-body about-grid">
        <div>
          <h2 style="margin:0 0 8px;color:var(--primary);">A.V Technical University Management System</h2>
          <p style="color:var(--muted);margin:0 0 12px;">Full-featured web portal deployed on Vercel, matching every module of the Java Swing desktop application.</p>
          <ul style="margin:0;padding-left:18px;color:var(--text);line-height:1.8;">
            <li><strong>Persistence:</strong> Saved automatically in your browser (<code>localStorage</code>) — changes stay across refreshes.</li>
            <li><strong>Backup / Restore:</strong> Export your complete dataset to JSON or restore it anytime below.</li>
            <li><strong>Printing:</strong> Official marksheets and fee receipts print cleanly with one click.</li>
            <li><strong>Original Project:</strong> Techcoder A.V (<code>techcoderav@gmail.com</code>)</li>
          </ul>
        </div>
        <div style="text-align:center;"><img src="assets/about.png" alt="About" /></div>
      </div></div>

      <div class="card"><div class="card-header"><h3>Data Management</h3></div>
        <div class="card-body" style="display:flex;gap:10px;flex-wrap:wrap;align-items:center;">
          <button id="bk-export" class="btn btn-primary">Export JSON Backup</button>
          <label class="btn btn-outline" style="cursor:pointer;">
            Import JSON Backup
            <input id="bk-import" type="file" accept="application/json" hidden />
          </label>
          <button id="bk-reset" class="btn btn-danger">Reset Demo Data</button>
        </div>
      </div>
    `;

    document.getElementById("bk-export").onclick = () => {
      const blob = new Blob([S.exportJson()], { type: "application/json" });
      const url = URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = `avtech-ums-backup-${S.todayFormatted()}.json`;
      a.click();
      URL.revokeObjectURL(url);
      toast("Backup downloaded.");
    };
    document.getElementById("bk-import").onchange = (e) => {
      const file = e.target.files[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = () => {
        try {
          S.importJson(String(reader.result));
          toast("Backup restored!");
          navigate("dashboard");
        } catch (ex) {
          toast("Import failed: " + ex.message, "error");
        }
      };
      reader.readAsText(file);
    };
    document.getElementById("bk-reset").onclick = () => {
      if (confirm("Reset all data back to the initial demo dataset? This cannot be undone.")) {
        S.resetDemo();
        toast("Demo data restored.");
        navigate("dashboard");
      }
    };
  }

  // ==================== BOOT ====================
  const session = S.getSession();
  if (session) showApp(session);
  else showLogin();
})();
