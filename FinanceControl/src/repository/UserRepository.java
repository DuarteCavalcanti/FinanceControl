package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import model.User;
import service.PasswordService;

public class UserRepository {

    public User register(String username, String password) {
        if (username == null || username.trim().length() < 3
                || username.trim().length() > 50) {
            throw new IllegalArgumentException("Username must have between 3 and 50 characters.");
        }

        if (password == null || password.length() < 8 || password.length() > 128) {
            throw new IllegalArgumentException("Password must have between 8 and 128 characters.");
        }

        username = username.trim().toLowerCase(Locale.ROOT);
        String passwordHash = PasswordService.createHash(password);

        String insertSql = "INSERT INTO users (username, password_hash) VALUES (?, ?)";
        String selectSql = "SELECT id FROM users WHERE username = ?";

        try (Connection connection = Database.connect();
                PreparedStatement insert = connection.prepareStatement(insertSql);
                PreparedStatement select = connection.prepareStatement(selectSql)) {

            insert.setString(1, username);
            insert.setString(2, passwordHash);
            insert.executeUpdate();

            select.setString(1, username);

            try (ResultSet result = select.executeQuery()) {
                if (result.next()) {
                    return new User(result.getInt("id"), username);
                }
            }

            throw new IllegalStateException("Unable to find the new user.");
        } catch (SQLException e) {
            if (e.getErrorCode() == 19) {
                throw new IllegalArgumentException("Username already exists.", e);
            }
            throw new IllegalStateException("Unable to register the user.", e);
        }
    }

    public User login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }

        username = username.trim().toLowerCase(Locale.ROOT);

        String sql = "SELECT id, username, password_hash FROM users WHERE username = ?";

        try (Connection connection = Database.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    boolean correctPassword = PasswordService.checkPassword(
                        password, result.getString("password_hash")
                    );

                    if (correctPassword) {
                        return new User(
                            result.getInt("id"),
                            result.getString("username")
                        );
                    }
                }
            }

            return null;
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to check the login.", e);
        }
    }
}

