package org.example.model.entity;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain Entity representing an authenticated user session (US2, US3).
 */
public class Session {

    private final String token;
    private final UUID userId;
    private final LocalDateTime createdAt;
    private final LocalDateTime expiresAt;
    private boolean active;

    public Session(String token, UUID userId, long durationMinutes) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Session token cannot be empty.");
        }
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null.");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Session duration must be positive.");
        }
        this.token = token;
        this.userId = userId;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = this.createdAt.plusMinutes(durationMinutes);
        this.active = true;
    }

    public boolean isValid() {
        return active && LocalDateTime.now().isBefore(expiresAt);
    }

    public void terminate() {
        this.active = false;
    }

    public String getToken() {
        return token;
    }

    public UUID getUserId() {
        return userId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Session session)) {
            return false;
        }
        return Objects.equals(token, session.token);
    }

    @Override
    public int hashCode() {
        return Objects.hash(token);
    }
}
