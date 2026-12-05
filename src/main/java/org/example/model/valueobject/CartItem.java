package org.example.model.valueobject;

import java.util.Objects;
import java.util.UUID;

/**
 * Immutable Value Object representing a line item inside a shopping cart (US15-US18).
 */
public final class CartItem {

    private final UUID productId;
    private final String productName;
    private final Money unitPrice;
    private final Quantity quantity;

    public CartItem(UUID productId, String productName, Money unitPrice, Quantity quantity) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null.");
        }
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        if (unitPrice == null) {
            throw new IllegalArgumentException("Unit price cannot be null.");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("Quantity cannot be null.");
        }
        this.productId = productId;
        this.productName = productName.trim();
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public CartItem increaseQuantity(Quantity addedQuantity) {
        return new CartItem(
                this.productId,
                this.productName,
                this.unitPrice,
                this.quantity.add(addedQuantity));
    }

    public CartItem withQuantity(Quantity newQuantity) {
        return new CartItem(this.productId, this.productName, this.unitPrice, newQuantity);
    }

    public Money calculateSubtotal() {
        return unitPrice.multiply(quantity.value());
    }

    public UUID getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public Money getUnitPrice() {
        return unitPrice;
    }

    public Quantity getQuantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CartItem cartItem)) {
            return false;
        }
        return Objects.equals(productId, cartItem.productId)
                && Objects.equals(productName, cartItem.productName)
                && Objects.equals(unitPrice, cartItem.unitPrice)
                && Objects.equals(quantity, cartItem.quantity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, productName, unitPrice, quantity);
    }

    @Override
    public String toString() {
        return String.format(
                "%s (ID: %s) | Unit Price: %s | Qty: %s | Subtotal: %s",
                productName, productId, unitPrice, quantity, calculateSubtotal());
    }
}
