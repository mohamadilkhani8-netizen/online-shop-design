package org.example.service;

import java.util.UUID;
import org.example.model.entity.Order;
import org.example.model.entity.Payment;
import org.example.model.valueobject.Money;
import org.example.repository.OrderRepository;
import org.example.repository.PaymentRepository;
import org.example.repository.ProductRepository;

/**
 * Application Service handling order payments, failed payments, and gateway verification (US23-US25).
 * Depends on the PaymentGateway abstraction (DIP).
 */
public class PaymentService {

    private final PaymentRepository payments;
    private final OrderRepository orders;
    private final PaymentStock stock;
    private final OrderDetails orderDetails;
    private final PaymentGateway paymentGateway;

    public PaymentService(
            PaymentRepository payments,
            ProductRepository products,
            OrderRepository orders,
            OrderDetails orderDetails,
            PaymentGateway paymentGateway) {
        if (orders == null
                || payments == null
                || products == null
                || orderDetails == null
                || paymentGateway == null) {
            throw new IllegalArgumentException("PaymentService dependencies cannot be null.");
        }
        this.payments = payments;
        this.orders = orders;
        this.stock = new PaymentStock(products);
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

        var deductions = stock.plan(order);

        Money exactOrderAmount = order.getTotalAmount();
        Payment payment = new Payment(UUID.randomUUID(), order.getId(), exactOrderAmount);
        payments.save(payment);

        String gatewayRef = paymentGateway.charge(order.getId(), exactOrderAmount);
        boolean verified =
                gatewayRef != null
                        && paymentGateway.verifyTransaction(gatewayRef, exactOrderAmount);

        if (verified) {
            stock.deduct(deductions);
            payment.confirmSuccess(gatewayRef, exactOrderAmount);
            order.markAsPaid();
        } else {
            payment.markFailed("Payment declined or not verified by gateway.");
            order.markPaymentFailed();
        }
        payments.save(payment);
        orders.save(order);
        return payment;
    }
}
