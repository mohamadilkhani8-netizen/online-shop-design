package org.example.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.example.model.entity.Order;
import org.example.model.enums.OrderStatus;

/** Order snapshots, customer history and status queries. */
public interface OrderRepository {

    /**
     * US23–25, US27. Look up the order with this id.
     * No match returns Optional.empty().
     * @throws DataAccessException if the read cannot complete
     */
    Optional<Order> findById(UUID id);

    /**
     * US26. Return orders owned by the supplied user ID.
     * No matches return an empty list.
     * @throws DataAccessException if the read cannot complete
     */
    List<Order> byOwner(UUID ownerId);

    /**
     * US36. Return orders matching the supplied status. Null selects all.
     * No matches return an empty list.
     * @throws DataAccessException if the read cannot complete
     */
    List<Order> byStatus(OrderStatus status);

    /**
     * US30–31. Test whether an order for this owner and product has one of the supplied states.
     * No match returns false.
     * @throws DataAccessException if the read cannot complete
     */
    boolean containsProduct(UUID ownerId, UUID productId, Set<OrderStatus> statuses);

    /**
     * US20–25. Store the supplied order by id so subsequent reads see it.
     * No empty outcome for a write.
     * @throws DataAccessException if the write cannot complete
     */
    void save(Order value);
}
