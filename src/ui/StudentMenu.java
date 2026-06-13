package ui;

import dao.StudentDAO;
import model.Student;
import util.InputValidator;
import util.TablePrinter;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Console UI for Student CRUD.
 * Demonstrates: menu-driven program design, exception handling in UI layer.
 */
public class StudentMenu {

    private final StudentDAO studentDAO;
    private final Scanner sc;

    public StudentMenu(Scanner sc) throws SQLException {
        this.studentDAO = new StudentDAO();
        this.sc         = sc;
    }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n┌─────────────────────────────┐");
            System.out.println("│      STUDENT MANAGEMENT     │");
            System.out.println("├─────────────────────────────┤");
            System.out.println("│  1. Add Student             │");
            System.out.println("│  2. View All Students       │");
            System.out.println("│  3. Search Students         │");
            System.out.println("│  4. Edit Student            │");
            System.out.println("│  5. Delete Student          │");
            System.out.println("│  6. Filter by Dept & Sem    │");
            System.out.println("│  0. Back                    │");
            System.out.println("└─────────────────────────────┘");

            int choice = InputValidator.readInt(sc, "  Choice: ", 0, 6);
            try {
                switch (choice) {
                    case 1 -> addStudent();
                    case 2 -> viewAllStudents();
                    case 3 -> searchStudents();
                    case 4 -> editStudent();
                    case 5 -> deleteStudent();
                    case 6 -> filterByDeptSem();
                    case 0 -> running = false;
                }
            } catch (SQLException e) {
                System.err.println("\n[ERROR] Database error: " + e.getMessage());
            }
        }
    }

    private void addStudent() throws SQLException {
        System.out.println("\n--- Add New Student ---");
        Student s = new Student();
        s.setRollNumber  (InputValidator.readRequiredString(sc, "  Roll Number   : "));
        s.setFirstName   (InputValidator.readRequiredString(sc, "  First Name    : "));
        s.setLastName    (InputValidator.readRequiredString(sc, "  Last Name     : "));
        s.setEmail       (InputValidator.readEmail(sc,          "  Email         : "));
        s.setPhone       (InputValidator.readOptionalString(sc, "  Phone         : "));
        s.setDob         (InputValidator.readDate(sc,           "  Date of Birth "));
        System.out.print ("  Gender (Male/Female/Other): ");
        s.setGender      (sc.nextLine().trim());
        s.setDepartment  (InputValidator.readRequiredString(sc, "  Department    : "));
        s.setSemester    (InputValidator.readInt(sc,            "  Semester      : ", 1, 12));
        s.setAdmissionDate(LocalDate.now());
        s.setAddress     (InputValidator.readOptionalString(sc, "  Address       : "));

        if (studentDAO.addStudent(s)) {
            System.out.println("\n  ✓ Student added successfully!");
        } else {
            System.out.println("\n  ✗ Failed to add student.");
        }
    }

    private void viewAllStudents() throws SQLException {
        List<Student> list = studentDAO.getAllStudents();
        System.out.println("\n--- All Students (" + list.size() + " total) ---");
        if (list.isEmpty()) { System.out.println("  No students found."); return; }

        System.out.printf("%-5s %-12s %-25s %-10s %-5s %-30s%n",
                "ID", "Roll No", "Name", "Dept", "Sem", "Email");
        TablePrinter.printLine(90);
        for (Student s : list) {
            System.out.printf("%-5d %-12s %-25s %-10s %-5d %-30s%n",
                    s.getStudentId(), s.getRollNumber(), s.getFullName(),
                    s.getDepartment(), s.getSemester(), s.getEmail());
        }
    }

    private void searchStudents() throws SQLException {
        String keyword = InputValidator.readRequiredString(sc, "\n  Search (name/roll/email/dept): ");
        List<Student> list = studentDAO.searchStudents(keyword);
        System.out.println("\n  Found " + list.size() + " result(s):");
        for (Student s : list) System.out.println("  → " + s);
    }

    private void editStudent() throws SQLException {
        int id = InputValidator.readInt(sc, "\n  Enter Student ID to edit: ", 1, Integer.MAX_VALUE);
        Student s = studentDAO.getStudentById(id);
        if (s == null) { System.out.println("  Student not found."); return; }

        System.out.println("  Current: " + s);
        System.out.println("  (Press Enter to keep existing value)");

        String fn = InputValidator.readOptionalString(sc, "  First Name [" + s.getFirstName() + "]: ");
        if (!fn.isEmpty()) s.setFirstName(fn);
        String ln = InputValidator.readOptionalString(sc, "  Last Name  [" + s.getLastName() + "]: ");
        if (!ln.isEmpty()) s.setLastName(ln);
        String em = InputValidator.readOptionalString(sc, "  Email      [" + s.getEmail() + "]: ");
        if (!em.isEmpty() && InputValidator.isValidEmail(em)) s.setEmail(em);
        String ph = InputValidator.readOptionalString(sc, "  Phone      [" + s.getPhone() + "]: ");
        if (!ph.isEmpty()) s.setPhone(ph);
        String dept = InputValidator.readOptionalString(sc, "  Department [" + s.getDepartment() + "]: ");
        if (!dept.isEmpty()) s.setDepartment(dept);

        if (studentDAO.updateStudent(s)) System.out.println("  ✓ Student updated.");
        else System.out.println("  ✗ Update failed.");
    }

    private void deleteStudent() throws SQLException {
        int id = InputValidator.readInt(sc, "\n  Enter Student ID to delete: ", 1, Integer.MAX_VALUE);
        Student s = studentDAO.getStudentById(id);
        if (s == null) { System.out.println("  Student not found."); return; }

        System.out.println("  Student: " + s);
        System.out.print  ("  Confirm delete? (yes/no): ");
        if ("yes".equalsIgnoreCase(sc.nextLine().trim())) {
            if (studentDAO.deleteStudent(id)) System.out.println("  ✓ Student deleted.");
            else System.out.println("  ✗ Delete failed.");
        } else {
            System.out.println("  Cancelled.");
        }
    }

    private void filterByDeptSem() throws SQLException {
        String dept = InputValidator.readRequiredString(sc, "\n  Department: ");
        int    sem  = InputValidator.readInt(sc, "  Semester  : ", 1, 12);
        List<Student> list = studentDAO.getStudentsByDeptAndSem(dept, sem);
        System.out.println("\n  " + dept + " - Semester " + sem + " (" + list.size() + " students):");
        for (Student s : list) System.out.println("  → " + s);
    }
}
