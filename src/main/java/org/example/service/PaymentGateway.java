package org.example.service;

import java.util.UUID;
import org.example.model.valueobject.Money;

/**
 * Abstraction for an external payment gateway (satisfies DIP & OCP).
 */
public interface PaymentGateway {

    /**
     * Charges the specified amount for the given order.
     *
     * @param orderId The target order identifier.
     * @param amount  The exact amount to charge.
     * @return A unique gateway reference string if initiated/charged, or null if declined.
     */
    String charge(UUID orderId, Money amount);

    /**
     * Verifies whether the transaction reference is valid and matches the expected amount (US25).
     */
    boolean verifyTransaction(String gatewayRef, Money expectedAmount);
}
