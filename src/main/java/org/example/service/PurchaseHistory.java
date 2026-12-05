package org.example.service;

import java.util.UUID;

/** Eligibility for a verified-purchase review (paid or shipped). */
@FunctionalInterface
public interface PurchaseHistory {
    boolean hasUserPurchasedProduct(UUID userId, UUID productId);
}
