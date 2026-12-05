package org.example.model.entity;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import org.example.model.valueobject.Rating;

/**
 * Domain Entity representing a customer product review and rating (US30-US32).
 */
public class Review {

    public static final int MAX_COMMENT_LENGTH = 500;

    private final UUID id;
    private final UUID userId;
    private final String authorDisplayName;
    private final UUID productId;
    private final Rating rating;
    private final String commentText;
    private boolean approved;
    private final LocalDateTime createdAt;

    public Review(
            UUID id,
            UUID userId,
            String authorDisplayName,
            UUID productId,
            Rating rating,
            String commentText) {
        if (id == null || userId == null || productId == null) {
            throw new IllegalArgumentException("Review, User, and Product IDs cannot be null.");
        }
        if (authorDisplayName == null || authorDisplayName.isBlank()) {
            throw new IllegalArgumentException("Author display name cannot be empty.");
        }
        if (rating == null) {
            throw new IllegalArgumentException("Rating cannot be null (US31).");
        }
        if (commentText == null || commentText.isBlank()) {
            throw new IllegalArgumentException("Review comment text cannot be empty (US30).");
        }
        if (commentText.trim().length() > MAX_COMMENT_LENGTH) {
            throw new IllegalArgumentException(
                    "Review comment exceeds maximum length of " + MAX_COMMENT_LENGTH + " characters.");
        }
        this.id = id;
        this.userId = userId;
        this.authorDisplayName = authorDisplayName.trim();
        this.productId = productId;
        this.rating = rating;
        this.commentText = commentText.trim();
        this.approved = true;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Returns a public view of the review without exposing private user data like email/phone (US32).
     */
    public String getPublicView() {
        return String.format(
            "[%s] %s: \"%s\" (%s)",
            rating,
            authorDisplayName,
            commentText,
            createdAt.toLocalDate()
        );
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getAuthorDisplayName() {
        return authorDisplayName;
    }

    public UUID getProductId() {
        return productId;
    }

    public Rating getRating() {
        return rating;
    }

    public String getCommentText() {
        return commentText;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Review review)) {
            return false;
        }
        return Objects.equals(id, review.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
