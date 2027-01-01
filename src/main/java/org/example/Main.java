package org.example;

import java.util.Scanner;
import java.util.UUID;
import org.example.cli.AdminCli;
import org.example.cli.AuthCli;
import org.example.cli.CartCli;
import org.example.cli.CatalogCli;
import org.example.cli.MainMenuCli;
import org.example.cli.OrderCli;
import org.example.cli.ProfileCli;
import org.example.gateway.InMemoryPaymentGateway;
import org.example.model.entity.Category;
import org.example.model.entity.Product;
import org.example.model.entity.User;
import org.example.model.valueobject.Address;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.PhoneNumber;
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
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CatalogService;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PaymentService;
import org.example.service.ReviewService;
import org.example.service.SimulationService;
import org.example.service.UserService;

/**
 * Application entry point wiring repositories, services, and CLI controllers.
 */
public class Main {

    public static void main(String[] args) {
        // 1. Share a single instance of each repository across services.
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

        AuthService authService = new AuthService(users, sessions, codes);
        UserService userService = new UserService(users, authService);
        CatalogService catalogService =
                new CatalogService(products, categories, userService);
        InventoryService inventoryService = new InventoryService(products, logs, userService);
        CartService cartService = new CartService(carts, products, userService);
        OrderService orderService =
                new OrderService(orders, products, cartService, userService);
        InMemoryPaymentGateway paymentGateway = new InMemoryPaymentGateway(transactions);
        PaymentService paymentService =
                new PaymentService(payments, products, orders, orderService, paymentGateway);
        ReviewService reviewService =
                new ReviewService(reviews, products, catalogService, orderService, userService);

        // 3. Seed Sample Data for Immediate Testing
        seedInitialData(authService, userService, catalogService);

        // 4. CLI Layer Wiring
        Scanner scanner = new Scanner(System.in);
        AuthCli authCli = new AuthCli(authService, scanner);
        ProfileCli profileCli = new ProfileCli(userService, scanner);
        CatalogCli catalogCli = new CatalogCli(catalogService, reviewService, scanner);
        CartCli cartCli = new CartCli(cartService, scanner);
        OrderCli orderCli =
                new OrderCli(orderService, paymentService, new SimulationService(paymentGateway), profileCli, scanner);
        AdminCli adminCli =
                new AdminCli(catalogService, inventoryService, orderService, scanner);

        MainMenuCli mainMenuCli =
                new MainMenuCli(
                        authService,
                        authCli,
                        profileCli,
                        catalogCli,
                        cartCli,
                        orderCli,
                        adminCli,
                        scanner);
        mainMenuCli.start();
    }

    private static void seedInitialData(
            AuthService authService, UserService userService, CatalogService catalogService) {
        User admin =
                authService.registerAdmin(
                        "System Admin", "admin@shop.ir", "09120000000", "admin123");
        User customer =
                authService.registerGuest(
                        "Ali Ahmadi", "ali@example.com", "09121112233", "pass123");

        userService.addAddress(
                customer.getId(),
                new Address(
                        "Home",
                        "Ali Ahmadi",
                        new PhoneNumber("09121112233"),
                        "Iran",
                        "Tehran",
                        "Valiasr St, No. 424",
                        "1591611111",
                        true));

        Category electronics =
                catalogService.createCategory(
                        admin.getId(), "Electronics", "Laptops, Phones, and Accessories");
        Category books =
                catalogService.createCategory(
                        admin.getId(), "Books", "Computer Science and Software Engineering Books");

        Product laptop =
                catalogService.createProduct(
                        admin.getId(),
                        "ThinkPad X1 Carbon",
                        "14-inch Ultrabook Laptop",
                        "Lenovo",
                        Money.of(65000000),
                        10,
                        electronics.getId());
        Product book =
                catalogService.createProduct(
                        admin.getId(),
                        "Clean Code",
                        "A Handbook of Agile Software Craftsmanship",
                        "PrenticeHall",
                        Money.of(850000),
                        3,
                        books.getId());

        System.out.println("[Seed Info] Admin Login:    admin@shop.ir / admin123");
        System.out.println("[Seed Info] Customer Login: ali@example.com / pass123");
        System.out.println("[Seed Info] Sample Laptop UUID: " + laptop.getId());
        System.out.println("[Seed Info] Sample Book UUID:   " + book.getId());
    }
}
