package ui;

import dao.ResultDAO;
import dao.StudentDAO;
import dao.SubjectDAO;
import model.Result;
import model.Student;
import model.Subject;
import util.InputValidator;
import util.TablePrinter;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Console UI for Result/Marks Management.
 */
public class ResultMenu {

    private final ResultDAO  resultDAO;
    private final StudentDAO studentDAO;
    private final SubjectDAO subjectDAO;
    private final Scanner sc;

    public ResultMenu(Scanner sc) throws SQLException {
        this.resultDAO  = new ResultDAO();
        this.studentDAO = new StudentDAO();
        this.subjectDAO = new SubjectDAO();
        this.sc         = sc;
    }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n┌─────────────────────────────┐");
            System.out.println("│      RESULT MANAGEMENT      │");
            System.out.println("├─────────────────────────────┤");
            System.out.println("│  1. Enter / Update Marks    │");
            System.out.println("│  2. Student Results         │");
            System.out.println("│  3. Generate Marksheet      │");
            System.out.println("│  4. Class Toppers           │");
            System.out.println("│  0. Back                    │");
            System.out.println("└─────────────────────────────┘");

            int choice = InputValidator.readInt(sc, "  Choice: ", 0, 4);
            try {
                switch (choice) {
                    case 1 -> enterMarks();
                    case 2 -> viewStudentResults();
                    case 3 -> generateMarksheet();
                    case 4 -> viewToppers();
                    case 0 -> running = false;
                }
            } catch (SQLException e) {
                System.err.println("[ERROR] " + e.getMessage());
            }
        }
    }

    private void enterMarks() throws SQLException {
        int studentId = InputValidator.readInt(sc, "\n  Student ID  : ", 1, Integer.MAX_VALUE);
        int subjectId = InputValidator.readInt(sc,   "  Subject ID  : ", 1, Integer.MAX_VALUE);
        System.out.print("  Exam Type (Internal/Midterm/Final): ");
        String examType = sc.nextLine().trim();
        System.out.print("  Marks Obtained: ");
        double marks = Double.parseDouble(sc.nextLine().trim());
        LocalDate date = InputValidator.readDate(sc, "  Exam Date   ");
        String remarks = InputValidator.readOptionalString(sc, "  Remarks     : ");

        Result r = new Result(studentId, subjectId, examType, marks);
        r.setExamDate(date);
        r.setRemarks(remarks);
        if (resultDAO.saveResult(r)) System.out.println("  ✓ Marks saved.");
        else System.out.println("  ✗ Failed.");
    }

    private void viewStudentResults() throws SQLException {
        int studentId = InputValidator.readInt(sc, "\n  Student ID: ", 1, Integer.MAX_VALUE);
        Student s = studentDAO.getStudentById(studentId);
        if (s == null) { System.out.println("  Student not found."); return; }

        List<Result> results = resultDAO.getResultsByStudent(studentId);
        TablePrinter.printHeader("RESULTS - " + s.getFullName(), 75);
        System.out.printf("  %-20s %-10s %-8s %-8s %-8s%n",
                "Subject", "Exam Type", "Marks", "Max", "Grade");
        TablePrinter.printLine(65);
        for (Result r : results) {
            System.out.printf("  %-20s %-10s %-8.1f %-8d %-8s%n",
                    r.getSubjectName(), r.getExamType(),
                    r.getMarksObtained(), r.getMaxMarks(), r.getGrade());
        }
    }

    private void generateMarksheet() throws SQLException {
        int studentId = InputValidator.readInt(sc, "\n  Student ID: ", 1, Integer.MAX_VALUE);
        Student s = studentDAO.getStudentById(studentId);
        if (s == null) { System.out.println("  Student not found."); return; }

        List<Map<String, Object>> sheet = resultDAO.generateMarksheet(studentId);

        System.out.println("\n" + "=".repeat(80));
        System.out.println(TablePrinter.center("OFFICIAL MARKSHEET", 80));
        System.out.println(TablePrinter.center(s.getFullName() + " | " + s.getRollNumber(), 80));
        System.out.println(TablePrinter.center(s.getDepartment() + " - Semester " + s.getSemester(), 80));
        System.out.println("=".repeat(80));
        TablePrinter.printMapList(sheet);

        double totalPct = sheet.stream()
                .mapToDouble(r -> (double) r.get("percentage")).average().orElse(0);
        System.out.printf("%n  Overall Percentage : %.2f%%%n", totalPct);
        System.out.printf("  Overall Grade      : %s%n", computeGrade(totalPct));
        System.out.printf("  Result             : %s%n", totalPct >= 40 ? "PASS" : "FAIL");
        System.out.println("=".repeat(80));
    }

    private void viewToppers() throws SQLException {
        int subjectId = InputValidator.readInt(sc, "\n  Subject ID: ", 1, Integer.MAX_VALUE);
        System.out.print("  Exam Type (Internal/Midterm/Final): ");
        String examType = sc.nextLine().trim();
        List<Map<String, Object>> toppers = resultDAO.getClassToppers(subjectId, examType);
        TablePrinter.printHeader("TOP 5 - " + examType, 50);
        TablePrinter.printMapList(toppers);
    }

    private String computeGrade(double pct) {
        if (pct >= 90) return "O (Outstanding)";
        if (pct >= 80) return "A+ (Excellent)";
        if (pct >= 70) return "A (Very Good)";
        if (pct >= 60) return "B+ (Good)";
        if (pct >= 50) return "B (Average)";
        if (pct >= 40) return "C (Pass)";
        return "F (Fail)";
    }
}
