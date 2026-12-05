package org.example.model.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.example.model.valueobject.Money;

/**
 * Domain Entity representing a store product (US8-US12, US28-US29, US33-US35).
 */
public class Product {

    private final UUID id;
    private String name;
    private String description;
    private String brand;
    private Money price;
    private int stock;
    private UUID categoryId;
    private final List<String> imageUrls;
    private boolean active;
    private double averageRating;
    private int reviewCount;
    private int salesCount;
    private final LocalDateTime createdAt;

    public Product(
            UUID id,
            String name,
            String description,
            String brand,
            Money price,
            int stock,
            UUID categoryId) {
        if (id == null) {
            throw new IllegalArgumentException("Product ID cannot be null.");
        }
        validateProductFields(name, price, stock, categoryId);

        this.id = id;
        this.name = name.trim();
        this.description = description != null ? description.trim() : "";
        this.brand = (brand != null && !brand.isBlank()) ? brand.trim() : "Generic";
        this.price = price;
        this.stock = stock;
        this.categoryId = categoryId;
        this.imageUrls = new ArrayList<>();
        this.active = true;
        this.averageRating = 0.0;
        this.reviewCount = 0;
        this.salesCount = 0;
        this.createdAt = LocalDateTime.now();
    }

    public void updateDetails(
            String newName,
            String newDescription,
            String newBrand,
            Money newPrice,
            int newStock,
            UUID newCategoryId) {
        validateProductFields(newName, newPrice, newStock, newCategoryId);
        this.name = newName.trim();
        this.description = newDescription != null ? newDescription.trim() : "";
        this.brand = (newBrand != null && !newBrand.isBlank()) ? newBrand.trim() : "Generic";
        this.price = newPrice;
        this.stock = newStock;
        this.categoryId = newCategoryId;
    }

    public boolean hasEnoughStock(int requestedQuantity) {
        return requestedQuantity > 0 && this.stock >= requestedQuantity;
    }

    public void reduceStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to reduce must be positive.");
        }
        if (quantity > this.stock) {
            throw new IllegalArgumentException(
                    "Not enough stock for product '" + name + "'. Available: " + stock);
        }
        this.stock -= quantity;
        this.salesCount += quantity;
    }

    public void increaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to increase must be positive.");
        }
        this.stock += quantity;
    }

    public void adjustStock(int delta) {
        int updatedStock = this.stock + delta;
        if (updatedStock < 0) {
            throw new IllegalArgumentException(
                    "Stock cannot become negative (current: " + stock + ", delta: " + delta + ").");
        }
        this.stock = updatedStock;
    }

    public boolean isLowStock(int threshold) {
        return this.stock <= threshold;
    }

    public void updateRatingStats(double newAverageRating, int totalReviews) {
        if (newAverageRating < 0.0 || newAverageRating > 5.0 || totalReviews < 0) {
            throw new IllegalArgumentException("Invalid rating statistics.");
        }
        this.averageRating = newAverageRating;
        this.reviewCount = totalReviews;
    }

    public void addImageUrl(String url) {
        if (url != null && !url.isBlank()) {
            this.imageUrls.add(url.trim());
        }
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean isPurchasable() {
        return this.active && this.stock > 0;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getBrand() {
        return brand;
    }

    public Money getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public List<String> getImageUrls() {
        return List.copyOf(imageUrls);
    }

    public boolean isActive() {
        return active;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public int getSalesCount() {
        return salesCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    private static void validateProductFields(
            String name, Money price, int stock, UUID categoryId) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be empty (US33, US34).");
        }
        if (price == null) {
            throw new IllegalArgumentException("Product price cannot be null.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Product stock cannot be negative (US8, US28, US33).");
        }
        if (categoryId == null) {
            throw new IllegalArgumentException("Product must belong to a valid category (US33).");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Product product)) {
            return false;
        }
        return Objects.equals(id, product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format(
                "Product [%s] %s (%s) | Price: %s | Stock: %d | Rating: %.1f (%d reviews) | Active: %s",
                id, name, brand, price, stock, averageRating, reviewCount, active);
    }
}
