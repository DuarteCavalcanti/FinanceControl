package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.User;
import service.EmailValidation;
import service.PasswordService;

public class UserRepository {
    private static final String REGISTER = "INSERT INTO users (email, password_hash) VALUES (?, ?)";
    private static final String FIND_EMAIL = "SELECT id, email FROM users WHERE email = ?";
    private static final String EMAIL_EXISTS = "SELECT id FROM users WHERE email = ?";
    private static final String LOGIN = "SELECT id, email, password_hash FROM users WHERE email = ?";
    private static final String UPDATE_PASSWORD = "UPDATE users SET password_hash = ? WHERE id = ?";

    public User register(String email, String password) {
        requireEmail(email);
        requirePassword(password);
        email = EmailValidation.normalize(email);
        String hash = PasswordService.createHash(password);
        try (Connection connection = AuthenticationSchema.connect();
                PreparedStatement insert = connection.prepareStatement(REGISTER);
                PreparedStatement select = connection.prepareStatement(FIND_EMAIL)) {
            connection.setAutoCommit(false);
            try {
                insert.setString(1, email);
                insert.setString(2, hash);
                insert.executeUpdate();
                select.setString(1, email);
                User user;
                try (ResultSet result = select.executeQuery()) {
                    if (!result.next()) {
                        throw new SQLException("Unable to find the new account.");
                    }
                    user = readUser(result);
                }
                connection.commit();
                return user;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        } catch (SQLException exception) {
            throw databaseError(exception, "Unable to register the account.");
        }
    }

    public User login(String email, String password) {
        if (!EmailValidation.isValid(email) || password == null) {
            return null;
        }
        email = EmailValidation.normalize(email);
        try (Connection connection = AuthenticationSchema.connect();
                PreparedStatement statement = connection.prepareStatement(LOGIN)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next() && PasswordService.checkPassword(password, result.getString("password_hash"))) {
                    return readUser(result);
                }
            }
            return null;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to check the login.", exception);
        }
    }

    public boolean isEmailAvailable(String email) {
        requireEmail(email);
        email = EmailValidation.normalize(email);
        try (Connection connection = AuthenticationSchema.connect();
                PreparedStatement statement = connection.prepareStatement(EMAIL_EXISTS)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                return !result.next();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to check the email.", exception);
        }
    }

    public User findByEmail(String email) {
        requireEmail(email);
        try (Connection connection = AuthenticationSchema.connect();
                PreparedStatement statement = connection.prepareStatement(FIND_EMAIL)) {
            statement.setString(1, EmailValidation.normalize(email));
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return readUser(result);
                }
            }
            return null;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to find the account.", exception);
        }
    }

    public void updatePassword(int userId, String password) {
        requirePassword(password);
        String hash = PasswordService.createHash(password);
        try (Connection connection = AuthenticationSchema.connect();
                PreparedStatement statement = connection.prepareStatement(UPDATE_PASSWORD)) {
            statement.setString(1, hash);
            statement.setInt(2, userId);
            if (statement.executeUpdate() != 1) {
                throw new IllegalStateException("Unable to update the password.");
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to update the password.", exception);
        }
    }

    private static User readUser(ResultSet result) throws SQLException {
        return new User(result.getInt("id"), result.getString("email"));
    }

    private static void requireEmail(String email) {
        if (!EmailValidation.isValid(email)) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
    }

    private static void requirePassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 128) {
            throw new IllegalArgumentException("Password must have between 8 and 128 characters.");
        }
    }

    private static RuntimeException databaseError(SQLException exception, String message) {
        if (exception.getErrorCode() == 19) {
            return new IllegalArgumentException("This email is already registered.", exception);
        }
        return new IllegalStateException(message, exception);
    }
}
