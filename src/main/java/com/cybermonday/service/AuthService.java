package com.cybermonday.service;

import com.cybermonday.dao.UserDAO;
import com.cybermonday.model.User;
import com.cybermonday.util.PasswordUtil;
import com.cybermonday.util.ValidationUtil;

import java.sql.SQLException;

/**
 * Handles user registration, authentication, and profile updates with PBKDF2 password hashing.
 */
public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this(new UserDAO());
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User register(String name, String email, String password, String confirmPassword)
            throws ValidationException, SQLException {

        String cleanName = ValidationUtil.trimToNull(name);
        String cleanEmail = ValidationUtil.trimToNull(email);

        if (!ValidationUtil.isValidName(cleanName)) {
            throw new ValidationException("Name must be between 2 and 100 characters.");
        }
        if (!ValidationUtil.isValidEmail(cleanEmail)) {
            throw new ValidationException("Please enter a valid email address.");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            throw new ValidationException("Password must be at least 8 characters long.");
        }
        if (!password.equals(confirmPassword)) {
            throw new ValidationException("Password and confirmation do not match.");
        }

        User existing = userDAO.findByEmail(cleanEmail);
        if (existing != null) {
            throw new ValidationException("An account with this email already exists.");
        }

        String hashed = PasswordUtil.hashPassword(password);
        User newUser = new User(cleanName, cleanEmail.toLowerCase(), hashed, "CUSTOMER");
        return sanitizeForSession(userDAO.createUser(newUser));
    }

    public User login(String email, String password) throws ValidationException, SQLException {
        String cleanEmail = ValidationUtil.trimToNull(email);
        if (!ValidationUtil.isValidEmail(cleanEmail) || ValidationUtil.isBlank(password)) {
            throw new ValidationException("Please enter a valid email and password.");
        }

        User user = userDAO.findByEmail(cleanEmail);
        if (user == null || !PasswordUtil.verifyPassword(password, user.getPassword())) {
            throw new ValidationException("Invalid email or password.");
        }

        return sanitizeForSession(user);
    }

    public User updateProfile(int userId, String newName) throws ValidationException, SQLException {
        String cleanName = ValidationUtil.trimToNull(newName);
        if (!ValidationUtil.isValidName(cleanName)) {
            throw new ValidationException("Display name must be between 2 and 100 characters.");
        }
        boolean updated = userDAO.updateProfileName(userId, cleanName);
        if (!updated) {
            throw new ValidationException("Unable to update profile.");
        }
        User refreshed = userDAO.findById(userId);
        return refreshed != null ? sanitizeForSession(refreshed) : null;
    }

    public void changePassword(int userId, String currentPassword, String newPassword, String confirmPassword)
            throws ValidationException, SQLException {
        if (ValidationUtil.isBlank(currentPassword)) {
            throw new ValidationException("Current password is required.");
        }
        if (!ValidationUtil.isValidPassword(newPassword)) {
            throw new ValidationException("New password must be at least 8 characters long.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new ValidationException("New password and confirmation do not match.");
        }

        User user = userDAO.findById(userId);
        if (user == null || !PasswordUtil.verifyPassword(currentPassword, user.getPassword())) {
            throw new ValidationException("Current password is incorrect.");
        }

        userDAO.updatePassword(userId, PasswordUtil.hashPassword(newPassword));
    }

    private User sanitizeForSession(User user) {
        if (user == null) {
            return null;
        }
        User safe = new User();
        safe.setId(user.getId());
        safe.setName(user.getName());
        safe.setEmail(user.getEmail());
        safe.setRole(ValidationUtil.normalizeRole(user.getRole()));
        safe.setCreatedAt(user.getCreatedAt());
        safe.setPassword(null);
        return safe;
    }
}
