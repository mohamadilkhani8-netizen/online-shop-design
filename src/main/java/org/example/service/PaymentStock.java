package org.example.service;

import java.util.Map;
import java.util.UUID;
import org.example.model.entity.Order;
import org.example.model.entity.Product;
import org.example.model.valueobject.OrderItem;

/** Handles stock checks and deductions for the single-threaded checkout process. */
final class PaymentStock {
    private final Map<UUID, Product> productsById;

    PaymentStock(Map<UUID, Product> productsById) {
        this.productsById = productsById;
    }

    void ensureAvailable(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = productsById.get(item.getProductId());
            if (product == null || !product.isPurchasable()) {
                throw new IllegalStateException(
                        "Product '" + item.getProductNameSnapshot() + "' is no longer purchasable.");
            }
            if (!product.hasEnoughStock(item.getQuantity().value())) {
                throw new IllegalStateException(
                        "Insufficient stock for '" + product.getName() + "'.");
            }
        }
    }

    void deduct(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = productsById.get(item.getProductId());
            product.reduceStock(item.getQuantity().value());
        }
    }
}
