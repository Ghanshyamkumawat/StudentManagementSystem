package dao;

import config.DBConnection;
import model.Attendance;

import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

/**
 * DAO for Attendance operations.
 * Demonstrates: SQL GROUP BY, aggregate functions,
 *               multi-table JOINs, upsert with ON DUPLICATE KEY.
 */
public class AttendanceDAO {

    private Connection conn;

    public AttendanceDAO() throws SQLException {
        this.conn = DBConnection.getInstance().getConnection();
    }

    // ── MARK ATTENDANCE (upsert) ──────────────────────────────────────
    public boolean markAttendance(Attendance a) throws SQLException {
        String sql = "INSERT INTO attendance (student_id, subject_id, date, status, remarks) "
                   + "VALUES (?, ?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE status=VALUES(status), remarks=VALUES(remarks)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt   (1, a.getStudentId());
            ps.setInt   (2, a.getSubjectId());
            ps.setDate  (3, Date.valueOf(a.getDate()));
            ps.setString(4, a.getStatus());
            ps.setString(5, a.getRemarks());
            return ps.executeUpdate() > 0;
        }
    }

    // ── BULK MARK (same subject, same date, list of students) ─────────
    public void markBulkAttendance(List<Attendance> records) throws SQLException {
        conn.setAutoCommit(false);  // Transaction demo!
        try {
            for (Attendance a : records) markAttendance(a);
            conn.commit();
            System.out.println("[DB] Bulk attendance committed: " + records.size() + " records.");
        } catch (SQLException e) {
            conn.rollback();
            System.err.println("[DB] Rollback on bulk attendance: " + e.getMessage());
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    // ── ATTENDANCE REPORT FOR A STUDENT ───────────────────────────────
    /**
     * Returns attendance % per subject for a student.
     * SQL: GROUP BY with COUNT and conditional aggregation.
     */
    public List<Map<String, Object>> getAttendanceReport(int studentId) throws SQLException {
        String sql = "SELECT sub.subject_code, sub.subject_name, "
                   + "       COUNT(*) AS total, "
                   + "       SUM(a.status = 'Present') AS present, "
                   + "       SUM(a.status = 'Absent')  AS absent, "
                   + "       SUM(a.status = 'Late')    AS late, "
                   + "       ROUND(SUM(a.status='Present')*100.0/COUNT(*), 2) AS percentage "
                   + "FROM attendance a "
                   + "JOIN subjects sub ON a.subject_id = sub.subject_id "
                   + "WHERE a.student_id = ? "
                   + "GROUP BY sub.subject_id, sub.subject_code, sub.subject_name "
                   + "ORDER BY sub.subject_code";

        List<Map<String, Object>> report = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("subjectCode",  rs.getString("subject_code"));
                    row.put("subjectName",  rs.getString("subject_name"));
                    row.put("total",        rs.getInt("total"));
                    row.put("present",      rs.getInt("present"));
                    row.put("absent",       rs.getInt("absent"));
                    row.put("late",         rs.getInt("late"));
                    row.put("percentage",   rs.getDouble("percentage"));
                    report.add(row);
                }
            }
        }
        return report;
    }

    // ── ATTENDANCE BY DATE RANGE ───────────────────────────────────────
    public List<Attendance> getAttendanceByDateRange(int studentId, LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT a.*, s.first_name, s.last_name, sub.subject_name "
                   + "FROM attendance a "
                   + "JOIN students s   ON a.student_id = s.student_id "
                   + "JOIN subjects sub ON a.subject_id = sub.subject_id "
                   + "WHERE a.student_id = ? AND a.date BETWEEN ? AND ? "
                   + "ORDER BY a.date DESC";
        List<Attendance> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt (1, studentId);
            ps.setDate(2, Date.valueOf(from));
            ps.setDate(3, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Attendance a = new Attendance();
                    a.setAttendanceId(rs.getInt("attendance_id"));
                    a.setStudentId   (rs.getInt("student_id"));
                    a.setSubjectId   (rs.getInt("subject_id"));
                    a.setDate        (rs.getDate("date").toLocalDate());
                    a.setStatus      (rs.getString("status"));
                    a.setRemarks     (rs.getString("remarks"));
                    a.setStudentName (rs.getString("first_name") + " " + rs.getString("last_name"));
                    a.setSubjectName (rs.getString("subject_name"));
                    list.add(a);
                }
            }
        }
        return list;
    }

    // ── STUDENTS WITH LOW ATTENDANCE (< threshold%) ───────────────────
    public List<Map<String, Object>> getLowAttendanceStudents(int threshold) throws SQLException {
        String sql = "SELECT s.roll_number, CONCAT(s.first_name,' ',s.last_name) AS name, "
                   + "       sub.subject_name, "
                   + "       ROUND(SUM(a.status='Present')*100.0/COUNT(*),2) AS pct "
                   + "FROM attendance a "
                   + "JOIN students s   ON a.student_id = s.student_id "
                   + "JOIN subjects sub ON a.subject_id = sub.subject_id "
                   + "GROUP BY s.student_id, sub.subject_id "
                   + "HAVING pct < ? "
                   + "ORDER BY pct ASC";
        List<Map<String, Object>> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("rollNumber",  rs.getString("roll_number"));
                    row.put("name",        rs.getString("name"));
                    row.put("subject",     rs.getString("subject_name"));
                    row.put("percentage",  rs.getDouble("pct"));
                    list.add(row);
                }
            }
        }
        return list;
    }
}