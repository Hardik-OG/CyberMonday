package com.cybermonday.service;

import com.cybermonday.dao.UserDAO;
import com.cybermonday.model.User;
import com.cybermonday.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService authService;
    private Map<String, User> inMemoryUsers;
    private int nextId;

    @BeforeEach
    void setUp() {
        inMemoryUsers = new HashMap<>();
        nextId = 1;

        UserDAO stubUserDAO = new UserDAO() {
            @Override
            public User findByEmail(String email) {
                return email == null ? null : inMemoryUsers.get(email.toLowerCase());
            }

            @Override
            public User findById(int id) {
                return inMemoryUsers.values().stream().filter(u -> u.getId() == id).findFirst().orElse(null);
            }

            @Override
            public User createUser(User user) {
                user.setId(nextId++);
                inMemoryUsers.put(user.getEmail().toLowerCase(), user);
                return user;
            }

            @Override
            public boolean updateProfileName(int userId, String newName) {
                User u = findById(userId);
                if (u == null) return false;
                u.setName(newName);
                return true;
            }

            @Override
            public boolean updatePassword(int userId, String passwordHash) {
                User u = findById(userId);
                if (u == null) return false;
                u.setPassword(passwordHash);
                return true;
            }
        };

        authService = new AuthService(stubUserDAO);
    }

    @Test
    @DisplayName("User registration hashes password with PBKDF2 and sanitizes session object")
    void registerAndLoginFlow() throws Exception {
        User registered = authService.register("Hardik Singal", "Hardik@Example.com", "SecurePass123", "SecurePass123");

        assertNotNull(registered);
        assertEquals(1, registered.getId());
        assertEquals("hardik@example.com", registered.getEmail());
        assertEquals("CUSTOMER", registered.getRole());
        assertNull(registered.getPassword(), "Session user must never retain password hash");

        User stored = inMemoryUsers.get("hardik@example.com");
        assertTrue(PasswordUtil.isHashed(stored.getPassword()));

        User loggedIn = authService.login("hardik@example.com", "SecurePass123");
        assertEquals(registered.getId(), loggedIn.getId());
        assertNull(loggedIn.getPassword());
    }

    @Test
    @DisplayName("Registration rejects duplicate emails, mismatched passwords, and invalid inputs")
    void registrationValidation() throws Exception {
        authService.register("Test User", "dup@example.com", "ValidPass123", "ValidPass123");

        assertThrows(ValidationException.class,
                () -> authService.register("Test User", "dup@example.com", "ValidPass123", "ValidPass123"));
        assertThrows(ValidationException.class,
                () -> authService.register("Test User", "new@example.com", "ValidPass123", "Mismatch123"));
        assertThrows(ValidationException.class,
                () -> authService.register("A", "new@example.com", "ValidPass123", "ValidPass123"));
        assertThrows(ValidationException.class,
                () -> authService.register("Valid Name", "bad-email", "ValidPass123", "ValidPass123"));
        assertThrows(ValidationException.class,
                () -> authService.register("Valid Name", "new2@example.com", "short", "short"));
    }

    @Test
    @DisplayName("Login fails on wrong password or unknown email")
    void loginRejectsBadCredentials() throws Exception {
        authService.register("Buyer", "buyer@example.com", "ValidPass123", "ValidPass123");

        assertThrows(ValidationException.class, () -> authService.login("buyer@example.com", "WrongPass123"));
        assertThrows(ValidationException.class, () -> authService.login("nobody@example.com", "ValidPass123"));
    }
}
