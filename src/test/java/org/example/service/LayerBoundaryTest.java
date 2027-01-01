package org.example.service;

import java.lang.reflect.Constructor;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.example.cli.*;
import org.example.gateway.InMemoryPaymentGateway;
import org.example.model.entity.*;
import org.example.model.enums.OrderStatus;
import org.example.model.valueobject.*;
import org.example.repository.*;
import org.example.repository.memory.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LayerBoundaryTest {
    private final UserRepository users = new MemoryUserRepository();
    private final SessionRepository sessions = new MemorySessionRepository();
    private final RecoveryRepository codes = new MemoryRecoveryRepository();
    private final CategoryRepository categories = new MemoryCategoryRepository();
    private final ProductRepository products = new MemoryProductRepository();
    private final CartRepository carts = new MemoryCartRepository();
    private final OrderRepository orders = new MemoryOrderRepository();
    private final StockLogRepository logs = new MemoryStockLogRepository();
    private final ReviewRepository reviews = new MemoryReviewRepository();
    private final TransactionRepository transactions = new MemoryTransactionRepository();
    private final AuthService auth = new AuthService(users, sessions, codes);
    private final UserService profiles = new UserService(users, auth);
    private final CatalogService catalog = new CatalogService(products, categories, profiles);
    private final InventoryService inventory = new InventoryService(products, logs, profiles);
    private final CartService basket = new CartService(carts, products, profiles);
    private final OrderService checkout = new OrderService(orders, products, basket, profiles);
    private final User customer = auth.registerGuest("Buyer", "test@shop.ir", "", "secret123");
    private final UUID buyer = customer.getId();
    private final UUID admin = auth.registerAdmin("Manager", "mgr@shop.ir", "", "sample123").getId();
    private final UUID books = catalog.createCategory(admin, "Books", "Paperbacks").getId();
    private final Product item = catalog.createProduct(admin, "Workbook", "Exercises", "AUT",
            Money.of(850000), 3, books);
    private final UUID book = item.getId();

    private Order placeOrder() {
        profiles.addAddress(buyer, new Address("Home", "Buyer", new PhoneNumber("09121112233"),
                "Iran", "Tehran", "Street", "1234567890", true));
        basket.addToCart(buyer, book, 2);
        return checkout.initiateCheckout(buyer, 0);
    }

    @Test
    void missingReadsAreSuccessfulAndDoNotInventRecords() {
        UUID id = UUID.randomUUID();
        assertTrue(users.findById(id).isEmpty());
        assertTrue(users.findByIdentifier("nobody").isEmpty());
        assertTrue(categories.findById(id).isEmpty());
        assertTrue(products.findById(id).isEmpty());
        assertTrue(carts.findByOwner(id).isEmpty());
        assertTrue(orders.findById(id).isEmpty());
        assertTrue(sessions.find("unknown").isEmpty());
        assertTrue(codes.ownerOf("missing").isEmpty());
        assertTrue(transactions.amountFor("unverified").isEmpty());
        assertEquals(List.of(), orders.byOwner(id));
        assertEquals(List.of(), reviews.approvedFor(book));
        assertFalse(orders.containsProduct(buyer, book, Set.of(OrderStatus.PAID)));
    }

    @Test
    void failedReadMustNotCreateACart() {
        CartRepository offline = new CartRepository() {
            public java.util.Optional<Cart> findByOwner(UUID id) {
                throw new DataAccessException("read unavailable");
            }
            public void save(Cart cart) { fail("no write after failed lookup"); }
        };
        CartService service = new CartService(offline, products, profiles);
        assertThrows(DataAccessException.class, () -> service.viewCart(buyer));
        assertTrue(carts.findByOwner(buyer).isEmpty());
    }

    @Test
    void failedAttemptWriteStopsBeforeChargeAndStockDeduction() {
        Order order = placeOrder();
        PaymentRepository offline = payment -> { throw new DataAccessException("write failed"); };
        PaymentGateway gateway = new PaymentGateway() {
            public String charge(UUID id, Money amount) { return fail("unexpected charge"); }
            public boolean verifyTransaction(String ref, Money amount) { return fail("unexpected verify"); }
        };
        PaymentService service = new PaymentService(offline, products, orders, checkout, gateway);
        assertThrows(DataAccessException.class, () -> service.processOrderPayment(buyer, order.getId()));
        assertEquals(3, item.getStock());
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
    }

    @Test
    void successfulResetConsumesCodeAndLogoutRevokesSession() {
        String code = auth.requestPasswordRecovery("TEST@shop.ir");
        assertEquals(buyer, codes.ownerOf(code).orElseThrow());
        auth.resetPassword(code, "changed123");
        assertTrue(codes.ownerOf(code).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> auth.resetPassword(code, "again123"));
        Session session = auth.login("test@shop.ir", "changed123");
        assertTrue(sessions.find(session.getToken()).isPresent());
        auth.logout(session.getToken());
        assertFalse(session.isValid());
        assertTrue(sessions.find(session.getToken()).isEmpty());
    }

    @Test
    void profileChangeUpdatesLoginButRejectsOtherUsersCredentials() {
        profiles.updateProfile(buyer, "Buyer", "new@shop.ir", "09121110000");
        assertTrue(users.findByIdentifier("test@shop.ir").isEmpty());
        assertEquals(buyer, auth.login("09121110000", "secret123").getUserId());
        assertThrows(IllegalArgumentException.class,
                () -> profiles.updateProfile(buyer, "Buyer", "mgr@shop.ir", ""));
        assertEquals("new@shop.ir", profiles.viewProfile(buyer).getEmail().getValue());
    }

    @Test
    void orderReadsRespectOwnerAndAdminRoles() {
        Order placed = placeOrder();
        UUID other = auth.registerGuest("Other", "other@shop.ir", "", "hello123").getId();
        assertEquals(List.of(), checkout.getUserOrders(other));
        assertThrows(IllegalStateException.class, () -> checkout.getOrderDetails(other, placed.getId()));
        assertThrows(IllegalStateException.class, () -> checkout.getAllOrdersForAdmin(buyer, null));
        assertEquals(placed, checkout.getOrderDetails(admin, placed.getId()));
        assertEquals(List.of(placed), checkout.getAllOrdersForAdmin(admin, OrderStatus.PENDING_PAYMENT));
        assertTrue(checkout.getAllOrdersForAdmin(admin, OrderStatus.PAID).isEmpty());
    }

    @Test
    void stockChangesAreSharedByCheckoutAndInventory() {
        basket.addToCart(buyer, book, 2);
        inventory.changeStock(admin, book, -2);
        assertThrows(IllegalStateException.class, () -> checkout.previewCheckoutAmount(buyer));
        assertEquals(1, catalog.getProductDetails(book).getStock());
        assertEquals(1, logs.entries().size());
        assertThrows(IllegalStateException.class, () -> inventory.changeStock(buyer, book, 1));
        assertThrows(IllegalArgumentException.class, () -> inventory.changeStock(admin, book, -2));
        assertEquals(1, logs.entries().size());
        assertEquals(1, item.getStock());
    }

    @Test
    void badAddressLeavesBasketAndOrderHistoryUntouched() {
        basket.addToCart(buyer, book, 2);
        assertThrows(IllegalStateException.class, () -> checkout.initiateCheckout(buyer, 0));
        assertEquals(Money.of(1700000), basket.calculateCartTotal(buyer));
        assertTrue(orders.byOwner(buyer).isEmpty());
    }

    @Test
    void onlyVerifiedPurchasesCanPublishAndAffectTheRating() {
        ReviewService service = new ReviewService(reviews, products, catalog, checkout, profiles);
        Order order = placeOrder();
        InMemoryPaymentGateway gateway = new InMemoryPaymentGateway(transactions);
        PaymentService payments = new PaymentService(new MemoryPaymentRepository(), products,
                orders, checkout, gateway);
        gateway.setSimulateFailure(true);
        payments.processOrderPayment(buyer, order.getId());
        assertThrows(IllegalStateException.class, () -> service.submitReview(buyer, book, 5, "No"));
        gateway.setSimulateFailure(false);
        payments.processOrderPayment(buyer, order.getId());
        Review first = service.submitReview(buyer, book, 3, "First");
        first.setApproved(false);
        Review second = service.submitReview(buyer, book, 5, "Second");
        assertEquals(List.of(second), service.getApprovedReviewsForProduct(book));
        assertEquals(1, item.getReviewCount());
        assertEquals(5.0, item.getAverageRating());
        assertEquals(1, item.getStock());
        assertTrue(orders.containsProduct(buyer, book, Set.of(OrderStatus.PAID)));
    }

    @Test
    void gatewayRejectsUnknownOrWrongAmounts() {
        InMemoryPaymentGateway gateway = new InMemoryPaymentGateway(transactions);
        assertFalse(gateway.verifyTransaction("missing", Money.of(50)));
        String ref = gateway.charge(UUID.randomUUID(), Money.of(50));
        assertTrue(gateway.verifyTransaction(ref, Money.of(50)));
        assertFalse(gateway.verifyTransaction(ref, Money.of(51)));
    }

    @Test
    void previousResultsDoNotGrowWithNewRecords() {
        List<String> history = logs.entries();
        inventory.changeStock(admin, book, 4);
        assertTrue(history.isEmpty());
        assertTrue(inventory.getLowStockProducts(admin).isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> logs.entries().clear());
    }

    @Test
    void controllersAndServicesHaveNoConcreteStoreDependencies() {
        for (Class<?> type : List.of(AdminCli.class, MainMenuCli.class, ProfileCli.class,
                OrderCli.class, CatalogCli.class, CartCli.class, AuthCli.class,
                AuthService.class, CartService.class, CatalogService.class, OrderService.class,
                UserService.class, ReviewService.class, InventoryService.class, PaymentService.class,
                PaymentStock.class, SimulationService.class)) {
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                for (Class<?> parameter : constructor.getParameterTypes()) {
                    assertFalse(Map.class.isAssignableFrom(parameter), type.getName());
                    if (parameter.getPackageName().startsWith("org.example.repository")) {
                        assertTrue(parameter.isInterface(), type.getName());
                        assertFalse(type.getPackageName().endsWith(".cli"), type.getName());
                    }
                    assertFalse(parameter.getPackageName().equals("org.example.gateway"), type.getName());
                }
            }
            for (var field : type.getDeclaredFields()) {
                assertFalse(Map.class.isAssignableFrom(field.getType()), type.getName());
            }
        }
    }
}
