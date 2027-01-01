package org.example.repository.memory;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.example.model.entity.Product;
import org.example.model.enums.ProductSortOption;
import org.example.model.valueobject.ProductFilterCriteria;
import org.example.repository.ProductRepository;

public final class MemoryProductRepository implements ProductRepository {
    private final Map<UUID, Product> rows = new HashMap<>();

    @Override
    public Optional<Product> findById(UUID id) {
        return Optional.ofNullable(rows.get(id));
    }

    @Override
    public List<Product> matching(String keyword, ProductFilterCriteria criteria, ProductSortOption sort) {
        var results = rows.values().stream()
                .filter(p -> keyword == null
                        || p.getName().toLowerCase(Locale.ROOT).contains(keyword)
                        || p.getDescription().toLowerCase(Locale.ROOT).contains(keyword)
                        || p.getBrand().toLowerCase(Locale.ROOT).contains(keyword))
                .filter(p -> matchesCriteria(p, criteria));
        return (sort == null ? results : results.sorted(getComparator(sort))).toList();
    }

    @Override
    public List<Product> inCategory(UUID categoryId) {
        return rows.values().stream()
                .filter(p -> categoryId == null || categoryId.equals(p.getCategoryId())).toList();
    }

    @Override
    public List<Product> lowStock(int threshold) {
        return rows.values().stream().filter(p -> p.isLowStock(threshold)).toList();
    }

    @Override
    public void save(Product value) {
        rows.put(value.getId(), value);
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
