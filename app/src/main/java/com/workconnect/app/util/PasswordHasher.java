package com.workconnect.app.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Locale;

/**
 * Utility class for secure password hashing and verification.
 * Uses SHA-256 with a unique cryptographic salt per user/password.
 * Format stored: salt$hash
 */
public class PasswordHasher {

    private static final int SALT_LENGTH = 16;

    /**
     * Hashes a plain-text password using SHA-256 and a cryptographically secure random salt.
     *
     * @param plainPassword Raw password entered by the user
     * @return Formatted string "salt$hash" in hexadecimal format
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null) return null;
        try {
            SecureRandom random = new SecureRandom();
            byte[] saltBytes = new byte[SALT_LENGTH];
            random.nextBytes(saltBytes);
            String saltHex = bytesToHex(saltBytes);

            String hashHex = computeHash(plainPassword, saltHex);
            return saltHex + "$" + hashHex;
        } catch (Exception e) {
            // Fallback safety
            return plainPassword;
        }
    }

    /**
     * Verifies if an input plain password matches the stored salted hash (or legacy plain text).
     *
     * @param plainPassword Raw password entered during login
     * @param storedHash    Password field stored in the database
     * @return true if credentials match
     */
    public static boolean verifyPassword(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null) {
            return false;
        }

        // Check if stored password is in "salt$hash" format
        if (storedHash.contains("$")) {
            String[] parts = storedHash.split("\\$", 2);
            if (parts.length == 2) {
                String saltHex = parts[0];
                String expectedHash = parts[1];
                String computedHash = computeHash(plainPassword, saltHex);
                return expectedHash.equalsIgnoreCase(computedHash);
            }
        }

        // Backward compatibility fallback for unhashed/plain text passwords
        return plainPassword.equals(storedHash);
    }

    private static String computeHash(String password, String saltHex) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(saltHex.getBytes());
            byte[] hashedBytes = md.digest(password.getBytes());
            return bytesToHex(hashedBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format(Locale.US, "%02x", b));
        }
        return sb.toString();
    }
}
