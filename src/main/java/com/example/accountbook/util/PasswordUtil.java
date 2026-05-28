package com.example.accountbook.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public final class PasswordUtil {

    private static final String SALT = "account-book";
    private static final BCryptPasswordEncoder BCRYPT = new BCryptPasswordEncoder();

    private PasswordUtil() {
    }

    public static String encrypt(String rawPassword) {
        return BCRYPT.encode(rawPassword);
    }

    public static boolean matches(String rawPassword, String encryptedPassword) {
        if (encryptedPassword == null) {
            return false;
        }
        if (isBcrypt(encryptedPassword)) {
            return BCRYPT.matches(rawPassword, encryptedPassword);
        }
        return legacySha256(rawPassword).equals(encryptedPassword);
    }

    public static boolean isLegacyHash(String encryptedPassword) {
        return encryptedPassword != null && !isBcrypt(encryptedPassword);
    }

    private static boolean isBcrypt(String encryptedPassword) {
        return encryptedPassword.startsWith("$2a$")
                || encryptedPassword.startsWith("$2b$")
                || encryptedPassword.startsWith("$2y$");
    }

    private static String legacySha256(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((rawPassword + SALT).getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte b : bytes) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
