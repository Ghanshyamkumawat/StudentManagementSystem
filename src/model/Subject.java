package model;

public class Subject {
    private int    subjectId;
    private String subjectCode;
    private String subjectName;
    private String department;
    private int    semester;
    private int    maxMarks;
    private int    credits;

    public Subject() {}

    public Subject(String subjectCode, String subjectName, String department,
                   int semester, int maxMarks, int credits) {
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.department  = department;
        this.semester    = semester;
        this.maxMarks    = maxMarks;
        this.credits     = credits;
    }

    public int    getSubjectId()   { return subjectId; }
    public void   setSubjectId(int id){ this.subjectId = id; }
    public String getSubjectCode() { return subjectCode; }
    public void   setSubjectCode(String c){ this.subjectCode = c; }
    public String getSubjectName() { return subjectName; }
    public void   setSubjectName(String n){ this.subjectName = n; }
    public String getDepartment()  { return department; }
    public void   setDepartment(String d){ this.department = d; }
    public int    getSemester()    { return semester; }
    public void   setSemester(int s){ this.semester = s; }
    public int    getMaxMarks()    { return maxMarks; }
    public void   setMaxMarks(int m){ this.maxMarks = m; }
    public int    getCredits()     { return credits; }
    public void   setCredits(int c){ this.credits = c; }

    @Override
    public String toString() {
        return String.format("[%s] %s | Dept: %s | Sem: %d | Max: %d | Credits: %d",
                subjectCode, subjectName, department, semester, maxMarks, credits);
    }
}
