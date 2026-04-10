package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseConnection {
    private static DatabaseConnection instance;

    private static final String URL = "jdbc:mysql://localhost:3306/typingtest"
            + "?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "deadpool@@2006";

    private DatabaseConnection() {
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() throws Exception {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USERNAME, PASSWORD);
        } catch (Exception exception) {
            throw new Exception("Database connection failed. Update MySQL credentials in DatabaseConnection.java. "
                    + exception.getMessage(), exception);
        }
    }

    public void initializeSchema() throws Exception {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        name VARCHAR(100) NOT NULL UNIQUE
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS test_results (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        user_id INT NOT NULL,
                        wpm DOUBLE NOT NULL,
                        accuracy DOUBLE NOT NULL,
                        date DATETIME NOT NULL,
                        CONSTRAINT fk_test_results_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS training_sessions (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        difficulty VARCHAR(20) NOT NULL,
                        result VARCHAR(255) NOT NULL
                    )
                    """);

            insertSampleUsersIfEmpty(connection);
        } catch (Exception exception) {
            throw new Exception("Schema initialization failed: " + exception.getMessage(), exception);
        }
    }

    private void insertSampleUsersIfEmpty(Connection connection) throws Exception {
        try (PreparedStatement countStatement = connection.prepareStatement("SELECT COUNT(*) FROM users");
                ResultSet resultSet = countStatement.executeQuery()) {
            if (resultSet.next() && resultSet.getInt(1) == 0) {
                try (PreparedStatement insertStatement = connection.prepareStatement(
                        "INSERT INTO users(name) VALUES (?), (?), (?)")) {
                    insertStatement.setString(1, "Alice");
                    insertStatement.setString(2, "Brian");
                    insertStatement.setString(3, "Catherine");
                    insertStatement.executeUpdate();
                }
            }
        } catch (Exception exception) {
            throw new Exception("Failed to seed sample users: " + exception.getMessage(), exception);
        }
    }
}
