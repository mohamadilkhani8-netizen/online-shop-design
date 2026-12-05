package org.example.service;

import java.util.Map;
import java.util.UUID;
import org.example.model.entity.Order;
import org.example.model.entity.Payment;
import org.example.model.entity.Product;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.OrderItem;

/**
 * Application Service handling order payments, failed payments, and gateway verification (US23-US25).
 * Depends on the PaymentGateway abstraction (DIP).
 */
public class PaymentService {

    private final Map<UUID, Payment> paymentsById;
    private final Map<UUID, Product> productsById;
    private final OrderDetails orderDetails;
    private final PaymentGateway paymentGateway;

    public PaymentService(
            Map<UUID, Payment> paymentsById,
            Map<UUID, Product> productsById,
            OrderDetails orderDetails,
            PaymentGateway paymentGateway) {
        if (paymentsById == null
                || productsById == null
                || orderDetails == null
                || paymentGateway == null) {
            throw new IllegalArgumentException("PaymentService dependencies cannot be null.");
        }
        this.paymentsById = paymentsById;
        this.productsById = productsById;
        this.orderDetails = orderDetails;
        this.paymentGateway = paymentGateway;
    }

    /**
     * Processes payment for an order using the configured PaymentGateway (US23, US24, US25).
     */
    public Payment processOrderPayment(UUID userId, UUID orderId) {
        Order order = orderDetails.getOrderDetails(userId, orderId);
        if (!order.isPayable()) {
            throw new IllegalStateException(
                    "Order is not payable (current status: " + order.getStatus() + ") (US23).");
        }

        ensureStockBeforePayment(order);

        Money exactOrderAmount = order.getTotalAmount();
        Payment payment = new Payment(UUID.randomUUID(), order.getId(), exactOrderAmount);
        paymentsById.put(payment.getId(), payment);

        String gatewayRef = paymentGateway.charge(order.getId(), exactOrderAmount);
        boolean verified =
                gatewayRef != null
                        && paymentGateway.verifyTransaction(gatewayRef, exactOrderAmount);

        if (verified) {
            deductOrderStock(order);
            payment.confirmSuccess(gatewayRef, exactOrderAmount);
            order.markAsPaid();
        } else {
            payment.markFailed("Payment declined or not verified by gateway.");
            order.markPaymentFailed();
        }
        return payment;
    }

    private void ensureStockBeforePayment(Order order) {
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

    private void deductOrderStock(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = productsById.get(item.getProductId());
            product.reduceStock(item.getQuantity().value());
        }
    }
}
