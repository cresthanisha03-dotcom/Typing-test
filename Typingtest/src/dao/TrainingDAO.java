package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.TrainingSession;
import util.DatabaseConnection;

public class TrainingDAO {
    public TrainingSession saveSession(TrainingSession session) throws Exception {
        String sql = "INSERT INTO training_sessions(user_id, difficulty, result) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, session.getUserId());
            statement.setString(2, session.getDifficulty());
            statement.setString(3, session.getResult());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    session.setId(keys.getInt(1));
                    return session;
                }
            }
        } catch (Exception exception) {
            throw new Exception("Unable to save training session: " + exception.getMessage(), exception);
        }

        throw new Exception("Training session insertion failed.");
    }

    public List<TrainingSession> getAllSessions() throws Exception {
        List<TrainingSession> sessions = new ArrayList<>();
        String sql = "SELECT id, user_id, difficulty, result FROM training_sessions ORDER BY id DESC";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                sessions.add(new TrainingSession(
                        resultSet.getInt("id"),
                        resultSet.getInt("user_id"),
                        resultSet.getString("difficulty"),
                        resultSet.getString("result")));
            }
        } catch (Exception exception) {
            throw new Exception("Unable to load training sessions: " + exception.getMessage(), exception);
        }

        return sessions;
    }

    public List<TrainingSession> getSessionsByUser(int userId) throws Exception {
        List<TrainingSession> sessions = new ArrayList<>();
        String sql = "SELECT id, user_id, difficulty, result FROM training_sessions WHERE user_id = ? ORDER BY id DESC";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    sessions.add(new TrainingSession(
                            resultSet.getInt("id"),
                            resultSet.getInt("user_id"),
                            resultSet.getString("difficulty"),
                            resultSet.getString("result")));
                }
            }
        } catch (Exception exception) {
            throw new Exception("Unable to load training sessions for user: " + exception.getMessage(), exception);
        }

        return sessions;
    }

    public void deleteSession(int id) throws Exception {
        String sql = "DELETE FROM training_sessions WHERE id = ?";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            int deleted = statement.executeUpdate();
            if (deleted == 0) {
                throw new Exception("No training session found with id " + id);
            }
        } catch (Exception exception) {
            throw new Exception("Unable to delete training session: " + exception.getMessage(), exception);
        }
    }
}
