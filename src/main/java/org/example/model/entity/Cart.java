package org.example.model.entity;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.example.model.valueobject.CartItem;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.Quantity;

/**
 * Mutable Entity / Abstract Data Type representing a customer's shopping cart (US15-US19).
 *
 * <p>AF(c) = A mapping from Product UUID to CartItem (with positive Quantity and unit price)
 * belonging to customer c.userId.
 *
 * <p>RI:
 * - id != null && userId != null
 * - items != null
 * - For every entry (k, v) in items: k != null, v != null, and k.equals(v.getProductId()).
 */
public class Cart {

    private final UUID id;
    private final UUID userId;
    private final Map<UUID, CartItem> items;
    private LocalDateTime updatedAt;

    public Cart(UUID id, UUID userId) {
        if (id == null) {
            throw new IllegalArgumentException("Cart ID cannot be null.");
        }
        if (userId == null) {
            throw new IllegalArgumentException("Cart owner user ID cannot be null.");
        }
        this.id = id;
        this.userId = userId;
        this.items = new LinkedHashMap<>();
        this.updatedAt = LocalDateTime.now();
        checkRep();
    }

    /**
     * REQUIRES: product != null, quantity != null.
     * MODIFIES: this cart.
     * EFFECTS: Adds the product to the cart or increases its quantity if already present,
     *          verifying that the total quantity does not exceed product stock (US15).
     */
    public void addItem(Product product, Quantity quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("Quantity cannot be null.");
        }
        if (!product.isPurchasable()) {
            throw new IllegalArgumentException(
                    "Product '" + product.getName() + "' is inactive or out of stock.");
        }

        CartItem existing = items.get(product.getId());
        Quantity targetQuantity =
                (existing == null) ? quantity : existing.getQuantity().add(quantity);

        if (!product.hasEnoughStock(targetQuantity.value())) {
            throw new IllegalArgumentException(
                    "Requested quantity ("
                            + targetQuantity.value()
                            + ") exceeds available stock ("
                            + product.getStock()
                            + ").");
        }

        if (existing == null) {
            items.put(
                    product.getId(),
                    new CartItem(
                            product.getId(), product.getName(), product.getPrice(), quantity));
        } else {
            items.put(product.getId(), existing.increaseQuantity(quantity));
        }
        this.updatedAt = LocalDateTime.now();
        checkRep();
    }

    /**
     * REQUIRES: productId != null, newQuantity != null, availableStock >= 0.
     * MODIFIES: this cart.
     * EFFECTS: Updates the quantity of an existing product in the cart (US17).
     */
    public void updateItemQuantity(UUID productId, Quantity newQuantity, int availableStock) {
        if (productId == null || newQuantity == null) {
            throw new IllegalArgumentException("Product ID and new quantity cannot be null.");
        }
        CartItem existing = items.get(productId);
        if (existing == null) {
            throw new IllegalArgumentException("Product is not present in the cart.");
        }
        if (newQuantity.value() > availableStock) {
            throw new IllegalArgumentException(
                    "Requested quantity ("
                            + newQuantity.value()
                            + ") exceeds available stock ("
                            + availableStock
                            + ").");
        }
        items.put(productId, existing.withQuantity(newQuantity));
        this.updatedAt = LocalDateTime.now();
        checkRep();
    }

    /**
     * REQUIRES: productId != null.
     * MODIFIES: this cart.
     * EFFECTS: Removes the specified product from the cart (US18).
     */
    public void removeItem(UUID productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null.");
        }
        if (!items.containsKey(productId)) {
            throw new IllegalArgumentException("Product does not exist in the shopping cart (US18).");
        }
        items.remove(productId);
        this.updatedAt = LocalDateTime.now();
        checkRep();
    }

    /**
     * MODIFIES: this cart.
     * EFFECTS: Empties the cart so item count is 0 and total is 0 (US19).
     */
    public void clear() {
        items.clear();
        this.updatedAt = LocalDateTime.now();
        checkRep();
    }

    /**
     * EFFECTS: Computes and returns the total amount of all items in the cart (US16).
     *          Does not modify the cart (Observer).
     */
    public Money calculateTotal() {
        Money total = Money.zero();
        for (CartItem item : items.values()) {
            total = total.add(item.calculateSubtotal());
        }
        checkRep();
        return total;
    }

    /**
     * EFFECTS: Returns an unmodifiable defensive copy of the cart items (prevents Rep Exposure).
     */
    public List<CartItem> getItems() {
        checkRep();
        return List.copyOf(items.values());
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public boolean isOwnedBy(UUID candidateUserId) {
        return this.userId.equals(candidateUserId);
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    private void checkRep() {
        assert id != null : "Cart id must not be null";
        assert userId != null : "Cart userId must not be null";
        assert items != null : "Cart items map must not be null";
        for (Map.Entry<UUID, CartItem> entry : items.entrySet()) {
            assert entry.getKey() != null : "Map key must not be null";
            assert entry.getValue() != null : "CartItem must not be null";
            assert entry.getKey().equals(entry.getValue().getProductId())
                    : "Map key must match CartItem productId";
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cart cart)) {
            return false;
        }
        return Objects.equals(id, cart.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
