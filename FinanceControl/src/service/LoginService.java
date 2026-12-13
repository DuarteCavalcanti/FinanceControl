package service;

import model.User;
import repository.UserRepository;

public class LoginService {

    private UserRepository userRepository;
    private User currentUser;

    public LoginService() {
        userRepository = new UserRepository();
    }

    public String login(String username, String password) {
        currentUser = null;

        String message = validateFields(username, password);

        if (message.length() > 0) {
            return message;
        }

        try {
            User user = userRepository.login(username, password);

            if (user == null) {
                return "Invalid username or password.";
            }

            currentUser = user;
            return "";
        } catch (IllegalStateException e) {
            return "Unable to log in. Check the database configuration.";
        }
    }

    public String register(String username, String password, String confirmPassword) {
        String message = validateFields(username, password);

        if (message.length() > 0) {
            return message;
        }

        if (confirmPassword == null || confirmPassword.length() == 0) {
            return "Confirm your password.";
        }

        if (!password.equals(confirmPassword)) {
            return "Passwords do not match.";
        }

        try {
            userRepository.register(username, password);
            return "";
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        } catch (IllegalStateException e) {
            return "Unable to register. Check the database configuration.";
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void logout() {
        currentUser = null;
    }

    private String validateFields(String username, String password) {
        if (username == null || username.trim().length() == 0) {
            return "Enter a username.";
        }

        if (password == null || password.length() == 0) {
            return "Enter a password.";
        }

        return "";
    }
}

