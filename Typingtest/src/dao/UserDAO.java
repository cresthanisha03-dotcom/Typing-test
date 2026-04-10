package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.User;
import util.DatabaseConnection;

public class UserDAO {
    public User createUser(String name) throws Exception {
        String sql = "INSERT INTO users(name) VALUES (?)";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return new User(keys.getInt(1), name);
                }
            }
        } catch (Exception exception) {
            throw new Exception("Unable to create user: " + exception.getMessage(), exception);
        }

        throw new Exception("User creation did not return a generated key.");
    }

    public List<User> getAllUsers() throws Exception {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, name FROM users ORDER BY name";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                users.add(new User(resultSet.getInt("id"), resultSet.getString("name")));
            }
        } catch (Exception exception) {
            throw new Exception("Unable to load users: " + exception.getMessage(), exception);
        }

        return users;
    }

    public User getUserById(int userId) throws Exception {
        String sql = "SELECT id, name FROM users WHERE id = ?";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new User(resultSet.getInt("id"), resultSet.getString("name"));
                }
            }
        } catch (Exception exception) {
            throw new Exception("Unable to find user with ID " + userId + ": " + exception.getMessage(), exception);
        }

        return null; // User not found
    }
}
