package com.ticketbooking.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/** bcrypt password hashing, with support for upgrading old salt$sha256 records. */
public class PasswordUtil {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int COST = 12;
    private static final int MAX_BYTES = 72; // bcrypt input limit

    private PasswordUtil() {
    }

    /** True if the password is non-empty and within bcrypt's 72-byte limit. */
    public static boolean isValidLength(String password) {
        if (password == null || password.isEmpty()) return false;
        return password.getBytes(StandardCharsets.UTF_8).length <= MAX_BYTES;
    }

    /** Hash a new password. The salt is generated and stored inside the result. */
    public static String encode(String rawPassword) {
        if (!isValidLength(rawPassword)) {
            throw new IllegalArgumentException("Password must be 1 to 72 bytes");
        }
        return BCrypt.withDefaults().hashToString(COST, rawPassword.toCharArray());
    }

    /** Verify against a bcrypt hash or a legacy salt$sha256 string. */
    public static boolean verify(String rawPassword, String stored) {
        if (rawPassword == null || stored == null) return false;
        if (needsRehash(stored)) return verifyLegacy(rawPassword, stored);
        if (!isValidLength(rawPassword)) return false;
        return BCrypt.verifyer().verify(rawPassword.toCharArray(), stored).verified;
    }

    /** True for old SHA-256 records, which should be re-hashed after a successful login. */
    public static boolean needsRehash(String stored) {
        return !stored.startsWith("$2");
    }

    // Used only to check existing accounts. Never use this to create hashes.
    private static boolean verifyLegacy(String rawPassword, String stored) {
        String[] parts = stored.split("\\$", 2);
        if (parts.length != 2) return false;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            // Same charset behaviour as the old code, so existing hashes still match
            byte[] digest = md.digest((parts[0] + rawPassword).getBytes());
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) hex.append(String.format("%02x", b));
            return MessageDigest.isEqual(
                    hex.toString().getBytes(StandardCharsets.UTF_8),
                    parts[1].getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    /** Generate a random alphanumeric booking reference. */
    public static String generateBookingRef() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder("BK");
        for (int i = 0; i < 8; i++) sb.append(chars.charAt(RANDOM.nextInt(chars.length())));
        return sb.toString();
    }
}