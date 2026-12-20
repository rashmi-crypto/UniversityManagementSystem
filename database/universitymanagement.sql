-- ==========================================================
-- University Management System - MySQL 8+ Database Schema
-- ==========================================================
-- Default login (for local testing): admin / admin
-- Note: Update password in production. The app supports both
-- plain text (legacy) and salted SHA-256 hashes (sha256$...).

CREATE DATABASE IF NOT EXISTS universitymanagement
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE universitymanagement;

CREATE TABLE IF NOT EXISTS login (
    username VARCHAR(60) PRIMARY KEY,
    password VARCHAR(255) NOT NULL,
    role     VARCHAR(40) NOT NULL DEFAULT 'Administrator'
);

CREATE TABLE IF NOT EXISTS courses (
    course         VARCHAR(40) PRIMARY KEY,
    branches       VARCHAR(500) NOT NULL,
    duration_years VARCHAR(10) NOT NULL,
    description    VARCHAR(255) DEFAULT ''
);

CREATE TABLE IF NOT EXISTS student (
    name      VARCHAR(100) NOT NULL,
    fname     VARCHAR(100) NOT NULL,
    rollno    VARCHAR(30) PRIMARY KEY,
    dob       VARCHAR(40) NOT NULL,
    address   VARCHAR(255) NOT NULL,
    phone     VARCHAR(20) NOT NULL,
    email     VARCHAR(120) NOT NULL,
    class_x   VARCHAR(15) NOT NULL,
    class_xii VARCHAR(15) NOT NULL,
    aadhar    VARCHAR(20) NOT NULL,
    course    VARCHAR(40) NOT NULL,
    branch    VARCHAR(80) NOT NULL
);

CREATE TABLE IF NOT EXISTS teacher (
    name       VARCHAR(100) NOT NULL,
    fname      VARCHAR(100) NOT NULL,
    empId      VARCHAR(30) PRIMARY KEY,
    dob        VARCHAR(40) NOT NULL,
    address    VARCHAR(255) NOT NULL,
    phone      VARCHAR(20) NOT NULL,
    email      VARCHAR(120) NOT NULL,
    class_x    VARCHAR(15) NOT NULL,
    class_xii  VARCHAR(15) NOT NULL,
    aadhar     VARCHAR(20) NOT NULL,
    education  VARCHAR(60) NOT NULL,
    department VARCHAR(80) NOT NULL
);

CREATE TABLE IF NOT EXISTS studentleave (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    rollno   VARCHAR(30) NOT NULL,
    date     VARCHAR(40) NOT NULL,
    duration VARCHAR(30) NOT NULL,
    reason   VARCHAR(255) DEFAULT '',
    status   VARCHAR(20) NOT NULL DEFAULT 'Pending',
    INDEX idx_studentleave_rollno (rollno)
);

CREATE TABLE IF NOT EXISTS teacherleave (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    empId    VARCHAR(30) NOT NULL,
    date     VARCHAR(40) NOT NULL,
    duration VARCHAR(30) NOT NULL,
    reason   VARCHAR(255) DEFAULT '',
    status   VARCHAR(20) NOT NULL DEFAULT 'Pending',
    INDEX idx_teacherleave_empid (empId)
);

CREATE TABLE IF NOT EXISTS subject (
    rollno   VARCHAR(30) NOT NULL,
    semester VARCHAR(30) NOT NULL,
    subj1    VARCHAR(100) NOT NULL,
    subj2    VARCHAR(100) NOT NULL,
    subj3    VARCHAR(100) NOT NULL,
    subj4    VARCHAR(100) NOT NULL,
    subj5    VARCHAR(100) NOT NULL,
    PRIMARY KEY (rollno, semester)
);

CREATE TABLE IF NOT EXISTS marks (
    rollno   VARCHAR(30) NOT NULL,
    semester VARCHAR(30) NOT NULL,
    mrk1     VARCHAR(10) NOT NULL,
    mrk2     VARCHAR(10) NOT NULL,
    mrk3     VARCHAR(10) NOT NULL,
    mrk4     VARCHAR(10) NOT NULL,
    mrk5     VARCHAR(10) NOT NULL,
    PRIMARY KEY (rollno, semester)
);

CREATE TABLE IF NOT EXISTS fee (
    course    VARCHAR(40) PRIMARY KEY,
    semester1 VARCHAR(20) DEFAULT '0',
    semester2 VARCHAR(20) DEFAULT '0',
    semester3 VARCHAR(20) DEFAULT '0',
    semester4 VARCHAR(20) DEFAULT '0',
    semester5 VARCHAR(20) DEFAULT '0',
    semester6 VARCHAR(20) DEFAULT '0',
    semester7 VARCHAR(20) DEFAULT '0',
    semester8 VARCHAR(20) DEFAULT '0'
);

CREATE TABLE IF NOT EXISTS feecollege (
    receipt_id   VARCHAR(40) PRIMARY KEY,
    rollno       VARCHAR(30) NOT NULL,
    course       VARCHAR(40) NOT NULL,
    branch       VARCHAR(80) NOT NULL,
    semester     VARCHAR(30) NOT NULL,
    total        VARCHAR(20) NOT NULL,
    payment_date VARCHAR(40) NOT NULL,
    INDEX idx_feecollege_rollno (rollno)
);

CREATE TABLE IF NOT EXISTS attendance (
    date   VARCHAR(40) NOT NULL,
    rollno VARCHAR(30) NOT NULL,
    name   VARCHAR(100) NOT NULL,
    course VARCHAR(40) NOT NULL,
    branch VARCHAR(80) NOT NULL,
    status VARCHAR(20) NOT NULL,
    PRIMARY KEY (date, rollno)
);

-- Seed Default Users
INSERT IGNORE INTO login (username, password, role) VALUES
('admin', 'admin', 'Administrator'),
('staff', 'staff123', 'Staff');

-- Seed Courses
INSERT IGNORE INTO courses (course, branches, duration_years, description) VALUES
('B.Tech', 'Computer Science;Electronics;Mechanical;Civil;IT', '4', 'Bachelor of Technology'),
('BBA',    'Finance;Marketing;HR;General', '3', 'Bachelor of Business Administration'),
('BCA',    'Computer Applications;Data Science;Cloud Computing', '3', 'Bachelor of Computer Applications'),
('BSc',    'Computer Science;Physics;Mathematics;Chemistry', '3', 'Bachelor of Science'),
('MSc',    'Computer Science;Physics;Mathematics;Data Analytics', '2', 'Master of Science'),
('MBA',    'Finance;Marketing;HR;Operations;IT', '2', 'Master of Business Administration'),
('MCA',    'Software Engineering;AI & ML;Cybersecurity', '2', 'Master of Computer Applications'),
('MCom',   'Accounting;Finance;Taxation', '2', 'Master of Commerce'),
('MA',     'English;Economics;History', '2', 'Master of Arts'),
('BA',     'English;Economics;Political Science;Psychology', '3', 'Bachelor of Arts');

-- Seed Fee Structure
INSERT IGNORE INTO fee (course, semester1, semester2, semester3, semester4, semester5, semester6, semester7, semester8) VALUES
('B.Tech', '48000', '45000', '45000', '45000', '48000', '48000', '50000', '50000'),
('BBA',    '32000', '30000', '30000', '30000', '32000', '32000', '0', '0'),
('BCA',    '35000', '33000', '33000', '33000', '35000', '35000', '0', '0'),
('BSc',    '22000', '20000', '20000', '20000', '22000', '22000', '0', '0'),
('MSc',    '28000', '26000', '26000', '28000', '0', '0', '0', '0'),
('MBA',    '65000', '62000', '62000', '65000', '0', '0', '0', '0'),
('MCA',    '45000', '42000', '42000', '45000', '0', '0', '0', '0'),
('MCom',   '20000', '19000', '19000', '20000', '0', '0', '0', '0'),
('MA',     '18000', '17000', '17000', '18000', '0', '0', '0', '0'),
('BA',     '15000', '14000', '14000', '14000', '15000', '15000', '0', '0');

-- Seed Sample Students
INSERT IGNORE INTO student VALUES
('Aarav Sharma', 'Rajesh Sharma', '14091021', '14 May 2004', '42 MG Road, Pune', '9876543210', 'aarav.sharma@jisuniversity.ac.in', '92.4', '89.8', '452189741201', 'B.Tech', 'Computer Science'),
('Priya Patel', 'Suresh Patel', '14091022', '02 Nov 2004', '18 Satellite Rd, Ahmedabad', '9823456710', 'priya.patel@jisuniversity.ac.in', '94.0', '91.2', '562189741202', 'B.Tech', 'Electronics'),
('Rohan Verma', 'Anil Verma', '14091023', '21 Feb 2005', '7 Civil Lines, Jaipur', '9712345608', 'rohan.verma@jisuniversity.ac.in', '86.5', '84.0', '672189741203', 'BCA', 'Data Science'),
('Ananya Iyer', 'Karthik Iyer', '14091024', '09 Aug 2003', '29 Adyar, Chennai', '9845012345', 'ananya.iyer@jisuniversity.ac.in', '95.2', '93.6', '782189741204', 'MBA', 'Finance'),
('Kabir Singh', 'Harpreet Singh', '14091025', '17 Jan 2004', '105 Model Town, Ludhiana', '9811223344', 'kabir.singh@jisuniversity.ac.in', '88.0', '85.5', '892189741205', 'BBA', 'Marketing');

-- Seed Sample Faculty
INSERT IGNORE INTO teacher VALUES
('Dr. Meera Nair', 'Gopal Nair', '1012041', '12 Mar 1982', '14 Indiranagar, Bengaluru', '9880011223', 'meera.nair@jisuniversity.ac.in', '94.5', '93.0', '234156789001', 'M.Tech', 'Computer Science'),
('Prof. Vikram Rao', 'Narayan Rao', '1012042', '27 Sep 1979', '8 Banjara Hills, Hyderabad', '9700112233', 'vikram.rao@jisuniversity.ac.in', '90.0', '88.5', '234156789002', 'Ph.D', 'Electronics'),
('Prof. Sneha Kulkarni', 'Mahesh Kulkarni', '1012043', '05 Jul 1985', '55 Kothrud, Pune', '9822334455', 'sneha.k@jisuniversity.ac.in', '91.8', '90.4', '234156789003', 'MBA', 'Finance'),
('Prof. Arjun Mehta', 'Deepak Mehta', '1012044', '19 Dec 1980', '22 Navrangpura, Ahmedabad', '9898776655', 'arjun.mehta@jisuniversity.ac.in', '89.2', '87.9', '234156789004', 'M.Tech', 'Mechanical');

-- Seed Sample Subjects & Marks
INSERT IGNORE INTO subject VALUES
('14091021', '1st Semester', 'Data Structures', 'Discrete Maths', 'Digital Logic', 'Java Programming', 'Operating Systems'),
('14091021', '2nd Semester', 'Algorithms', 'DBMS', 'Computer Networks', 'Software Engineering', 'Web Technologies'),
('14091022', '1st Semester', 'Circuit Theory', 'Signals & Systems', 'Analog Electronics', 'Engineering Maths', 'C Programming');

INSERT IGNORE INTO marks VALUES
('14091021', '1st Semester', '88', '82', '79', '91', '85'),
('14091021', '2nd Semester', '90', '86', '84', '88', '92'),
('14091022', '1st Semester', '78', '85', '81', '89', '76');

-- Seed Sample Fee Payments
INSERT IGNORE INTO feecollege VALUES
('RCP20261110-1001', '14091021', 'B.Tech', 'Computer Science', 'semester1', '48000', '10 Nov 2026'),
('RCP20261115-1002', '14091022', 'B.Tech', 'Electronics', 'semester1', '48000', '15 Nov 2026'),
('RCP20261201-1003', '14091024', 'MBA', 'Finance', 'semester1', '65000', '01 Dec 2026');
