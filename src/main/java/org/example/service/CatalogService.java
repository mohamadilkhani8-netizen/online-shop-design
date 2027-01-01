package org.example.service;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.example.model.entity.Category;
import org.example.model.entity.Product;
import org.example.model.enums.ProductSortOption;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.ProductFilterCriteria;
import org.example.repository.CategoryRepository;
import org.example.repository.ProductRepository;

/**
 * Application Service for browsing, searching, filtering, sorting, and admin management
 * of products and categories (US8-US14, US33-US35).
 */
public class CatalogService {

    public static final int MAX_SEARCH_QUERY_LENGTH = 100;

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final UserService userService;

    public CatalogService(
            ProductRepository products,
            CategoryRepository categories,
            UserService userService) {
        if (products == null || categories == null || userService == null) {
            throw new IllegalArgumentException("CatalogService dependencies cannot be null.");
        }
        this.products = products;
        this.categories = categories;
        this.userService = userService;
    }

    /**
     * Lists all active products (US8).
     */
    public List<Product> listActiveProducts() {
        return visible(products.matching(null, null, null));
    }

    /**
     * Lists all products including inactive ones (for Admin).
     */
    public List<Product> listAllProductsForAdmin(UUID adminId) {
        verifyAdmin(adminId);
        return products.inCategory(null);
    }

    /**
     * Retrieves details of a specific product (US9).
     */
    public Product getProductDetails(UUID productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null.");
        }
        Product product = products.findById(productId).orElse(null);
        if (product == null) {
            throw new IllegalArgumentException("Product does not exist (US9): " + productId);
        }
        return product;
    }

    /**
     * Retrieves product details only when both the product and its category are active.
     * Admin and internal services can continue using getProductDetails(UUID).
     */
    public Product getVisibleProductDetails(UUID productId) {
        Product product = getProductDetails(productId);
        if (!isVisibleToCustomers(product)) {
            throw new IllegalStateException("Product is not available in the active catalog (US9).");
        }
        return product;
    }

    /**
     * Searches active products by keyword in name, description, or brand (US10).
     */
    public List<Product> searchProducts(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search query cannot be empty.");
        }
        if (query.length() > MAX_SEARCH_QUERY_LENGTH) {
            throw new IllegalArgumentException(
                    "Search query cannot exceed " + MAX_SEARCH_QUERY_LENGTH + " characters (US10).");
        }
        String normalized = query.trim().toLowerCase(Locale.ROOT);
        return visible(products.matching(normalized, null, null));
    }

    /**
     * Filters and sorts active products according to criteria and sort option (US11, US12).
     */
    public List<Product> filterAndSortProducts(
            ProductFilterCriteria criteria, ProductSortOption sortOption) {
        if (criteria != null
                && criteria.getCategoryId() != null
                && categories.findById(criteria.getCategoryId()).isEmpty()) {
            throw new IllegalArgumentException("Selected category does not exist (US11).");
        }

        return visible(products.matching(null, criteria, sortOption));
    }

    /**
     * Lists all active categories (US13).
     */
    public List<Category> listActiveCategories() {
        return categories.active();
    }

    /**
     * Lists active products belonging to a specific category (US14).
     */
    public List<Product> getProductsByCategory(UUID categoryId) {
        if (categoryId == null || categories.findById(categoryId).isEmpty()) {
            throw new IllegalArgumentException("Category does not exist (US14).");
        }
        return visible(products.inCategory(categoryId));
    }

    /**
     * Creates a new category (Admin).
     */
    public Category createCategory(UUID adminId, String name, String description) {
        verifyAdmin(adminId);
        Category category = new Category(UUID.randomUUID(), name, description);
        categories.save(category);
        return category;
    }

    /**
     * Creates a new product (Admin - US33).
     */
    public Product createProduct(
            UUID adminId,
            String name,
            String description,
            String brand,
            Money price,
            int initialStock,
            UUID categoryId) {
        verifyAdmin(adminId);
        if (categoryId == null || categories.findById(categoryId).isEmpty()) {
            throw new IllegalArgumentException("Product must have a valid existing category (US33).");
        }
        Product product =
                new Product(
                        UUID.randomUUID(),
                        name,
                        description,
                        brand,
                        price,
                        initialStock,
                        categoryId);
        products.save(product);
        return product;
    }

    /**
     * Updates an existing product's details (Admin - US34).
     */
    public void updateProduct(
            UUID adminId,
            UUID productId,
            String newName,
            String newDescription,
            String newBrand,
            Money newPrice,
            int newStock,
            UUID newCategoryId) {
        verifyAdmin(adminId);
        Product product = getProductDetails(productId);
        if (newCategoryId == null || categories.findById(newCategoryId).isEmpty()) {
            throw new IllegalArgumentException("Valid category is required.");
        }
        product.updateDetails(
                newName, newDescription, newBrand, newPrice, newStock, newCategoryId);
        products.save(product);
    }

    /**
     * Deactivates a product without deleting historical orders (Admin - US35).
     */
    public void deactivateProduct(UUID adminId, UUID productId) {
        verifyAdmin(adminId);
        Product product = getProductDetails(productId);
        product.deactivate();
        products.save(product);
    }

    public Category getCategoryById(UUID categoryId) {
        return categories.findById(categoryId).orElse(null);
    }

    private void verifyAdmin(UUID adminId) {
        userService.requireAdmin(adminId, "Access denied: Admin privileges required.");
    }

    private List<Product> visible(List<Product> candidates) {
        return candidates.stream().filter(this::isVisibleToCustomers).toList();
    }

    private boolean isVisibleToCustomers(Product product) {
        Category category = categories.findById(product.getCategoryId()).orElse(null);
        return product.isActive() && category != null && category.isActive();
    }
}
