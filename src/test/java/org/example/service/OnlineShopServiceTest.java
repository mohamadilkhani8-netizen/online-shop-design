package org.example.service;

import java.util.List;
import org.example.gateway.InMemoryPaymentGateway;
import org.example.model.entity.Category;
import org.example.model.entity.Order;
import org.example.model.entity.Payment;
import org.example.model.entity.Product;
import org.example.model.entity.Review;
import org.example.model.entity.Session;
import org.example.model.entity.User;
import org.example.model.enums.OrderStatus;
import org.example.model.enums.ProductSortOption;
import org.example.model.valueobject.Address;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.PhoneNumber;
import org.example.model.valueobject.ProductFilterCriteria;
import org.example.repository.CartRepository;
import org.example.repository.CategoryRepository;
import org.example.repository.OrderRepository;
import org.example.repository.PaymentRepository;
import org.example.repository.ProductRepository;
import org.example.repository.RecoveryRepository;
import org.example.repository.ReviewRepository;
import org.example.repository.SessionRepository;
import org.example.repository.StockLogRepository;
import org.example.repository.TransactionRepository;
import org.example.repository.UserRepository;
import org.example.repository.memory.MemoryCartRepository;
import org.example.repository.memory.MemoryCategoryRepository;
import org.example.repository.memory.MemoryOrderRepository;
import org.example.repository.memory.MemoryPaymentRepository;
import org.example.repository.memory.MemoryProductRepository;
import org.example.repository.memory.MemoryRecoveryRepository;
import org.example.repository.memory.MemoryReviewRepository;
import org.example.repository.memory.MemorySessionRepository;
import org.example.repository.memory.MemoryStockLogRepository;
import org.example.repository.memory.MemoryTransactionRepository;
import org.example.repository.memory.MemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration & unit tests for Application Services covering US1 through US36.
 */
class OnlineShopServiceTest {

    private AuthService authService;
    private UserService userService;
    private CatalogService catalogService;
    private InventoryService inventoryService;
    private CartService cartService;
    private OrderService orderService;
    private InMemoryPaymentGateway paymentGateway;
    private PaymentService paymentService;
    private ReviewService reviewService;

    private User admin;
    private User customer;
    private Category electronics;
    private Product laptop;

    @BeforeEach
    void setUp() {
        UserRepository users = new MemoryUserRepository();
        CategoryRepository categories = new MemoryCategoryRepository();
        ProductRepository products = new MemoryProductRepository();
        CartRepository carts = new MemoryCartRepository();
        ReviewRepository reviews = new MemoryReviewRepository();
        OrderRepository orders = new MemoryOrderRepository();
        PaymentRepository payments = new MemoryPaymentRepository();
        SessionRepository sessions = new MemorySessionRepository();
        StockLogRepository logs = new MemoryStockLogRepository();
        RecoveryRepository codes = new MemoryRecoveryRepository();
        TransactionRepository transactions = new MemoryTransactionRepository();

        authService = new AuthService(users, sessions, codes);
        userService = new UserService(users, authService);
        catalogService = new CatalogService(products, categories, userService);
        inventoryService = new InventoryService(products, logs, userService);
        cartService = new CartService(carts, products, userService);
        orderService = new OrderService(orders, products, cartService, userService);
        paymentGateway = new InMemoryPaymentGateway(transactions);
        paymentService =
                new PaymentService(payments, products, orders, orderService, paymentGateway);
        reviewService =
                new ReviewService(reviews, products, catalogService, orderService, userService);

        admin =
                authService.registerAdmin(
                        "Admin User", "admin@shop.ir", "09120000000", "admin123");
        customer =
                authService.registerGuest(
                        "Customer User", "cust@shop.ir", "09121112233", "cust123");
        userService.addAddress(
                customer.getId(),
                new Address(
                        "Home",
                        "Customer User",
                        new PhoneNumber("09121112233"),
                        "Iran",
                        "Tehran",
                        "Enghelab St",
                        "1234567890",
                        true));

        electronics =
                catalogService.createCategory(admin.getId(), "Electronics", "Digital devices");
        laptop =
                catalogService.createProduct(
                        admin.getId(),
                        "MacBook Pro",
                        "Apple M3 Laptop",
                        "Apple",
                        Money.of(90000000),
                        5,
                        electronics.getId());
    }

    @Test
    void authenticationAndPasswordRecoveryShouldWorkCorrectly() {
        // US1: Duplicate email rejected
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        authService.registerGuest(
                                "Other", "cust@shop.ir", "09129998877", "pass123"));

        // US2: Login success & failure
        Session session = authService.login("cust@shop.ir", "cust123");
        assertNotNull(session.getToken());
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login("cust@shop.ir", "wrong"));

        // US3: Logout invalidates session
        authService.logout(session.getToken());
        assertThrows(
                IllegalStateException.class,
                () -> authService.getAuthenticatedUser(session.getToken()));

        // US4: Password recovery
        String recToken = authService.requestPasswordRecovery("cust@shop.ir");
        authService.resetPassword(recToken, "newpass456");
        Session newSession = authService.login("cust@shop.ir", "newpass456");
        assertTrue(newSession.isValid());
    }

    @Test
    void checkoutPaymentAndReviewLifecycleShouldEnforceDomainRules() {
        // US30: Cannot review before purchasing
        assertThrows(
                IllegalStateException.class,
                () ->
                        reviewService.submitReview(
                                customer.getId(), laptop.getId(), 5, "Great laptop!"));

        // US15-US22: Add to cart and checkout
        cartService.addToCart(customer.getId(), laptop.getId(), 2);
        assertEquals(Money.of(180000000), orderService.previewCheckoutAmount(customer.getId()));
        Order order = orderService.initiateCheckout(customer.getId(), 0);
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());

        // US24: Simulate failed payment first
        paymentGateway.setSimulateFailure(true);
        Payment failedPayment =
                paymentService.processOrderPayment(customer.getId(), order.getId());
        assertFalse(failedPayment.isSuccessful());
        assertEquals(OrderStatus.PAYMENT_FAILED, order.getStatus());
        assertEquals(5, laptop.getStock()); // Stock not deducted on failed payment

        // US23 & US25: Retry payment with gateway in success mode
        paymentGateway.setSimulateFailure(false);
        Payment successPayment =
                paymentService.processOrderPayment(customer.getId(), order.getId());
        assertTrue(successPayment.isSuccessful());
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertFalse(order.isCancellable());
        assertThrows(IllegalStateException.class, order::cancel);
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(3, laptop.getStock()); // Stock deducted

        // US23: Paying an already paid order is rejected
        assertThrows(
                IllegalStateException.class,
                () -> paymentService.processOrderPayment(customer.getId(), order.getId()));

        // US30-US32: Now customer can submit review and rating
        Review review =
                reviewService.submitReview(
                        customer.getId(), laptop.getId(), 5, "Excellent performance!");
        assertNotNull(review);
        assertEquals(5.0, laptop.getAverageRating());
        assertEquals(1, reviewService.getApprovedReviewsForProduct(laptop.getId()).size());

        // US35: Deactivating product hides it from catalog but preserves historical order snapshot
        catalogService.deactivateProduct(admin.getId(), laptop.getId());
        assertTrue(catalogService.listActiveProducts().isEmpty());
        Order historicalOrder = orderService.getOrderDetails(customer.getId(), order.getId());
        assertEquals("MacBook Pro", historicalOrder.getItems().get(0).getProductNameSnapshot());
    }

    @Test
    void checkoutPreviewAndOrderMustUseSameCartPriceSnapshot() {
        Money originalPrice = laptop.getPrice();
        cartService.addToCart(customer.getId(), laptop.getId(), 2);
        catalogService.updateProduct(
                admin.getId(), laptop.getId(), "MacBook Pro", "Apple M3 Laptop",
                "Apple", Money.of(120000000), 5, electronics.getId());

        Money expected = originalPrice.multiply(2);
        assertEquals(expected, cartService.calculateCartTotal(customer.getId()));
        assertEquals(expected, orderService.previewCheckoutAmount(customer.getId()));
        Order order = orderService.initiateCheckout(customer.getId(), 0);
        assertEquals(expected, order.getTotalAmount());
        assertEquals(originalPrice, order.getItems().get(0).getUnitPriceSnapshot());
    }

    @Test
    void cancellationIsAllowedOnlyBeforeSuccessfulPayment() {
        cartService.addToCart(customer.getId(), laptop.getId(), 1);
        Order order = orderService.initiateCheckout(customer.getId(), 0);
        assertTrue(order.isCancellable());
        order.cancel();
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertFalse(order.isCancellable());
        assertThrows(IllegalStateException.class, order::cancel);

        cartService.addToCart(customer.getId(), laptop.getId(), 1);
        Order secondOrder = orderService.initiateCheckout(customer.getId(), 0);
        paymentGateway.setSimulateFailure(true);
        paymentService.processOrderPayment(customer.getId(), secondOrder.getId());
        assertEquals(OrderStatus.PAYMENT_FAILED, secondOrder.getStatus());
        assertTrue(secondOrder.isCancellable());
        secondOrder.cancel();
        assertEquals(OrderStatus.CANCELLED, secondOrder.getStatus());
    }

    @Test
    void inactiveCategoryProductsAreHiddenFromEveryCustomerCatalogPath() {
        Category hidden = catalogService.createCategory(admin.getId(), "Hidden", "Hidden category");
        Product hiddenProduct = catalogService.createProduct(
                admin.getId(), "Secret Tablet", "Unlisted product", "Demo",
                Money.of(1000), 3, hidden.getId());
        assertEquals(2, catalogService.listActiveProducts().size());
        hidden.deactivate();

        assertEquals(1, catalogService.listActiveProducts().size());
        assertTrue(catalogService.searchProducts("Secret").isEmpty());
        assertEquals(1, catalogService.filterAndSortProducts(null, null).size());
        assertTrue(catalogService.getProductsByCategory(hidden.getId()).isEmpty());
        assertThrows(IllegalStateException.class,
                () -> catalogService.getVisibleProductDetails(hiddenProduct.getId()));
        // Admin still has access to the product for editing or reactivation.
        assertEquals(hiddenProduct, catalogService.getProductDetails(hiddenProduct.getId()));
        hidden.activate();
        assertEquals(2, catalogService.listActiveProducts().size());
    }

    @Test
    void catalogSearchFilterAndInventoryManagementShouldWork() {
        catalogService.createProduct(
                admin.getId(),
                "Galaxy S24",
                "Flagship smartphone",
                "Samsung",
                Money.of(45000000),
                2,
                electronics.getId());

        // US10: Search
        assertEquals(1, catalogService.searchProducts("MacBook").size());

        // US11 & US12: Filter and Sort
        ProductFilterCriteria criteria =
                new ProductFilterCriteria(
                        electronics.getId(),
                        Money.of(10000000),
                        Money.of(100000000),
                        null,
                        null,
                        true);
        List<Product> sorted =
                catalogService.filterAndSortProducts(criteria, ProductSortOption.CHEAPEST);
        assertEquals(2, sorted.size());
        assertEquals("Galaxy S24", sorted.get(0).getName());

        // US28 & US29: Inventory low-stock alert & adjustment
        assertEquals(2, inventoryService.getLowStockProducts(admin.getId()).size());
        inventoryService.changeStock(admin.getId(), laptop.getId(), 10);
        assertEquals(15, laptop.getStock());
        assertEquals(1, inventoryService.getStockAuditLogs(admin.getId()).size());
    }
}
