-- ============================================
-- Student Management System - Database Schema
-- ============================================

CREATE DATABASE IF NOT EXISTS student_mgmt;
USE student_mgmt;

CREATE TABLE IF NOT EXISTS students (
    student_id    INT AUTO_INCREMENT PRIMARY KEY,
    roll_number   VARCHAR(20)  NOT NULL UNIQUE,
    first_name    VARCHAR(50)  NOT NULL,
    last_name     VARCHAR(50)  NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    phone         VARCHAR(15),
    dob           DATE,
    gender        ENUM('Male','Female','Other'),
    department    VARCHAR(50)  NOT NULL,
    semester      INT          NOT NULL,
    admission_date DATE        NOT NULL DEFAULT (CURDATE()),
    address       TEXT,
    created_at    TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP   DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS subjects (
    subject_id   INT AUTO_INCREMENT PRIMARY KEY,
    subject_code VARCHAR(20)  NOT NULL UNIQUE,
    subject_name VARCHAR(100) NOT NULL,
    department   VARCHAR(50)  NOT NULL,
    semester     INT          NOT NULL,
    max_marks    INT          NOT NULL DEFAULT 100,
    credits      INT          NOT NULL DEFAULT 4
);

CREATE TABLE IF NOT EXISTS attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id    INT  NOT NULL,
    subject_id    INT  NOT NULL,
    date          DATE NOT NULL,
    status        ENUM('Present','Absent','Late') NOT NULL,
    remarks       VARCHAR(200),
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(subject_id) ON DELETE CASCADE,
    UNIQUE KEY unique_attendance (student_id, subject_id, date)
);

CREATE TABLE IF NOT EXISTS results (
    result_id     INT AUTO_INCREMENT PRIMARY KEY,
    student_id    INT          NOT NULL,
    subject_id    INT          NOT NULL,
    exam_type     ENUM('Internal','Midterm','Final') NOT NULL,
    marks_obtained DECIMAL(5,2) NOT NULL,
    exam_date     DATE,
    remarks       VARCHAR(200),
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(subject_id) ON DELETE CASCADE,
    UNIQUE KEY unique_result (student_id, subject_id, exam_type)
);

INSERT INTO students (roll_number, first_name, last_name, email, phone, dob, gender, department, semester, admission_date) VALUES
('MCA2401', 'Ghanshyam', 'Sharma',    'ghanshyam@example.com', '9876543210', '2001-05-15', 'Male',   'MCA', 3, '2023-07-01'),
('MCA2402', 'Mahesh',    'Shinde',    'mahesh@example.com',    '9876543211', '2001-08-22', 'Male',   'MCA', 3, '2023-07-01'),
('MCA2403', 'Priya',     'Patil',     'priya@example.com',     '9876543212', '2002-01-10', 'Female', 'MCA', 3, '2023-07-01'),
('MCA2404', 'Abhishekh', 'Mane',      'abhishekh@example.com', '9876543213', '2001-11-30', 'Male',   'MCA', 3, '2023-07-01'),
('BCA2301', 'Sneha',     'Joshi',     'sneha@example.com',     '9876543214', '2003-03-25', 'Female', 'BCA', 5, '2022-07-01');

INSERT INTO subjects (subject_code, subject_name, department, semester, max_marks, credits) VALUES
('MCA301', 'Advanced Java',        'MCA', 3, 100, 4),
('MCA302', 'Database Management',  'MCA', 3, 100, 4),
('MCA303', 'Software Engineering', 'MCA', 3, 100, 4),
('MCA304', 'Web Technologies',     'MCA', 3, 100, 4),
('BCA501', 'Operating Systems',    'BCA', 5, 100, 4),
('BCA502', 'Computer Networks',    'BCA', 5, 100, 4);

INSERT INTO attendance (student_id, subject_id, date, status) VALUES
(1,1,'2024-01-15','Present'),(1,1,'2024-01-16','Present'),(1,1,'2024-01-17','Absent'),
(1,2,'2024-01-15','Present'),(1,2,'2024-01-16','Late'),   (1,2,'2024-01-17','Present'),
(2,1,'2024-01-15','Absent'), (2,1,'2024-01-16','Present'),(2,1,'2024-01-17','Present'),
(3,1,'2024-01-15','Present'),(3,1,'2024-01-16','Present'),(3,1,'2024-01-17','Present');

INSERT INTO results (student_id, subject_id, exam_type, marks_obtained, exam_date) VALUES
(1,1,'Internal',42.00,'2024-02-01'),(1,1,'Midterm',38.00,'2024-03-01'),(1,1,'Final',75.00,'2024-05-01'),
(1,2,'Internal',45.00,'2024-02-01'),(1,2,'Midterm',40.00,'2024-03-01'),(1,2,'Final',80.00,'2024-05-01'),
(2,1,'Internal',35.00,'2024-02-01'),(2,1,'Midterm',32.00,'2024-03-01'),(2,1,'Final',68.00,'2024-05-01'),
(3,1,'Internal',48.00,'2024-02-01'),(3,1,'Midterm',44.00,'2024-03-01'),(3,1,'Final',88.00,'2024-05-01');
