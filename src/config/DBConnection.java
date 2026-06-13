package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton DB connection manager.
 * Demonstrates: Singleton Pattern, JDBC basics, resource management.
 */
public class DBConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/student_mgmt"
                                         + "?useSSL=false&serverTimezone=Asia/Kolkata&allowPublicKeyRetrieval=true";
    private static final String USER     = "root";
    private static final String PASSWORD = "root"; // ← Change this

    private static DBConnection instance;
    private Connection connection;

    private DBConnection() throws SQLException {
        // Class.forName() not needed for Connector/J 8+ (uses ServiceLoader)
        this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
        System.out.println("[DB] Connected to student_mgmt database.");
    }

    public static synchronized DBConnection getInstance() throws SQLException {
        if (instance == null || instance.connection.isClosed()) {
            instance = new DBConnection();
        }
        return instance;
    }

    public Connection getConnection() { return connection; }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error closing connection: " + e.getMessage());
        }
    }
}