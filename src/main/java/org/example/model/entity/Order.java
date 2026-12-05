package org.example.model.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.example.model.enums.OrderStatus;
import org.example.model.valueobject.Address;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.OrderItem;

/**
 * Domain Entity representing a customer Order (US20-US27, US35, US36).
 */
public class Order {

    private final UUID id;
    private final UUID userId;
    private final List<OrderItem> items;
    private final Address shippingAddress;
    private final Money totalAmount;
    private OrderStatus status;
    private final LocalDateTime createdAt;

    public Order(UUID id, UUID userId, List<OrderItem> items, Address shippingAddress) {
        if (id == null) {
            throw new IllegalArgumentException("Order ID cannot be null.");
        }
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item (US20).");
        }
        if (shippingAddress == null) {
            throw new IllegalArgumentException("Shipping address cannot be null (US21).");
        }
        this.id = id;
        this.userId = userId;
        this.items = List.copyOf(items);
        this.shippingAddress = shippingAddress;
        this.totalAmount = calculateFinalAmountInternal(this.items);
        this.status = OrderStatus.PENDING_PAYMENT;
        this.createdAt = LocalDateTime.now();
    }

    public Money calculateFinalAmount() {
        return totalAmount;
    }

    public void markAsPaid() {
        if (this.status == OrderStatus.PAID || this.status == OrderStatus.SHIPPED) {
            throw new IllegalStateException("Order is already paid (US23, US25).");
        }
        if (this.status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cannot pay for a cancelled order.");
        }
        this.status = OrderStatus.PAID;
    }

    public void markPaymentFailed() {
        if (this.status == OrderStatus.PAID || this.status == OrderStatus.SHIPPED) {
            throw new IllegalStateException("Cannot mark an already paid order as failed.");
        }
        this.status = OrderStatus.PAYMENT_FAILED;
    }

    public void markAsShipped() {
        if (this.status != OrderStatus.PAID) {
            throw new IllegalStateException("Only paid orders can be shipped.");
        }
        this.status = OrderStatus.SHIPPED;
    }

    public void cancel() {
        if (!isCancellable()) {
            throw new IllegalStateException(
                    "Order cannot be cancelled in status: " + this.status);
        }
        this.status = OrderStatus.CANCELLED;
    }

    public boolean isPayable() {
        return this.status == OrderStatus.PENDING_PAYMENT
                || this.status == OrderStatus.PAYMENT_FAILED;
    }

    public boolean isCancellable() {
        // Refunds and stock restoration are not implemented: paid orders cannot be cancelled.
        return this.status == OrderStatus.PENDING_PAYMENT
                || this.status == OrderStatus.PAYMENT_FAILED;
    }

    public boolean containsProduct(UUID productId) {
        return items.stream().anyMatch(item -> item.getProductId().equals(productId));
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

    public List<OrderItem> getItems() {
        return items;
    }

    public Address getShippingAddress() {
        return shippingAddress;
    }

    public Money getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    private static Money calculateFinalAmountInternal(List<OrderItem> orderItems) {
        Money sum = Money.zero();
        for (OrderItem item : orderItems) {
            sum = sum.add(item.calculateSubtotal());
        }
        return sum;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Order order)) {
            return false;
        }
        return Objects.equals(id, order.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format(
                "Order [%s] | User: %s | Items: %d | Total: %s | Status: %s | Created: %s",
                id, userId, items.size(), totalAmount, status, createdAt);
    }
}
