package org.example.cli;

import java.util.List;
import java.util.Scanner;
import java.util.UUID;
import org.example.model.entity.Order;
import org.example.model.entity.Payment;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.OrderItem;
import org.example.service.InMemoryPaymentGateway;
import org.example.service.OrderService;
import org.example.service.PaymentService;

/**
 * CLI handler for checkout, payment, and customer order history (US20-US27).
 */
public class OrderCli {

    private final OrderService orderService;
    private final PaymentService paymentService;
    private final InMemoryPaymentGateway paymentGateway;
    private final ProfileCli profileCli;
    private final Scanner scanner;

    public OrderCli(
            OrderService orderService,
            PaymentService paymentService,
            InMemoryPaymentGateway paymentGateway,
            ProfileCli profileCli,
            Scanner scanner) {
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.paymentGateway = paymentGateway;
        this.profileCli = profileCli;
        this.scanner = scanner;
    }

    public void showOrderMenu(UUID userId) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Checkout, Payment & Orders Menu (US20-US27) ---");
            System.out.println("1. Checkout Cart & Place Order (US20, US21, US22)");
            System.out.println("2. Pay for an Order (US23, US24, US25)");
            System.out.println("3. View My Orders History (US26)");
            System.out.println("4. View Specific Order Details (US27)");
            System.out.println(
                    "5. Toggle Gateway Failure Simulation (currently: "
                            + (paymentGateway.isSimulateFailure() ? "FAIL MODE" : "SUCCESS MODE")
                            + ")");
            System.out.println("0. Back");
            System.out.print("Select option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> handleCheckout(userId);
                    case "2" -> handlePayOrder(userId);
                    case "3" -> handleListUserOrders(userId);
                    case "4" -> handleViewOrderDetails(userId);
                    case "5" -> {
                        paymentGateway.setSimulateFailure(!paymentGateway.isSimulateFailure());
                        System.out.println(
                                "Gateway simulation mode updated. Simulate failure = "
                                        + paymentGateway.isSimulateFailure());
                    }
                    case "0" -> back = true;
                    default -> System.out.println("Invalid option.");
                }
            } catch (RuntimeException e) {
                System.out.println("[Order/Payment Error] " + e.getMessage());
            }
        }
    }

    private void handleCheckout(UUID userId) {
        Money finalAmount = orderService.previewCheckoutAmount(userId);
        System.out.println("Final Payable Amount (calculated by system - US22): " + finalAmount);
        profileCli.handleListAddresses(userId);
        System.out.print("Select shipping address index (US21): ");
        int addrIndex = Integer.parseInt(scanner.nextLine().trim());

        Order order = orderService.initiateCheckout(userId, addrIndex);
        System.out.println("Order created successfully! " + order);
        System.out.print("Proceed to payment now? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            executePayment(userId, order.getId());
        }
    }

    private void handlePayOrder(UUID userId) {
        System.out.print("Enter Order UUID to pay: ");
        UUID orderId = UUID.fromString(scanner.nextLine().trim());
        executePayment(userId, orderId);
    }

    private void executePayment(UUID userId, UUID orderId) {
        Payment payment = paymentService.processOrderPayment(userId, orderId);
        Order updatedOrder = orderService.getOrderDetails(userId, orderId);
        if (payment.isSuccessful()) {
            System.out.println("Payment SUCCESSFUL (US23, US25)! " + payment.getSanitizedSummary());
            System.out.println("Updated Order Status: " + updatedOrder.getStatus());
        } else {
            System.out.println(
                    "Payment FAILED (US24)! Reason: "
                            + payment.getFailureReason()
                            + " | Order Status: "
                            + updatedOrder.getStatus());
            System.out.println("You can retry payment for this order later.");
        }
    }

    private void handleListUserOrders(UUID userId) {
        List<Order> orders = orderService.getUserOrders(userId);
        if (orders.isEmpty()) {
            System.out.println("You have no orders yet.");
            return;
        }
        for (Order order : orders) {
            System.out.println(order);
        }
    }

    private void handleViewOrderDetails(UUID userId) {
        System.out.print("Enter Order UUID: ");
        UUID orderId = UUID.fromString(scanner.nextLine().trim());
        Order order = orderService.getOrderDetails(userId, orderId);
        printOrderDetails(order);
    }

    public static void printOrderDetails(Order order) {
        System.out.println("\n=== Order Details (US27) ===");
        System.out.println("Order ID:         " + order.getId());
        System.out.println("Status:           " + order.getStatus());
        System.out.println("Total Amount:     " + order.getTotalAmount());
        System.out.println("Shipping Address: " + order.getShippingAddress().formatFullAddress());
        System.out.println("Items:");
        for (OrderItem item : order.getItems()) {
            System.out.println("  * " + item);
        }
    }
}
