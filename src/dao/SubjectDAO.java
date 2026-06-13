package dao;

import config.DBConnection;
import model.Subject;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SubjectDAO {

    private Connection conn;

    public SubjectDAO() throws SQLException {
        this.conn = DBConnection.getInstance().getConnection();
    }

    public boolean addSubject(Subject s) throws SQLException {
        String sql = "INSERT INTO subjects (subject_code, subject_name, department, semester, max_marks, credits) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getSubjectCode());
            ps.setString(2, s.getSubjectName());
            ps.setString(3, s.getDepartment());
            ps.setInt   (4, s.getSemester());
            ps.setInt   (5, s.getMaxMarks());
            ps.setInt   (6, s.getCredits());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Subject> getAllSubjects() throws SQLException {
        List<Subject> list = new ArrayList<>();
        String sql = "SELECT * FROM subjects ORDER BY subject_code";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Subject> getSubjectsByDeptAndSem(String dept, int sem) throws SQLException {
        List<Subject> list = new ArrayList<>();
        String sql = "SELECT * FROM subjects WHERE department=? AND semester=? ORDER BY subject_code";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dept);
            ps.setInt(2, sem);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Subject mapRow(ResultSet rs) throws SQLException {
        Subject s = new Subject();
        s.setSubjectId  (rs.getInt("subject_id"));
        s.setSubjectCode(rs.getString("subject_code"));
        s.setSubjectName(rs.getString("subject_name"));
        s.setDepartment (rs.getString("department"));
        s.setSemester   (rs.getInt("semester"));
        s.setMaxMarks   (rs.getInt("max_marks"));
        s.setCredits    (rs.getInt("credits"));
        return s;
    }
}
