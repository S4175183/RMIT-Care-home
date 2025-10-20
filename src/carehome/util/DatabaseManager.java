package carehome.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages the SQLite database connection using a singleton pattern.
 * Ensures only one connection is active throughout the application lifecycle.
 */
public class DatabaseManager {

    private static final String URL = "jdbc:sqlite:data/carehome.db";
    private static Connection connection = null;

    // Returns the active database connection, creating one if necessary
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            // Ensure parent directory exists (SQLite won't create directories)
            try {
                java.nio.file.Path dbPath = java.nio.file.Paths.get("data");
                java.nio.file.Files.createDirectories(dbPath);
            } catch (Exception ignore) {}
            connection = DriverManager.getConnection(URL);
            System.out.println("Database connection established successfully.");
        }
        return connection;
    }

    // Closes the active database connection
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.out.println("Error closing DB connection: " + e.getMessage());
        }
    }
}

