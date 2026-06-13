import ui.MainMenu;

/**
 * =========================================================
 * Student Management System
 * Tech Stack : Java 17+ | JDBC | MySQL 8.x
 * Author     : Ghanshyam Sharma
 * Purpose    : Fresher placement portfolio project
 *              demonstrating OOP, JDBC, SQL skills
 * =========================================================
 *
 * Compile & Run:
 *   javac -cp ".;lib/mysql-connector-j-8.x.jar" -sourcepath src -d out src/Main.java
 *   java  -cp "out;lib/mysql-connector-j-8.x.jar" Main
 *
 * (On Linux/Mac replace ';' with ':')
 */
public class Main {
    public static void main(String[] args) {
        new MainMenu().start();
    }
}
