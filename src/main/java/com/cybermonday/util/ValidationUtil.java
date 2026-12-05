package com.cybermonday.util;

import java.util.regex.Pattern;

/**
 * Input validation and normalization helpers across controllers and services.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private ValidationUtil() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static boolean isValidEmail(String email) {
        if (isBlank(email)) {
            return false;
        }
        String trimmed = email.trim();
        return trimmed.length() <= 150 && EMAIL_PATTERN.matcher(trimmed).matches();
    }

    public static boolean isValidName(String name) {
        if (isBlank(name)) {
            return false;
        }
        String trimmed = name.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 100;
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 8 && password.length() <= 128;
    }

    public static Integer parsePositiveInt(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer parseNonNegativeInt(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val >= 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String normalizeRole(String role) {
        if ("ADMIN".equalsIgnoreCase(trimToNull(role))) {
            return "ADMIN";
        }
        return "CUSTOMER";
    }
}
