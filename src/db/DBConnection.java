package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection — Singleton-style Oracle JDBC connection helper.
 *
 * Thread-safe singleton with lazy initialisation and auto-reconnect.
 */
public class DBConnection {

    private static final String URL      = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@localhost:1521/XEPDB1");
    private static final String USERNAME = System.getenv().getOrDefault("DB_USER", "your_username");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "your_password");

    private static Connection connection = null;

    /** Returns a live connection, reconnecting automatically if the existing one is stale. */
    public static synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("oracle.jdbc.OracleDriver");
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                connection.setAutoCommit(true);
                System.out.println("[DB] Connected to Oracle XEPDB1 successfully.");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] Oracle JDBC driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("[DB] Connection failed: " + e.getMessage());
        }
        return connection;
    }

    /** Closes the connection gracefully (called from MainApp.stop()). */
    public static synchronized void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error closing connection: " + e.getMessage());
        }
    }
}
