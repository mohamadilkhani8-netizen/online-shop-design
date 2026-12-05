package org.example.model.entity;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import org.example.model.enums.PaymentStatus;
import org.example.model.valueobject.Money;

/**
 * Domain Entity representing a payment attempt for an Order (US23-US25, US36).
 */
public class Payment {

    private final UUID id;
    private final UUID orderId;
    private final Money amount;
    private PaymentStatus status;
    private String gatewayReference;
    private String failureReason;
    private final LocalDateTime createdAt;

    public Payment(UUID id, UUID orderId, Money amount) {
        if (id == null) {
            throw new IllegalArgumentException("Payment ID cannot be null.");
        }
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null.");
        }
        if (amount == null) {
            throw new IllegalArgumentException("Payment amount cannot be null.");
        }
        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.status = PaymentStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public void confirmSuccess(String gatewayRef, Money paidAmount) {
        if (this.status == PaymentStatus.SUCCESS) {
            throw new IllegalStateException("Payment has already been confirmed (US25).");
        }
        if (gatewayRef == null || gatewayRef.isBlank()) {
            throw new IllegalArgumentException("Gateway reference cannot be empty.");
        }
        if (!this.amount.equals(paidAmount)) {
            throw new IllegalArgumentException(
                    "Paid amount (" + paidAmount + ") does not match order amount (" + amount + ").");
        }
        this.gatewayReference = gatewayRef.trim();
        this.status = PaymentStatus.SUCCESS;
    }

    public void markFailed(String reason) {
        if (this.status == PaymentStatus.SUCCESS) {
            throw new IllegalStateException("Cannot fail an already successful payment.");
        }
        this.failureReason = (reason != null && !reason.isBlank()) ? reason.trim() : "Declined";
        this.status = PaymentStatus.FAILED;
    }

    public boolean isSuccessful() {
        return this.status == PaymentStatus.SUCCESS;
    }

    /**
     * Returns a sanitized summary without exposing sensitive gateway credentials (US36).
     */
    public String getSanitizedSummary() {
        return String.format(
                "Payment [%s] | Order: %s | Amount: %s | Status: %s",
                id, orderId, amount, status);
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public Money getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getGatewayReference() {
        return gatewayReference;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Payment payment)) {
            return false;
        }
        return Objects.equals(id, payment.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
