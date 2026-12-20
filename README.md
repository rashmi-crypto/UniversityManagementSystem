# University Management System (A.V Technical University)

A complete, runnable Java Swing desktop application for managing students, faculty, courses, attendance, leave requests, examination marks/results, and fee collection.

## Highlights

- **Runs out of the box (zero external JARs required):**
  - Built-in UTF-8 CSV persistence (`./data/*.csv`) automatically seeded with sample records on first launch.
  - Built-in interactive Swing `DatePicker` (replaces `jcalendar-tz`).
  - Built-in sortable, read-only `TableUtils` (replaces `rs2xml`).
- **MySQL 8+ ready:**
  - Switch `db.mode=mysql` in [`config/db.properties`](config/db.properties) and run [`database/universitymanagement.sql`](database/universitymanagement.sql).
  - Parameterized `PreparedStatement` queries throughout (no SQL injection).
- **Security & reliability fixes:**
  - Fixed login query bug (`select * fron login`), deprecated `getText()`, SQL injection, missing `Cancel` handler in `EnterMarks`, empty `Update` buttons in `StudentDetails` / `TeacherDetails`, missing `aadhar` updates, course name mismatch (`BTech` vs `B.Tech`), heading/UI typos, and unused internal imports (`com.sun.source.tree.IfTree`).
  - Salted SHA-256 password hashing in local mode (`PasswordUtil`).
  - Full input validation (email, phone, Aadhar, marks 0–100, percentages 0–100, duplicate fee payment checks).

## Default Login Credentials

| Role          | Username | Password   |
|---------------|----------|------------|
| Administrator | `admin`  | `admin`    |
| Staff         | `staff`  | `staff123` |

## Modules Included

1. **Splash & Login** — Animated splash screen, password visibility toggle, Enter-to-login.
2. **Live Dashboard** — Real-time KPI cards (Students, Faculty, Courses, Pending Leaves, Fees Collected) + Quick Actions.
3. **Student Management** — Register, search/filter, print, update (double-click row), and cascading delete.
4. **Faculty Management** — Register, search/filter, print, update (double-click row), and cascading delete.
5. **Leave Management** — Student & Faculty leave application (with reason & date picker) + approval workflow (`Pending` / `Approved` / `Rejected`) and delete.
6. **Attendance** — Mark daily student attendance (`Present` / `Absent` / `Late`, bulk mark all) + attendance log with percentage summary.
7. **Examinations & Marksheets** — Enter/overwrite marks (5 subjects per semester, 0–100 validation) + printable marksheet with semester selector, Total, Percentage, Grade, and PASS/FAIL status.
8. **Courses & Branches** — Full CRUD synced dynamically with Registration, Fee Structure, and Fee Payment forms.
9. **Fees** — Editable semester-wise Fee Structure, auto-calculating Student Fee Form with receipt generation, and Fee Payment History with totals & print.
10. **Utilities & About** — Calculator, Notepad, Logout, and active storage diagnostics.

## Quick Start

### Option 1: Double-click `run.bat` (Windows)
Automatically finds `javac`/`java` (from `PATH`, `JAVA_HOME`, or IntelliJ's bundled JBR), compiles everything, copies icons, and launches the app.

### Option 2: PowerShell
```powershell
.\build.ps1          # Compile only
.\build.ps1 -Run     # Compile and launch
```

### Option 3: IntelliJ IDEA
Open this folder in IntelliJ IDEA, verify Project SDK (JDK 17+), and run `university.management.system.Splash`.

## Switching to MySQL 8+

1. Start MySQL Server and execute:
   ```sql
   SOURCE database/universitymanagement.sql;
   ```
2. Download `mysql-connector-j-*.jar` and place it inside the `lib/` folder.
3. Edit `config/db.properties`:
   ```properties
   db.mode=mysql
   mysql.url=jdbc:mysql://localhost:3306/universitymanagement?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   mysql.username=root
   mysql.password=YOUR_PASSWORD
   ```
   (You can also override via environment variables `UMS_DB_MODE`, `UMS_DB_URL`, `UMS_DB_USER`, `UMS_DB_PASSWORD`.)
4. Rebuild and run using `run.bat` or `.\build.ps1 -Run`.

## Project Structure

```
src/university/management/system/
  db/          CsvStore, AppConfig, PasswordUtil, AcademicUtils, UniversityRepository
  ui/          UiTheme, TableUtils, DatePicker
  *.java       All Swing windows (Splash, Login, main_class, Student/Faculty/Leave/Exam/Fee/Attendance/Courses/About)
src/icon/      Image assets
config/        db.properties
database/      universitymanagement.sql
data/          Auto-generated local CSV database files (local mode)
web/           Standalone web portal (HTML/CSS/JS) ready for Vercel deployment
build.ps1      Build & optional run script
run.bat        One-click launcher for Windows
```

## Web Portal (Vercel Deployment)

A runnable browser-based portal mirroring all modules lives in [`web/`](web/) (persists data via `localStorage` with JSON backup/restore and CSV export — no server required):

```powershell
cd web
npx vercel --prod
```

When deploying from GitHub or the Vercel Dashboard, set the **Root Directory** to `web`. Default demo logins are `admin` / `admin` and `staff` / `staff123`.

> **Note for DBMS demos:** Vercel hosts the static web portal (`web/`). To demonstrate SQL queries/relational storage alongside it, import [`database/universitymanagement.sql`](database/universitymanagement.sql) into MySQL 8+ and switch `db.mode=mysql` in [`config/db.properties`](config/db.properties) for the Java Swing desktop app (or connect a cloud database API such as Postgres/Supabase via Vercel serverless functions).
