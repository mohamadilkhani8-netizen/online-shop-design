package org.example.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.example.gateway.InMemoryPaymentGateway;
import org.example.model.entity.Order;
import org.example.model.entity.Payment;
import org.example.model.entity.Product;
import org.example.model.enums.OrderStatus;
import org.example.model.enums.PaymentStatus;
import org.example.model.valueobject.Address;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.OrderItem;
import org.example.model.valueobject.PhoneNumber;
import org.example.model.valueobject.Quantity;
import org.example.repository.OrderRepository;
import org.example.repository.PaymentRepository;
import org.example.repository.ProductRepository;
import org.example.repository.memory.MemoryOrderRepository;
import org.example.repository.memory.MemoryProductRepository;
import org.example.repository.memory.MemoryTransactionRepository;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PaymentPortTest {
    private final UUID customer = UUID.randomUUID();
    private final Product book = new Product(UUID.randomUUID(), "Clean Code", "Book",
            "PrenticeHall", Money.of(850000), 3, UUID.randomUUID());
    private final Address home = new Address("Home", "Ali Ahmadi", new PhoneNumber("09121112233"),
            "Iran", "Tehran", "Valiasr St, No. 424", "1591611111", true);
    private final Order order = new Order(UUID.randomUUID(), customer, List.of(
            new OrderItem(book.getId(), book.getName(), book.getPrice(), new Quantity(2))), home);
    private final Map<UUID, Payment> attempts = new HashMap<>();

    private PaymentService service(PaymentGateway gateway) {
        OrderDetails reader = (userId, orderId) -> {
            assertEquals(customer, userId);
            assertEquals(order.getId(), orderId);
            return order;
        };
        ProductRepository products = new MemoryProductRepository();
        products.save(book);
        OrderRepository orders = new MemoryOrderRepository();
        orders.save(order);
        PaymentRepository payments = value -> attempts.put(value.getId(), value);
        return new PaymentService(payments, products, orders, reader, gateway);
    }

    @Test
    void twoAttemptsProduceTheDocumentedSnapshot() {
        InMemoryPaymentGateway gateway = new InMemoryPaymentGateway(new MemoryTransactionRepository());
        GatewaySimulation mode = gateway;
        PaymentService payments = service(gateway);
        mode.setSimulateFailure(true);
        Payment declined = payments.processOrderPayment(customer, order.getId());
        assertEquals(PaymentStatus.FAILED, declined.getStatus());
        assertEquals(3, book.getStock());

        mode.setSimulateFailure(false);
        Payment accepted = payments.processOrderPayment(customer, order.getId());
        assertEquals(PaymentStatus.SUCCESS, accepted.getStatus());
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(Money.of(1700000), accepted.getAmount());
        assertEquals(1, book.getStock());
        assertEquals(2, book.getSalesCount());
        assertEquals(2, attempts.size());
        assertThrows(IllegalStateException.class,
                () -> payments.processOrderPayment(customer, order.getId()));
        assertEquals(2, attempts.size());
    }

    @Test
    void unverifiedReferenceLeavesStockIntact() {
        PaymentGateway unverified = new PaymentGateway() {
            public String charge(UUID id, Money amount) {
                assertEquals(order.getId(), id);
                assertEquals(order.getTotalAmount(), amount);
                return "unconfirmed";
            }
            public boolean verifyTransaction(String ref, Money expectedAmount) {
                assertEquals("unconfirmed", ref);
                assertEquals(order.getTotalAmount(), expectedAmount);
                return false;
            }
        };
        Payment payment = service(unverified).processOrderPayment(customer, order.getId());
        assertEquals(PaymentStatus.FAILED, payment.getStatus());
        assertEquals(OrderStatus.PAYMENT_FAILED, order.getStatus());
        assertEquals(3, book.getStock());
        assertEquals(0, book.getSalesCount());
        assertEquals(1, attempts.size());
    }

    @Test
    void insufficientStockStopsPaymentBeforeCreatingAnAttempt() {
        book.adjustStock(-2);
        PaymentService payments = service(new InMemoryPaymentGateway(new MemoryTransactionRepository()));
        assertThrows(IllegalStateException.class,
                () -> payments.processOrderPayment(customer, order.getId()));
        assertTrue(attempts.isEmpty());
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
        assertEquals(1, book.getStock());
    }
}
