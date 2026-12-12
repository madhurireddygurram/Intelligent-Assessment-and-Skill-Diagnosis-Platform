
package com.exam.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class PasswordUtil {

    private static final PasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    // Convert a normal password into a secure BCrypt hash.
    public static String hashPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        return passwordEncoder.encode(rawPassword);
    }

    // Check whether the entered password matches the stored hash.
    public static boolean verifyPassword(
            String rawPassword,
            String storedHash
    ) {
        if (rawPassword == null || storedHash == null) {
            return false;
        }

        return passwordEncoder.matches(rawPassword, storedHash);
    }
}
