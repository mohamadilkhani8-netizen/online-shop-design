package org.example.model.valueobject;

/**
 * Immutable Value Object representing a product rating between 1 and 5 (US11, US31).
 * RI: 1 <= score <= 5.
 */
public record Rating(int score) {

    public static final int MIN_SCORE = 1;
    public static final int MAX_SCORE = 5;

    public Rating {
        if (score < MIN_SCORE || score > MAX_SCORE) {
            throw new IllegalArgumentException(
                    "Rating score must be between " + MIN_SCORE + " and " + MAX_SCORE + ".");
        }
    }

    @Override
    public String toString() {
        return score + "/5";
    }
}
