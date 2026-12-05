package org.example.model.valueobject;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

/**
 * Immutable Value Object storing an encrypted/hashed password (US1, US5).
 */
public final class PasswordHash {

    private static final int MIN_RAW_LENGTH = 6;

    private final String hashedValue;

    private PasswordHash(String hashedValue) {
        if (hashedValue == null || hashedValue.isBlank()) {
            throw new IllegalArgumentException("Password hash cannot be empty.");
        }
        this.hashedValue = hashedValue;
    }

    public static PasswordHash fromRawPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        if (rawPassword.length() < MIN_RAW_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be at least " + MIN_RAW_LENGTH + " characters long.");
        }
        return new PasswordHash(sha256(rawPassword));
    }

    public boolean matches(String candidateRawPassword) {
        if (candidateRawPassword == null || candidateRawPassword.isBlank()) {
            return false;
        }
        return this.hashedValue.equals(sha256(candidateRawPassword));
    }

    public String getHashedValue() {
        return hashedValue;
    }

    private static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(encoded);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available.", e);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PasswordHash that)) {
            return false;
        }
        return Objects.equals(hashedValue, that.hashedValue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(hashedValue);
    }

    @Override
    public String toString() {
        return "[PROTECTED_PASSWORD_HASH]";
    }
}
