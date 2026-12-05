package org.example.model.valueobject;

/**
 * Immutable Value Object representing a positive item quantity (US15, US17).
 * RI: value >= 1.
 */
public record Quantity(int value) {

    public Quantity {
        if (value < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1, got: " + value);
        }
    }

    public Quantity add(Quantity other) {
        if (other == null) {
            throw new IllegalArgumentException("Quantity to add cannot be null.");
        }
        return new Quantity(this.value + other.value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
