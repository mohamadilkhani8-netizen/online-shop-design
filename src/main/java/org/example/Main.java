package org.example;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;
import org.example.cli.AdminCli;
import org.example.cli.AuthCli;
import org.example.cli.CartCli;
import org.example.cli.CatalogCli;
import org.example.cli.MainMenuCli;
import org.example.cli.OrderCli;
import org.example.cli.ProfileCli;
import org.example.model.entity.Cart;
import org.example.model.entity.Category;
import org.example.model.entity.Order;
import org.example.model.entity.Payment;
import org.example.model.entity.Product;
import org.example.model.entity.Review;
import org.example.model.entity.User;
import org.example.model.valueobject.Address;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.PhoneNumber;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CatalogService;
import org.example.service.InMemoryPaymentGateway;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PaymentService;
import org.example.service.ReviewService;
import org.example.service.UserService;

/**
 * Application entry point wiring in-memory maps, services, and CLI controllers.
 */
public class Main {

    public static void main(String[] args) {
        // 1. In-Memory Data Stores (Maps)
        Map<UUID, User> usersById = new HashMap<>();
        Map<UUID, Category> categoriesById = new HashMap<>();
        Map<UUID, Product> productsById = new HashMap<>();
        Map<UUID, Cart> cartsByUserId = new HashMap<>();
        Map<UUID, Order> ordersById = new HashMap<>();
        Map<UUID, Payment> paymentsById = new HashMap<>();
        Map<UUID, List<Review>> reviewsByProductId = new HashMap<>();

        // 2. Service Layer Wiring (Dependency Injection)
        AuthService authService = new AuthService(usersById);
        UserService userService = new UserService(usersById, authService);
        CatalogService catalogService =
                new CatalogService(productsById, categoriesById, userService);
        InventoryService inventoryService = new InventoryService(productsById, userService);
        CartService cartService = new CartService(cartsByUserId, productsById, userService);
        OrderService orderService =
                new OrderService(ordersById, productsById, cartService, userService);
        InMemoryPaymentGateway paymentGateway = new InMemoryPaymentGateway();
        PaymentService paymentService =
                new PaymentService(paymentsById, productsById, orderService, paymentGateway);
        ReviewService reviewService =
                new ReviewService(reviewsByProductId, catalogService, orderService, userService);

        // 3. Seed Sample Data for Immediate Testing
        seedInitialData(authService, userService, catalogService);

        // 4. CLI Layer Wiring
        Scanner scanner = new Scanner(System.in);
        AuthCli authCli = new AuthCli(authService, scanner);
        ProfileCli profileCli = new ProfileCli(userService, scanner);
        CatalogCli catalogCli = new CatalogCli(catalogService, reviewService, scanner);
        CartCli cartCli = new CartCli(cartService, scanner);
        OrderCli orderCli =
                new OrderCli(orderService, paymentService, paymentGateway, profileCli, scanner);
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
