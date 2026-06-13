package dao;

import config.DBConnection;
import model.Student;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Student CRUD operations.
 * Demonstrates: JDBC PreparedStatement, ResultSet mapping,
 *               SQL CRUD, OOP encapsulation, exception handling.
 */
public class StudentDAO {

    private Connection conn;

    public StudentDAO() throws SQLException {
        this.conn = DBConnection.getInstance().getConnection();
    }

    // ── CREATE ────────────────────────────────────────────────────────
    public boolean addStudent(Student s) throws SQLException {
        String sql = "INSERT INTO students "
                   + "(roll_number, first_name, last_name, email, phone, dob, "
                   + " gender, department, semester, admission_date, address) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getRollNumber());
            ps.setString(2, s.getFirstName());
            ps.setString(3, s.getLastName());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getPhone());
            ps.setDate  (6, s.getDob() != null ? Date.valueOf(s.getDob()) : null);
            ps.setString(7, s.getGender());
            ps.setString(8, s.getDepartment());
            ps.setInt   (9, s.getSemester());
            ps.setDate  (10, s.getAdmissionDate() != null ? Date.valueOf(s.getAdmissionDate()) : Date.valueOf(LocalDate.now()));
            ps.setString(11, s.getAddress());
            return ps.executeUpdate() > 0;
        }
    }

    // ── READ ALL ──────────────────────────────────────────────────────
    public List<Student> getAllStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY roll_number";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ── READ BY ID ────────────────────────────────────────────────────
    public Student getStudentById(int id) throws SQLException {
        String sql = "SELECT * FROM students WHERE student_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ── SEARCH ────────────────────────────────────────────────────────
    /**
     * Flexible search: matches against roll_number, name, email, or department.
     * Demonstrates: SQL LIKE pattern matching, CONCAT in SQL.
     */
    public List<Student> searchStudents(String keyword) throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students "
                   + "WHERE roll_number LIKE ? "
                   + "   OR CONCAT(first_name,' ',last_name) LIKE ? "
                   + "   OR email LIKE ? "
                   + "   OR department LIKE ? "
                   + "ORDER BY roll_number";
        String pattern = "%" + keyword + "%";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ── SEARCH BY DEPARTMENT + SEMESTER ──────────────────────────────
    public List<Student> getStudentsByDeptAndSem(String dept, int sem) throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE department = ? AND semester = ? ORDER BY roll_number";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dept);
            ps.setInt(2, sem);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ── UPDATE ────────────────────────────────────────────────────────
    public boolean updateStudent(Student s) throws SQLException {
        String sql = "UPDATE students SET "
                   + "first_name=?, last_name=?, email=?, phone=?, dob=?, "
                   + "gender=?, department=?, semester=?, address=? "
                   + "WHERE student_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getFirstName());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getPhone());
            ps.setDate  (5, s.getDob() != null ? Date.valueOf(s.getDob()) : null);
            ps.setString(6, s.getGender());
            ps.setString(7, s.getDepartment());
            ps.setInt   (8, s.getSemester());
            ps.setString(9, s.getAddress());
            ps.setInt   (10, s.getStudentId());
            return ps.executeUpdate() > 0;
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────
    public boolean deleteStudent(int studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    // ── TOTAL COUNT ───────────────────────────────────────────────────
    public int getTotalStudents() throws SQLException {
        String sql = "SELECT COUNT(*) FROM students";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // ── HELPER: map ResultSet row → Student object ────────────────────
    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId   (rs.getInt("student_id"));
        s.setRollNumber  (rs.getString("roll_number"));
        s.setFirstName   (rs.getString("first_name"));
        s.setLastName    (rs.getString("last_name"));
        s.setEmail       (rs.getString("email"));
        s.setPhone       (rs.getString("phone"));
        s.setGender      (rs.getString("gender"));
        s.setDepartment  (rs.getString("department"));
        s.setSemester    (rs.getInt("semester"));
        s.setAddress     (rs.getString("address"));
        Date dob = rs.getDate("dob");
        if (dob != null) s.setDob(dob.toLocalDate());
        Date adm = rs.getDate("admission_date");
        if (adm != null) s.setAdmissionDate(adm.toLocalDate());
        return s;
    }
}
