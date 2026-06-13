package ui;

import dao.StudentDAO;
import util.InputValidator;

import java.sql.SQLException;
import java.util.Scanner;

/**
 * Entry-point console UI.
 * Demonstrates: composition over inheritance, modular UI design.
 */
public class MainMenu {

    private final Scanner sc = new Scanner(System.in);
    private StudentMenu    studentMenu;
    private AttendanceMenu attendanceMenu;
    private ResultMenu     resultMenu;

    public void start() {
        try {
            // Lazy-init menus (each gets its own DAO via shared DB connection)
            studentMenu    = new StudentMenu(sc);
            attendanceMenu = new AttendanceMenu(sc);
            resultMenu     = new ResultMenu(sc);
        } catch (SQLException e) {
            System.err.println("Fatal: Cannot connect to database. " + e.getMessage());
            System.err.println("Ensure MySQL is running and credentials in DBConnection.java are correct.");
            return;
        }

        printBanner();

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = InputValidator.readInt(sc, "  Choice: ", 0, 4);
            try {
                switch (choice) {
                    case 1 -> studentMenu.show();
                    case 2 -> attendanceMenu.show();
                    case 3 -> resultMenu.show();
                    case 4 -> showStats();
                    case 0 -> running = false;
                }
            } catch (Exception e) {
                System.err.println("[ERROR] Unexpected error: " + e.getMessage());
            }
        }
        System.out.println("\n  Goodbye!");
        sc.close();
    }

    private void printBanner() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║    STUDENT MANAGEMENT SYSTEM v1.0        ║");
        System.out.println("║    Tech Stack: Java | JDBC | MySQL        ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    private void printMainMenu() {
        System.out.println("\n┌─────────────────────────────┐");
        System.out.println("│         MAIN MENU           │");
        System.out.println("├─────────────────────────────┤");
        System.out.println("│  1. Student Management      │");
        System.out.println("│  2. Attendance Management   │");
        System.out.println("│  3. Result / Marks          │");
        System.out.println("│  4. Dashboard / Stats       │");
        System.out.println("│  0. Exit                    │");
        System.out.println("└─────────────────────────────┘");
    }

    private void showStats() throws SQLException {
        StudentDAO dao = new StudentDAO();
        System.out.println("\n╔══════════════════════════╗");
        System.out.println("║       DASHBOARD          ║");
        System.out.println("╠══════════════════════════╣");
        System.out.printf ("║  Total Students: %-7d ║%n", dao.getTotalStudents());
        System.out.println("╚══════════════════════════╝");
    }
}
