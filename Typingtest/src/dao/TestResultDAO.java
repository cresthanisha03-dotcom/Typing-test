package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.TestResult;
import util.DatabaseConnection;

public class TestResultDAO {
    public TestResult saveResult(TestResult result) throws Exception {
        String sql = "INSERT INTO test_results(user_id, wpm, accuracy, date) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, result.getUserId());
            statement.setDouble(2, result.getWpm());
            statement.setDouble(3, result.getAccuracy());
            statement.setTimestamp(4, java.sql.Timestamp.valueOf(result.getDate()));
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    result.setId(keys.getInt(1));
                    return result;
                }
            }
        } catch (Exception exception) {
            throw new Exception("Unable to save test result: " + exception.getMessage(), exception);
        }

        throw new Exception("Test result insertion failed.");
    }

    public List<TestResult> getResultsByUser(int userId) throws Exception {
        List<TestResult> results = new ArrayList<>();
        String sql = "SELECT id, user_id, wpm, accuracy, date FROM test_results WHERE user_id = ? ORDER BY date DESC";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    results.add(new TestResult(
                            resultSet.getInt("id"),
                            resultSet.getInt("user_id"),
                            resultSet.getDouble("wpm"),
                            resultSet.getDouble("accuracy"),
                            resultSet.getTimestamp("date").toLocalDateTime()));
                }
            }
        } catch (Exception exception) {
            throw new Exception("Unable to load test history: " + exception.getMessage(), exception);
        }

        return results;
    }

    public void deleteResult(int id) throws Exception {
        String sql = "DELETE FROM test_results WHERE id = ?";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (Exception exception) {
            throw new Exception("Unable to delete result: " + exception.getMessage(), exception);
        }
    }
}
