package com.cybermonday.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    @DisplayName("PBKDF2 hashing produces salted unique hashes and verifies matching passwords")
    void hashAndVerifySuccess() {
        String hash1 = PasswordUtil.hashPassword("CyberMonday#2026");
        String hash2 = PasswordUtil.hashPassword("CyberMonday#2026");

        assertNotNull(hash1);
        assertTrue(PasswordUtil.isHashed(hash1));
        assertNotEquals(hash1, hash2, "Each password hash must use a unique random salt");
        assertTrue(PasswordUtil.verifyPassword("CyberMonday#2026", hash1));
        assertTrue(PasswordUtil.verifyPassword("CyberMonday#2026", hash2));
    }

    @Test
    @DisplayName("Password verification rejects wrong, null, or malformed hashes")
    void verifyRejectsInvalidInputs() {
        String hash = PasswordUtil.hashPassword("SecretPass123");

        assertFalse(PasswordUtil.verifyPassword("WrongPass123", hash));
        assertFalse(PasswordUtil.verifyPassword("", hash));
        assertFalse(PasswordUtil.verifyPassword(null, hash));
        assertFalse(PasswordUtil.verifyPassword("SecretPass123", null));
        assertFalse(PasswordUtil.verifyPassword("SecretPass123", "plaintext-password"));
        assertFalse(PasswordUtil.verifyPassword("SecretPass123", "pbkdf2_sha256$bad$salt$hash"));
    }

    @Test
    @DisplayName("Hashing null or empty password throws IllegalArgumentException")
    void hashRejectsEmptyPassword() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword(""));
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword(null));
    }
}
