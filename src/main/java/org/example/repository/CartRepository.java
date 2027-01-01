package org.example.repository;

import java.util.Optional;
import java.util.UUID;
import org.example.model.entity.Cart;

/** One shopping cart per owner. */
public interface CartRepository {

    /**
     * US15–22. Look up this owner’s cart without creating it.
     * No match returns Optional.empty().
     * @throws DataAccessException if the read cannot complete
     */
    Optional<Cart> findByOwner(UUID ownerId);

    /**
     * US15–22. Store the supplied cart by owner ID so subsequent reads see it.
     * No empty outcome for a write.
     * @throws DataAccessException if the write cannot complete
     */
    void save(Cart value);
}
