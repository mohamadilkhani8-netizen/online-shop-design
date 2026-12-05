package org.example.model.enums;

/**
 * Represents the lifecycle status of a customer order.
 */
public enum OrderStatus {
    PENDING_PAYMENT,
    PAID,
    PAYMENT_FAILED,
    SHIPPED,
    CANCELLED
}
