package org.example.cli;

import java.util.List;
import java.util.Scanner;
import java.util.UUID;
import org.example.model.entity.Category;
import org.example.model.entity.Order;
import org.example.model.entity.Product;
import org.example.model.enums.OrderStatus;
import org.example.model.valueobject.Money;
import org.example.service.CatalogService;
import org.example.service.InventoryService;
import org.example.service.OrderService;

/**
 * CLI handler for Admin panel operations: inventory management, product CRUD,
 * and store-wide order management (US28, US29, US33-US36).
 */
public class AdminCli {

    private final CatalogService catalogService;
    private final InventoryService inventoryService;
    private final OrderService orderService;
    private final Scanner scanner;

    public AdminCli(
            CatalogService catalogService,
            InventoryService inventoryService,
            OrderService orderService,
            Scanner scanner) {
        this.catalogService = catalogService;
        this.inventoryService = inventoryService;
        this.orderService = orderService;
        this.scanner = scanner;
    }

    public void showAdminMenu(UUID adminId) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Admin Management Panel (US28-US29, US33-US36) ---");
            System.out.println("1. View Inventory & Low-Stock Warnings (US28)");
            System.out.println("2. Increase / Decrease Product Stock (US29)");
            System.out.println("3. Create New Category");
            System.out.println("4. Create New Product (US33)");
            System.out.println("5. Edit Existing Product (US34)");
            System.out.println("6. Deactivate Product (US35)");
            System.out.println("7. View & Filter All Store Orders (US36)");
            System.out.println("0. Back");
            System.out.print("Select option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> handleViewInventory(adminId);
                    case "2" -> handleAdjustStock(adminId);
                    case "3" -> handleCreateCategory(adminId);
                    case "4" -> handleCreateProduct(adminId);
                    case "5" -> handleUpdateProduct(adminId);
                    case "6" -> handleDeactivateProduct(adminId);
                    case "7" -> handleManageOrders(adminId);
                    case "0" -> back = true;
                    default -> System.out.println("Invalid option.");
                }
            } catch (RuntimeException e) {
                System.out.println("[Admin Error] " + e.getMessage());
            }
        }
    }

    private void handleViewInventory(UUID adminId) {
        System.out.print("Filter by Category UUID (or leave blank for all): ");
        String catStr = scanner.nextLine().trim();
        UUID categoryId = catStr.isEmpty() ? null : UUID.fromString(catStr);

        List<Product> products = inventoryService.viewInventory(adminId, categoryId);
        System.out.println("--- Current Inventory (US28) ---");
        for (Product product : products) {
            System.out.println(product);
        }

        List<Product> lowStock = inventoryService.getLowStockProducts(adminId);
        if (!lowStock.isEmpty()) {
            System.out.println("!!! LOW STOCK WARNING (<= " + InventoryService.LOW_STOCK_THRESHOLD + ") !!!");
            for (Product p : lowStock) {
                System.out.println(" [LOW STOCK] " + p.getName() + " -> Stock: " + p.getStock());
            }
        }
    }

    private void handleAdjustStock(UUID adminId) {
        System.out.print("Enter Product UUID: ");
        UUID productId = UUID.fromString(scanner.nextLine().trim());
        System.out.print("Enter stock change delta (e.g., +10 or -3): ");
        int delta = Integer.parseInt(scanner.nextLine().trim());
        inventoryService.changeStock(adminId, productId, delta);
        System.out.println("Stock updated and logged successfully (US29).");
    }

    private void handleCreateCategory(UUID adminId) {
        System.out.print("Category Name: ");
        String name = scanner.nextLine();
        System.out.print("Description: ");
        String desc = scanner.nextLine();
        Category category = catalogService.createCategory(adminId, name, desc);
        System.out.println("Category created: " + category);
    }

    private void handleCreateProduct(UUID adminId) {
        System.out.print("Product Name: ");
        String name = scanner.nextLine();
        System.out.print("Description: ");
        String desc = scanner.nextLine();
        System.out.print("Brand: ");
        String brand = scanner.nextLine();
        System.out.print("Price: ");
        Money price = Money.of(Double.parseDouble(scanner.nextLine().trim()));
        System.out.print("Initial Stock: ");
        int stock = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Category UUID: ");
        UUID categoryId = UUID.fromString(scanner.nextLine().trim());

        Product created =
                catalogService.createProduct(
                        adminId, name, desc, brand, price, stock, categoryId);
        System.out.println("Product created (US33): " + created);
    }

    private void handleUpdateProduct(UUID adminId) {
        System.out.print("Product UUID to edit: ");
        UUID productId = UUID.fromString(scanner.nextLine().trim());
        System.out.print("New Name: ");
        String name = scanner.nextLine();
        System.out.print("New Description: ");
        String desc = scanner.nextLine();
        System.out.print("New Brand: ");
        String brand = scanner.nextLine();
        System.out.print("New Price: ");
        Money price = Money.of(Double.parseDouble(scanner.nextLine().trim()));
        System.out.print("New Stock: ");
        int stock = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Category UUID: ");
        UUID categoryId = UUID.fromString(scanner.nextLine().trim());

        catalogService.updateProduct(
                adminId, productId, name, desc, brand, price, stock, categoryId);
        System.out.println("Product updated successfully (US34).");
    }

    private void handleDeactivateProduct(UUID adminId) {
        System.out.print("Enter Product UUID to deactivate: ");
        UUID productId = UUID.fromString(scanner.nextLine().trim());
        catalogService.deactivateProduct(adminId, productId);
        System.out.println(
                "Product deactivated (US35). Previous orders containing this product remain intact.");
    }

    private void handleManageOrders(UUID adminId) {
        System.out.println(
                "Filter by Status: 1=PENDING_PAYMENT, 2=PAID, 3=PAYMENT_FAILED, 4=SHIPPED, 5=CANCELLED, Enter=ALL");
        System.out.print("Choice: ");
        String statusChoice = scanner.nextLine().trim();
        OrderStatus filter =
                switch (statusChoice) {
                    case "1" -> OrderStatus.PENDING_PAYMENT;
                    case "2" -> OrderStatus.PAID;
                    case "3" -> OrderStatus.PAYMENT_FAILED;
                    case "4" -> OrderStatus.SHIPPED;
                    case "5" -> OrderStatus.CANCELLED;
                    default -> null;
                };

        List<Order> orders = orderService.getAllOrdersForAdmin(adminId, filter);
        if (orders.isEmpty()) {
            System.out.println("No orders found.");
            return;
        }
        for (Order order : orders) {
            OrderCli.printOrderDetails(order);
        }
    }
}
