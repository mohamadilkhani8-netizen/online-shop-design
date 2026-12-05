package org.example.model.valueobject;

import java.util.Objects;
import java.util.UUID;

/**
 * Immutable Snapshot Value Object representing a purchased item in an Order (US20, US27, US35).
 */
public final class OrderItem {

    private final UUID productId;
    private final String productNameSnapshot;
    private final Money unitPriceSnapshot;
    private final Quantity quantity;

    public OrderItem(
            UUID productId,
            String productNameSnapshot,
            Money unitPriceSnapshot,
            Quantity quantity) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null.");
        }
        if (productNameSnapshot == null || productNameSnapshot.isBlank()) {
            throw new IllegalArgumentException("Product name snapshot cannot be empty.");
        }
        if (unitPriceSnapshot == null) {
            throw new IllegalArgumentException("Unit price snapshot cannot be null.");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("Quantity cannot be null.");
        }
        this.productId = productId;
        this.productNameSnapshot = productNameSnapshot.trim();
        this.unitPriceSnapshot = unitPriceSnapshot;
        this.quantity = quantity;
    }

    public static OrderItem fromCartItem(CartItem cartItem) {
        return new OrderItem(
                cartItem.getProductId(),
                cartItem.getProductName(),
                cartItem.getUnitPrice(),
                cartItem.getQuantity());
    }

    public Money calculateSubtotal() {
        return unitPriceSnapshot.multiply(quantity.value());
    }

    public UUID getProductId() {
        return productId;
    }

    public String getProductNameSnapshot() {
        return productNameSnapshot;
    }

    public Money getUnitPriceSnapshot() {
        return unitPriceSnapshot;
    }

    public Quantity getQuantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrderItem orderItem)) {
            return false;
        }
        return Objects.equals(productId, orderItem.productId)
                && Objects.equals(productNameSnapshot, orderItem.productNameSnapshot)
                && Objects.equals(unitPriceSnapshot, orderItem.unitPriceSnapshot)
                && Objects.equals(quantity, orderItem.quantity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, productNameSnapshot, unitPriceSnapshot, quantity);
    }

    @Override
    public String toString() {
        return String.format(
                "%s | Unit Price: %s | Qty: %s | Subtotal: %s",
                productNameSnapshot, unitPriceSnapshot, quantity, calculateSubtotal());
    }
}
