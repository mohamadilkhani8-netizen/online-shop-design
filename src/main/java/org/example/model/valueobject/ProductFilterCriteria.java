package org.example.model.valueobject;

import java.util.UUID;

/**
 * Immutable Value Object encapsulating product filter parameters (US11).
 */
public final class ProductFilterCriteria {

    private final UUID categoryId;
    private final Money minPrice;
    private final Money maxPrice;
    private final String brand;
    private final Rating minRating;
    private final boolean onlyAvailable;

    public ProductFilterCriteria(
            UUID categoryId,
            Money minPrice,
            Money maxPrice,
            String brand,
            Rating minRating,
            boolean onlyAvailable) {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException(
                    "Minimum price cannot be greater than maximum price.");
        }
        this.categoryId = categoryId;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.brand = (brand != null && !brand.isBlank()) ? brand.trim() : null;
        this.minRating = minRating;
        this.onlyAvailable = onlyAvailable;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public Money getMinPrice() {
        return minPrice;
    }

    public Money getMaxPrice() {
        return maxPrice;
    }

    public String getBrand() {
        return brand;
    }

    public Rating getMinRating() {
        return minRating;
    }

    public boolean isOnlyAvailable() {
        return onlyAvailable;
    }
}
