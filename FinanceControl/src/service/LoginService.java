package service;

import java.security.SecureRandom;
import model.User;
import repository.UserRepository;

public class LoginService {
    private static final long CODE_LIFETIME = 5 * 60 * 1000L;
    private static final int MAX_ATTEMPTS = 5;
    private final UserRepository userRepository;
    private User currentUser;
    private int resetUserId;
    private String resetCode;
    private long resetExpiresAt;
    private int resetAttempts;
    private boolean resetVerified;

    public LoginService() {
        this(new UserRepository());
    }

    public LoginService(UserRepository userRepository) {
        if (userRepository == null) {
            throw new IllegalArgumentException("User repository is required.");
        }
        this.userRepository = userRepository;
    }

    public String login(String email, String password) {
        currentUser = null;
        if (!EmailValidation.isValid(email)) {
            return "Enter a valid email address.";
        }
        if (password == null || password.length() == 0) {
            return "Enter a password.";
        }
        try {
            User user = userRepository.login(email, password);
            if (user == null) {
                return "Invalid email or password.";
            }
            currentUser = user;
            return "";
        } catch (IllegalStateException exception) {
            return "Unable to log in. Check the database configuration.";
        }
    }

    public String validateRegistrationEmail(String email) {
        if (!EmailValidation.isValid(email)) {
            return "Enter a valid email address.";
        }
        try {
            if (!userRepository.isEmailAvailable(email)) {
                return "This email is already registered.";
            }
            return "";
        } catch (IllegalStateException exception) {
            return "Unable to check the email. Check the database configuration.";
        }
    }

    public String register(String email, String password, String confirmPassword) {
        if (!EmailValidation.isValid(email)) {
            return "Enter a valid email address.";
        }
        String message = validatePasswords(password, confirmPassword);
        if (message.length() > 0) {
            return message;
        }
        try {
            userRepository.register(email, password);
            return "";
        } catch (IllegalArgumentException exception) {
            return exception.getMessage();
        } catch (IllegalStateException exception) {
            return "Unable to register. Check the database configuration.";
        }
    }

    public String requestPasswordReset(String email) {
        cancelPasswordReset();
        if (!EmailValidation.isValid(email)) {
            return "Enter a valid email address.";
        }
        try {
            User user = userRepository.findByEmail(email);
            if (user == null) {
                return "This email is not registered.";
            }
            resetUserId = user.getId();
            // Somar 100000 garante um código de seis dígitos.
            SecureRandom random = new SecureRandom();
            int number = random.nextInt(900000) + 100000;
            resetCode = String.valueOf(number);
            resetExpiresAt = currentTimeMillis() + CODE_LIFETIME;
            return "";
        } catch (IllegalStateException exception) {
            return "Unable to request a code. Check the database configuration.";
        }
    }

    // Na demonstração em sala, o código aparece na tela em vez de ser enviado por e-mail.
    public String getDemoResetCode() {
        if (!hasActiveReset() || resetVerified) {
            return null;
        }
        return resetCode;
    }

    public boolean hasActiveReset() {
        if (resetUserId == 0 || currentTimeMillis() >= resetExpiresAt) {
            cancelPasswordReset();
            return false;
        }
        return true;
    }

    public String verifyResetCode(String code) {
        if (!hasActiveReset() || resetVerified) {
            return "Request a new code. The previous code is no longer available.";
        }
        if (code == null || !resetCode.equals(code.trim())) {
            resetAttempts++;
            if (resetAttempts >= MAX_ATTEMPTS) {
                cancelPasswordReset();
                return "Too many attempts. Request a new code.";
            }
            return "Invalid code. Try again.";
        }
        resetVerified = true;
        resetCode = null;
        return "";
    }

    public String resetPassword(String password, String confirmPassword) {
        if (!hasActiveReset() || !resetVerified) {
            return "Request and verify a new code before changing the password.";
        }
        String message = validatePasswords(password, confirmPassword);
        if (message.length() > 0) {
            return message;
        }
        try {
            userRepository.updatePassword(resetUserId, password);
            cancelPasswordReset();
            currentUser = null;
            return "";
        } catch (IllegalStateException exception) {
            return "Unable to change the password. Check the database configuration.";
        }
    }

    public void cancelPasswordReset() {
        resetUserId = 0;
        resetCode = null;
        resetExpiresAt = 0;
        resetAttempts = 0;
        resetVerified = false;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void logout() {
        currentUser = null;
        cancelPasswordReset();
    }

    protected long currentTimeMillis() {
        return System.currentTimeMillis();
    }

    private String validatePasswords(String password, String confirmation) {
        if (password == null || password.length() < 8 || password.length() > 128) {
            return "Password must have between 8 and 128 characters.";
        }
        if (confirmation == null || confirmation.length() == 0) {
            return "Confirm your password.";
        }
        if (!password.equals(confirmation)) {
            return "Passwords do not match.";
        }
        return "";
    }
}
