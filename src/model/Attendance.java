package model;

import java.time.LocalDate;

public class Attendance {
    private int       attendanceId;
    private int       studentId;
    private int       subjectId;
    private LocalDate date;
    private String    status;  // Present | Absent | Late
    private String    remarks;

    // Student/Subject name (for display — populated via JOIN queries)
    private String studentName;
    private String subjectName;

    public Attendance() {}

    public Attendance(int studentId, int subjectId, LocalDate date, String status) {
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.date      = date;
        this.status    = status;
    }

    public int       getAttendanceId()    { return attendanceId; }
    public void      setAttendanceId(int id){ this.attendanceId = id; }
    public int       getStudentId()       { return studentId; }
    public void      setStudentId(int id) { this.studentId = id; }
    public int       getSubjectId()       { return subjectId; }
    public void      setSubjectId(int id) { this.subjectId = id; }
    public LocalDate getDate()            { return date; }
    public void      setDate(LocalDate d) { this.date = d; }
    public String    getStatus()          { return status; }
    public void      setStatus(String s)  { this.status = s; }
    public String    getRemarks()         { return remarks; }
    public void      setRemarks(String r) { this.remarks = r; }
    public String    getStudentName()     { return studentName; }
    public void      setStudentName(String n){ this.studentName = n; }
    public String    getSubjectName()     { return subjectName; }
    public void      setSubjectName(String n){ this.subjectName = n; }
}
