package org.example.service;

import java.util.List;
import org.example.model.entity.Order;
import org.example.model.entity.Product;
import org.example.repository.ProductRepository;

/** Handles stock checks and deductions for the single-threaded checkout process. */
final class PaymentStock {
    private final ProductRepository products;

    PaymentStock(ProductRepository products) {
        this.products = products;
    }

    record Deduction(Product product, int quantity) {}

    List<Deduction> plan(Order order) {
        return order.getItems().stream().map(item -> {
            Product product = products.findById(item.getProductId()).orElse(null);
            if (product == null || !product.isPurchasable()) {
                throw new IllegalStateException(
                        "Product '" + item.getProductNameSnapshot() + "' is no longer purchasable.");
            }
            if (!product.hasEnoughStock(item.getQuantity().value())) {
                throw new IllegalStateException(
                        "Insufficient stock for '" + product.getName() + "'.");
            }
            return new Deduction(product, item.getQuantity().value());
        }).toList();
    }

    void deduct(List<Deduction> deductions) {
        for (Deduction deduction : deductions) {
            Product product = deduction.product();
            product.reduceStock(deduction.quantity());
            products.save(product);
        }
    }
}
