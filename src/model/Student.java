package model;

import java.time.LocalDate;

/**
 * Student entity model.
 * Demonstrates: POJO design, encapsulation, toString() override.
 */
public class Student {

    private int       studentId;
    private String    rollNumber;
    private String    firstName;
    private String    lastName;
    private String    email;
    private String    phone;
    private LocalDate dob;
    private String    gender;
    private String    department;
    private int       semester;
    private LocalDate admissionDate;
    private String    address;

    // ── Constructors ──────────────────────────────────────────────────
    public Student() {}

    public Student(String rollNumber, String firstName, String lastName,
                   String email, String phone, LocalDate dob, String gender,
                   String department, int semester, LocalDate admissionDate) {
        this.rollNumber    = rollNumber;
        this.firstName     = firstName;
        this.lastName      = lastName;
        this.email         = email;
        this.phone         = phone;
        this.dob           = dob;
        this.gender        = gender;
        this.department    = department;
        this.semester      = semester;
        this.admissionDate = admissionDate;
    }

    // ── Getters & Setters ─────────────────────────────────────────────
    public int       getStudentId()     { return studentId; }
    public void      setStudentId(int id){ this.studentId = id; }
    public String    getRollNumber()    { return rollNumber; }
    public void      setRollNumber(String r){ this.rollNumber = r; }
    public String    getFirstName()     { return firstName; }
    public void      setFirstName(String f){ this.firstName = f; }
    public String    getLastName()      { return lastName; }
    public void      setLastName(String l){ this.lastName = l; }
    public String    getFullName()      { return firstName + " " + lastName; }
    public String    getEmail()         { return email; }
    public void      setEmail(String e) { this.email = e; }
    public String    getPhone()         { return phone; }
    public void      setPhone(String p) { this.phone = p; }
    public LocalDate getDob()           { return dob; }
    public void      setDob(LocalDate d){ this.dob = d; }
    public String    getGender()        { return gender; }
    public void      setGender(String g){ this.gender = g; }
    public String    getDepartment()    { return department; }
    public void      setDepartment(String d){ this.department = d; }
    public int       getSemester()      { return semester; }
    public void      setSemester(int s) { this.semester = s; }
    public LocalDate getAdmissionDate() { return admissionDate; }
    public void      setAdmissionDate(LocalDate a){ this.admissionDate = a; }
    public String    getAddress()       { return address; }
    public void      setAddress(String a){ this.address = a; }

    @Override
    public String toString() {
        return String.format("[%s] %s | Dept: %s | Sem: %d | Email: %s",
                rollNumber, getFullName(), department, semester, email);
    }
}
