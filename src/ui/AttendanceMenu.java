package ui;

import dao.AttendanceDAO;
import dao.StudentDAO;
import dao.SubjectDAO;
import model.Attendance;
import model.Student;
import model.Subject;
import util.InputValidator;
import util.TablePrinter;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Console UI for Attendance Management.
 */
public class AttendanceMenu {

    private final AttendanceDAO attendanceDAO;
    private final StudentDAO    studentDAO;
    private final SubjectDAO    subjectDAO;
    private final Scanner sc;

    public AttendanceMenu(Scanner sc) throws SQLException {
        this.attendanceDAO = new AttendanceDAO();
        this.studentDAO    = new StudentDAO();
        this.subjectDAO    = new SubjectDAO();
        this.sc            = sc;
    }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n┌─────────────────────────────┐");
            System.out.println("│    ATTENDANCE MANAGEMENT    │");
            System.out.println("├─────────────────────────────┤");
            System.out.println("│  1. Mark Attendance         │");
            System.out.println("│  2. Bulk Mark (Class)       │");
            System.out.println("│  3. Student Attendance      │");
            System.out.println("│  4. Low Attendance Alert    │");
            System.out.println("│  5. Date Range Report       │");
            System.out.println("│  0. Back                    │");
            System.out.println("└─────────────────────────────┘");

            int choice = InputValidator.readInt(sc, "  Choice: ", 0, 5);
            try {
                switch (choice) {
                    case 1 -> markSingle();
                    case 2 -> markBulk();
                    case 3 -> studentReport();
                    case 4 -> lowAttendanceAlert();
                    case 5 -> dateRangeReport();
                    case 0 -> running = false;
                }
            } catch (SQLException e) {
                System.err.println("[ERROR] " + e.getMessage());
            }
        }
    }

    private void markSingle() throws SQLException {
        int studentId = InputValidator.readInt(sc, "\n  Student ID : ", 1, Integer.MAX_VALUE);
        int subjectId = InputValidator.readInt(sc,   "  Subject ID : ", 1, Integer.MAX_VALUE);
        LocalDate date = InputValidator.readDate(sc, "  Date       ");
        System.out.print("  Status (Present/Absent/Late): ");
        String status = sc.nextLine().trim();
        String remarks = InputValidator.readOptionalString(sc, "  Remarks    : ");

        Attendance a = new Attendance(studentId, subjectId, date, status);
        a.setRemarks(remarks);
        if (attendanceDAO.markAttendance(a)) System.out.println("  ✓ Attendance marked.");
        else System.out.println("  ✗ Failed.");
    }

    private void markBulk() throws SQLException {
        int subjectId = InputValidator.readInt(sc, "\n  Subject ID : ", 1, Integer.MAX_VALUE);
        LocalDate date = InputValidator.readDate(sc, "  Date       ");
        String dept = InputValidator.readRequiredString(sc, "  Department: ");
        int    sem  = InputValidator.readInt(sc, "  Semester  : ", 1, 12);

        List<Student> students = studentDAO.getStudentsByDeptAndSem(dept, sem);
        if (students.isEmpty()) { System.out.println("  No students found."); return; }

        List<Attendance> records = new ArrayList<>();
        for (Student s : students) {
            System.out.print("  " + s.getRollNumber() + " " + s.getFullName() + " (P/A/L): ");
            String status = sc.nextLine().trim().toUpperCase();
            status = switch (status) {
                case "P" -> "Present";
                case "A" -> "Absent";
                case "L" -> "Late";
                default  -> "Present";
            };
            records.add(new Attendance(s.getStudentId(), subjectId, date, status));
        }
        attendanceDAO.markBulkAttendance(records);
        System.out.println("  ✓ Bulk attendance saved for " + records.size() + " students.");
    }

    private void studentReport() throws SQLException {
        int studentId = InputValidator.readInt(sc, "\n  Student ID: ", 1, Integer.MAX_VALUE);
        Student s = studentDAO.getStudentById(studentId);
        if (s == null) { System.out.println("  Student not found."); return; }

        List<Map<String, Object>> report = attendanceDAO.getAttendanceReport(studentId);
        TablePrinter.printHeader("ATTENDANCE REPORT - " + s.getFullName(), 80);
        TablePrinter.printMapList(report);

        double avg = report.stream()
                .mapToDouble(r -> (double) r.get("percentage")).average().orElse(0);
        System.out.printf("  Overall Average: %.2f%%%n", avg);
        if (avg < 75) System.out.println("  ⚠ WARNING: Attendance below 75%!");
    }

    private void lowAttendanceAlert() throws SQLException {
        int threshold = InputValidator.readInt(sc, "\n  Threshold % (e.g. 75): ", 1, 100);
        List<Map<String, Object>> list = attendanceDAO.getLowAttendanceStudents(threshold);
        TablePrinter.printHeader("STUDENTS WITH < " + threshold + "% ATTENDANCE", 70);
        TablePrinter.printMapList(list);
    }

    private void dateRangeReport() throws SQLException {
        int studentId  = InputValidator.readInt(sc, "\n  Student ID : ", 1, Integer.MAX_VALUE);
        LocalDate from = InputValidator.readDate(sc, "  From date  ");
        LocalDate to   = InputValidator.readDate(sc, "  To date    ");

        List<Attendance> list = attendanceDAO.getAttendanceByDateRange(studentId, from, to);
        System.out.println("\n  Records (" + list.size() + "):");
        System.out.printf("  %-12s %-20s %-10s%n", "Date", "Subject", "Status");
        TablePrinter.printLine(45);
        for (Attendance a : list)
            System.out.printf("  %-12s %-20s %-10s%n",
                    a.getDate(), a.getSubjectName(), a.getStatus());
    }
}
