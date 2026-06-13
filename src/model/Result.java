package model;

import java.time.LocalDate;

public class Result {
    private int       resultId;
    private int       studentId;
    private int       subjectId;
    private String    examType;   // Internal | Midterm | Final
    private double    marksObtained;
    private LocalDate examDate;
    private String    remarks;

    // Joined fields for display
    private String studentName;
    private String subjectName;
    private int    maxMarks;
    private String rollNumber;

    public Result() {}

    public Result(int studentId, int subjectId, String examType, double marksObtained) {
        this.studentId      = studentId;
        this.subjectId      = subjectId;
        this.examType       = examType;
        this.marksObtained  = marksObtained;
    }

    public int       getResultId()       { return resultId; }
    public void      setResultId(int id) { this.resultId = id; }
    public int       getStudentId()      { return studentId; }
    public void      setStudentId(int id){ this.studentId = id; }
    public int       getSubjectId()      { return subjectId; }
    public void      setSubjectId(int id){ this.subjectId = id; }
    public String    getExamType()       { return examType; }
    public void      setExamType(String e){ this.examType = e; }
    public double    getMarksObtained()  { return marksObtained; }
    public void      setMarksObtained(double m){ this.marksObtained = m; }
    public LocalDate getExamDate()       { return examDate; }
    public void      setExamDate(LocalDate d){ this.examDate = d; }
    public String    getRemarks()        { return remarks; }
    public void      setRemarks(String r){ this.remarks = r; }
    public String    getStudentName()    { return studentName; }
    public void      setStudentName(String n){ this.studentName = n; }
    public String    getSubjectName()    { return subjectName; }
    public void      setSubjectName(String n){ this.subjectName = n; }
    public int       getMaxMarks()       { return maxMarks; }
    public void      setMaxMarks(int m)  { this.maxMarks = m; }
    public String    getRollNumber()     { return rollNumber; }
    public void      setRollNumber(String r){ this.rollNumber = r; }

    public double getPercentage() {
        return maxMarks > 0 ? (marksObtained / maxMarks) * 100 : 0;
    }

    public String getGrade() {
        double pct = getPercentage();
        if (pct >= 90) return "O";
        if (pct >= 80) return "A+";
        if (pct >= 70) return "A";
        if (pct >= 60) return "B+";
        if (pct >= 50) return "B";
        if (pct >= 40) return "C";
        return "F";
    }
}
