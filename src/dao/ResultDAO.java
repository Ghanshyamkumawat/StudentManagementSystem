package dao;

import config.DBConnection;
import model.Result;

import java.sql.*;
import java.sql.Date;
import java.util.*;

/**
 * DAO for Result/Marks operations.
 * Demonstrates: aggregate SQL, multi-join queries, GPA computation.
 */
public class ResultDAO {

    private Connection conn;

    public ResultDAO() throws SQLException {
        this.conn = DBConnection.getInstance().getConnection();
    }

    // ── ADD / UPDATE MARKS ─────────────────────────────────────────────
    public boolean saveResult(Result r) throws SQLException {
        String sql = "INSERT INTO results (student_id, subject_id, exam_type, marks_obtained, exam_date, remarks) "
                   + "VALUES (?, ?, ?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE marks_obtained=VALUES(marks_obtained), remarks=VALUES(remarks)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt   (1, r.getStudentId());
            ps.setInt   (2, r.getSubjectId());
            ps.setString(3, r.getExamType());
            ps.setDouble(4, r.getMarksObtained());
            ps.setDate  (5, r.getExamDate() != null ? Date.valueOf(r.getExamDate()) : null);
            ps.setString(6, r.getRemarks());
            return ps.executeUpdate() > 0;
        }
    }

    // ── RESULTS FOR A STUDENT (all subjects) ──────────────────────────
    public List<Result> getResultsByStudent(int studentId) throws SQLException {
        String sql = "SELECT r.*, s.roll_number, "
                   + "       CONCAT(s.first_name,' ',s.last_name) AS student_name, "
                   + "       sub.subject_name, sub.max_marks "
                   + "FROM results r "
                   + "JOIN students s   ON r.student_id = s.student_id "
                   + "JOIN subjects sub ON r.subject_id = sub.subject_id "
                   + "WHERE r.student_id = ? "
                   + "ORDER BY sub.subject_code, r.exam_type";
        return fetchResults(sql, studentId);
    }

    // ── GENERATE MARKSHEET (summary per subject, best attempt logic) ──
    /**
     * Produces a marksheet: for each subject shows Internal, Midterm, Final marks,
     * total, percentage, grade.
     * SQL: Pivot-like query using conditional aggregation (SUM CASE WHEN).
     */
    public List<Map<String, Object>> generateMarksheet(int studentId) throws SQLException {
        String sql = "SELECT sub.subject_code, sub.subject_name, sub.max_marks, sub.credits, "
                   + "       MAX(CASE WHEN r.exam_type='Internal' THEN r.marks_obtained END) AS internal, "
                   + "       MAX(CASE WHEN r.exam_type='Midterm'  THEN r.marks_obtained END) AS midterm, "
                   + "       MAX(CASE WHEN r.exam_type='Final'    THEN r.marks_obtained END) AS final_marks, "
                   + "       ROUND(SUM(r.marks_obtained),2) AS total "
                   + "FROM results r "
                   + "JOIN subjects sub ON r.subject_id = sub.subject_id "
                   + "WHERE r.student_id = ? "
                   + "GROUP BY sub.subject_id, sub.subject_code, sub.subject_name, sub.max_marks, sub.credits "
                   + "ORDER BY sub.subject_code";

        List<Map<String, Object>> marksheet = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double total    = rs.getDouble("total");
                    // For simplicity: max_marks per subject entry = 100 (Internal 50 + Final 50)
                    double maxTotal = 250.0; // 50 internal + 50 midterm + 100 final (example)
                    double pct      = (total / maxTotal) * 100;

                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("subjectCode", rs.getString("subject_code"));
                    row.put("subjectName", rs.getString("subject_name"));
                    row.put("credits",     rs.getInt("credits"));
                    row.put("internal",    rs.getObject("internal"));
                    row.put("midterm",     rs.getObject("midterm"));
                    row.put("final",       rs.getObject("final_marks"));
                    row.put("total",       total);
                    row.put("percentage",  Math.round(pct * 100.0) / 100.0);
                    row.put("grade",       computeGrade(pct));
                    marksheet.add(row);
                }
            }
        }
        return marksheet;
    }

    // ── CLASS TOPPER (per subject, per exam type) ─────────────────────
    public List<Map<String, Object>> getClassToppers(int subjectId, String examType) throws SQLException {
        String sql = "SELECT s.roll_number, CONCAT(s.first_name,' ',s.last_name) AS name, "
                   + "       r.marks_obtained "
                   + "FROM results r "
                   + "JOIN students s ON r.student_id = s.student_id "
                   + "WHERE r.subject_id = ? AND r.exam_type = ? "
                   + "ORDER BY r.marks_obtained DESC "
                   + "LIMIT 5";
        List<Map<String, Object>> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt   (1, subjectId);
            ps.setString(2, examType);
            try (ResultSet rs = ps.executeQuery()) {
                int rank = 1;
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("rank",       rank++);
                    row.put("rollNumber", rs.getString("roll_number"));
                    row.put("name",       rs.getString("name"));
                    row.put("marks",      rs.getDouble("marks_obtained"));
                    list.add(row);
                }
            }
        }
        return list;
    }

    // ── HELPER: grade from percentage ─────────────────────────────────
    private String computeGrade(double pct) {
        if (pct >= 90) return "O";
        if (pct >= 80) return "A+";
        if (pct >= 70) return "A";
        if (pct >= 60) return "B+";
        if (pct >= 50) return "B";
        if (pct >= 40) return "C";
        return "F";
    }

    private List<Result> fetchResults(String sql, int id) throws SQLException {
        List<Result> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Result r = new Result();
                    r.setResultId     (rs.getInt("result_id"));
                    r.setStudentId    (rs.getInt("student_id"));
                    r.setSubjectId    (rs.getInt("subject_id"));
                    r.setExamType     (rs.getString("exam_type"));
                    r.setMarksObtained(rs.getDouble("marks_obtained"));
                    r.setStudentName  (rs.getString("student_name"));
                    r.setRollNumber   (rs.getString("roll_number"));
                    r.setSubjectName  (rs.getString("subject_name"));
                    r.setMaxMarks     (rs.getInt("max_marks"));
                    Date d = rs.getDate("exam_date");
                    if (d != null) r.setExamDate(d.toLocalDate());
                    list.add(r);
                }
            }
        }
        return list;
    }
}