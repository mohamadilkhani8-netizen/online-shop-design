package org.example.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.example.model.entity.Product;
import org.example.model.enums.ProductSortOption;
import org.example.model.valueobject.ProductFilterCriteria;

/** Product queries include inactive records. The catalog service applies its visibility rule. */
public interface ProductRepository {

    /**
     * US9, US15, US17, US20–25, US29–35. Look up the product with this id.
     * No match returns Optional.empty().
     * @throws DataAccessException if the read cannot complete
     */
    Optional<Product> findById(UUID id);

    /**
     * US8, US10–12. Match a normalized keyword, filter and order. A null argument omits that restriction.
     * No matches return an empty list.
     * @throws DataAccessException if the read cannot complete
     */
    List<Product> matching(String keyword, ProductFilterCriteria criteria, ProductSortOption sort);

    /**
     * US14, US28, admin catalog. Return products in this category, or all products when categoryId is null.
     * No matches return an empty list.
     * @throws DataAccessException if the read cannot complete
     */
    List<Product> inCategory(UUID categoryId);

    /**
     * US28. Return products whose stock is at or below the supplied threshold.
     * No matches return an empty list.
     * @throws DataAccessException if the read cannot complete
     */
    List<Product> lowStock(int threshold);

    /**
     * US23, US25, US29–31, US33–35. Store the supplied product by id so subsequent reads see it.
     * No empty outcome for a write.
     * @throws DataAccessException if the write cannot complete
     */
    void save(Product value);
}
