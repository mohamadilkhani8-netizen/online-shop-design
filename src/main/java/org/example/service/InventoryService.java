package org.example.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.example.model.entity.Product;
import org.example.repository.ProductRepository;
import org.example.repository.StockLogRepository;

/**
 * Application Service for Admin inventory viewing, low-stock alerts, and stock adjustments (US28, US29).
 */
public class InventoryService {

    public static final int LOW_STOCK_THRESHOLD = 5;

    private final ProductRepository products;
    private final UserService userService;
    private final StockLogRepository stockAuditLogs;

    public InventoryService(ProductRepository products, StockLogRepository logs, UserService userService) {
        if (products == null || logs == null || userService == null) {
            throw new IllegalArgumentException("Dependencies cannot be null.");
        }
        this.products = products;
        this.stockAuditLogs = logs;
        this.userService = userService;
    }

    /**
     * Views product inventory optionally filtered by category (Admin - US28).
     */
    public List<Product> viewInventory(UUID adminId, UUID optionalCategoryId) {
        verifyAdmin(adminId);
        return products.inCategory(optionalCategoryId);
    }

    /**
     * Returns products whose stock is at or below the low-stock warning threshold (DS19 / US28).
     */
    public List<Product> getLowStockProducts(UUID adminId) {
        verifyAdmin(adminId);
        return products.lowStock(LOW_STOCK_THRESHOLD);
    }

    /**
     * Increases or decreases product stock and logs the change (Admin - US29).
     */
    public void changeStock(UUID adminId, UUID productId, int delta) {
        verifyAdmin(adminId);
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null.");
        }
        Product product = products.findById(productId).orElse(null);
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
        products.save(product);
        stockAuditLogs.append(logEntry);
    }

    public List<String> getStockAuditLogs(UUID adminId) {
        verifyAdmin(adminId);
        return stockAuditLogs.entries();
    }

    private void verifyAdmin(UUID adminId) {
        userService.requireAdmin(adminId, "Access denied: Only admins can manage inventory (US28, US29).");
    }
}
