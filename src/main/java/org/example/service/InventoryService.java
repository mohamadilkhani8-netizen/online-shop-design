package org.example.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.example.model.entity.Product;
import org.example.model.entity.User;

/**
 * Application Service for Admin inventory viewing, low-stock alerts, and stock adjustments (US28, US29).
 */
public class InventoryService {

    public static final int LOW_STOCK_THRESHOLD = 5;

    private final Map<UUID, Product> productsById;
    private final UserService userService;
    private final List<String> stockAuditLogs = new ArrayList<>();

    public InventoryService(Map<UUID, Product> productsById, UserService userService) {
        if (productsById == null || userService == null) {
            throw new IllegalArgumentException("Dependencies cannot be null.");
        }
        this.productsById = productsById;
        this.userService = userService;
    }

    /**
     * Views product inventory optionally filtered by category (Admin - US28).
     */
    public List<Product> viewInventory(UUID adminId, UUID optionalCategoryId) {
        verifyAdmin(adminId);
        return productsById.values().stream()
                .filter(
                        p ->
                                optionalCategoryId == null
                                        || p.getCategoryId().equals(optionalCategoryId))
                .collect(Collectors.toList());
    }

    /**
     * Returns products whose stock is at or below the low-stock warning threshold (DS19 / US28).
     */
    public List<Product> getLowStockProducts(UUID adminId) {
        verifyAdmin(adminId);
        return productsById.values().stream()
                .filter(p -> p.isLowStock(LOW_STOCK_THRESHOLD))
                .collect(Collectors.toList());
    }

    /**
     * Increases or decreases product stock and logs the change (Admin - US29).
     */
    public void changeStock(UUID adminId, UUID productId, int delta) {
        verifyAdmin(adminId);
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null.");
        }
        Product product = productsById.get(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found (US29): " + productId);
        }
        int oldStock = product.getStock();
        product.adjustStock(delta);
        String logEntry =
                String.format(
                        "[%s] Admin %s adjusted stock of '%s' (%s): %d -> %d (delta: %+d)",
                        LocalDateTime.now(),
                        adminId,
                        product.getName(),
                        productId,
                        oldStock,
                        product.getStock(),
                        delta);
        stockAuditLogs.add(logEntry);
    }

    public List<String> getStockAuditLogs(UUID adminId) {
        verifyAdmin(adminId);
        return List.copyOf(stockAuditLogs);
    }

    private void verifyAdmin(UUID adminId) {
        User user = userService.getRequiredUser(adminId);
        if (!user.isAdmin()) {
            throw new IllegalStateException("Access denied: Only admins can manage inventory (US28, US29).");
        }
    }
}
