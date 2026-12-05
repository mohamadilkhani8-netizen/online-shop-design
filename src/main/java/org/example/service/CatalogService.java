package org.example.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.example.model.entity.Category;
import org.example.model.entity.Product;
import org.example.model.entity.User;
import org.example.model.enums.ProductSortOption;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.ProductFilterCriteria;

/**
 * Application Service for browsing, searching, filtering, sorting, and admin management
 * of products and categories (US8-US14, US33-US35).
 */
public class CatalogService {

    public static final int MAX_SEARCH_QUERY_LENGTH = 100;

    private final Map<UUID, Product> productsById;
    private final Map<UUID, Category> categoriesById;
    private final UserService userService;

    public CatalogService(
            Map<UUID, Product> productsById,
            Map<UUID, Category> categoriesById,
            UserService userService) {
        if (productsById == null || categoriesById == null || userService == null) {
            throw new IllegalArgumentException("CatalogService dependencies cannot be null.");
        }
        this.productsById = productsById;
        this.categoriesById = categoriesById;
        this.userService = userService;
    }

    /**
     * Lists all active products (US8).
     */
    public List<Product> listActiveProducts() {
        return productsById.values().stream()
                .filter(this::isVisibleToCustomers)
                .collect(Collectors.toList());
    }

    /**
     * Lists all products including inactive ones (for Admin).
     */
    public List<Product> listAllProductsForAdmin(UUID adminId) {
        verifyAdmin(adminId);
        return new ArrayList<>(productsById.values());
    }

    /**
     * Retrieves details of a specific product (US9).
     */
    public Product getProductDetails(UUID productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null.");
        }
        Product product = productsById.get(productId);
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
        return productsById.values().stream()
                .filter(this::isVisibleToCustomers)
                .filter(
                        p ->
                                p.getName().toLowerCase(Locale.ROOT).contains(normalized)
                                        || p.getDescription()
                                                .toLowerCase(Locale.ROOT)
                                                .contains(normalized)
                                        || p.getBrand()
                                                .toLowerCase(Locale.ROOT)
                                                .contains(normalized))
                .collect(Collectors.toList());
    }

    /**
     * Filters and sorts active products according to criteria and sort option (US11, US12).
     */
    public List<Product> filterAndSortProducts(
            ProductFilterCriteria criteria, ProductSortOption sortOption) {
        if (criteria != null
                && criteria.getCategoryId() != null
                && !categoriesById.containsKey(criteria.getCategoryId())) {
            throw new IllegalArgumentException("Selected category does not exist (US11).");
        }

        List<Product> filtered =
                productsById.values().stream()
                        .filter(this::isVisibleToCustomers)
                        .filter(p -> matchesCriteria(p, criteria))
                        .collect(Collectors.toList());

        if (sortOption != null) {
            filtered.sort(getComparator(sortOption));
        }
        return filtered;
    }

    /**
     * Lists all active categories (US13).
     */
    public List<Category> listActiveCategories() {
        return categoriesById.values().stream()
                .filter(Category::isActive)
                .collect(Collectors.toList());
    }

    /**
     * Lists active products belonging to a specific category (US14).
     */
    public List<Product> getProductsByCategory(UUID categoryId) {
        if (categoryId == null || !categoriesById.containsKey(categoryId)) {
            throw new IllegalArgumentException("Category does not exist (US14).");
        }
        return productsById.values().stream()
                .filter(this::isVisibleToCustomers)
                .filter(p -> p.getCategoryId().equals(categoryId))
                .collect(Collectors.toList());
    }

    /**
     * Creates a new category (Admin).
     */
    public Category createCategory(UUID adminId, String name, String description) {
        verifyAdmin(adminId);
        Category category = new Category(UUID.randomUUID(), name, description);
        categoriesById.put(category.getId(), category);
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
        if (categoryId == null || !categoriesById.containsKey(categoryId)) {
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
        productsById.put(product.getId(), product);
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
        if (newCategoryId == null || !categoriesById.containsKey(newCategoryId)) {
            throw new IllegalArgumentException("Valid category is required.");
        }
        product.updateDetails(
                newName, newDescription, newBrand, newPrice, newStock, newCategoryId);
    }

    /**
     * Deactivates a product without deleting historical orders (Admin - US35).
     */
    public void deactivateProduct(UUID adminId, UUID productId) {
        verifyAdmin(adminId);
        Product product = getProductDetails(productId);
        product.deactivate();
    }

    public Category getCategoryById(UUID categoryId) {
        return categoriesById.get(categoryId);
    }

    private void verifyAdmin(UUID adminId) {
        User user = userService.getRequiredUser(adminId);
        if (!user.isAdmin()) {
            throw new IllegalStateException("Access denied: Admin privileges required.");
        }
    }

    private boolean isVisibleToCustomers(Product product) {
        Category category = categoriesById.get(product.getCategoryId());
        return product.isActive() && category != null && category.isActive();
    }

    private boolean matchesCriteria(Product product, ProductFilterCriteria criteria) {
        if (criteria == null) {
            return true;
        }
        if (criteria.getCategoryId() != null
                && !product.getCategoryId().equals(criteria.getCategoryId())) {
            return false;
        }
        if (criteria.getMinPrice() != null
                && product.getPrice().compareTo(criteria.getMinPrice()) < 0) {
            return false;
        }
        if (criteria.getMaxPrice() != null
                && product.getPrice().compareTo(criteria.getMaxPrice()) > 0) {
            return false;
        }
        if (criteria.getBrand() != null
                && !product.getBrand().equalsIgnoreCase(criteria.getBrand())) {
            return false;
        }
        if (criteria.getMinRating() != null
                && product.getAverageRating() < criteria.getMinRating().score()) {
            return false;
        }
        if (criteria.isOnlyAvailable() && product.getStock() <= 0) {
            return false;
        }
        return true;
    }

    private Comparator<Product> getComparator(ProductSortOption sortOption) {
        return switch (sortOption) {
            case CHEAPEST -> Comparator.comparing(Product::getPrice);
            case MOST_EXPENSIVE -> Comparator.comparing(Product::getPrice).reversed();
            case NEWEST -> Comparator.comparing(Product::getCreatedAt).reversed();
            case MOST_POPULAR -> Comparator.comparingInt(Product::getSalesCount).reversed();
            case HIGHEST_RATED -> Comparator.comparingDouble(Product::getAverageRating).reversed();
        };
    }
}
